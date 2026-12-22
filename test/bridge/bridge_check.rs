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

/// A made-up world: stone below y = 2, air above, the Counter block at the positions ticked, with its `lit` kept;
/// how many questions it was asked, and how many times it was lit. A Pusher below one more Counter, which is there
/// (NEIGHBOUR 0), taken away (1), or there in a chunk that isn't loaded (2): no question about it is answered then. In
/// its place, a block of the game's with a block entity, a chest (3), or without, stone (4).
static ASKED: std::sync::atomic::AtomicUsize = std::sync::atomic::AtomicUsize::new(0);
static LIT: std::sync::Mutex<Option<std::collections::HashMap<(i32, i32, i32), bool>>> = std::sync::Mutex::new(None);
static LIT_ON: std::sync::atomic::AtomicUsize = std::sync::atomic::AtomicUsize::new(0);
const COUNTERS: [(i32, i32, i32); 2] = [(1, 2, 3), (4, 5, 6)];
const ABOVE: (i32, i32, i32) = (20, 21, 22);
const PUSHER: (i32, i32, i32) = (20, 20, 22);
static NEIGHBOUR: std::sync::atomic::AtomicUsize = std::sync::atomic::AtomicUsize::new(0);
/// How many times the comparators beside the Pusher were told its output changed ("outputsignal x y z").
static OUTPUT_SIGNALS: std::sync::atomic::AtomicUsize = std::sync::atomic::AtomicUsize::new(0);
/// The blocks the world was asked whether they have a block entity ("blockentity id"), in order.
static BLOCK_ENTITY_ASKED: std::sync::Mutex<Vec<String>> = std::sync::Mutex::new(Vec::new());

fn world(question: &[u16]) -> Option<Vec<u16>> {
    ASKED.fetch_add(1, std::sync::atomic::Ordering::Relaxed);
    let q = String::from_utf16_lossy(question);
    let words: Vec<&str> = q.split(' ').collect();
    let mut lit = LIT.lock().unwrap();
    let lit = lit.get_or_insert_with(std::collections::HashMap::new);
    let place = |x: &str, y: &str, z: &str| Some((x.parse::<i32>().ok()?, y.parse::<i32>().ok()?, z.parse::<i32>().ok()?));
    let neighbour = NEIGHBOUR.load(std::sync::atomic::Ordering::Relaxed);
    let answer = match words.as_slice() {
        ["block", x, y, z] => {
            let at = place(x, y, z)?;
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
    // second slot (10 ticks a second now); what it changed comes back, and isn't given to it again. The game's item ids,
    // and the diamond's components (a stack placed below reads them), given first, as `dump`'s facts give them. Its
    // compound saves no items: they are Horizon's slots.
    let text = |s: &str| java::jbridge_string(&s.encode_utf16().collect::<Vec<u16>>());
    for (registry, ids) in [("item", "minecraft:diamond"), ("item_blocks", ""), ("block_items", ""),
        ("components", "minecraft:diamond=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common")] {
        java::horizon_bridge__known(text(registry), text(ids)).expect("the game's item ids given");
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
        stack.insert(JavaString::from("components"), Tag::Compound(components));
        stack
    };
    for (at, seconds) in [([10, 11, 12], 100), ([13, 14, 15], -5)] {
        bridge::placed(at, placed(seconds));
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
    bridge::removed(above);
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
    // The game's data, as Horizon's tags_updated gives it when the world opens, then on /reload, a level ticking after each:
    // what the mod saw of it (DataWatch), saved by a counter ticked afterwards. The component types, the mod's namespace,
    // its item tag's files and the number of recipe files given first, as `dump`'s facts and the jar give them.
    // The game's barrier, which it shows in place of an ingredient of an empty tag, is an item given like the others.
    for (registry, ids) in [("item", "minecraft:barrier,minecraft:diamond"), ("component", "minecraft:max_stack_size,minecraft:rarity,minecraft:lore"),
        ("components", concat!("minecraft:barrier=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:epic,name:block.minecraft.barrier;",
            "minecraft:diamond=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common")),
        ("namespaces", "counter"), ("tags_item", "counter:counted=counter:counter,minecraft:diamond"), ("recipe_files", "1294")] {
        java::horizon_bridge__known(text(registry), text(ids)).expect("the game's data given");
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
