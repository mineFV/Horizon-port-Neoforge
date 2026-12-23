// Runs the bridge (BridgeRust's bridge.rs) on the translation of the made-up Counter mod (testmod/counter), as
// Horizon's block-entity tick would: TRANSLATED_DIR holds translated.rs and bridge.rs (written with --bridge super::java).
use horizon_world::nbt::{Compound, JavaString, Tag};

#[allow(dead_code, unused_mut, unused_variables, unused_parens, unused_assignments, unreachable_code, non_snake_case, clippy::all)]
mod java {
    include!(concat!(env!("TRANSLATED_DIR"), "/translated.rs"));
}

mod bridge {
    include!(concat!(env!("TRANSLATED_DIR"), "/bridge.rs"));
}

fn shown(c: &Compound) -> String {
    let mut parts = Vec::new();
    for (k, v) in c {
        parts.push(format!("{}={:?}", String::from_utf16_lossy(&k.0), v));
    }
    parts.join(" ")
}

/// A compound as the game writes one in commands, for the few kinds of tag a counter's start has.
fn text(c: &Compound) -> String {
    let parts = c.iter().map(|(k, v)| {
        let key = String::from_utf16_lossy(&k.0);
        let value = match v {
            Tag::Compound(inner) => text(inner),
            Tag::Long(n) => format!("{n}L"),
            Tag::String(s) => format!("{:?}", String::from_utf16_lossy(&s.0)),
            other => format!("{other:?}"),
        };
        if key.contains(':') { format!("{key:?}:{value}") } else { format!("{key}:{value}") }
    });
    format!("{{{}}}", parts.collect::<Vec<_>>().join(","))
}

/// A made-up world: stone below y = 2, air above, the Counter block at the positions ticked, with its `lit` kept;
/// how many questions it was asked, and how many times it was lit. A Pusher below one more Counter, which is there
/// (NEIGHBOUR 0), taken away (1), or there in a chunk that isn't loaded (2): no question about it is answered then. In
/// its place, a block of the game's with a block entity, a chest (3), or without, stone (4).
static ASKED: std::sync::atomic::AtomicUsize = std::sync::atomic::AtomicUsize::new(0);
static LIT: std::sync::Mutex<Option<std::collections::HashMap<(i32, i32, i32), bool>>> = std::sync::Mutex::new(None);
static LIT_ON: std::sync::atomic::AtomicUsize = std::sync::atomic::AtomicUsize::new(0);
const COUNTERS: [(i32, i32, i32); 5] = [(1, 2, 3), (4, 5, 6), (7, 8, 9), (27, 8, 9), (1001, 100, 1000)];
const ABOVE: (i32, i32, i32) = (20, 21, 22);
const PUSHER: (i32, i32, i32) = (20, 20, 22);
static NEIGHBOUR: std::sync::atomic::AtomicUsize = std::sync::atomic::AtomicUsize::new(0);
/// How many times the comparators beside the Pusher were told its output changed ("outputsignal x y z").
static OUTPUT_SIGNALS: std::sync::atomic::AtomicUsize = std::sync::atomic::AtomicUsize::new(0);
/// The counter that comes and goes, at x = 1000 where it notes what it is told, and the block there now.
const GOING: [i32; 3] = [1000, 100, 1000];
static THERE: std::sync::Mutex<&str> = std::sync::Mutex::new("counter:counter[lit=false]");
/// The redstone that reaches it from the blocks around.
static POWER: std::sync::atomic::AtomicI32 = std::sync::atomic::AtomicI32::new(0);
/// Whether the world calls the bridge back while the Java waits for its answer, as Horizon may.
static CALLS_BACK: std::sync::atomic::AtomicBool = std::sync::atomic::AtomicBool::new(false);
/// Below the pump: the block there now; and what the world was told of it (its writes, its neighbours, game events).
const PUMPED: (i32, i32, i32) = (30, 99, 30);
static BELOW: std::sync::Mutex<String> = std::sync::Mutex::new(String::new());
static TOLD: std::sync::Mutex<Vec<String>> = std::sync::Mutex::new(Vec::new());
/// The block with a menu and a screen of its own (DialBlock).
const DIAL: (i32, i32, i32) = (60, 61, 62);
/// The blocks the world was asked whether they have a block entity ("blockentity id"), in order.
static BLOCK_ENTITY_ASKED: std::sync::Mutex<Vec<String>> = std::sync::Mutex::new(Vec::new());

/// What Horizon says of the game's blocks here: their properties and their default states.
fn states(id: &str) -> Option<&'static str> {
    Some(match id {
        "minecraft:air" => ";minecraft:air",
        "minecraft:stone" => ";minecraft:stone",
        "minecraft:redstone_block" => ";minecraft:redstone_block",
        "minecraft:lever" => "face=floor|wall|ceiling,facing=north|south|west|east,powered=true|false;minecraft:lever[face=wall,facing=north,powered=false]",
        "minecraft:water" => "level=0|1|2|3|4|5|6|7|8|9|10|11|12|13|14|15;minecraft:water[level=0]",
        "minecraft:lava" => "level=0|1|2|3|4|5|6|7|8|9|10|11|12|13|14|15;minecraft:lava[level=0]",
        "minecraft:bubble_column" => "drag=true|false;minecraft:bubble_column[drag=true]",
        "minecraft:chest" => "facing=north|south|west|east,type=single|left|right,waterlogged=true|false;minecraft:chest[facing=north,type=single,waterlogged=false]",
        "minecraft:oak_stairs" => concat!(
            "facing=north|south|west|east,half=top|bottom,shape=straight|inner_left|inner_right|outer_left|outer_right,waterlogged=true|false;",
            "minecraft:oak_stairs[facing=north,half=bottom,shape=straight,waterlogged=false]"
        ),
        _ => return None,
    })
}

/// The world below the pump: its block, written as Horizon writes one; what the writes are told is kept.
fn pumped(words: &[&str], question: &str) -> Option<String> {
    let mut below = BELOW.lock().unwrap();
    let put = |below: &mut String, state: String| {
        let changed = *below != state;
        *below = state;
        changed.to_string()
    };
    if words[0] != "block" {
        TOLD.lock().unwrap().push(question.to_string());
    }
    Some(match words {
        ["block", ..] => below.clone(),
        ["setblock", _, _, _, state, _] => put(&mut below, state.to_string()),
        ["set", _, _, _, "waterlogged", value, _] => {
            let state = below.replace("waterlogged=true", "waterlogged=_").replace("waterlogged=false", "waterlogged=_").replace('_', "\u{1}");
            let state = state.replace("waterlogged=\u{1}", &format!("waterlogged={value}")).replace('\u{1}', "_");
            put(&mut below, state)
        }
        ["set", _, _, _, key, value, _] => (!below.contains(&format!("{key}={value}"))).to_string(),
        ["destroyblock", ..] => put(&mut below, "minecraft:air".to_string()),
        ["neighbours", ..] => "true".to_string(),
        _ => return None,
    })
}

fn world(question: &[u16]) -> Option<Vec<u16>> {
    ASKED.fetch_add(1, std::sync::atomic::Ordering::Relaxed);
    let q = String::from_utf16_lossy(question);
    let words: Vec<&str> = q.split(' ').collect();
    let mut lit = LIT.lock().unwrap();
    let lit = lit.get_or_insert_with(std::collections::HashMap::new);
    let place = |x: &str, y: &str, z: &str| Some((x.parse::<i32>().ok()?, y.parse::<i32>().ok()?, z.parse::<i32>().ok()?));
    let neighbour = NEIGHBOUR.load(std::sync::atomic::Ordering::Relaxed);
    if CALLS_BACK.swap(false, std::sync::atomic::Ordering::Relaxed) {
        println!("called back while it waits: {:?}", bridge::item_bar(&Compound::new(), &mut |_| None));
    }
    let answer = match words.as_slice() {
        [_, x, y, z, ..] if place(x, y, z) == Some(PUMPED) => pumped(&words, &q)?,
        ["states", id] => states(id)?.to_string(),
        // Water can be replaced and is as hard as 100; the stairs can't, and are as hard as 2.
        ["stateinfo", state] => if state.starts_with("minecraft:oak_stairs") { format!("false {} 0", 2f32.to_bits() as i32) } else { format!("true {} 0", 100f32.to_bits() as i32) },
        ["gamerule", "water_source_conversion"] => "true".to_string(),
        ["powered", x, y, z] if place(x, y, z)? == (GOING[0], GOING[1], GOING[2]) => (POWER.load(std::sync::atomic::Ordering::Relaxed) > 0).to_string(),
        ["signal", x, y, z] if place(x, y, z)? == (GOING[0], GOING[1], GOING[2]) => POWER.load(std::sync::atomic::Ordering::Relaxed).to_string(),
        ["gameevent", ..] => {
            TOLD.lock().unwrap().push(q.clone());
            "true".to_string()
        }
        ["block", x, y, z] => {
            let at = place(x, y, z)?;
            if at == (GOING[0], GOING[1], GOING[2]) {
                return Some(THERE.lock().unwrap().encode_utf16().collect());
            }
            if at == ABOVE && neighbour == 2 {
                return None;
            }
            if at == ABOVE && neighbour == 3 {
                "minecraft:chest[facing=north,type=single,waterlogged=false]".to_string()
            } else if at == ABOVE && neighbour == 4 {
                "minecraft:stone".to_string()
            } else if COUNTERS.contains(&at) || (at == ABOVE && neighbour == 0) {
                format!("counter:counter[lit={}]", lit.get(&at).copied().unwrap_or(false))
            } else if at == PUSHER {
                "counter:pusher".to_string()
            } else if at == DIAL {
                "counter:dial".to_string()
            } else if at.1 < 2 {
                "minecraft:stone".to_string()
            } else {
                "minecraft:air".to_string()
            }
        }
        ["set", x, y, z, "lit", value, "3"] => {
            let at = (x.parse::<i32>().ok()?, y.parse::<i32>().ok()?, z.parse::<i32>().ok()?);
            let on = *value == "true";
            let was = lit.insert(at, on).unwrap_or(false);
            if on && !was {
                LIT_ON.fetch_add(1, std::sync::atomic::Ordering::Relaxed);
            }
            (was != on).to_string()
        }
        ["isloaded", x, y, z] => (place(x, y, z)? != ABOVE || neighbour != 2).to_string(),
        ["bounds", x, y, z] => {
            let at = place(x, y, z)?;
            (at.0.abs() < 30_000_000 && at.2.abs() < 30_000_000 && (-64..320).contains(&at.1)).to_string()
        }
        ["height"] => "-64 384".to_string(),
        ["outputsignal", x, y, z] => {
            if place(x, y, z)? == PUSHER {
                OUTPUT_SIGNALS.fetch_add(1, std::sync::atomic::Ordering::Relaxed);
            }
            "true".to_string()
        }
        // The language the Pusher's texts are in: one key has a text, any other none.
        ["text", key] => if *key == "counter.pusher.found" { "=Found %s above".to_string() } else { "-".to_string() },
        // A chest has a block entity; no other block of the game's here has.
        ["blockentity", id] => {
            BLOCK_ENTITY_ASKED.lock().unwrap().push(id.to_string());
            (*id == "minecraft:chest").to_string()
        }
        // The chunk the Counter's blocks are in (blocks 16 to 31 on x and z) is loaded, and the one east of it; no other is.
        ["loaded", x, z] => (matches!(x.parse::<i32>().ok()?, 1 | 2) && z.parse::<i32>().ok()? == 1).to_string(),
        // The server's tick has time; its view distance is 10 chunks.
        ["hastime"] => "true".to_string(),
        ["viewdistance"] => "10".to_string(),
        ["dimension"] => "minecraft:the_nether".to_string(),
        ["tag" | "registered" | "recipes" | "items" | "item", ..] => data(&words)?,
        _ => return None,
    };
    Some(answer.encode_utf16().collect())
}

/// The game's data: none read yet (0), the world's as it opened (1), another's once it was read again (2).
static DATA: std::sync::atomic::AtomicUsize = std::sync::atomic::AtomicUsize::new(0);
/// What the mod's Java asked of it, in order.
static DATA_ASKED: std::sync::Mutex<Vec<String>> = std::sync::Mutex::new(Vec::new());

/// The items of the game: a diamond, one the stand-ins weren't given (a later version's), the mod's. The mod's recipes, a
/// line for each's id and one for its file: at first four, one its serializer refuses and one whose tag is empty, then
/// one; smelting's, as Minecraft 26.3 writes them. What the mod's item tag holds: a diamond, the counter's item the mod's
/// files put there too not among the game's items then; the later item once read again.
fn data(words: &[&str]) -> Option<String> {
    let read = DATA.load(std::sync::atomic::Ordering::Relaxed);
    if read == 0 {
        return None;
    }
    DATA_ASKED.lock().unwrap().push(words.join(" "));
    let first = read == 1;
    Some(match words {
        ["items"] => "minecraft:barrier,minecraft:diamond,minecraft:copper_nugget,counter:counter".to_string(),
        ["item", "minecraft:copper_nugget", _] => "- 30 max_stack_size:64,rarity:rare".to_string(),
        ["tag", "item", "counter:counted"] => if first { "minecraft:diamond" } else { "minecraft:copper_nugget" }.to_string(),
        ["tag", "item", _] => String::new(),
        ["registered", "item", id] => (*id != "counter:counter").to_string(),
        ["recipes", "counter:counting"] if first => concat!(
            "counter:nugget\n{\"type\":\"counter:counting\",\"input\":{\"item\":\"minecraft:copper_nugget\"},\"seconds\":2}\n",
            "counter:tagged\n{\"type\":\"counter:counting\",\"input\":{\"tag\":\"counter:counted\"},\"seconds\":3}\n",
            "counter:broken\n{\"type\":\"counter:counting\",\"input\":{\"item\":\"minecraft:diamond\"},\"seconds\":0}\n",
            "counter:nothing\n{\"type\":\"counter:counting\",\"input\":{\"tag\":\"counter:nobody\"},\"seconds\":4}\n"
        ).to_string(),
        ["recipes", "counter:counting"] => "counter:tagged\n{\"type\":\"counter:counting\",\"input\":{\"tag\":\"counter:counted\"},\"seconds\":5}\n".to_string(),
        ["recipes", "minecraft:smelting"] => "minecraft:nugget\n{\"type\":\"minecraft:smelting\",\"cookingtime\":200,\"experience\":0.1,\"ingredient\":[\"minecraft:diamond\",\"#counter:counted\"],\"result\":{\"id\":\"minecraft:copper_nugget\"}}\n".to_string(),
        _ => return None,
    })
}

/// The letters of a text in the game's JSON form: its literals and its translations' keys.
fn letters(json: &str) -> String {
    let mut out = String::new();
    for key in ["\"text\":\"", "\"translate\":\""] {
        for part in json.split(key).skip(1) {
            out.push_str(part.split('"').next().unwrap());
        }
    }
    out
}

/// The clicks the screen sent its menu's server, by their numbers.
static CLICKED: std::sync::Mutex<Vec<i32>> = std::sync::Mutex::new(Vec::new());

/// What Horizon's client answers of a screen's texts (each letter 6 wide, a text cut in no lines), its keyboard and its
/// sounds; the world the rest.
fn client(question: &[u16]) -> Option<Vec<u16>> {
    let q = String::from_utf16_lossy(question);
    let (what, about) = q.split_once(' ').unwrap_or((&q, ""));
    let answer = match what {
        "textwidth" => (6 * letters(about).chars().count()).to_string(),
        "textsplit" => about.split_once(' ')?.1.to_string(),
        "bidi" | "keydown" => "false".to_string(),
        "playsound" => {
            println!("dial: a sound: {about}");
            "true".to_string()
        }
        "menubutton" => {
            CLICKED.lock().unwrap().push(about.parse().ok()?);
            "true".to_string()
        }
        _ => return world(question),
    };
    Some(answer.encode_utf16().collect())
}

/// A piece of a screen, in one line.
fn drawn(d: &bridge::Drawn) -> String {
    use bridge::Piece::*;
    let what = match &d.what {
        Fill(r, a, b) => format!("fill {r:?} {a:08x} {b:08x}"),
        Texture(t, r, uv, c) => format!("texture {t} {r:?} of {uv:?} {c:08x}"),
        Atlas(t, r, uv, c) => format!("atlas {t} {r:?} of {uv:?} {c:08x}"),
        Sprite(t, r, c) => format!("sprite {t} {r:?} {c:08x}"),
        Text(t, p, c, shadow) => format!("text {} {p:?} {c:08x} {shadow}", letters(t)),
        Item(c, p, icon, over, t) => format!("item {} {p:?} {icon} {over} {t:?}", text(c)),
        Tooltip(lines, p, size) => format!("tooltip {:?} {p:?} {size:?}", lines.iter().map(|l| letters(l)).collect::<Vec<_>>()),
    };
    let (scale, at) = (if d.scale == [1.0, 1.0] { String::new() } else { format!(" scaled {:?}", d.scale) }, if d.at == [0.0, 0.0] { String::new() } else { format!(" at {:?}", d.at) });
    format!("{what}{scale}{at}{}", d.clip.map_or(String::new(), |c| format!(" cut to {c:?}")))
}

fn ticks(at: [i32; 3], n: usize, nbt: &mut Compound) -> usize {
    let mut changed = 0;
    for _ in 0..n {
        if let Some(next) = bridge::tick("counter:counter", "counter:counter", at, nbt, &mut world) {
            *nbt = next;
            changed += 1;
        }
    }
    changed
}

fn main() {
    // A new block entity: 45 ticks, saved every tick (its ticks change each time).
    let mut nbt = Compound::new();
    nbt.insert(JavaString::from("horizon"), Tag::Int(7));
    let changed = ticks([1, 2, 3], 45, &mut nbt);
    println!("new: {} changes; {}", changed, shown(&nbt));
    // The world reloaded elsewhere: a block entity loaded from that compound goes on counting.
    let mut moved = nbt.clone();
    ticks([4, 5, 6], 25, &mut moved);
    println!("loaded: {}", shown(&moved));
    // Its compound changed by something else: made again from it.
    let mut edited = nbt.clone();
    edited.insert(JavaString::from("ticks"), Tag::Int(1000));
    ticks([1, 2, 3], 5, &mut edited);
    println!("edited: {}", shown(&edited));
    println!("asked: {}; lit {} times; lit now at (1, 2, 3): {:?}", ASKED.load(std::sync::atomic::Ordering::Relaxed), LIT_ON.load(std::sync::atomic::Ordering::Relaxed),
        LIT.lock().unwrap().as_ref().and_then(|m| m.get(&(1, 2, 3)).copied()));
    // Every kind of tag, to the mod's and back.
    let mut all = Compound::new();
    all.insert(JavaString::from("b"), Tag::Byte(-3));
    all.insert(JavaString::from("s"), Tag::Short(-300));
    all.insert(JavaString::from("i"), Tag::Int(70000));
    all.insert(JavaString::from("l"), Tag::Long(1 << 40));
    all.insert(JavaString::from("f"), Tag::Float(2.5f32.to_bits()));
    all.insert(JavaString::from("d"), Tag::Double((-1e10f64).to_bits()));
    all.insert(JavaString(vec![0xD800, 0x61]), Tag::String(JavaString(vec![0xDC00, 0x7A])));
    all.insert(JavaString::from("ba"), Tag::ByteArray(vec![0, 255, 128]));
    all.insert(JavaString::from("ia"), Tag::IntArray(vec![i32::MIN, 3]));
    all.insert(JavaString::from("la"), Tag::LongArray(vec![i64::MAX]));
    all.insert(JavaString::from("li"), Tag::List(vec![Tag::Int(1), Tag::Int(2)]));
    let mut inner = Compound::new();
    inner.insert(JavaString::from("x"), Tag::List(vec![]));
    all.insert(JavaString::from("c"), Tag::Compound(inner));
    let back = bridge::to_java(&Tag::Compound(all.clone())).and_then(|j| bridge::from_java(&j));
    println!("round trip: {}", match back { Ok(Tag::Compound(c)) => (c == all).to_string(), other => format!("{:?}", other.err().map(|e| java::jdescribe(&e))) });
    // Its config files, as Horizon hands them over (API 397): listed with the text of a new one; read again with
    // another value, the mod counts its seconds by it; a file that isn't the mod's is said not to be.
    for (kind, file, text) in bridge::configs() {
        println!("config: {} {} {:?}", kind, file, text);
    }
    let found = bridge::config("counter-common.toml", "ticks_per_second = 10\n", true);
    let missing = bridge::config("nope.toml", "", false);
    let mut fast = Compound::new();
    ticks([7, 8, 9], 45, &mut fast);
    println!("reloaded: {} {}; {}", found, missing, shown(&fast));
    // Its item slots, kept by Horizon: three diamonds put in the first go to its Java, which moves one a second to the
    // second slot (10 ticks a second now); what it changed comes back, and isn't given to it again. The game's block and
    // item ids, and the diamond's components (a stack placed below reads them), given first, as `dump`'s facts give them.
    // Its compound saves no items: they are Horizon's slots.
    let given = |s: &str| java::jbridge_string(&s.encode_utf16().collect::<Vec<u16>>());
    for (registry, ids) in [("block", "minecraft:air,minecraft:stone,minecraft:chest"), ("item", "minecraft:diamond"), ("item_blocks", ""), ("block_items", ""), ("component", "minecraft:enchantments"),
        ("components", "minecraft:diamond=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common")] {
        java::horizon_bridge__known(given(registry), given(ids)).expect("the game's ids given");
    }
    let stone = |n: i32| {
        let mut c = Compound::new();
        c.insert(JavaString::from("id"), Tag::String(JavaString::from("minecraft:diamond")));
        c.insert(JavaString::from("count"), Tag::Int(n));
        c
    };
    let (mut nbt, mut items) = (Compound::new(), vec![Some(stone(3)), None]);
    for t in 0..45 {
        let ticked = bridge::tick_slots("counter:counter", "counter:counter", [7, 8, 9], &nbt, items.clone(), false, &mut world);
        if let Some(next) = ticked.nbt {
            nbt = next;
        }
        for (i, item) in &ticked.items {
            items[*i] = item.clone();
        }
        bridge::wrote([7, 8, 9], &ticked.items);
        if !ticked.items.is_empty() {
            println!("slots at {}: {}", t, ticked.items.iter().map(|(i, item)| format!("{}={}", i, item.as_ref().map_or("none".to_string(), shown))).collect::<Vec<_>>().join(" "));
        }
        if t == 25 {
            // A player takes what is in its second slot: given to its Java, which goes on from there.
            items[1] = None;
        }
    }
    println!("slots: {:?}; saved: {}", items.iter().map(|i| i.as_ref().map(shown)).collect::<Vec<_>>(), shown(&nbt));
    // Stacks of Minecraft 26.3's with what the mod's Java doesn't read of them (a name with a click, a lore of lines of two
    // kinds, enchantments, a component 1.21.1 hasn't): moved from slot to slot by its Java, they are as they were.
    let s = |text: &str| Tag::String(JavaString::from(text));
    let map = |pairs: Vec<(&str, Tag)>| pairs.into_iter().map(|(k, v)| (JavaString::from(k), v)).collect::<Compound>();
    let mut named = stone(2);
    named.insert(JavaString::from("components"), Tag::Compound(map(vec![
        ("minecraft:custom_name", Tag::Compound(map(vec![("text", s("Shiny")), ("color", s("gold")), ("click_event", Tag::Compound(map(vec![("action", s("run_command")), ("command", s("say hi"))])))]))),
        ("minecraft:lore", Tag::List(vec![s("plain"), Tag::Compound(map(vec![("text", s("bold")), ("bold", Tag::Byte(1))]))])),
        ("minecraft:enchantments", Tag::Compound(map(vec![("minecraft:mending", Tag::Int(1))]))),
        ("minecraft:item_model", s("a:b")),
    ])));
    let (mut nbt, mut items) = (Compound::new(), vec![Some(named.clone()), None]);
    for _ in 0..15 {
        let ticked = bridge::tick_slots("counter:counter", "counter:counter", [27, 8, 9], &nbt, items.clone(), false, &mut world);
        nbt = ticked.nbt.unwrap_or(nbt);
        for (i, item) in &ticked.items {
            items[*i] = item.clone();
        }
        bridge::wrote([27, 8, 9], &ticked.items);
    }
    println!("carried: {}", items.iter().map(|i| i.as_ref().map_or("none".to_string(), |c| format!("{:?} {}", c.get(&JavaString::from("count")),
        c.get(&JavaString::from("components")) == named.get(&JavaString::from("components"))))).collect::<Vec<_>>().join(", "));
    // What its slots take: no answer without the glue for a mod's own API (Mekanism's alone has one).
    println!("takes: {:?}", bridge::takes([7, 8, 9], 0, &stone(1), &mut world));
    // Placed from a stack whose component says where to start: its Java takes it before its first tick, as the game's
    // BlockItem.place gives a stack's components, read by the mod's own codec (translated); a value the codec refuses
    // is left out of the stack, and the counter starts afresh.
    let placed = |seconds: i64| {
        let mut start = Compound::new();
        start.insert(JavaString::from("seconds"), Tag::Long(seconds));
        let mut components = Compound::new();
        components.insert(JavaString::from("counter:start"), Tag::Compound(start));
        let mut stack = stone(1);
        stack.insert(JavaString::from("id"), Tag::String(JavaString::from("counter:counter")));
        stack.insert(JavaString::from("components"), Tag::Compound(components));
        stack
    };
    for (at, seconds) in [([10, 11, 12], 100), ([13, 14, 15], -5)] {
        bridge::placed(at, placed(seconds), None);
        let mut nbt = Compound::new();
        ticks(at, 1, &mut nbt);
        println!("placed {}: {}", seconds, shown(&nbt));
    }
    // The counter's item draws its own looks (CounterItem), as its Java gives them: a bar as long as its start's seconds
    // (13 at most), in green, and none without a start; its tooltip's own lines, each a text in the game's JSON form.
    let item = |seconds: Option<i64>| {
        let mut c = Compound::new();
        c.insert(JavaString::from("id"), Tag::String(JavaString::from("counter:counter")));
        c.insert(JavaString::from("count"), Tag::Int(1));
        if let Some(seconds) = seconds {
            let mut start = Compound::new();
            start.insert(JavaString::from("seconds"), Tag::Long(seconds));
            let mut components = Compound::new();
            components.insert(JavaString::from("counter:start"), Tag::Compound(start));
            c.insert(JavaString::from("components"), Tag::Compound(components));
        }
        c
    };
    println!("item bar, started at 100: {:?}; at 5: {:?}; without a start: {:?}", bridge::item_bar(&item(Some(100)), &mut world), bridge::item_bar(&item(Some(5)), &mut world),
        bridge::item_bar(&item(None), &mut world));
    for line in bridge::item_tooltip(&item(Some(100)), &mut world).unwrap_or_default() {
        println!("item tooltip: {}", line);
    }
    // Neighbours: a Pusher below a Counter that ticked once, with five diamonds in its first slot, finds it as
    // Mekanism's machines find theirs: its block entity (the one kept since its first tick, the same object asked of its
    // chunk as Mekanism's cables ask, none from the chunk beside) and its item handler from
    // below (a capability's cache); the Counter's block taken away, neither; there in a chunk that isn't loaded,
    // neither; back, both again. Then Horizon says the Counter was removed (its block broken): let go at the next tick,
    // which tells the Pusher's cache (it asked since); a new Counter placed there, made at its first tick, tells it
    // again, and is found, its slots empty.
    let above = [ABOVE.0, ABOVE.1, ABOVE.2];
    bridge::tick_slots("counter:counter", "counter:counter", above, &Compound::new(), vec![Some(stone(5)), None], false, &mut world);
    let mut pusher = Compound::new();
    let look = |what: &str, pusher: &mut Compound| {
        if let Some(next) = bridge::tick("counter:pusher", "counter:pusher", [PUSHER.0, PUSHER.1, PUSHER.2], pusher, &mut world) {
            *pusher = next;
        }
        println!("pusher, {}: {}", what, shown(pusher));
    };
    for (neighbour, what) in [(0, "the counter there"), (1, "the counter gone"), (2, "the counter unloaded"), (0, "the counter back")] {
        NEIGHBOUR.store(neighbour, std::sync::atomic::Ordering::Relaxed);
        look(what, &mut pusher);
    }
    NEIGHBOUR.store(1, std::sync::atomic::Ordering::Relaxed);
    bridge::removed(above, false);
    look("the counter removed", &mut pusher);
    NEIGHBOUR.store(0, std::sync::atomic::Ordering::Relaxed);
    bridge::tick("counter:counter", "counter:counter", above, &Compound::new(), &mut world);
    look("the counter placed again", &mut pusher);
    // Blocks of the game's above it in the Counter's place: whether one has a block entity is Horizon's answer, asked
    // once for each block however often it is looked at; a chest's block entity isn't the mod's, so none is found there.
    for (neighbour, what) in [(3, "a chest above"), (3, "a chest above still"), (4, "stone above"), (4, "stone above still")] {
        NEIGHBOUR.store(neighbour, std::sync::atomic::Ordering::Relaxed);
        look(what, &mut pusher);
    }
    println!("asked whether a block has a block entity: {:?}", BLOCK_ENTITY_ASKED.lock().unwrap());
    // An energy gauge's text: none for a mod without the glue for its own GUI (Mekanism's alone has one).
    println!("energy text without the mod's glue: {:?}", bridge::energy_text(1, 2, &mut world));
    println!("pusher told the comparators beside it {} times", OUTPUT_SIGNALS.load(std::sync::atomic::Ordering::Relaxed));
    // A pump over blocks of the game's (PumpBlockEntity), four ticks over each: what it says it found and did, as in a NeoForge
    // server (essais' explore CounterPump gives the same words), then what the world was asked to do for it.
    for start in ["minecraft:water[level=0]", "minecraft:oak_stairs[facing=east,half=top,shape=straight,waterlogged=true]", "minecraft:lava[level=0]", "minecraft:water[level=11]", "minecraft:bubble_column[drag=false]"] {
        *BELOW.lock().unwrap() = start.to_string();
        let mut pump = Compound::new();
        for _ in 0..4 {
            if let Some(next) = bridge::tick("counter:pump", "counter:pump", [PUMPED.0, PUMPED.1 + 1, PUMPED.2], &pump, &mut world) {
                pump = next;
            }
        }
        if let Some(Tag::String(did)) = pump.get(&JavaString::from("did")) {
            for line in String::from_utf16_lossy(&did.0).lines() {
                println!("pump: {line}");
            }
        }
        if start.contains("stairs") {
            println!("pump told: {}", TOLD.lock().unwrap().join("; "));
        }
        TOLD.lock().unwrap().clear();
    }
    // A counter that comes and goes, noting what it is told (goings), as NeoForge's level tells it (essais' explore
    // CounterGoings gives the same words): placed from a stack, three diamonds in its first slot and one in its second,
    // then broken: its item takes what its loot table copies of it (its start, with how many its first slot holds), so
    // the first slot's diamonds are in the item and the second's spill. Then replaced by stone, broken before its first
    // tick, and its chunk unloaded, then back: read from its save. Last, by a pusher, itself a block with a block entity.
    let nothing = "minecraft:air";
    let player = Some((0x41c82c87_7afb_4024_ba57_13d2c99cae77_u128, "[Minecraft]".to_string()));
    let there = |block: &'static str| *THERE.lock().unwrap() = block;
    let (mut said, mut beside) = (0, Compound::new());
    let mut goings = |what: &str| {
        // What the counters there were told since: any of them saves it all, one beside it that stays.
        ticks([1001, 100, 1000], 1, &mut beside);
        let all = match beside.get(&JavaString::from("goings")) {
            Some(Tag::String(text)) => String::from_utf16_lossy(&text.0),
            other => format!("{:?}", other),
        };
        println!("goings, {}: {}", what, &all[said.min(all.len())..]);
        said = all.len();
    };
    goings("another beside it");
    let mut full = Compound::new();
    let filled = |nbt: &mut Compound| {
        bridge::placed(GOING, placed(100), player.clone());
        *nbt = Compound::new();
        let items = vec![Some(stone(3)), Some(stone(1))];
        if let Some(next) = bridge::tick_slots("counter:counter", "counter:counter", GOING, nbt, items, false, &mut world).nbt {
            *nbt = next;
        }
    };
    let broken = |nbt: &Compound, items: Option<Vec<Option<Compound>>>| {
        let taken = bridge::broken("counter:counter", "counter:counter", GOING, nbt, items, "counter:counter", "counter:start", &mut world);
        println!("broken: slots in its item {:?}; it takes {}; again {:?}", taken, bridge::packed(GOING).as_ref().map_or("none".to_string(), text), bridge::packed(GOING));
    };
    filled(&mut full);
    goings("placed");
    broken(&full, Some(vec![Some(stone(3)), Some(stone(1))]));
    goings("being broken");
    there(nothing);
    bridge::removed(GOING, false);
    goings("broken");
    there("counter:counter[lit=false]");
    filled(&mut full);
    goings("placed again");
    broken(&full, None);
    there("minecraft:stone");
    bridge::removed(GOING, false);
    goings("replaced by stone, its slots spilt");
    there("counter:counter[lit=false]");
    bridge::placed(GOING, placed(100), player.clone());
    broken(&Compound::new(), Some(vec![None, None]));
    there(nothing);
    bridge::removed(GOING, false);
    goings("placed and broken at once");
    there("counter:counter[lit=false]");
    filled(&mut full);
    goings("placed once more");
    // The blocks beside it change, as the level tells it: a stone set there, a redstone block above, taken away, a lever's.
    bridge::beside(GOING, nothing.to_string(), [1001, 100, 1000], false);
    goings("a stone beside it");
    POWER.store(15, std::sync::atomic::Ordering::Relaxed);
    bridge::beside(GOING, nothing.to_string(), [1000, 101, 1000], false);
    goings("a redstone block above it");
    POWER.store(0, std::sync::atomic::Ordering::Relaxed);
    bridge::beside(GOING, "minecraft:redstone_block".to_string(), [1000, 101, 1000], false);
    goings("that taken away");
    bridge::beside(GOING, "minecraft:lever".to_string(), [1000, 100, 999], false);
    // One whose block entity isn't made (a block that doesn't tick, or hasn't yet): nothing to tell.
    bridge::beside([1000, 100, 2000], nothing.to_string(), [1000, 100, 2001], false);
    goings("the north told it too, as a lever");
    bridge::unloaded(GOING);
    goings("its chunk unloaded");
    bridge::tick_slots("counter:counter", "counter:counter", GOING, &full, vec![None, None], false, &mut world);
    goings("its chunk back");
    there("counter:pusher");
    bridge::removed(GOING, true);
    goings("replaced by a pusher, as if pushed");
    // One the bridge doesn't keep (a block that doesn't tick), broken: made from its save.
    there("counter:counter[lit=false]");
    broken(&full, Some(vec![Some(stone(2)), None]));
    // Horizon calls the bridge back while the Java waits for the answer: not run, and said.
    CALLS_BACK.store(true, std::sync::atomic::Ordering::Relaxed);
    let mut other = Compound::new();
    ticks([50, 51, 52], 1, &mut other);
    println!("called back: {}", shown(&other));
    // The server's ticks, as Horizon's server_tick gives them: two where the world runs, then one where it doesn't (a
    // frozen world). Their listeners on the game's bus say what they saw; a counter ticked afterwards saves it.
    for running in [true, true, false] {
        bridge::server_tick(false, running, &mut world);
        bridge::server_tick(true, running, &mut world);
    }
    let mut after = Compound::new();
    ticks([40, 41, 42], 1, &mut after);
    let server = match after.get(&JavaString::from("server")) {
        Some(Tag::String(text)) => String::from_utf16_lossy(&text.0),
        other => format!("{:?}", other),
    };
    println!("server ticks: {}", server);
    // A block with a menu and a screen of its own, opened by its own code (DialBlock): used crouching, nothing; used, its
    // menu open and its screen drawn, its frame split where the slots go, each part from the furthest to the nearest. The mouse over its
    // button, then its gauge: a tooltip; pressed, the button sends its server a message, handled at the server's next
    // tick. Its field written in, the letters kept from Horizon's keys; a key it has no use for handed back. Its cell, which
    // Horizon's menu has none of, clicked: three counters on the cursor put there, one more taken half by half, the rest given to the player.
    let dial = [DIAL.0, DIAL.1, DIAL.2];
    let who = 0x41c82c87_7afb_4024_ba57_13d2c99cae77_u128;
    let mut turned = Compound::new();
    let mut save = |what: &str| {
        if let Some(next) = bridge::tick("counter:dial", "counter:dial", dial, &turned, &mut world) {
            turned = next;
        }
        println!("dial, {}: {}", what, text(&turned));
    };
    save("made");
    let used = |flags: i32| bridge::used(dial, (who, "Turner".to_string()), flags, Compound::new(), Compound::new(), [60.5, 62.0, 62.5], 1, &mut world);
    println!("dial used crouching: {:?}; used: {:?}", used(1), used(0));
    let frame = |what: &str, mouse: [i32; 2], ticks: i32| match bridge::screen(who, [320, 240], mouse, 0.5, ticks, 0, Compound::new(), &mut client) {
        None => println!("dial, {what}: no screen"),
        Some(f) => {
            println!("dial, {what}: corner {:?} closes {}", f.corner, f.closes);
            for (part, pieces) in [("under", &f.under), ("over", &f.over)] {
                for d in pieces {
                    println!("dial   {part}: {}", drawn(d));
                }
            }
        }
    };
    let input = |what: &str, kind: i32, mouse: [f64; 2], which: i32, held: i32| {
        println!("dial, {what}: {}", bridge::input(kind, mouse, which, 0, [0.0, 0.0], held, &mut client));
    };
    frame("opened", [5, 5], 0);
    frame("over its button", [140, 85], 3);
    frame("over its gauge", [90, 70], 0);
    input("its button pressed", 0, [140.0, 85.0], 0, 0);
    input("let go", 1, [140.0, 85.0], 0, 0);
    input("a slot pressed", 0, [85.0, 190.0], 0, 0);
    save("before the server's tick");
    bridge::server_tick(false, true, &mut world);
    save("after it");
    input("its field pressed", 0, [140.0, 65.0], 0, 0);
    for letter in "dy".chars() {
        input("a letter", 5, [0.0, 0.0], letter as i32, 0);
    }
    input("a letter's key", 4, [0.0, 0.0], 69, 0);
    input("its button pressed with shift", 0, [140.0, 85.0], 0, 1);
    bridge::server_tick(false, true, &mut world);
    save("named");
    frame("turned", [5, 5], 1);
    input("a function key", 4, [0.0, 0.0], 290, 0);
    let mut cursor = Compound::new();
    cursor.insert(JavaString::from("id"), Tag::String(JavaString::from("counter:counter")));
    cursor.insert(JavaString::from("count"), Tag::Int(3));
    for (what, which, held) in [("put", 0, 0), ("half taken", 1, 0), ("put back", 0, 0), ("given", 0, 1), ("empty", 0, 0)] {
        input(&format!("its cell, {what}"), 0, [230.0, 105.0], which, held);
        for number in std::mem::take(&mut *CLICKED.lock().unwrap()) {
            match bridge::menu_clicked(who, number, cursor.clone(), &mut world) {
                None => println!("dial   no click"),
                Some((carried, given)) => {
                    println!("dial   on the cursor {}; given {:?}", text(&carried), given.iter().map(text).collect::<Vec<_>>());
                    cursor = carried;
                }
            }
        }
        save("then");
    }
    println!("dial, a menu's own button: {:?}", bridge::menu_clicked(who, 7, Compound::new(), &mut world).is_none());
    bridge::screen_closed(&mut client);
    bridge::menu_closed(who, &mut world);
    save("closed");
    frame("after", [5, 5], 0);
    // The game's data, as Horizon's tags_updated gives it when the world opens, then on /reload, a level ticking after each:
    // what the mod saw of it (DataWatch), saved by a counter ticked afterwards. The component types, the mod's namespace,
    // its item tag's files, the number of recipe files and its data map's file given first, as `dump`'s facts and the jar give them.
    // The game's barrier, which it shows in place of an ingredient of an empty tag, is an item given like the others.
    for (registry, ids) in [("item", "minecraft:barrier,minecraft:diamond"), ("component", "minecraft:max_stack_size,minecraft:rarity,minecraft:lore"),
        ("components", concat!("minecraft:barrier=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:epic,name:block.minecraft.barrier;",
            "minecraft:diamond=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common")),
        ("namespaces", "counter"), ("tags_item", "counter:counted=counter:counter,minecraft:diamond"), ("recipe_files", "1294"),
        ("data_maps", "counter:item/worth\n{\"values\": {\"#counter:counted\": {\"value\": 5},\"counter:counter\": 7,\"counter:lost\": 1}}\n")] {
        java::horizon_bridge__known(given(registry), given(ids)).expect("the game's data given");
    }
    for read in [1, 2] {
        DATA.store(read, std::sync::atomic::Ordering::Relaxed);
        bridge::data_loaded(read == 2, &mut world);
        bridge::level_tick(false, &mut world);
        bridge::level_tick(true, &mut world);
    }
    let mut after = Compound::new();
    ticks([43, 44, 45], 1, &mut after);
    let data = match after.get(&JavaString::from("data")) {
        Some(Tag::String(text)) => String::from_utf16_lossy(&text.0),
        other => format!("{:?}", other),
    };
    println!("data: {}", data);
    println!("asked of the data: {}", DATA_ASKED.lock().unwrap().join("; "));
}
