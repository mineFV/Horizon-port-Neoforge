// Runs the bridge (BridgeRust's bridge.rs) on the translation of the made-up Counter mod (testmod/counter), as
// Horizon's block-entity tick would: TRANSLATED_DIR holds translated.rs and bridge.rs (written with --bridge super::java).
use horizon_world::nbt::{Compound, JavaString, Tag};

#[allow(dead_code, unused_mut, unused_variables, unused_parens, unused_assignments, unreachable_code, non_snake_case, clippy::all)]
mod java {
    include!(concat!(env!("TRANSLATED_DIR"), "/translated.rs"));
}

// What only the package's other modules call isn't called here (the package itself is checked against Horizon's API).
#[allow(dead_code)]
mod bridge {
    include!(concat!(env!("TRANSLATED_DIR"), "/bridge.rs"));
}

/// A position of the overworld's, as the bridge has them: with the level's number.
fn o(pos: [i32; 3]) -> bridge::At {
    bridge::at("minecraft:overworld", pos)
}

/// Without it.
fn here(pos: bridge::At) -> [i32; 3] {
    [pos[0], pos[1], pos[2]]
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
            Tag::List(all) if all.iter().all(|one| matches!(one, Tag::Compound(_))) => {
                let each = all.iter().map(|one| match one { Tag::Compound(c) => text(c), _ => String::new() });
                format!("[{}]", each.collect::<Vec<_>>().join(","))
            }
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
const COUNTERS: [(i32, i32, i32); 9] = [(1012, 100, 1000), (1, 2, 3), (4, 5, 6), (7, 8, 9), (27, 8, 9), (1001, 100, 1000), (5, 64, 5), (6, 64, 5), (37, 64, 5)];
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
        ["neighbours" | "neighbour", ..] => "true".to_string(),
        _ => return None,
    })
}

/// A question without the level it is about, which one says first of another than the one it runs in, and any that a thread of the mod's asks
/// ("in minecraft:overworld block 1 2 3"): this world is one.
fn bare(question: &[u16]) -> String {
    let asked = String::from_utf16_lossy(question);
    match asked.strip_prefix("in ").and_then(|of| of.split_once(' ')) {
        Some((_, rest)) => rest.to_string(),
        None => asked,
    }
}

/// The level the world answers of.
static LEVEL: std::sync::Mutex<&str> = std::sync::Mutex::new("minecraft:overworld");

/// BRIDGE_ASKED=1: what it has no answer for is said, for whoever adds a question; 2: every question, with its answer.
fn world(question: &[u16]) -> Option<Vec<u16>> {
    let answer = world_says(question);
    let says = std::env::var("BRIDGE_ASKED").unwrap_or_default();
    if answer.is_none() && !says.is_empty() {
        eprintln!("not answered: {}", String::from_utf16_lossy(question));
    } else if says == "2" {
        eprintln!("asked: {} -> {}", String::from_utf16_lossy(question), String::from_utf16_lossy(answer.as_deref().unwrap_or_default()));
    }
    answer
}

fn world_says(question: &[u16]) -> Option<Vec<u16>> {
    ASKED.fetch_add(1, std::sync::atomic::Ordering::Relaxed);
    let q = bare(question);
    let words: Vec<&str> = q.split(' ').collect();
    let mut lit = LIT.lock().unwrap();
    let lit = lit.get_or_insert_with(std::collections::HashMap::new);
    let place = |x: &str, y: &str, z: &str| Some((x.parse::<i32>().ok()?, y.parse::<i32>().ok()?, z.parse::<i32>().ok()?));
    let neighbour = NEIGHBOUR.load(std::sync::atomic::Ordering::Relaxed);
    // What a tick is told beforehand is asked before the Java runs.
    if !matches!(words[0], "time" | "block") && CALLS_BACK.swap(false, std::sync::atomic::Ordering::Relaxed) {
        println!("called back while it waits for {}: {:?}", words[0], bridge::item_bar(&Compound::new(), &mut |_| None));
    }
    if let Some(answer) = yard(&words, &q) {
        return Some(answer.encode_utf16().collect());
    }
    if let Some(answer) = herd(&words, &q) {
        return Some(answer.encode_utf16().collect());
    }
    let answer = match words.as_slice() {
        [what, "1008", y, z, rest @ ..] => piles(what, place("1008", y, z)?, rest)?,
        // No player but the one a use names, two levels; no enchantment, nothing looked at.
        ["entries", "enchantment"] => String::new(),
        ["crosshair"] => "-".to_string(),
        ["abilities", _] => "false false false false true".to_string(),
        ["online", ..] => String::new(),
        ["levels"] => "minecraft:overworld,minecraft:the_nether".to_string(),
        ["haslevel", of] => matches!(*of, "minecraft:overworld" | "minecraft:the_nether").to_string(),
        ["tell", _, words @ ..] => {
            TOLD.lock().unwrap().push(words.join(" "));
            "true".to_string()
        }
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
        ["found", x, y, z] if place(x, y, z)? == (GOING[0], GOING[1], GOING[2]) && THERE.lock().unwrap().starts_with("counter:pusher") => {
            bridge::found("counter:pusher".to_string(), "counter:pusher".to_string(), Compound::new());
            "true".to_string()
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
        ["dimension"] => LEVEL.lock().unwrap().to_string(),
        ["section" | "sectionempty", ..] => section(&words, &q)?,
        // What stone sounds like, which the helper walks on: how loud, how high (one, as the bits of a float), and its five sounds.
        ["blocksound", _] => "1065353216 1065353216 minecraft:block.stone.break minecraft:block.stone.step minecraft:block.stone.place minecraft:block.stone.hit minecraft:block.stone.fall".to_string(),
        ["tag" | "registered" | "recipes" | "items" | "item", ..] => data(&words)?,
        _ => return None,
    };
    Some(answer.encode_utf16().collect())
}

/// The sections of a chunk asked whole, and whether one is only air: stone up to a height, a lever in it, air above.
static SECTIONS: std::sync::Mutex<Vec<String>> = std::sync::Mutex::new(Vec::new());

fn section(words: &[&str], question: &str) -> Option<String> {
    let y: i32 = words.get(2)?.parse().ok()?;
    SECTIONS.lock().unwrap().push(question.to_string());
    Some(match (words[0], y) {
        ("sectionempty", _) => (y >= 48).to_string(),
        (_, 16) => "minecraft:stone;minecraft:lever[face=floor,facing=east,powered=true]|4000:0,1:1,95:0".to_string(),
        (_, 32) => "minecraft:stone;minecraft:air|256:0,3840:1".to_string(),
        _ => "-".to_string(),
    })
}

/// The mod's own entities as entities.rs has them, by number: their type, UUID, place, motion and what is saved of them; and what is done to them.
struct Being {
    kind: String,
    uuid: (i64, i64),
    at: [f64; 3],
    motion: [f64; 3],
    saved: Compound,
}
static YARD: std::sync::Mutex<std::collections::BTreeMap<u32, Being>> = std::sync::Mutex::new(std::collections::BTreeMap::new());
static YARD_TOLD: std::sync::Mutex<Vec<String>> = std::sync::Mutex::new(Vec::new());

/// Which of the helper's ticks it is, the world's time then; 0 while it has none.
static HELPED: std::sync::atomic::AtomicI32 = std::sync::atomic::AtomicI32::new(0);

fn yard(words: &[&str], question: &str) -> Option<String> {
    // Where the spark says it is.
    if words.first() == Some(&"levelevent") && words.get(1).is_some_and(|n| n.starts_with("15")) {
        YARD_TOLD.lock().unwrap().push(question.to_string());
        return Some("true".to_string());
    }
    let mut all = YARD.lock().unwrap();
    let bits = |v: &f64| (v.to_bits() as i64).to_string();
    let number = |v: &str| v.parse::<f64>().unwrap();
    if let ["addown", kind, most, least, x, y, z, _, _, mx, my, mz] = words {
        let id = 60 + all.len() as u32;
        let being = Being {
            kind: kind.to_string(),
            uuid: (most.parse().unwrap(), least.parse().unwrap()),
            at: [number(x), number(y), number(z)],
            motion: [number(mx), number(my), number(mz)],
            saved: Compound::new(),
        };
        YARD_TOLD.lock().unwrap().push(format!("addown {kind} at {:?} going {:?}", being.at, being.motion));
        all.insert(id, being);
        return Some(id.to_string());
    }
    // The ground the helper walks on: stone under y = 50. A world of normal difficulty.
    match words {
        ["difficulty"] => return Some("normal".to_string()),
        // How it would be hurt by a fall, asked wherever it comes down.
        ["resource", "minecraft:damage_type/fall.json"] => return Some("={\"message_id\":\"fall\",\"scaling\":\"when_caused_by_living_non_player\",\"exhaustion\":0.0}".to_string()),
        ["players"] => return Some(String::new()),
        ["time"] if HELPED.load(std::sync::atomic::Ordering::Relaxed) > 0 => return Some(HELPED.load(std::sync::atomic::Ordering::Relaxed).to_string()),
        ["shape", .., "minecraft:stone"] => return Some("0 0 0 1 1 1".to_string()),
        ["shape", .., "minecraft:air"] => return Some(String::new()),
        ["entitiesin", x, ..] if (0.0..10.0).contains(&number(x)) => return Some(String::new()),
        ["boxes", _, low, _, x, _, _] if number(x) < 60.0 => return Some(if number(low) < 50.0 { "-16 49 -16 32 50 32".to_string() } else { String::new() }),
        ["collides", x, ..] if number(x) < 60.0 => return Some("false".to_string()),
        ["fluidsin", x, ..] if number(x) < 60.0 => return Some(String::new()),
        ["block", _, y, _] if HELPED.load(std::sync::atomic::Ordering::Relaxed) > 0 => return Some(if number(y) < 50.0 { "minecraft:stone" } else { "minecraft:air" }.to_string()),
        // Its steps, heard.
        ["sound", what, ..] if HELPED.load(std::sync::atomic::Ordering::Relaxed) > 0 => {
            YARD_TOLD.lock().unwrap().push(format!("sound {what}"));
            return Some("true".to_string());
        }
        ["cube", x, y, _] if number(x) < 60.0 => {
            let stone = (50 - y.parse::<i32>().unwrap()).clamp(0, 8) * 64;
            let runs: Vec<String> = [(stone, 0), (512 - stone, 1)].iter().filter(|r| r.0 > 0).map(|(n, what)| format!("{n}:{what}")).collect();
            return Some(format!("minecraft:stone;minecraft:air|{}", runs.join(",")));
        }
        _ => {}
    }
    // Of a place, not of one of them.
    if matches!(words[0], "block" | "blockentity" | "found" | "loaded" | "isloaded" | "bounds" | "set" | "setblock" | "removeblock" | "destroyblock" | "neighbours" | "neighbour" | "outputsignal" | "section" | "sectionempty" | "powered" | "signal") {
        return None;
    }
    let id: u32 = words.get(1)?.parse().ok()?;
    if id < 50 {
        return None;
    }
    let Some(being) = all.get_mut(&id) else {
        return Some("-".to_string());
    };
    Some(match words {
        ["entity", _] => {
            let lives = being.kind == "counter:helper";
            let [x, y, z] = being.at;
            let half = if lives { 0.25 } else { 0.125 };
            let numbers: Vec<String> = [x, y, z, x - half, y, z - half, x + half, y + 2.0 * half, z + half].iter().map(bits).collect();
            format!("{id} {} {} {} {} {}", being.kind, being.uuid.0, being.uuid.1, if lives { "_LMAG" } else { "_A" }, numbers.join(" "))
        }
        ["entitymore", _] => format!("{} 0 0 0 0 0 -1 300 300 5 {} {} 0 neutral", being.motion.iter().map(bits).collect::<Vec<_>>().join(" "), 3f32.to_bits() as i32, 3f32.to_bits() as i32),
        ["ownsaved", _] => {
            bridge::hand(Tag::Compound(being.saved.clone()));
            "tag".to_string()
        }
        ["discard", _] => {
            YARD_TOLD.lock().unwrap().push(question.to_string());
            all.remove(&id);
            // As Horizon may tell of it in the middle of the answer.
            bridge::entity_left(id);
            "true".to_string()
        }
        ["effects", _] => String::new(),
        // Its Java moves it: its body is where that says it is.
        ["follow", _, x, y, z, yaw, _, _, stands, vx, vy, vz] => {
            being.at = [number(x), number(y), number(z)];
            being.motion = [number(vx), number(vy), number(vz)];
            YARD_TOLD.lock().unwrap().push(format!("follow {id} {:.3} {:.3} {:.3} turned {:.0} {stands}", being.at[0], being.at[1], being.at[2], number(yaw)));
            "true".to_string()
        }
        ["puppet" | "size", ..] => {
            YARD_TOLD.lock().unwrap().push(question.to_string());
            "true".to_string()
        }
        _ => return None,
    })
}

/// What is around the counter at x = 1012: an item on the ground, a zombie, a player, an arrow, as entities.rs says them; and what is
/// done to them, written down.
static HERD: std::sync::Mutex<Vec<String>> = std::sync::Mutex::new(Vec::new());

fn herd(words: &[&str], question: &str) -> Option<String> {
    let bits = |v: f64| (v.to_bits() as i64).to_string();
    let line = |id: i32, kind: &str, uuid: (i64, i64), is: &str| {
        let at: Vec<String> = [1012.5, 100.0, 1000.5, 1012.0, 100.0, 1000.0, 1013.0, 101.0, 1001.0].iter().map(|v| bits(*v)).collect();
        format!("{id} minecraft:{kind} {} {} {is} {}", uuid.0, uuid.1, at.join(" "))
    };
    let stack = |id: &str, count: i32| {
        let mut c = Compound::new();
        c.insert(JavaString::from("id"), Tag::String(JavaString::from(id)));
        c.insert(JavaString::from("count"), Tag::Int(count));
        Tag::Compound(c)
    };
    let one = |key: &str| match key {
        "7" => line(7, "item", (0, 7), "_IA"),
        "11" => line(11, "item", (0, 11), "_IA"),
        "8" => line(8, "zombie", (0, 8), "_LMAG"),
        "9" => line(9, "arrow", (0, 9), "_JA"),
        "p00000000-0000-0001-0000-000000000002" | "10" => line(10, "player", (1, 2), "_PLAK"),
        _ => "-".to_string(),
    };
    let handed = |tag: Tag| {
        bridge::hand(tag);
        "tag".to_string()
    };
    let did = || {
        HERD.lock().unwrap().push(question.to_string());
        "true".to_string()
    };
    Some(match words {
        ["entitiesin", ..] => ["7", "8", "9", "10"].map(one).join("\n"),
        ["entity", key] => one(key),
        ["entityname", "10"] => "1 Drover".to_string(),
        ["entityname", _] => "-".to_string(),
        // Its motion, its angles, its eyes (as bits), its fire, its air, its age, its health.
        ["entitymore", _] => format!("0 0 0 0 0 {} {} 0 -1 300 300 5 {} {} 0 neutral", 45f32.to_bits() as i32, 30f32.to_bits() as i32, 17.5f32.to_bits() as i32, 20f32.to_bits() as i32),
        ["itementity", "7"] => "3 40".to_string(),
        ["itemstack", "7"] => handed(stack("counter:counter", 3)),
        ["itemstack", "11"] => handed(stack("counter:counter", 2)),
        ["equipment", "8", "mainhand"] => {
            let given = HERD.lock().unwrap().iter().any(|done| done.starts_with("equip 8 mainhand"));
            handed(stack("counter:counter", if given { 5 } else { 2 }))
        }
        ["inventory", _] => {
            let mut all = Compound::new();
            all.insert(JavaString::from("selected"), Tag::Int(0));
            all.insert(JavaString::from("0"), stack("counter:counter", 7));
            handed(Tag::Compound(all))
        }
        ["attribute", "8", "minecraft:burning_time"] => bits(1.0),
        ["resource", "minecraft:damage_type/magic.json"] => "={\"message_id\":\"magic\",\"scaling\":\"when_caused_by_living_non_player\",\"exhaustion\":0.0}".to_string(),
        ["immune", ..] => "false".to_string(),
        ["additem", ..] => {
            did();
            "11".to_string()
        }
        ["setitem" | "equip" | "setslot" | "hurt" | "fire" | "discard", ..] => did(),
        _ => return None,
    })
}

/// Where a pile builds, x = 1008: the blocks there, and what the world saves of their block entities. As Horizon does, a block of the
/// mod's that goes is told of while the Java waits for the answer.
static PILES: std::sync::Mutex<std::collections::BTreeMap<(i32, i32, i32), (String, Compound)>> = std::sync::Mutex::new(std::collections::BTreeMap::new());
const PILE: [i32; 3] = [1008, 100, 1000];

fn piles(what: &str, at: (i32, i32, i32), rest: &[&str]) -> Option<String> {
    let mut all = PILES.lock().unwrap();
    let there = all.get(&at).cloned();
    let block = |state: &str| state.split('[').next().unwrap_or_default().to_string();
    let mut put = |state: &str| {
        let was = there.as_ref().map_or("minecraft:air".to_string(), |t| block(&t.0));
        if state == "minecraft:air" { all.remove(&at) } else { all.insert(at, (state.to_string(), Compound::new())) };
        if was.starts_with("counter:") && was != block(state) {
            bridge::removed(o([at.0, at.1, at.2]), false);
        }
        "true".to_string()
    };
    Some(match (what, rest) {
        ("block", []) => there.map_or("minecraft:air".to_string(), |t| t.0),
        ("setblock", [state, _]) => put(state),
        ("removeblock", [_]) => put("minecraft:air"),
        ("found", []) => {
            let (state, compound) = there.filter(|t| t.0.starts_with("counter:"))?;
            bridge::found(block(&state), block(&state), compound);
            "true".to_string()
        }
        ("isloaded" | "neighbours" | "neighbour" | "outputsignal", _) => "true".to_string(),
        _ => return None,
    })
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
        ["item", "minecraft:copper_nugget", _] => "- 30 - max_stack_size:64,rarity:rare".to_string(),
        ["tag", "item", "counter:counted"] => if first { "minecraft:diamond" } else { "minecraft:copper_nugget" }.to_string(),
        ["tag", ..] => String::new(),
        ["intag", ..] => "false".to_string(),
        ["registered", "item", id] => (*id != "counter:counter").to_string(),
        ["recipes", "minecraft:crafting"] => String::new(),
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

/// How many particles of the game's the mod made on its client.
static SMOKED: std::sync::atomic::AtomicU32 = std::sync::atomic::AtomicU32::new(0);

/// A piece of what the mod's own renderers draw in the world, in one line.
fn painted(p: &bridge::Painted) -> String {
    let short = |v: &[f32]| v.iter().map(|x| format!("{:.3}", x + 0.0)).collect::<Vec<_>>().join(" ");
    format!("{} {:?} stack {:?} under {} at {} with {:x?}", p.kind, p.text, p.stack.as_ref().map(text), short(&p.matrix), short(&p.places), p.numbers)
}

/// What Horizon's client answers of a screen's texts (each letter 6 wide, a text cut in no lines), its keyboard and its
/// sounds; the world the rest.
fn client(question: &[u16]) -> Option<Vec<u16>> {
    let q = String::from_utf16_lossy(question);
    let (what, about) = q.split_once(' ').unwrap_or((&q, ""));
    let answer = match what {
        "textwidth" => (6 * letters(about).chars().count()).to_string(),
        "textsplit" => about.split_once(' ')?.1.to_string(),
        "bidi" | "keydown" => "false".to_string(),
        "light" => (7 << 4 | 15 << 20).to_string(),
        "soundstart" => {
            println!("dial: a sound: {about}");
            "1".to_string()
        }
        "soundstate" => "over".to_string(),
        // A zombie beside them, with a diamond on its head, as the client has it.
        "entity" if about == "77" => format!("77 minecraft:zombie 0 77 _LMAG {}", [62.5, 61.0, 60.5, 62.2, 61.0, 60.2, 62.8, 62.95, 60.8].map(|v: f64| (v.to_bits() as i64).to_string()).join(" ")),
        "entitymore" if about == "77" => format!("0 0 0 0 0 0 0 {} -1 300 300 5 {} {} 0 hostile", 1.74f32.to_bits() as i32, 20f32.to_bits() as i32, 20f32.to_bits() as i32),
        "equipment" if about == "77 head" => {
            bridge::hand(Tag::Compound(stack("minecraft:diamond", 1)));
            "tag".to_string()
        }
        "equipment" => {
            bridge::hand(Tag::Compound(Compound::new()));
            "tag".to_string()
        }
        "entity" => format!("7 minecraft:player {} {} _PLAG {}", (0x41c82c87_7afb_4024_ba57_13d2c99cae77_u128 >> 64) as i64, 0x41c82c87_7afb_4024_ba57_13d2c99cae77_u128 as i64,
            [60.5, 61.0, 60.5, 60.2, 61.0, 60.2, 60.8, 62.8, 60.8].map(|v: f64| (v.to_bits() as i64).to_string()).join(" ")),
        "particle" => {
            SMOKED.fetch_add(1, std::sync::atomic::Ordering::Relaxed);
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
        Quads(all) => format!("quads {}", all.iter().map(|(at, c)| format!("{at:?} {c:08x}")).collect::<Vec<_>>().join(", ")),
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

/// The spark the mod added (Beings), which is its Java's alone: it falls as its own level ticks, until it goes.
fn spark() {
    for on in ["minecraft:the_nether", "minecraft:overworld", "minecraft:overworld", "minecraft:overworld", "minecraft:overworld", "minecraft:overworld"] {
        *LEVEL.lock().unwrap() = on;
        bridge::level_tick(false, &mut world);
        println!("spark, {on} ticks: {}", std::mem::take(&mut *YARD_TOLD.lock().unwrap()).join("; "));
    }
}

/// The mod's own entities (Beings): a helper means what its goals say, its body the world's.
fn beings() {
    let told = |what: &str| {
        let all: Vec<String> = std::mem::take(&mut *YARD_TOLD.lock().unwrap());
        println!("beings, {what}: {}", all.join("; "));
    };
    told("added");
    YARD.lock().unwrap().insert(52, Being { kind: "counter:helper".to_string(), uuid: (0, 52), at: [4.5, 50.0, 4.5], motion: [0.0; 3], saved: Compound::new() });
    let shown = |saved: Option<Compound>| saved.map_or("nothing".to_string(), |c| text(&c));
    // It falls the hair it stands above the ground, then goes twice three blocks further, its body where its Java has it.
    for n in 0..100 {
        HELPED.store(n + 1, std::sync::atomic::Ordering::Relaxed);
        let saved = shown(bridge::entity_tick(52, &mut world));
        if n == 0 || saved != "nothing" || n % 25 == 24 {
            told(&format!("the helper ticks {n}, saves {saved}"));
        }
        YARD_TOLD.lock().unwrap().clear();
    }
    HELPED.store(0, std::sync::atomic::Ordering::Relaxed);
    println!("beings there: {:?}", YARD.lock().unwrap().keys().collect::<Vec<_>>());
}

/// A tick, with the compound Horizon would have were it saved at once: the bridge saves a chunk's block entities now and
/// then (the last part of this test).
fn tick(block: &str, id: &str, at: [i32; 3], nbt: &Compound, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> Option<Compound> {
    tick_slots(block, id, at, nbt, Vec::new(), false, world).nbt
}

fn tick_slots(block: &str, id: &str, at: [i32; 3], nbt: &Compound, items: Vec<Option<Compound>>, energy: bool, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> bridge::Ticked {
    let mut ticked = as_the_package(block, id, at, nbt, items, energy, world);
    if let Some(write) = bridge::settled(o(at), world) {
        ticked.nbt = Some(written(ticked.nbt.as_ref().unwrap_or(nbt), &write));
    }
    ticked
}

/// A tick as the package gives it: a block entity whose slots are as its last tick left them is ticked with nothing of it copied, when
/// its compound is too (tick_again); how many were, and how many turned out not to be.
fn as_the_package(block: &str, id: &str, at: [i32; 3], nbt: &Compound, items: Vec<Option<Compound>>, energy: bool, world: &mut dyn FnMut(&[u16]) -> Option<Vec<u16>>) -> bridge::Ticked {
    let as_left = items.is_empty() || LEFT.lock().unwrap().get(&at) == Some(&items);
    let again = if as_left { bridge::tick_again(id, o(at), nbt, items.len(), energy, false, world) } else { None };
    if as_left {
        AS_LEFT.lock().unwrap()[again.is_none() as usize] += 1;
    }
    let ticked = again.unwrap_or_else(|| bridge::tick_slots(block, id, o(at), nbt, items.clone(), energy, false, world));
    let mut after = items;
    for (i, item) in &ticked.items {
        after[*i] = item.clone();
    }
    LEFT.lock().unwrap().insert(at, after);
    ticked
}

static LEFT: std::sync::Mutex<std::collections::BTreeMap<[i32; 3], Vec<Option<Compound>>>> = std::sync::Mutex::new(std::collections::BTreeMap::new());
static AS_LEFT: std::sync::Mutex<[usize; 2]> = std::sync::Mutex::new([0; 2]);

/// A compound with what the bridge left to write put in, as the package does it: the keys of the one written last taken out.
fn written(nbt: &Compound, write: &bridge::Write) -> Compound {
    let mut next = nbt.clone();
    for key in write.before.keys() {
        next.remove(key);
    }
    next.extend(write.after.clone());
    next
}

fn ticks(at: [i32; 3], n: usize, nbt: &mut Compound) -> usize {
    let mut changed = 0;
    for _ in 0..n {
        if let Some(next) = tick("counter:counter", "counter:counter", at, nbt, &mut world) {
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
    bridge::configs_in(std::env::temp_dir().join("counter-game"), "counter");
    println!("configs kept at: {} {} {}", bridge::config_at("Counter/screens.toml"), bridge::config_at("counter-common.toml"), bridge::config_at("other.toml"));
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
    for (registry, ids) in [("entity_type", "minecraft:zombie=MONSTER,1,1,0,0,1058642330,1073322394,8,3"), ("block", "minecraft:air,minecraft:stone,minecraft:chest"), ("item", "minecraft:diamond"), ("item_blocks", ""), ("block_items", ""), ("component", "minecraft:enchantments"),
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
        let ticked = tick_slots("counter:counter", "counter:counter", [7, 8, 9], &nbt, items.clone(), false, &mut world);
        if let Some(next) = ticked.nbt {
            nbt = next;
        }
        for (i, item) in &ticked.items {
            items[*i] = item.clone();
        }
        bridge::wrote(o([7, 8, 9]), &ticked.items);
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
        let ticked = tick_slots("counter:counter", "counter:counter", [27, 8, 9], &nbt, items.clone(), false, &mut world);
        nbt = ticked.nbt.unwrap_or(nbt);
        for (i, item) in &ticked.items {
            items[*i] = item.clone();
        }
        bridge::wrote(o([27, 8, 9]), &ticked.items);
    }
    println!("carried: {}", items.iter().map(|i| i.as_ref().map_or("none".to_string(), |c| format!("{:?} {}", c.get(&JavaString::from("count")),
        c.get(&JavaString::from("components")) == named.get(&JavaString::from("components"))))).collect::<Vec<_>>().join(", "));
    // What its slots take: no answer without the glue for a mod's own API (Mekanism's alone has one).
    println!("takes: {:?}", bridge::takes(o([7, 8, 9]), 0, &stone(1), &mut world));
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
        bridge::placed(o(at), placed(seconds), None);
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
    for line in bridge::item_tooltip(&item(Some(100)), false, &mut world).unwrap_or_default() {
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
    tick_slots("counter:counter", "counter:counter", above, &Compound::new(), vec![Some(stone(5)), None], false, &mut world);
    let mut pusher = Compound::new();
    let look = |what: &str, pusher: &mut Compound| {
        if let Some(next) = tick("counter:pusher", "counter:pusher", [PUSHER.0, PUSHER.1, PUSHER.2], pusher, &mut world) {
            *pusher = next;
        }
        println!("pusher, {}: {}", what, shown(pusher));
    };
    for (neighbour, what) in [(0, "the counter there"), (1, "the counter gone"), (2, "the counter unloaded"), (0, "the counter back")] {
        NEIGHBOUR.store(neighbour, std::sync::atomic::Ordering::Relaxed);
        look(what, &mut pusher);
    }
    NEIGHBOUR.store(1, std::sync::atomic::Ordering::Relaxed);
    bridge::removed(o(above), false);
    look("the counter removed", &mut pusher);
    NEIGHBOUR.store(0, std::sync::atomic::Ordering::Relaxed);
    tick("counter:counter", "counter:counter", above, &Compound::new(), &mut world);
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
            if let Some(next) = tick("counter:pump", "counter:pump", [PUMPED.0, PUMPED.1 + 1, PUMPED.2], &pump, &mut world) {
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
        bridge::placed(o(GOING), placed(100), player.clone());
        *nbt = Compound::new();
        let items = vec![Some(stone(3)), Some(stone(1))];
        if let Some(next) = tick_slots("counter:counter", "counter:counter", GOING, nbt, items, false, &mut world).nbt {
            *nbt = next;
        }
    };
    let broken_as = |nbt: &Compound, items: Option<Vec<Option<Compound>>>, copies: &str| {
        let taken = bridge::broken("counter:counter", "counter:counter", o(GOING), nbt, items, "counter:counter", copies, &mut world);
        println!("broken: slots in its item {:?}; it takes {}; again {:?}", taken, bridge::packed(o(GOING)).as_ref().map_or("none".to_string(), text), bridge::packed(o(GOING)));
    };
    let broken = |nbt: &Compound, items: Option<Vec<Option<Compound>>>| broken_as(nbt, items, "counter:start");
    filled(&mut full);
    goings("placed");
    // Its loot table has a function of the mod's own too: done to the item once, all it held in it or nowhere.
    broken_as(&full, Some(vec![Some(stone(3)), Some(stone(1))]), "counter:start\n{\"function\": \"counter:stamp\",\"word\": \"held\"}");
    broken(&full, Some(vec![Some(stone(3)), Some(stone(1))]));
    goings("being broken");
    there(nothing);
    bridge::removed(o(GOING), false);
    goings("broken");
    there("counter:counter[lit=false]");
    filled(&mut full);
    goings("placed again");
    broken(&full, None);
    there("minecraft:stone");
    bridge::removed(o(GOING), false);
    goings("replaced by stone, its slots spilt");
    there("counter:counter[lit=false]");
    bridge::placed(o(GOING), placed(100), player.clone());
    broken(&Compound::new(), Some(vec![None, None]));
    there(nothing);
    bridge::removed(o(GOING), false);
    goings("placed and broken at once");
    there("counter:counter[lit=false]");
    filled(&mut full);
    goings("placed once more");
    // The blocks beside it change, as the level tells it: a stone set there, a redstone block above, taken away, a lever's.
    bridge::beside(o(GOING), nothing.to_string(), [1001, 100, 1000], false);
    goings("a stone beside it");
    POWER.store(15, std::sync::atomic::Ordering::Relaxed);
    bridge::beside(o(GOING), nothing.to_string(), [1000, 101, 1000], false);
    goings("a redstone block above it");
    POWER.store(0, std::sync::atomic::Ordering::Relaxed);
    bridge::beside(o(GOING), "minecraft:redstone_block".to_string(), [1000, 101, 1000], false);
    goings("that taken away");
    bridge::beside(o(GOING), "minecraft:lever".to_string(), [1000, 100, 999], false);
    // One whose block entity isn't made (a block that doesn't tick, or hasn't yet): nothing to tell.
    bridge::beside(o([1000, 100, 2000]), nothing.to_string(), [1000, 100, 2001], false);
    goings("the north told it too, as a lever");
    bridge::unloaded(o(GOING));
    goings("its chunk unloaded");
    tick_slots("counter:counter", "counter:counter", GOING, &full, vec![None, None], false, &mut world);
    goings("its chunk back");
    there("counter:pusher");
    bridge::removed(o(GOING), true);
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
    // A counter among an item, a zombie, an arrow and a player (Herd): what it was given of theirs is changed in place, and goes back as its
    // turn ends, or before it harms them.
    let mut beside = Compound::new();
    ticks([1012, 100, 1000], 1, &mut beside);
    let goings = match beside.get(&JavaString::from("goings")) {
        Some(Tag::String(text)) => String::from_utf16_lossy(&text.0),
        other => format!("{:?}", other),
    };
    println!("herd: {}", goings.split("herd: ").nth(1).unwrap_or("none"));
    for done in HERD.lock().unwrap().iter() {
        println!("herd   {done}");
    }
    // A counter whose thread looks through a chunk (Searcher) while the server ticks on: what that asks is answered as each tick ends,
    // a chunk's blocks sixteen high at a time.
    bridge::asides(&mut world);
    let mut seen = Compound::new();
    ticks([1013, 100, 1000], 1, &mut seen);
    // Until it asks for a chunk it has no use for, the last thing it does.
    let mut done = false;
    for _ in 0..20000 {
        bridge::asides(&mut |question: &[u16]| {
            done |= bare(question) == "loaded 2 1";
            world(question)
        });
        if done {
            break;
        }
        std::thread::sleep(std::time::Duration::from_millis(1));
    }
    // Another beside it says what was found.
    let mut told = Compound::new();
    ticks([1013, 101, 1000], 1, &mut told);
    let looked = match told.get(&JavaString::from("goings")) {
        Some(Tag::String(text)) => String::from_utf16_lossy(&text.0).split("searched: ").nth(1).unwrap_or("none").to_string(),
        other => format!("{other:?}"),
    };
    println!("searched: {looked}");
    println!("sections asked: {}", SECTIONS.lock().unwrap().join(", "));
    // One that needs what a thread of its own holds while that asks the world.
    let mut held = Compound::new();
    ticks([1014, 100, 1000], 1, &mut held);
    let held = match held.get(&JavaString::from("goings")) {
        Some(Tag::String(text)) => String::from_utf16_lossy(&text.0).split("held: ").nth(1).unwrap_or("none").to_string(),
        other => format!("{other:?}"),
    };
    println!("held: {held}");
    // A thread of its own asks what a tag holds, and no one answers it yet: another of Horizon's threads, which has no world to answer it with, asks the
    // Java something that goes through the same classes, and doesn't wait for it. Then the server answers it.
    let open = || {
        let mut about = Compound::new();
        about.insert(JavaString::from("state"), Tag::String(JavaString::from("counter:counter[lit=false]")));
        about.insert(JavaString::from("how"), Tag::String(JavaString::from("WATER")));
        about
    };
    let tagged = |question: &[u16]| match bare(question).as_str() {
        "intag fluid minecraft:empty minecraft:water" => Some("false".encode_utf16().collect()),
        "intag block counter:counter counter:unheard" => Some("true".encode_utf16().collect()),
        _ => world(question),
    };
    let asked = bridge::event("block_open", open(), &mut |question| tagged(question)).map(|said| shown(&said));
    ticks([1015, 100, 1000], 1, &mut Compound::new());
    std::thread::sleep(std::time::Duration::from_millis(600));
    let (done, over) = std::sync::mpsc::channel();
    let about = open();
    std::thread::spawn(move || done.send(bridge::event("block_open", about, &mut |_| None).map(|said| shown(&said))));
    let said = over.recv_timeout(std::time::Duration::from_secs(20));
    println!("beside one that waits: {}", said.map_or("it waits too".to_string(), |said| format!("{said:?}, {}", said == asked)));
    // Its question, then whatever else that brings it to ask.
    let mut left = 5000;
    while left > 0 {
        let mut heard = false;
        bridge::asides(&mut |question: &[u16]| {
            heard = true;
            tagged(question)
        });
        left = if heard { 300 } else { left - 1 };
        std::thread::sleep(std::time::Duration::from_millis(1));
    }
    let mut told = Compound::new();
    ticks([1015, 101, 1000], 1, &mut told);
    let told = match told.get(&JavaString::from("goings")) {
        Some(Tag::String(text)) => String::from_utf16_lossy(&text.0).split("unheard: ").nth(1).unwrap_or("none").to_string(),
        other => format!("{other:?}"),
    };
    println!("unheard: {told}");
    // A block with a menu and a screen of its own, opened by its own code (DialBlock): used crouching, nothing; used, its
    // menu open and its screen drawn, its frame split where the slots go, each part from the furthest to the nearest. The mouse over its
    // button, then its gauge: a tooltip; pressed, the button sends its server a message, handled at the server's next
    // tick. Its field written in, the letters kept from Horizon's keys; a key it has no use for handed back. Its cell, which
    // Horizon's menu has none of, clicked: three counters on the cursor put there, one more taken half by half, the rest given to the player.
    let dial = [DIAL.0, DIAL.1, DIAL.2];
    let who = 0x41c82c87_7afb_4024_ba57_13d2c99cae77_u128;
    let mut turned = Compound::new();
    let mut save = |what: &str| {
        if let Some(next) = tick("counter:dial", "counter:dial", dial, &turned, &mut world) {
            turned = next;
        }
        println!("dial, {}: {}", what, text(&turned));
    };
    save("made");
    let used = |flags: i32| bridge::used(o(dial), (who, "Turner".to_string()), flags, Compound::new(), Compound::new(), [60.5, 62.0, 62.5], 1, &mut world);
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
    // Drawn in the world by the mod's own renderer: its client side loaded once, then two frames, a tick of the client's between them; what it draws by
    // itself from the eye; an entity no one knows. Near it, its block smokes by chance: over many ticks, about as often as the game would.
    println!("drawn: the mod's client side: {:?}", bridge::client_load(&mut client));
    for (what, ticks) in [("a frame", 0), ("the next", 1)] {
        let of = std::collections::BTreeMap::from([(dial, 0xF00070), ([1, 2, 3], 0)]);
        let seen = vec![bridge::Seen { entity: 7, turned: 0.0, light: 0xF000F0 }];
        match bridge::world_frame(who, [60.5, 64.0, 58.0], [0.0, 10.0], 0.5, ticks, of, seen, &mut client) {
            None => println!("drawn: {what}: nothing"),
            Some(scene) => {
                for (pos, pieces) in &scene.blocks {
                    pieces.iter().for_each(|p| println!("drawn: {what}: {pos:?} {}", painted(p)));
                }
                println!("drawn: {what}: {} entities", scene.entities.len());
                scene.rest.iter().for_each(|p| println!("drawn: {what}: by itself {}", painted(p)));
            }
        }
    }
    // What the mod draws over a body: the player's own, bare-headed, and a zombie's; each part by itself, 64 blocks from the one before.
    for (whose, other) in [("the player", None), ("the zombie", Some(77))] {
        match bridge::worn(who, other, false, 0.5, &mut client) {
            None => println!("drawn: over {whose}: nothing to draw with"),
            Some((hidden, arms, pieces)) => {
                println!("drawn: over {whose}: hidden {hidden:?}, arms {arms:?}, {} pieces", pieces.len());
                pieces.iter().for_each(|p| println!("drawn: over {whose}: {}", painted(p)));
            }
        }
    }
    SMOKED.store(0, std::sync::atomic::Ordering::Relaxed);
    for _ in 0..400 {
        bridge::world_frame(who, [60.5, 64.0, 58.0], [0.0, 10.0], 0.5, 5, Default::default(), Vec::new(), &mut client);
    }
    let smoked = SMOKED.load(std::sync::atomic::Ordering::Relaxed);
    println!("drawn: it smoked as often as it should: {}", (250..450).contains(&smoked));
    if !(250..450).contains(&smoked) {
        eprintln!("the dial smoked {smoked} times in 2000 ticks");
    }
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
        *LEVEL.lock().unwrap() = "minecraft:the_nether";
        bridge::level_tick(false, &mut world);
        bridge::level_tick(true, &mut world);
        *LEVEL.lock().unwrap() = "minecraft:overworld";
    }
    let mut after = Compound::new();
    ticks([43, 44, 45], 1, &mut after);
    let data = match after.get(&JavaString::from("data")) {
        Some(Tag::String(text)) => String::from_utf16_lossy(&text.0),
        other => format!("{:?}", other),
    };
    println!("data: {}", data);
    println!("asked of the data: {}", DATA_ASKED.lock().unwrap().join("; "));
    // One that lives, once the data is read: its ground's tags are looked at.
    beings();
    spark();
    // What the mod adds to two of the game's creative tabs, and to the first as an operator sees it.
    for (tab, permissions) in [("minecraft:ingredients", 0), ("minecraft:combat", 0), ("minecraft:ingredients", 1)] {
        let about = Compound::from([("tab".into(), Tag::String(tab.into())), ("permissions".into(), Tag::Byte(permissions))]);
        println!("a tab: {tab} {}", bridge::client_event("creative_tab", about, &mut world).map_or("nothing".to_string(), |done| text(&done)));
    }
    twice();
    saved();
    built();
    crafted();
    afar();
}

/// One plays here from another game, and has one chunk: as each tick ends they are told of the block entities put there and of those whose block changed, each once (HorizonAfar); of none elsewhere, and no
/// one is once they left.
fn afar() {
    const THEIRS: [i32; 3] = [2000, 100, 2000];
    const NOT: [i32; 3] = [2100, 100, 2000];
    let told = std::cell::RefCell::new(Vec::<String>::new());
    // Both are lit or not, as the Java last set them.
    let lit = std::cell::RefCell::new([false; 2]);
    let mut there = |question: &[u16]| -> Option<Vec<u16>> {
        let asked = bare(question);
        if let Some((who, what)) = asked.strip_prefix("payloadto ").and_then(|rest| rest.split_once(' ')) {
            told.borrow_mut().push(format!("{} {}", who.trim_start_matches(['0', '-']), what.split('\n').next().unwrap_or_default()));
            return Some("true".encode_utf16().collect());
        }
        for (i, at) in ["2000 100 2000", "2100 100 2000"].into_iter().enumerate() {
            if asked == format!("block {at}") {
                return Some(format!("counter:counter[lit={}]", lit.borrow()[i]).encode_utf16().collect());
            }
            if let Some(now) = asked.strip_prefix(&format!("set {at} lit ")).and_then(|rest| rest.split(' ').next()) {
                let before = std::mem::replace(&mut lit.borrow_mut()[i], now == "true");
                return Some((before != (now == "true")).to_string().encode_utf16().collect());
            }
        }
        match asked.as_str() {
            "watchers 125 125" => Some("00000000-0000-0000-0000-000000000009".encode_utf16().collect()),
            _ if asked.starts_with("watchers ") => Some(Vec::new()),
            _ => world(question),
        }
    };
    let mut kept = std::collections::BTreeMap::from([(THEIRS, Compound::new()), (NOT, Compound::new())]);
    // Known to the Java by the first chunk they are sent, with nothing of the mod's in it.
    bridge::joined(9, "Elsewhere");
    bridge::guests(1, &mut there);
    bridge::chunk_sent((9, "Elsewhere".to_string()), String::new(), &mut there);
    let mut turns = |n: i32, guests: i32| {
        bridge::guests(guests, &mut there);
        for _ in 0..n {
            let begun = told.borrow().len();
            bridge::server_tick(false, true, &mut there);
            for (at, nbt) in &mut kept {
                if let Some(now) = tick("counter:counter", "counter:counter", *at, nbt, &mut there) {
                    *nbt = now;
                }
            }
            if told.borrow().len() != begun {
                told.borrow_mut().push("(before its tick ended)".to_string());
            }
            bridge::server_tick(true, true, &mut there);
        }
        match std::mem::take(&mut *told.borrow_mut()) {
            told if told.is_empty() => "nothing".to_string(),
            told => told.join(", "),
        }
    };
    println!("told elsewhere: {}", turns(1, 1));
    println!("then, in 60 ticks: {}", turns(60, 1));
    println!("no one there: {}", turns(60, 0));
}

/// Two counters at one position of two levels, ticked in turn: each has its own ticks, and the one whose chunk goes leaves the other.
fn twice() {
    const AT: [i32; 3] = [5, 70, 200];
    let mut saved = [Compound::new(), Compound::new()];
    let mut turn = |level: usize| {
        let dimension = ["minecraft:overworld", "minecraft:the_nether"][level];
        *LEVEL.lock().unwrap() = dimension;
        let at = bridge::at(dimension, AT);
        let done = bridge::tick_slots("counter:counter", "counter:counter", at, &saved[level], Vec::new(), false, false, &mut world);
        if let Some(next) = done.nbt {
            saved[level] = next;
        }
        if let Some(write) = bridge::settled(at, &mut world) {
            saved[level] = written(&saved[level], &write);
        }
        *LEVEL.lock().unwrap() = "minecraft:overworld";
        count(&saved[level])
    };
    let first = [turn(0), turn(1), turn(0), turn(0), turn(1)];
    bridge::unloaded(bridge::at("minecraft:the_nether", AT));
    println!("at one place of two levels: {first:?}, one gone {:?}", [turn(0), turn(1), turn(0)]);
    bridge::unloaded(bridge::at("minecraft:overworld", AT));
    bridge::unloaded(bridge::at("minecraft:the_nether", AT));
}

/// A crafting recipe of a kind of the mod's own (KitRecipe): what grids give by it, two of its ingredients the items of a tag of the world's, and
/// what is left in their cells.
fn crafted() {
    let kit = "{\"pattern\":[\"nc\",\" n\"],\"key\":{\"n\":{\"tag\":\"counter:counted\"},\"c\":{\"item\":\"counter:counter\"}},\"result\":{\"id\":\"counter:counter\",\"count\":2}}";
    let broken = "{\"pattern\":[\"nn\"],\"key\":{},\"result\":{\"id\":\"counter:counter\"}}";
    bridge::crafting("counter:kit", kit);
    bridge::crafting("counter:kit", broken);
    bridge::data_loaded(true, &mut world);
    let mut counter = stack("counter:counter", 1);
    counter.insert(JavaString::from("components"), Tag::Compound([(JavaString::from("counter:start"), Tag::Compound([(JavaString::from("seconds"), Tag::Long(21)), (JavaString::from("note"), Tag::String(JavaString::from("here")))].into_iter().collect()))].into_iter().collect()));
    let nugget = || stack("minecraft:copper_nugget", 1);
    let grid = |cells: &[(usize, Compound)]| -> Compound { cells.iter().map(|(i, c)| (JavaString::from(i.to_string().as_str()), Tag::Compound(c.clone()))).collect() };
    let said = |what: &str, recipe: &str, w: i32, h: i32, cells: Compound| {
        println!("{what}: {}", bridge::craft("counter:kit", recipe, w, h, cells).map_or("nothing".to_string(), |c| format!("{}, {} left", text(&c.result), c.remains.len())));
    };
    said("a kit", kit, 2, 2, grid(&[(0, nugget()), (1, counter.clone()), (3, nugget())]));
    said("a kit again", kit, 2, 2, grid(&[(0, nugget()), (1, counter.clone()), (3, nugget())]));
    said("a kit mirrored, at the grid's end", kit, 3, 3, grid(&[(4, counter.clone()), (5, nugget()), (7, nugget())]));
    said("a kit of a counter that starts from nothing", kit, 3, 3, grid(&[(0, nugget()), (1, stack("counter:counter", 3)), (4, nugget())]));
    said("a kit upside down", kit, 3, 3, grid(&[(4, counter.clone()), (0, nugget()), (3, nugget())]));
    said("one nugget short", kit, 2, 2, grid(&[(0, nugget()), (1, counter.clone())]));
    said("a recipe that can't be read", broken, 2, 1, grid(&[(0, nugget()), (1, nugget())]));
}

/// What a player has: so many of an item in each slot.
fn has(items: &[(i32, &str, i32)]) -> Compound {
    items.iter().map(|&(slot, id, n)| (JavaString::from(slot.to_string().as_str()), Tag::Compound(stack(id, n)))).collect()
}

fn stack(id: &str, n: i32) -> Compound {
    [(JavaString::from("id"), Tag::String(JavaString::from(id))), (JavaString::from("count"), Tag::Int(n))].into_iter().collect()
}

/// A player uses what they hold (`how`: 0 the block's answer to it, 1 the item before the block, 2 on it, 3 in the air): what comes of it,
/// what changed of what they have, and what they were told.
fn used(what: &str, how: i32, at: [i32; 3], crouching: bool, items: &[(i32, &str, i32)]) {
    let who: Compound = [
        ("most", Tag::Long(5)), ("least", Tag::Long(6)), ("name", Tag::String(JavaString::from("Clicker"))), ("flags", Tag::Int(crouching as i32)),
        ("x", Tag::Double(1008.5f64.to_bits())), ("y", Tag::Double(100f64.to_bits())), ("z", Tag::Double(997.5f64.to_bits())),
        ("yaw", Tag::Float(0)), ("pitch", Tag::Float(0)), ("eyes", Tag::Float(1.62f32.to_bits())), ("hand", Tag::Int(0)), ("selected", Tag::Int(0)), ("inventory", Tag::Compound(has(items))),
    ].into_iter().map(|(k, v)| (JavaString::from(k), v)).collect();
    TOLD.lock().unwrap().clear();
    let hit = [at[0] as f64 + 0.5, at[1] as f64 + 0.5, at[2] as f64 + 0.5];
    let came = bridge::used_item(how, who, (5u128 << 64) | 6, at, hit, 1, false, &mut world);
    let told = TOLD.lock().unwrap().join(", ");
    match came {
        None => println!("{what}: not said"),
        Some(u) => {
            let changed: Vec<String> = u.changed.iter().map(|(slot, s)| format!("{slot}={}", s.as_ref().map_or("nothing".to_string(), |s| text(s)))).collect();
            println!("{what}: {} {}{}{}", u.result, if changed.is_empty() { "nothing changed".to_string() } else { changed.join(" ") }, if u.opened.is_some() { ", opened" } else { "" },
                if told.is_empty() { String::new() } else { format!(", told {told}") });
        }
    }
}

/// A menu an item opens, over no block: how it is laid out, what clicks do in it, that it closes once its item isn't held.
fn padded() {
    let who = (5u128 << 64) | 6;
    used("the pad in the air", 3, PILE, false, &[(0, "counter:pad", 1), (9, "counter:tally", 5), (10, "counter:counter", 3)]);
    let laid = bridge::menu_layout(who, &mut world);
    println!("its menu: {}", laid.map_or("none".to_string(), |l| format!("{} of {} at {:?}, the inventory at {:?}, {:?} large", l.title, l.kind, l.own, l.rows, l.size)));
}

/// A block entity the mod asks for before it ticks, blocks it sets, replaces and takes away itself, their block entities at once
/// (NeoForge gives the same notes: essais' explore Piles); items used, by their own code and the block's; and a slot holding more than a
/// stack, of which Horizon has one stack, the changes made there made to the whole.
fn built() {
    let (north, pile) = ((PILE[0], PILE[1], PILE[2] - 1), (PILE[0], PILE[1], PILE[2]));
    PILES.lock().unwrap().insert(north, ("counter:counter[lit=false]".to_string(), [(JavaString::from("seconds"), Tag::Long(7))].into_iter().collect()));
    PILES.lock().unwrap().insert(pile, ("counter:pile".to_string(), Compound::new()));
    let mut nbt = Compound::new();
    let mut slot: Option<Compound> = None;
    let turn = |nbt: &mut Compound, slot: &mut Option<Compound>| {
        let done = tick_slots("counter:pile", "counter:pile", PILE, nbt, vec![slot.clone()], false, &mut world);
        if let Some(next) = done.nbt {
            *nbt = next;
        }
        for (i, item) in &done.items {
            assert_eq!(*i, 0);
            *slot = item.clone();
        }
        if !done.items.is_empty() {
            bridge::wrote(o(PILE), &done.items);
        }
        done.items.len()
    };
    for _ in 0..5 {
        turn(&mut nbt, &mut slot);
    }
    println!("pile: {}", text(&nbt));
    let counter = [north.0, north.1, north.2];
    used("tally first, crouching", 1, counter, true, &[(0, "counter:tally", 3)]);
    used("tally first", 1, counter, false, &[(0, "counter:tally", 3)]);
    used("tally on a counter", 2, counter, false, &[(0, "counter:tally", 3)]);
    used("the last one", 2, counter, false, &[(0, "counter:tally", 1)]);
    used("tally on the pile", 2, PILE, false, &[(0, "counter:tally", 3)]);
    used("tally in the air", 3, PILE, false, &[(0, "counter:tally", 3)]);
    padded();
    used("nothing on the pile", 0, PILE, false, &[]);
    for _ in 0..3 {
        used("diamonds on the pile", 0, PILE, false, &[(0, "minecraft:diamond", 64)]);
    }
    used("nuggets on the pile", 0, PILE, false, &[(0, "minecraft:copper_nugget", 5)]);
    used("diamonds on the pile, crouching", 0, PILE, true, &[(0, "minecraft:diamond", 64)]);
    let shown = |slot: &Option<Compound>| slot.as_ref().map_or("nothing".to_string(), |s| text(s));
    let many = |nbt: &Compound| match nbt.get(&JavaString::from("many")) { Some(Tag::Int(n)) => *n, _ => 0 };
    turn(&mut nbt, &mut slot);
    println!("the pile holds {}, Horizon's slot {}", many(&nbt), shown(&slot));
    // A hopper takes one, another puts one in; then the block entity is made again from its compound, one taken meanwhile.
    slot = Some(stack("minecraft:diamond", 62));
    turn(&mut nbt, &mut slot);
    println!("one taken: {}, {}", many(&nbt), shown(&slot));
    slot = Some(stack("minecraft:diamond", 64));
    let sent = turn(&mut nbt, &mut slot);
    println!("one put in: {}, {}, sent back {sent}; as it is: sent back {}", many(&nbt), shown(&slot), turn(&mut nbt, &mut slot));
    bridge::unloaded(o(PILE));
    slot = Some(stack("minecraft:diamond", 62));
    turn(&mut nbt, &mut slot);
    println!("made again, one taken: {}, {}", many(&nbt), shown(&slot));
    // Through a side of it, as a hopper of Horizon's reaches it (lib.rs, SideItems): what goes in and comes out, whole piles of it. What Horizon takes back with its transaction, its slot as it was,
    // its Java gives up at its next turn.
    let side = |slot: &Option<Compound>, side: i32, what: bridge::Reach| -> String {
        let Some(done) = bridge::reach(o(PILE), side, vec![slot.clone()], what, &mut world) else {
            return "none".to_string();
        };
        let holds: Vec<String> = done.holds.iter().map(|h| h.as_ref().map_or("nothing".to_string(), |(c, n)| format!("{n} of {}", text(c)))).collect();
        format!("{}{}{}", done.number, holds.iter().map(|h| format!(", {h}")).collect::<String>(), done.moves.map_or(String::new(), |(i, by, c)| format!(", {by} of {} in the slot {i}", text(&c))))
    };
    println!("its side: {}; its top: {}", side(&slot, 2, bridge::Reach::All), side(&slot, 1, bridge::Reach::All));
    println!("a diamond fits: {}, room {}; a nugget: {}", side(&slot, 1, bridge::Reach::Fits(0, stack("minecraft:diamond", 1))), side(&slot, 1, bridge::Reach::Room(0, stack("minecraft:diamond", 1))),
        side(&slot, 1, bridge::Reach::Try(0, stack("minecraft:copper_nugget", 1))));
    println!("ten taken: {}; three put in: {}", side(&slot, 1, bridge::Reach::Take(0, 10)), side(&slot, 1, bridge::Reach::Put(0, stack("minecraft:diamond", 3))));
    println!("nothing changed: {}", side(&slot, 1, bridge::Reach::All));
    // What Horizon's slot says of it goes to its Java, there and back.
    println!("ten fewer in the slot: {}", side(&Some(stack("minecraft:diamond", 53)), 1, bridge::Reach::All));
    println!("taken back: {}", side(&slot, 1, bridge::Reach::All));
    println!("given by its Java: {}, {}", side(&slot, 1, bridge::Reach::Give(0, stack("minecraft:diamond", 3))), side(&slot, 1, bridge::Reach::All));
    println!("shown by its Java: {}, drawn: {}, {}", side(&slot, 1, bridge::Reach::Show(0, 5)), side(&slot, 1, bridge::Reach::Draw(0, 5)), side(&slot, 1, bridge::Reach::All));
    println!("nowhere: {}", bridge::reach(o([70, 8, 9]), 1, Vec::new(), bridge::Reach::All, &mut world).is_none());
    // Its energy and its tank through its top, as another mod's package asks them (shares.rs), and through its bottom those of what stands below: another mod's, which its Java asks of Horizon.
    let asked = std::cell::RefCell::new(Vec::<String>::new());
    let below = format!("{} {} {}", PILE[0], PILE[1] - 1, PILE[2]);
    let mut with = |question: &[u16]| -> Option<Vec<u16>> {
        let q = bare(question);
        let told = if q == format!("block {below}") {
            "other:battery".to_string()
        } else if q.starts_with("power ") || q.starts_with("tank ") {
            asked.borrow_mut().push(q.replace(&below, "below"));
            let mut words = q.split(' ');
            match (words.next(), words.next()) {
                (Some("power"), Some("there" | "gives")) => "0",
                (Some("power"), Some("held")) => "70",
                (Some("power"), Some("most")) => "90",
                (Some("power"), Some("takes")) => "1",
                (Some("power"), _) => "20",
                (_, Some("size")) => "2",
                (_, Some("held")) => if q.ends_with(" 0") { "minecraft:lava 300" } else { "-" },
                (_, Some("most")) => "4000",
                (_, Some("fits")) => "1",
                _ => "250",
            }
            .to_string()
        } else {
            return world(question);
        };
        Some(told.encode_utf16().collect())
    };
    let shown = |n: Option<u32>| n.map_or("none".to_string(), |n| n.to_string());
    let mut power = |side: i32, what: i32, amount: u32| shown(bridge::side_energy(o(PILE), side, what, amount, &mut with));
    println!("its energy: beside {}, on top {}, {} of {}", power(2, 0, 0), power(1, 0, 0), power(1, 1, 0), power(1, 2, 0));
    println!("500 given: {} tried, {} done; 100 taken: {} tried, {} done; {} left", power(1, 3, 500), power(1, 5, 500), power(1, 4, 100), power(1, 6, 100), power(1, 1, 0));
    println!("the energy below: {} of {}, {} given, {} taken", power(0, 1, 0), power(0, 2, 0), power(0, 5, 40), power(0, 6, 40));
    let mut fluid = |side: i32, what: i32, tank: usize, fluid: &str, amount: u32| shown(bridge::side_fluids(o(PILE), side, what, tank, fluid, amount, &mut with));
    println!("water fits: {}, lava: {}; 1500 poured: {} tried, {} done, then {}; 200 drawn: {}; of lava: {}", fluid(1, 0, 0, "minecraft:water", 1), fluid(1, 0, 0, "minecraft:lava", 1),
        fluid(1, 1, 0, "minecraft:water", 1500), fluid(1, 3, 0, "minecraft:water", 1500), fluid(1, 3, 0, "minecraft:water", 1500), fluid(1, 4, 0, "minecraft:water", 200), fluid(1, 4, 0, "minecraft:lava", 200));
    println!("the tanks below: {} poured, {} drawn; one of no fluid's name: {}", fluid(0, 3, 0, "minecraft:lava", 600), fluid(0, 4, 0, "minecraft:lava", 600), fluid(0, 3, 0, "other:slime", 600));
    println!("its tanks: beside {:?}, on top {:?}, below {:?}", bridge::side_tanks(o(PILE), 2, &mut with), bridge::side_tanks(o(PILE), 1, &mut with), bridge::side_tanks(o(PILE), 0, &mut with));
    println!("asked of what is below: {}", asked.borrow().join("; "));
    // The counter beside it was kept, though it never ticks here: its seconds are written when the server stops.
    let ended = bridge::server_stopping(&mut world);
    let seconds = ended.writes.iter().find(|w| w.pos == o(counter)).and_then(|w| w.after.get(&JavaString::from("seconds")).cloned());
    println!("the counter beside it: {seconds:?}");
    println!("written: {}", ended.writes.iter().map(|w| w.id.as_str()).collect::<std::collections::BTreeSet<_>>().into_iter().collect::<Vec<_>>().join(", "));
}

/// How many ticks a counter's compound says it has had.
fn count(c: &Compound) -> i32 {
    match c.get(&JavaString::from("ticks")) {
        Some(Tag::Int(n)) => *n,
        _ => 0,
    }
}

/// What the mod noted of its server since its notes were this long.
fn noted(at: [i32; 3], since: &mut usize) -> String {
    let compound = tick("counter:counter", "counter:counter", at, &Compound::new(), &mut world).unwrap_or_default();
    let all = match compound.get(&JavaString::from("server")) {
        Some(Tag::String(text)) => String::from_utf16_lossy(&text.0),
        _ => String::new(),
    };
    let new = all[(*since).min(all.len())..].to_string();
    *since = all.len();
    new
}

/// Whole ticks of the server, as Horizon runs them, over counters in two chunks: when each one's compound is written and what it
/// holds then; one that ticks no more, one whose chunk goes and comes back, the server that stops and another world opened after it.
fn saved() {
    use std::collections::BTreeMap;
    const A: [i32; 3] = [5, 64, 5];
    const B: [i32; 3] = [6, 64, 5];
    const FAR: [i32; 3] = [37, 64, 5];
    let mut since = 0;
    bridge::joined(7, "Somebody");
    noted([0, 64, 100], &mut since);
    bridge::server_started(None, &mut world);
    println!("a world opened: {}", noted([0, 64, 101], &mut since));
    let mut compounds: BTreeMap<[i32; 3], Compound> = [A, B, FAR].into_iter().map(|p| (p, Compound::new())).collect();
    let mut kept: Option<Compound> = None;
    let mut n = 0;
    // One tick of the server, those block entities ticking: which compounds were written, by their tick (+) or at its end (=), and
    // how many ticks each holds.
    let mut whole = |compounds: &mut BTreeMap<[i32; 3], Compound>, kept: &mut Option<Compound>, ticking: &[[i32; 3]]| {
        n += 1;
        let mut said = Vec::new();
        bridge::server_tick(false, true, &mut world);
        for at in ticking {
            if let Some(next) = as_the_package("counter:counter", "counter:counter", *at, &compounds[at], Vec::new(), false, &mut world).nbt {
                said.push(format!("+{} {}", at[0], count(&next)));
                compounds.insert(*at, next);
            }
        }
        let ended = bridge::server_tick(true, true, &mut world);
        // Those of the test's other parts, ticked no more, are written too.
        for write in &ended.writes {
            let Some(before) = compounds.get(&here(write.pos)) else {
                continue;
            };
            let next = written(before, write);
            said.push(format!("={} {}", write.pos[0], count(&next)));
            compounds.insert(here(write.pos), next);
        }
        if ended.world.is_some() {
            *kept = ended.world;
        }
        if said.is_empty() { None } else { Some((n, said.join(", "))) }
    };
    // New ones are saved at their first tick's end; then each chunk's at its turn, together, a hundred ticks apart.
    let mut turns = Vec::new();
    for _ in 0..330 {
        turns.extend(whole(&mut compounds, &mut kept, &[A, B, FAR]));
    }
    let apart = |of: &str| {
        let at: Vec<i32> = turns.iter().filter(|(_, s)| s.contains(of)).map(|(n, _)| *n).collect();
        format!("first at {}, then every {:?}", at[0], at[1..].windows(2).map(|w| w[1] - w[0]).collect::<Vec<_>>())
    };
    println!("saved: at 5 and 6 together {}; {}; far {}", turns.iter().all(|(_, s)| s.contains("+5") == s.contains("+6")), apart("+5"), apart("+37"));
    println!("saved: each holds the ticks before the one that writes it: {}", turns.iter().all(|(n, s)| s.split(", ").all(|one| one.ends_with(&format!(" {}", n - 1)))));
    // One no longer ticked, its chunk still there: written at the end of the first tick without it.
    println!("no longer ticked: {:?}", whole(&mut compounds, &mut kept, &[A, FAR]).map(|(_, s)| s.split(", ").filter(|one| one.contains('=')).collect::<Vec<_>>().join(", ")));
    // The far one's chunk goes, saved with a compound from before: what it was is kept with the world, and it goes on from there.
    let before = count(&compounds[&FAR]);
    bridge::unloaded(o(FAR));
    kept = None;
    let mut waited = 0;
    while kept.is_none() && waited < 200 {
        whole(&mut compounds, &mut kept, &[A]);
        waited += 1;
    }
    let part = |kept: &Option<Compound>, name: &str| match kept.as_ref().and_then(|k| k.get(&JavaString::from(name))) {
        Some(Tag::Compound(c)) => c.clone(),
        _ => Compound::new(),
    };
    let late = part(&kept, "late");
    println!("its chunk gone: {}", late.iter().map(|(k, v)| {
        let of = |name: &str| match v { Tag::Compound(c) => match c.get(&JavaString::from(name)) { Some(Tag::Compound(c)) => count(c), _ => -1 }, _ => -1 };
        format!("{} was saved {} behind", String::from_utf16_lossy(&k.0), of("after") - of("before"))
    }).collect::<Vec<_>>().join(", ") + &format!(" ({})", late.len() == 1 && before == count(&compounds[&FAR])));
    let back = whole(&mut compounds, &mut kept, &[A, FAR]).map(|(_, s)| s.split(", ").filter(|one| one.contains("+37")).collect::<Vec<_>>().join(", "));
    println!("its chunk back: {:?}", back);
    // As its chunk goes Horizon still reads the one at 6, and writes it no more: what it was then is not lost with the chunk.
    whole(&mut compounds, &mut kept, &[A, B, FAR]);
    bridge::server_tick(false, true, &mut world);
    let mut refused = Vec::new();
    for write in bridge::server_tick(true, true, &mut world).writes {
        let at = here(write.pos);
        if at == B {
            refused.push((count(&write.after), bridge::late(write)));
        } else if let Some(next) = compounds.get(&at).map(|before| written(before, &write)) {
            compounds.insert(at, next);
        }
    }
    kept = None;
    let again = whole(&mut compounds, &mut kept, &[A, FAR]).is_some_and(|(_, s)| s.contains("=6"));
    bridge::unloaded(o(B));
    waited = 0;
    while kept.is_none() && waited < 200 {
        whole(&mut compounds, &mut kept, &[A, FAR]);
        waited += 1;
    }
    let of = |name: &str| part(&kept, "late").values().filter_map(|v| match v { Tag::Compound(c) => c.get(&JavaString::from(name)).cloned(), _ => None }).collect::<Vec<_>>();
    println!("refused as its chunk goes: {refused:?}, at once again {again}, then kept from what it was {}", of("before") == [Tag::Compound(compounds[&B].clone())]);
    let back = whole(&mut compounds, &mut kept, &[A, B, FAR]).map(|(_, s)| s.split(", ").filter(|one| one.contains("+6")).collect::<Vec<_>>().join(", "));
    println!("its chunk back too: {:?}", back);
    // A player uses a tally twice in the air, then dies: of what is attached to them, what says so is kept, with the world.
    let who = (5u128 << 64) | 6;
    for _ in 0..2 {
        used("tally in the air again", 3, A, false, &[(0, "counter:tally", 3)]);
    }
    bridge::cloned(who, true);
    // The server stops: every one as it is now, and what the world keeps of the mod's.
    whole(&mut compounds, &mut kept, &[A, FAR]);
    let ended = bridge::server_stopping(&mut world);
    println!("beings as it stops: {}", ended.entities.iter().map(|(id, saved)| format!("{id} {}", text(saved))).collect::<Vec<_>>().join(", "));
    for write in &ended.writes {
        compounds.insert(here(write.pos), written(&compounds.get(&here(write.pos)).cloned().unwrap_or_default(), write));
    }
    println!("the server stops: {}, {} and {} ticks", count(&compounds[&A]), count(&compounds[&B]), count(&compounds[&FAR]));
    let world_kept = ended.world.or(kept);
    println!("the world keeps: {}; {} late", text(&part(&world_kept, "data")), part(&world_kept, "late").len());
    for write in ended.writes {
        if here(write.pos) == [0, 64, 101] {
            bridge::late(write);
        }
    }
    bridge::server_stopped(&mut world);
    // The same world opened again, in the same game: its data given back, its block entities made from their compounds.
    bridge::server_started(world_kept, &mut world);
    let all = noted([0, 64, 102], &mut since);
    println!("the world opened again: {}", &all[all.find("stopping").unwrap_or(0)..]);
    let mut none = None;
    whole(&mut compounds, &mut none, &[A, B, FAR]);
    whole(&mut compounds, &mut none, &[A, B, FAR]);
    println!("ticked twice: {}, {} and {} ticks written", count(&compounds[&A]), count(&compounds[&B]), count(&compounds[&FAR]));
    // They use it once more, and leave the End: all of it stays.
    used("tally in the air again", 3, A, false, &[(0, "counter:tally", 3)]);
    bridge::cloned(who, false);
    let ended = bridge::server_stopping(&mut world);
    println!("kept of the player: {}", text(&part(&Some(part(&ended.world, "data")), "horizon:players")));
    let [left, not] = *AS_LEFT.lock().unwrap();
    println!("ticked as they were left: {left}; not so after all: {not}");
}
