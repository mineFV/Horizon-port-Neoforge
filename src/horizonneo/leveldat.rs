//! What a world's level.dat says that Horizon's API doesn't (MinecraftServer.isHardcore): read once as the world opens.

/// Whether the world of that folder is hardcore; none when its level.dat isn't there or can't be read. The folder Horizon names may be the
/// world's own or one in it.
pub fn hardcore(world: &std::path::Path) -> Option<bool> {
    let file = std::fs::read(world.join("level.dat")).or_else(|e| world.parent().map_or(Err(e), |above| std::fs::read(above.join("level.dat")))).ok()?;
    hardcore_in(&gunzip(&file)?)
}

/// The byte named "hardcore" of a saved compound (NBT: its kind, 1, its name's length, its name, its value), none without one.
pub fn hardcore_in(saved: &[u8]) -> Option<bool> {
    const NAMED: &[u8] = b"\x01\x00\x08hardcore";
    let at = saved.windows(NAMED.len()).position(|w| w == NAMED)?;
    Some(*saved.get(at + NAMED.len())? != 0)
}

/// What a gzip file holds (RFC 1952), its first member's; none for one cut short, or that isn't one.
pub fn gunzip(file: &[u8]) -> Option<Vec<u8>> {
    if *file.get(..3)? != [0x1f, 0x8b, 8] {
        return None;
    }
    let (flags, mut at) = (*file.get(3)?, 10);
    if flags & 4 != 0 {
        at += 2 + usize::from(*file.get(at)?) + 256 * usize::from(*file.get(at + 1)?);
    }
    for named in [8, 16] {
        if flags & named != 0 {
            at += file.get(at..)?.iter().position(|b| *b == 0)? + 1;
        }
    }
    if flags & 2 != 0 {
        at += 2;
    }
    inflate(file.get(at..)?)
}

/// The bits of a deflated stream, the first of each byte its lowest.
struct Bits<'a> {
    of: &'a [u8],
    at: usize,
}

impl Bits<'_> {
    fn one(&mut self) -> Option<u32> {
        let bit = self.of.get(self.at / 8)? >> (self.at % 8) & 1;
        self.at += 1;
        Some(u32::from(bit))
    }

    /// A number of so many bits, the first read its lowest.
    fn number(&mut self, bits: u32) -> Option<usize> {
        let mut value = 0;
        for i in 0..bits {
            value |= (self.one()? as usize) << i;
        }
        Some(value)
    }

    /// The next symbol of a code (Huffman's), its first bit read first.
    fn symbol(&mut self, code: &Code) -> Option<usize> {
        let mut read = 0;
        for length in 1..=15 {
            read = read << 1 | self.one()?;
            if let Some(symbol) = code.get(&(length, read)) {
                return Some(*symbol);
            }
        }
        None
    }
}

/// Which symbol each word stands for, by how long it is and its bits.
type Code = std::collections::HashMap<(usize, u32), usize>;

/// The code whose words are as long as said, given out in order (RFC 1951, 3.2.2).
fn code(lengths: &[usize]) -> Code {
    let mut made = Code::new();
    let mut word = 0;
    for length in 1..=15 {
        word <<= 1;
        for (symbol, _) in lengths.iter().enumerate().filter(|(_, l)| **l == length) {
            made.insert((length, word), symbol);
            word += 1;
        }
    }
    made
}

/// What a deflated stream holds (RFC 1951).
pub fn inflate(stream: &[u8]) -> Option<Vec<u8>> {
    let mut bits = Bits { of: stream, at: 0 };
    let mut out = Vec::new();
    loop {
        let last = bits.one()? == 1;
        match bits.number(2)? {
            0 => {
                let at = bits.at.div_ceil(8);
                let size = usize::from(*stream.get(at)?) + 256 * usize::from(*stream.get(at + 1)?);
                out.extend_from_slice(stream.get(at + 4..at + 4 + size)?);
                bits.at = (at + 4 + size) * 8;
            }
            1 => {
                let lengths: Vec<usize> = (0..288).map(|s| if s < 144 { 8 } else if s < 256 { 9 } else if s < 280 { 7 } else { 8 }).collect();
                block(&mut bits, &code(&lengths), &code(&[5; 30]), &mut out)?;
            }
            2 => {
                let (literals, distances, own) = (bits.number(5)? + 257, bits.number(5)? + 1, bits.number(4)? + 4);
                let mut lengths = [0; 19];
                for place in [16, 17, 18, 0, 8, 7, 9, 6, 10, 5, 11, 4, 12, 3, 13, 2, 14, 1, 15].into_iter().take(own) {
                    lengths[place] = bits.number(3)?;
                }
                let own = code(&lengths);
                let mut lengths: Vec<usize> = Vec::new();
                while lengths.len() < literals + distances {
                    let (length, times) = match bits.symbol(&own)? {
                        16 => (*lengths.last()?, 3 + bits.number(2)?),
                        17 => (0, 3 + bits.number(3)?),
                        18 => (0, 11 + bits.number(7)?),
                        length => (length, 1),
                    };
                    lengths.extend(std::iter::repeat_n(length, times));
                }
                block(&mut bits, &code(lengths.get(..literals)?), &code(lengths.get(literals..literals + distances)?), &mut out)?;
            }
            _ => return None,
        }
        if last {
            return Some(out);
        }
    }
}

/// A block's bytes, and those before that come again, how many and how far back (RFC 1951, 3.2.5).
fn block(bits: &mut Bits<'_>, literals: &Code, distances: &Code, out: &mut Vec<u8>) -> Option<()> {
    loop {
        let symbol = bits.symbol(literals)?;
        if symbol < 256 {
            out.push(symbol as u8);
            continue;
        }
        if symbol == 256 {
            return Some(());
        }
        let many = match symbol - 257 {
            n @ 0..=7 => n + 3,
            28 => 258,
            n @ 8..=27 => {
                let more = (n / 4 - 1) as u32;
                ((4 + n % 4) << more) + 3 + bits.number(more)?
            }
            _ => return None,
        };
        let back = match bits.symbol(distances)? {
            n @ 0..=3 => n + 1,
            n @ 4..=29 => {
                let more = (n / 2 - 1) as u32;
                ((2 + n % 2) << more) + 1 + bits.number(more)?
            }
            _ => return None,
        };
        let from = out.len().checked_sub(back)?;
        for i in from..from + many {
            out.push(out[i]);
        }
    }
}
