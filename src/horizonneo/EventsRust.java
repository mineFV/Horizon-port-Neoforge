package horizonneo;

/**
 * `events.rs` of the SDK package: what happens in the game, told to the mod's Java as the events NeoForge sends of it (HorizonEvents), when one of its listeners hears them, and what they make of
 * it given back to Horizon.
 */
final class EventsRust {
    private EventsRust() {}

    static final String FILE = "src/events.rs";

    static String module() {
        return TEMPLATE;
    }

    private static final String TEMPLATE = """
            //! What happens in the game, told to the mod's Java as NeoForge's events are (bridge.rs, event), those one of its listeners hears; what the
            //! listeners make of it is given back to Horizon. Some of it Horizon tells in the middle of a tick, where it gives no world to ask of: the Java is
            //! then answered what Horizon said as that player's last tick ended (KEPT), and what it changes is done at their next (LATER). Of others
            //! than players such a moment isn't told. Written by horizon-port-neoforge.
            use std::collections::{BTreeMap, BTreeSet};
            use std::sync::atomic::{AtomicU32, Ordering};
            use std::sync::{Mutex, MutexGuard};

            use mod_api::runtime::Flow;
            use mod_api::{
                BlockClick, ChunkTicketLevel, ChunkTicketLevelUpdatedEvent, ClientHost, Compound, EntityInvulnerabilityCheckEvent, FogData, FogType, Hand, Host, InteractionResult, ItemCraftedEvent, ItemPlace, ItemStack, LivingDeathEvent,
                LevelRef, LivingFallEvent, LivingIncomingDamageEvent, LivingJumpPowerEvent, MouseScrollingEvent, PlayerRef, ServerHost, Tag, TriState,
                ComputeFovModifierEvent, ItemDrop, ItemPickedUpEvent, ItemTooltipEvent, LeftClickBlockEvent, LivingDropsEvent, ProjectileImpactEvent, LivingDamagePostEvent, MovementInputEvent, Reduction,
            };

            use crate::bridge;

            /// Those one of the mod's listeners hears, by HorizonEvents' names; None until its Java was asked, and once more of its listeners may have come.
            static HEARD: Mutex<Option<BTreeSet<String>>> = Mutex::new(None);

            fn lock<T>(m: &Mutex<T>) -> MutexGuard<'_, T> {
                m.lock().unwrap_or_else(|e| e.into_inner())
            }

            pub fn heard(name: &str) -> bool {
                let mut heard = lock(&HEARD);
                if heard.is_none() {
                    if bridge::waiting() {
                        return false;
                    }
                    *heard = bridge::heard();
                }
                heard.as_ref().is_some_and(|all| all.contains(name))
            }

            /// Others of the mod's listeners may be there now.
            pub fn listened() {
                *lock(&HEARD) = None;
            }

            // ---- what Horizon says of a player where it gives no world

            #[derive(Clone)]
            struct Answer {
                said: Option<Vec<u16>>,
                tag: Option<Tag>,
            }

            /// What was last answered of what the mod's Java asked in such a moment, by the question.
            static KEPT: Mutex<BTreeMap<String, Answer>> = Mutex::new(BTreeMap::new());
            /// What is asked for it, each with the tick (of a player's) it was last wanted at: ten seconds later it isn't asked any more.
            static WANTED: Mutex<BTreeMap<String, u32>> = Mutex::new(BTreeMap::new());
            static TICK: AtomicU32 = AtomicU32::new(0);
            /// What it changed there, to be done at the player's next tick; what a client's own player does by itself in its Java is its server's to do, too.
            static LATER: Mutex<Vec<Later>> = Mutex::new(Vec::new());

            struct Later {
                question: String,
                /// Of a stack given back changed ("setslot"): whose, which slot of theirs, what it held when the Java had it: it is given back only while it is still there.
                slot: Option<(u128, u32, Option<Compound>)>,
            }
            /// The players that ticked, by their entity: who they are.
            static PLAYERS: Mutex<BTreeMap<u32, (u128, String)>> = Mutex::new(BTreeMap::new());

            /// The questions that change something.
            const CHANGES: &[&str] = &[
                "addeffect", "addmodifier", "air", "discard", "drop", "effect", "equip", "feed", "fire", "gameevent", "givelevels", "heal", "health", "hurt", "immune", "levelevent", "motion", "playerbreaks", "removeeffect",
                "removemodifier", "resetfall", "sendparticles", "setabilities", "setattributebase", "setcooldown", "setitem", "setslot", "sound", "stat", "swing", "teleport", "tell", "turn", "use", "wear",
            ];

            /// Something to be done as a player's next tick ends.
            pub fn later(question: String) {
                let what = question.strip_prefix("in ").and_then(|of| of.split_once(' ')).map_or(question.as_str(), |(_, what)| what);
                let words: Vec<&str> = what.splitn(4, ' ').collect();
                let slot = match words.as_slice() {
                    ["setslot", key, n, _] => {
                        let had = lock(&KEPT).get(&format!("inventory {key}")).and_then(|answer| match &answer.tag {
                            Some(Tag::Compound(all)) => Some(match all.get(&(*n).into()) {
                                Some(Tag::Compound(stack)) => Some(stack.clone()),
                                _ => None,
                            }),
                            _ => None,
                        });
                        let who = u128::from_str_radix(&key.trim_start_matches('p').replace('-', ""), 16);
                        let (Some(had), Ok(who), Ok(n)) = (had, who, n.parse()) else {
                            return;
                        };
                        Some((who, n, had))
                    }
                    _ => None,
                };
                let mut all = lock(&LATER);
                // Given back twice before it can be: as it was the last time, in the place of what was there the first.
                if let Some((who, n, _)) = &slot {
                    if let Some(before) = all.iter_mut().find(|l| l.slot.as_ref().is_some_and(|s| s.0 == *who && s.1 == *n)) {
                        before.question = question;
                        return;
                    }
                }
                all.push(Later { question, slot });
            }

            /// What was put off is done, but for a stack that isn't where it was any more.
            fn done_now(host: &mut dyn ServerHost, level: Option<LevelRef>, dimension: Option<&str>) {
                for one in std::mem::take(&mut *lock(&LATER)) {
                    if let Some((who, n, had)) = &one.slot {
                        let there = host.player(*who).and_then(|p| p.inventory_slots(&*host)).unwrap_or_default().into_iter().find(|(slot, _)| slot == n);
                        if there.and_then(|(_, stack)| stack.to_nbt(&*host)) != *had {
                            continue;
                        }
                    }
                    let question: Vec<u16> = one.question.encode_utf16().collect();
                    crate::answer(&mut *host, level, dimension, &question, false);
                }
            }

            pub fn kept(question: &[u16]) -> Option<Vec<u16>> {
                let asked = String::from_utf16_lossy(question);
                // Of another level than the one it runs in: "in DIMENSION " first (HorizonWorld.in).
                let what = asked.strip_prefix("in ").and_then(|of| of.split_once(' ')).map_or(asked.as_str(), |(_, what)| what);
                if CHANGES.contains(&what.split(' ').next().unwrap_or("")) {
                    later(asked);
                    return Some("true".encode_utf16().collect());
                }
                let known = lock(&KEPT).get(&asked).cloned();
                lock(&WANTED).insert(asked, TICK.load(Ordering::Relaxed));
                given(known?)
            }

            fn given(answer: Answer) -> Option<Vec<u16>> {
                if let Some(tag) = answer.tag {
                    bridge::hand(tag);
                }
                answer.said
            }

            /// What a client's own copy of the world doesn't say of players and entities: its server's word, in a world played alone.
            const OF_SERVER: &[&str] = &[
                "advancementdone", "attribute", "attributebase", "canharm", "climbing", "cooldown", "effects", "entity", "entitymore", "entityname", "equipment", "fed", "floats", "glidingticks", "haslevel",
                "highestfluid", "inventory", "itementity", "itemstack", "knowsrecipe", "lefthanded", "levels", "loots", "modifiers", "ownsaved", "owner", "permission", "persists", "rider", "ridden", "riders",
                "seed", "statistic", "target", "using",
            ];

            /// As the player's last tick ended; what wasn't asked yet, then and there, of the thread that ticks. Where nobody says (a world being left, a server that is late), an item is
            /// taken as ready, until a tick says.
            pub fn of_server(question: &[u16]) -> Option<Vec<u16>> {
                let asked = String::from_utf16_lossy(question);
                let ready = asked.starts_with("cooldown ").then(|| "0".encode_utf16().collect());
                if !OF_SERVER.contains(&asked.split(' ').next().unwrap_or("")) || lock(&PLAYERS).is_empty() {
                    return ready;
                }
                lock(&WANTED).insert(asked.clone(), TICK.load(Ordering::Relaxed));
                let known = lock(&KEPT).get(&asked).cloned();
                let answer = match known {
                    Some(answer) => answer,
                    None => {
                        let Some((said, tag)) = bridge::elsewhere(question) else {
                            return ready;
                        };
                        let answer = Answer { said, tag };
                        lock(&KEPT).insert(asked, answer.clone());
                        answer
                    }
                };
                given(answer).or(ready)
            }

            /// What another than the client's own player wears in a slot, as its server had it a tick ago: a client of Horizon's keeps that for itself. Without waiting, for each frame asks it:
            /// None until the player's next tick has asked. Where the server is another game's, what that one says (told.rs).
            pub fn worn(entity: u32, slot: &str) -> Option<Compound> {
                if crate::away() {
                    return crate::told::worn(entity, slot);
                }
                if lock(&PLAYERS).is_empty() {
                    return None;
                }
                let asked = format!("equipment {entity} {slot}");
                let known = lock(&KEPT).get(&asked).cloned();
                lock(&WANTED).insert(asked, TICK.load(Ordering::Relaxed));
                match known?.tag {
                    Some(Tag::Compound(stack)) if !stack.is_empty() => Some(stack),
                    _ => None,
                }
            }

            /// A player's key in the Java's questions.
            fn key(uuid: u128) -> String {
                let h = format!("{uuid:032x}");
                format!("p{}-{}-{}-{}-{}", &h[..8], &h[8..12], &h[12..16], &h[16..20], &h[20..])
            }

            /// What is always asked of one who falls, jumps or is hit: what they wear, how they stand, what lies under them.
            fn seeds(host: &dyn ServerHost, player: PlayerRef) -> Vec<String> {
                let key = key(player.uuid());
                let mut all: Vec<String> = ["inventory", "entity", "entitymore", "abilities", "effects"].iter().map(|what| format!("{what} {key}")).collect();
                all.push(format!("entitymore {}", player.entity().id()));
                for attribute in ["minecraft:safe_fall_distance", "minecraft:fall_damage_multiplier"] {
                    all.push(format!("attribute {key} {attribute}"));
                }
                all.push("time".to_string());
                // What lies under them, for one who falls what they will land on: as if that were there already, as far as one falls in a tick.
                if let Some([x, y, z]) = player.entity().position(host) {
                    for under in [0.00001, 0.2] {
                        all.push(format!("block {} {} {}", x.floor() as i32, (y - under).floor() as i32, z.floor() as i32));
                    }
                }
                all
            }

            pub fn about(uuid: u128, name: &str) -> Compound {
                let mut about = Compound::new();
                about.insert("most".into(), Tag::Long((uuid >> 64) as i64));
                about.insert("least".into(), Tag::Long(uuid as i64));
                about.insert("name".into(), Tag::String(name.into()));
                about
            }

            fn yes(of: &Compound, key: &str) -> bool {
                matches!(of.get(&key.into()), Some(Tag::Byte(b)) if *b != 0)
            }

            fn real(of: &Compound, key: &str) -> Option<f32> {
                match of.get(&key.into()) {
                    Some(Tag::Float(bits)) => Some(f32::from_bits(*bits)),
                    _ => None,
                }
            }

            fn double(value: f64) -> Tag {
                Tag::Double(value.to_bits())
            }

            fn float(value: f32) -> Tag {
                Tag::Float(value.to_bits())
            }

            // ---- players

            /// A player is about to tick, or has.
            pub fn player_ticked(host: &mut dyn ServerHost, player: PlayerRef, post: bool) {
                let name = if post { "player_tick_post" } else { "player_tick_pre" };
                let told = heard(name);
                let (uuid, level) = (player.uuid(), player.level(&*host));
                let who = player.name(&*host).unwrap_or_default();
                lock(&PLAYERS).entry(player.entity().id()).or_insert_with(|| (uuid, who.clone()));
                if post {
                    TICK.fetch_add(1, Ordering::Relaxed);
                }
                let middle = post && (["fall", "jump", "incoming_damage", "invulnerable"].iter().any(|n| heard(n)) || !lock(&WANTED).is_empty());
                if !told && !middle && lock(&LATER).is_empty() {
                    return;
                }
                let dimension = level.and_then(|l| l.dimension().id(&*host)).map(|d| d.to_string());
                if post {
                    done_now(host, level, dimension.as_deref());
                }
                if told {
                    bridge::event(name, about(uuid, &who), &mut |question: &[u16]| crate::answer(&mut *host, level, dimension.as_deref(), question, false));
                }
                if !middle {
                    return;
                }
                let own = key(uuid);
                let mut asked: BTreeSet<String> = seeds(&*host, player).into_iter().collect();
                {
                    let now = TICK.load(Ordering::Relaxed);
                    let mut wanted = lock(&WANTED);
                    let mut kept = lock(&KEPT);
                    wanted.retain(|question, at| {
                        let still = now.wrapping_sub(*at) < 200;
                        if !still && !bridge::of_data_text(question) {
                            kept.remove(question);
                        }
                        still
                    });
                    // What is the game's data is asked once, what is of another player as that one ticks.
                    asked.extend(wanted.keys().filter(|q| !q.contains(" p") || q.contains(&own)).filter(|q| !(bridge::of_data_text(q) && kept.contains_key(*q))).cloned());
                }
                // The blocks they are on, or will be: how they sound is asked of them.
                let mut trodden: BTreeSet<String> = BTreeSet::new();
                let mut tread = |state: &Option<Vec<u16>>| {
                    if let Some(state) = state {
                        trodden.insert(format!("blocksound {}", String::from_utf16_lossy(state).split('[').next().unwrap_or("")));
                    }
                };
                for question in asked {
                    let units: Vec<u16> = question.encode_utf16().collect();
                    bridge::handed();
                    let said = crate::answer(&mut *host, level, dimension.as_deref(), &units, false);
                    let tag = bridge::handed();
                    if question.starts_with("block ") {
                        tread(&said);
                    }
                    lock(&KEPT).insert(question, Answer { said, tag });
                }
                // One in the air is on the block they fall to when they are told to have fallen: that is what is under them then.
                if let (Some(false), Some([x, y, z])) = (player.entity().on_ground(&*host), player.entity().position(&*host)) {
                    let (x, y, z) = (x.floor() as i32, (y - 0.00001).floor() as i32, z.floor() as i32);
                    for under in 0..8 {
                        let units: Vec<u16> = format!("block {x} {} {z}", y - under).encode_utf16().collect();
                        let Some(said) = crate::answer(&mut *host, level, dimension.as_deref(), &units, false) else {
                            break;
                        };
                        if !String::from_utf16_lossy(&said).ends_with("air") {
                            for at in [y, y - 1] {
                                lock(&KEPT).insert(format!("block {x} {at} {z}"), Answer { said: Some(said.clone()), tag: None });
                            }
                            tread(&Some(said));
                            break;
                        }
                    }
                }
                for question in trodden {
                    if !lock(&KEPT).contains_key(&question) {
                        let units: Vec<u16> = question.encode_utf16().collect();
                        let said = crate::answer(&mut *host, level, dimension.as_deref(), &units, false);
                        lock(&KEPT).insert(question, Answer { said, tag: None });
                    }
                }
            }

            pub fn known(entity: u32) -> Option<(u128, String)> {
                lock(&PLAYERS).get(&entity).cloned()
            }

            /// One who falls has met the ground: how far they fell and how much it harms, as the mod's listeners leave it.
            pub fn fall(event: &mut LivingFallEvent<'_>) -> Flow {
                if event.kind != "minecraft:player" || !heard("fall") {
                    return Flow::Continue;
                }
                let Some((uuid, name)) = known(event.entity) else {
                    return Flow::Continue;
                };
                let mut said = about(uuid, &name);
                said.insert("distance".into(), float(event.distance as f32));
                said.insert("multiplier".into(), float(event.multiplier));
                let Some(done) = bridge::event("fall", said, &mut kept) else {
                    return Flow::Continue;
                };
                if let Some(distance) = real(&done, "distance").filter(|d| *d != event.distance as f32) {
                    event.distance = f64::from(distance);
                }
                if let Some(multiplier) = real(&done, "multiplier") {
                    event.multiplier = multiplier;
                }
                if yes(&done, "cancelled") { Flow::Cancel } else { Flow::Continue }
            }

            /// A client's own player jumps: by how much more, as the mod's listeners have it.
            pub fn jump(event: &mut LivingJumpPowerEvent<'_>) {
                if event.kind != "minecraft:player" || !heard("jump") {
                    return;
                }
                let Some((uuid, name)) = known(event.entity) else {
                    return;
                };
                if let Some(Tag::Double(up)) = bridge::event("jump", about(uuid, &name), &mut kept).and_then(|done| done.get(&"up".into()).cloned()) {
                    event.power += f64::from_bits(up) as f32;
                }
            }

            pub fn source(about: &mut Compound, source: &mod_api::HurtSource<'_>) {
                about.insert("type".into(), Tag::String(source.damage_type.into()));
                about.insert("causing".into(), Tag::Int(source.causing));
                about.insert("direct".into(), Tag::Int(source.direct));
                if let Some(at) = source.position {
                    for (key, v) in ["x", "y", "z"].iter().zip(at) {
                        about.insert((*key).into(), double(v));
                    }
                }
            }

            /// A player is about to be hurt: by how much, as the mod's listeners leave it.
            pub fn incoming_damage(event: &mut LivingIncomingDamageEvent<'_>) -> Flow {
                if event.kind != "minecraft:player" || !heard("incoming_damage") {
                    return Flow::Continue;
                }
                let Some((uuid, name)) = u32::try_from(event.entity).ok().and_then(known) else {
                    return Flow::Continue;
                };
                let mut said = about(uuid, &name);
                source(&mut said, event.source);
                said.insert("original".into(), float(event.container.original()));
                said.insert("amount".into(), float(event.container.new_damage()));
                let Some(done) = bridge::event("incoming_damage", said, &mut kept) else {
                    return Flow::Continue;
                };
                if let Some(amount) = real(&done, "amount").filter(|a| *a != event.container.new_damage()) {
                    event.container.set_new_damage(amount);
                }
                if yes(&done, "cancelled") { Flow::Cancel } else { Flow::Continue }
            }

            /// Those that were hurt this turn: told as the level's turn ends, when anything may be asked of them.
            static HURT: Mutex<Vec<(i32, Compound)>> = Mutex::new(Vec::new());

            /// One was hurt: by how much, and what took from it. A player by who they are, any other by its number.
            pub fn hurt(event: &LivingDamagePostEvent<'_>) {
                if !heard("damaged") {
                    return;
                }
                let player = u32::try_from(event.entity).ok().and_then(known).filter(|_| event.kind == "minecraft:player");
                let mut said = player.map_or_else(Compound::new, |(uuid, name)| about(uuid, &name));
                source(&mut said, event.source);
                said.insert("entity".into(), Tag::Int(event.entity));
                let of = event.container;
                for (key, value) in [("original", of.original()), ("amount", of.new_damage()), ("blocked", of.blocked()), ("shield", of.shield_damage())] {
                    said.insert(key.into(), float(value));
                }
                for (key, kind) in [
                    ("INVULNERABILITY", Reduction::Invulnerability), ("ARMOR", Reduction::Armor), ("ENCHANTMENTS", Reduction::Enchantments),
                    ("MOB_EFFECTS", Reduction::MobEffects), ("ABSORPTION", Reduction::Absorption),
                ] {
                    said.insert(key.into(), float(of.reduction(kind)));
                }
                said.insert("ticks".into(), Tag::Int(of.post_attack_invulnerability_ticks()));
                lock(&HURT).push((event.entity, said));
            }

            /// A level's turn ends: those of it that were hurt are told of; one that is in none any more isn't.
            pub fn hurts_told(host: &mut dyn ServerHost, level: LevelRef, dimension: &str) {
                let all = std::mem::take(&mut *lock(&HURT));
                for (entity, said) in all {
                    match u32::try_from(entity).ok().and_then(|e| host.entity(e)).and_then(|e| e.level(&*host)) {
                        Some(its) if its != level => lock(&HURT).push((entity, said)),
                        Some(_) => {
                            bridge::event("damaged", said, &mut |question: &[u16]| crate::answer(&mut *host, Some(level), Some(dimension), question, false));
                        }
                        None => {}
                    }
                }
            }

            /// A player over something on the ground: whether they take it, as the mod's listeners leave it.
            pub fn picks_up(host: &mut dyn ServerHost, event: &mut ItemPickedUpEvent<'_>) {
                if !heard("picks_up") {
                    return;
                }
                let Some(name) = host.player(event.player).and_then(|p| p.name(&*host)) else {
                    return;
                };
                let mut said = about(event.player, &name);
                let number = event.item.entity().id();
                said.insert("item".into(), Tag::Int(number as i32));
                said.insert("can".into(), Tag::String(match *event.can_pickup { TriState::True => "TRUE", TriState::False => "FALSE", _ => "DEFAULT" }.into()));
                let level = host.entity(number).and_then(|e| e.level(&*host));
                let dimension = level.and_then(|l| l.dimension().id(&*host)).map(|d| d.to_string());
                let done = bridge::event("picks_up", said, &mut |question: &[u16]| crate::answer(&mut *host, level, dimension.as_deref(), question, false));
                if let Some(Tag::String(can)) = done.as_ref().and_then(|d| d.get(&"can".into())) {
                    *event.can_pickup = match String::from_utf16_lossy(&can.0).as_str() {
                        "TRUE" => TriState::True,
                        "FALSE" => TriState::False,
                        _ => TriState::Default,
                    };
                }
            }

            /// Something of the game's thrown or shot is about to hit: whether it does, as the mod's listeners leave it. The mod's own say so themselves.
            pub fn impact(host: &mut dyn ServerHost, event: &mut ProjectileImpactEvent<'_>) -> Flow {
                if event.cancelled || event.kind.starts_with("{MOD}:") || !heard("impact") {
                    return Flow::Continue;
                }
                let mut said = Compound::new();
                said.insert("entity".into(), Tag::Int(event.projectile as i32));
                if let Some(hit) = event.entity {
                    said.insert("hit".into(), Tag::Int(hit as i32));
                }
                for (key, v) in ["bx", "by", "bz"].into_iter().zip(event.block) {
                    said.insert(key.into(), Tag::Int(v));
                }
                for (key, v) in ["x", "y", "z"].into_iter().zip(event.at) {
                    said.insert(key.into(), Tag::Double(v.to_bits()));
                }
                said.insert("face".into(), Tag::Int(crate::blocks::side_of(event.face)));
                let level = host.level(event.dimension);
                let dimension = event.dimension.to_string();
                let done = bridge::event("impact", said, &mut |question: &[u16]| crate::answer(&mut *host, level, Some(&dimension), question, false));
                if done.is_some_and(|done| yes(&done, "cancelled")) {
                    event.cancelled = true;
                    return Flow::Cancel;
                }
                Flow::Continue
            }

            /// Whether one can't be hurt by a harm, as the mod's listeners leave it: a player, as what was last answered of them; any other by its number and type alone.
            pub fn invulnerable(event: &mut EntityInvulnerabilityCheckEvent<'_>) {
                if !heard("invulnerable") {
                    return;
                }
                let player = u32::try_from(event.entity).ok().and_then(known).filter(|_| event.kind == "minecraft:player");
                let mut said = player.map_or_else(Compound::new, |(uuid, name)| about(uuid, &name));
                said.insert("entity".into(), Tag::Int(event.entity));
                said.insert("kind".into(), Tag::String(event.kind.into()));
                source(&mut said, event.source);
                said.insert("was".into(), Tag::Byte(event.original_invulnerability.into()));
                said.insert("now".into(), Tag::Byte(event.invulnerable.into()));
                if let Some(done) = bridge::event("invulnerable", said, &mut kept).filter(|done| done.get(&"invulnerable".into()).is_some()) {
                    event.invulnerable = yes(&done, "invulnerable");
                }
            }

            /// One dies of a harm.
            pub fn death(host: &mut dyn ServerHost, event: &mut LivingDeathEvent<'_>) -> Flow {
                if !heard("death") {
                    return Flow::Continue;
                }
                let player = known(event.entity).filter(|_| event.kind == "minecraft:player");
                let mut said = match &player {
                    Some((uuid, name)) => about(*uuid, name),
                    None => Compound::new(),
                };
                said.insert("entity".into(), Tag::Int(event.entity as i32));
                source(&mut said, event.source);
                let level = host.entity(event.entity).and_then(|e| e.level(&*host));
                let dimension = level.and_then(|l| l.dimension().id(&*host)).map(|d| d.to_string());
                let done = bridge::event("death", said, &mut |question: &[u16]| crate::answer(&mut *host, level, dimension.as_deref(), question, false));
                if done.is_some_and(|done| yes(&done, "cancelled")) { Flow::Cancel } else { Flow::Continue }
            }

            /// A stack's whole tooltip, as the mod's listeners leave it: a line they leave stays as Horizon has it.
            pub fn tooltip(host: &dyn ClientHost, event: &mut ItemTooltipEvent<'_>) {
                if !heard("item_tooltip") {
                    return;
                }
                let Some(stack) = event.stack.to_nbt(host) else {
                    return;
                };
                let mut lines = Vec::new();
                for (text, _) in event.lines.iter() {
                    let mut line = Compound::new();
                    if let Ok(tag) = host.text_to_nbt(text) {
                        line.insert("line".into(), tag);
                    }
                    line.insert("plain".into(), Tag::String(text.plain().as_str().into()));
                    lines.push(Tag::Compound(line));
                }
                let mut said = about(event.player, "");
                said.insert("stack".into(), Tag::Compound(stack));
                said.insert("advanced".into(), Tag::Byte(event.advanced.into()));
                said.insert("lines".into(), Tag::List(lines));
                // Asked at each frame: kept for half a second, and as long as the same keys are held.
                static TOLD: crate::Looked<Option<Vec<String>>> = crate::Looked::new();
                let now = crate::screens::ALL_TICKS.load(Ordering::Relaxed) / 10;
                let told = TOLD.get(format!("{now} {} {said:?}", crate::screens::held(host)), || {
                    let done = bridge::client_event("item_tooltip", said, &mut crate::screens::client(host))?;
                    let Some(Tag::List(left)) = done.get(&"lines".into()) else {
                        return None;
                    };
                    Some(left.iter().filter_map(|l| if let Tag::String(s) = l { Some(s.to_string_lossy().to_string()) } else { None }).collect())
                });
                let Some(told) = told else {
                    return;
                };
                let was = std::mem::take(event.lines);
                for line in told {
                    if let Some(at) = line.strip_prefix('=').and_then(|n| n.parse::<usize>().ok()) {
                        event.lines.extend(was.get(at).cloned());
                    } else if let Ok(Some(text)) = host.text_from_json(&line) {
                        event.lines.push((text, u32::MAX));
                    }
                }
            }

            /// What one leaves as they die, as the mod's listeners leave it: what of it they leave stays as Horizon has it.
            pub fn drops(host: &mut dyn ServerHost, event: &mut LivingDropsEvent<'_>) -> Flow {
                if event.cancelled || !heard("living_drops") {
                    return Flow::Continue;
                }
                let player = known(event.entity).filter(|_| event.kind == "minecraft:player");
                let mut said = match &player {
                    Some((uuid, name)) => about(*uuid, name),
                    None => Compound::new(),
                };
                said.insert("entity".into(), Tag::Int(event.entity as i32));
                source(&mut said, event.source);
                said.insert("hit".into(), Tag::Byte(event.recently_hit.into()));
                let mut all = Vec::new();
                for d in event.drops.iter() {
                    let mut one = Compound::new();
                    one.insert("stack".into(), Tag::Compound(d.stack.to_nbt(&*host).unwrap_or_else(Compound::new)));
                    for (key, v) in ["x", "y", "z", "mx", "my", "mz"].iter().zip(d.position.iter().chain(&d.velocity)) {
                        one.insert((*key).into(), double(*v));
                    }
                    one.insert("delay".into(), Tag::Int(d.pickup_delay as i32));
                    all.push(Tag::Compound(one));
                }
                said.insert("drops".into(), Tag::List(all));
                let level = host.entity(event.entity).and_then(|e| e.level(&*host));
                let dimension = level.and_then(|l| l.dimension().id(&*host)).map(|d| d.to_string());
                let Some(done) = bridge::event("living_drops", said, &mut |question: &[u16]| crate::answer(&mut *host, level, dimension.as_deref(), question, false)) else {
                    return Flow::Continue;
                };
                if yes(&done, "cancelled") {
                    event.cancelled = true;
                    return Flow::Cancel;
                }
                if let Some(Tag::List(left)) = done.get(&"drops".into()) {
                    let was = std::mem::take(event.drops);
                    let number = |of: &Compound, key: &str| if let Some(Tag::Double(bits)) = of.get(&key.into()) { f64::from_bits(*bits) } else { 0.0 };
                    for one in left.iter() {
                        let Tag::Compound(one) = one else {
                            continue;
                        };
                        if let Some(Tag::Int(at)) = one.get(&"was".into()) {
                            event.drops.extend(was.get(*at as usize).cloned());
                        } else if let Some(Tag::Compound(stack)) = one.get(&"stack".into()) {
                            if let Some(stack) = ItemStack::from_nbt(&*host, stack) {
                                event.drops.push(ItemDrop::new(stack, ["x", "y", "z"].map(|k| number(one, k)), ["mx", "my", "mz"].map(|k| number(one, k)), 10));
                            }
                        }
                    }
                }
                Flow::Continue
            }

            /// The player who acts, and in which level: what is told of them.
            fn acting(host: &dyn ServerHost) -> Option<(Compound, Option<LevelRef>, Option<String>)> {
                let player = host.players().acting_player()?;
                let level = player.level(host);
                let dimension = level.and_then(|l| l.dimension().id(host)).map(|d| d.to_string());
                Some((about(player.uuid(), &player.name(host).unwrap_or_default()), level, dimension))
            }

            /// A player hits a block: whether the game goes on with it, as the mod's listeners leave it.
            pub fn hits(host: &mut dyn ServerHost, event: &mut LeftClickBlockEvent) -> Flow {
                if event.cancelled || !heard("left_click_block") {
                    return Flow::Continue;
                }
                let Some((mut said, level, dimension)) = acting(&*host) else {
                    return Flow::Continue;
                };
                for (key, v) in ["bx", "by", "bz"].iter().zip(event.pos) {
                    said.insert((*key).into(), Tag::Int(v));
                }
                said.insert("face".into(), Tag::Int(crate::blocks::side_of(event.face)));
                let done = bridge::event("left_click_block", said, &mut |question: &[u16]| crate::answer(&mut *host, level, dimension.as_deref(), question, false));
                if done.is_some_and(|done| yes(&done, "cancelled")) {
                    event.cancelled = true;
                    return Flow::Cancel;
                }
                Flow::Continue
            }

            /// A player uses the item in hand in the air: what comes of it when the mod's listeners took it.
            pub fn uses(host: &mut dyn ServerHost, hand: Hand) -> Option<InteractionResult> {
                if !heard("right_click_item") {
                    return None;
                }
                let (mut said, level, dimension) = acting(&*host)?;
                said.insert("hand".into(), Tag::Int(i32::from(hand == Hand::Off)));
                let done = bridge::event("right_click_item", said, &mut |question: &[u16]| crate::answer(&mut *host, level, dimension.as_deref(), question, false))?;
                click_said(&done).2
            }

            /// A player uses a being, at a place of it or as a whole: what comes of it when the mod's listeners took it.
            pub fn interacts(host: &mut dyn ServerHost, entity: i32, hand: Hand, at: Option<[f64; 3]>) -> Option<InteractionResult> {
                let what = if at.is_some() { "entity_interact_at" } else { "entity_interact" };
                if !heard(what) {
                    return None;
                }
                let (mut said, level, dimension) = acting(&*host)?;
                said.insert("entity".into(), Tag::Int(entity));
                said.insert("hand".into(), Tag::Int(i32::from(hand == Hand::Off)));
                for (key, v) in ["x", "y", "z"].iter().zip(at.unwrap_or_default()) {
                    said.insert((*key).into(), double(v));
                }
                let done = bridge::event(what, said, &mut |question: &[u16]| crate::answer(&mut *host, level, dimension.as_deref(), question, false))?;
                click_said(&done).2
            }

            /// What happens to a player that needs no more than who they are: "logged_in", "logged_out", "respawned"; "changed_dimension", with where from and to.
            pub fn of_player(host: &mut dyn ServerHost, what: &str, uuid: u128, name: &str, more: &[(&str, &str)]) {
                if !heard(what) {
                    return;
                }
                let level = host.player(uuid).and_then(|p| p.level(&*host));
                let dimension = level.and_then(|l| l.dimension().id(&*host)).map(|d| d.to_string());
                let mut said = about(uuid, name);
                for (key, value) in more {
                    said.insert((*key).into(), Tag::String((*value).into()));
                }
                bridge::event(what, said, &mut |question: &[u16]| crate::answer(&mut *host, level, dimension.as_deref(), question, false));
            }

            /// A block is right-clicked, on one side or the other: what is told of it.
            pub fn clicked(host: &dyn Host, name: &str, click: &BlockClick<'_>) -> Option<Compound> {
                let player = host.player(click.player)?;
                let mut said = about(click.player, name);
                let flags = i32::from(player.is_secondary_use_active(host) == Some(true)) | i32::from(player.is_creative(host) == Some(true)) << 1 | i32::from(player.is_spectator(host) == Some(true)) << 2;
                said.insert("flags".into(), Tag::Int(flags));
                said.insert("hand".into(), Tag::Int(i32::from(click.hand == Hand::Off)));
                for (key, v) in ["bx", "by", "bz"].iter().zip(click.pos) {
                    said.insert((*key).into(), Tag::Int(v));
                }
                for (key, v) in ["x", "y", "z"].iter().zip(click.hit.point) {
                    said.insert((*key).into(), double(v));
                }
                let face = match click.hit.face {
                    [0, -1, 0] => 0,
                    [0, 0, -1] => 2,
                    [0, 0, 1] => 3,
                    [-1, 0, 0] => 4,
                    [1, 0, 0] => 5,
                    _ => 1,
                };
                said.insert("face".into(), Tag::Int(face));
                said.insert("inside".into(), Tag::Byte(i8::from(click.hit.inside)));
                Some(said)
            }

            /// Whether the block and the item are used, as the mod's listeners leave it, and what comes of it when they took it.
            pub fn click_said(done: &Compound) -> (TriState, TriState, Option<InteractionResult>) {
                let three = |key: &str| match done.get(&key.into()) {
                    Some(Tag::String(s)) if s.to_string_lossy() == "TRUE" => TriState::True,
                    Some(Tag::String(s)) if s.to_string_lossy() == "FALSE" => TriState::False,
                    _ => TriState::Default,
                };
                let result = match done.get(&"result".into()) {
                    Some(Tag::Int(1)) => InteractionResult::Success,
                    Some(Tag::Int(2)) => InteractionResult::Consume,
                    Some(Tag::Int(3)) => InteractionResult::Fail,
                    _ => InteractionResult::Pass,
                };
                (three("block"), three("item"), yes(done, "cancelled").then_some(result))
            }

            /// Something was made in a crafting grid: what the mod's listeners change of the grid and of what was made.
            pub fn crafted(host: &mut dyn ServerHost, event: &ItemCraftedEvent<'_>) {
                if !heard("crafted") {
                    return;
                }
                let Some(player) = host.player(event.player) else {
                    return;
                };
                let (level, name) = (player.level(&*host), player.name(&*host).unwrap_or_default());
                let mut grid = Compound::new();
                for (i, stack) in event.inputs.iter().enumerate() {
                    if let Some(saved) = stack.as_ref().and_then(|s| s.to_nbt(&*host)) {
                        grid.insert(i.to_string().as_str().into(), Tag::Compound(saved));
                    }
                }
                let mut said = about(event.player, &name);
                said.insert("size".into(), Tag::Int(event.inputs.len() as i32));
                said.insert("grid".into(), Tag::Compound(grid));
                said.insert("made".into(), Tag::Compound(event.stack.to_nbt(&*host).unwrap_or_default()));
                let dimension = level.and_then(|l| l.dimension().id(&*host)).map(|d| d.to_string());
                let done = bridge::event("crafted", said, &mut |question: &[u16]| crate::answer(&mut *host, level, dimension.as_deref(), question, false));
                let (Some(done), Some(menu)) = (done, player.container_menu(&*host)) else {
                    return;
                };
                if let Some(Tag::Compound(cells)) = done.get(&"grid".into()) {
                    for (cell, now) in cells {
                        let (Ok(cell), Tag::Compound(now)) = (cell.to_string_lossy().parse::<usize>(), now) else {
                            continue;
                        };
                        // Where Horizon has taken one of each already, one less of what the listeners left.
                        let place = ItemPlace::MenuSlot { menu, slot: 1 + cell };
                        let before = event.inputs.get(cell).and_then(|s| s.as_ref()).map_or(0, |s| s.count());
                        let there = place.stack(host).map_or(0, |s| s.count());
                        let mut stack = if now.is_empty() { None } else { ItemStack::from_nbt(&*host, now) };
                        if there < before {
                            stack = stack.and_then(|s| s.shrink(1));
                        }
                        crate::here::put(host, &place, stack);
                    }
                }
                if let Some(Tag::Compound(made)) = done.get(&"made".into()) {
                    let Some(made) = ItemStack::from_nbt(&*host, made) else {
                        return;
                    };
                    // What was made is on the cursor by now, or in the inventory.
                    let cursor = ItemPlace::PlayerCursor { menu };
                    if cursor.stack(host).as_ref() == Some(event.stack) {
                        crate::here::put(host, &cursor, Some(made));
                    } else if let Some((slot, _)) = player.inventory_slots(&*host).unwrap_or_default().into_iter().find(|(_, s)| s == event.stack) {
                        let _ = player.set_inventory_slot(host, slot, Some(made));
                    }
                }
            }

            /// A chunk came into a level ("chunk_load", new when just made), or left it ("chunk_unload"). The mod's Java has the one level the server ticks its machines in.
            pub fn chunk(host: &mut dyn ServerHost, what: &str, dimension: &str, [x, z]: [i32; 2], new: bool) {
                if !heard(what) {
                    return;
                }
                let mut said = Compound::new();
                said.insert("x".into(), Tag::Int(x));
                said.insert("z".into(), Tag::Int(z));
                said.insert("new".into(), Tag::Byte(new.into()));
                let level = host.level(dimension);
                bridge::event(what, said, &mut |question: &[u16]| crate::answer(&mut *host, level, Some(dimension), question, false));
            }

            /// A chunk is kept loaded more, or less.
            pub fn chunk_ticket(host: &mut dyn ServerHost, event: &ChunkTicketLevelUpdatedEvent) {
                let kept_at = |l: ChunkTicketLevel| match l {
                    ChunkTicketLevel::Loaded(n) => i32::from(n),
                    _ => 34,
                };
                let (old, new) = (kept_at(event.old), kept_at(event.new));
                // The mod's Java has the one level the server ticks its machines in.
                if old == new || !heard("chunk_ticket") {
                    return;
                }
                let [x, z] = event.chunk.pos();
                let level = event.chunk.level();
                let dimension = level.dimension().id(&*host).map(|d| d.to_string());
                let mut said = Compound::new();
                for (key, v) in [("x", x), ("z", z), ("old", old), ("new", new)] {
                    said.insert(key.into(), Tag::Int(v));
                }
                bridge::event("chunk_ticket", said, &mut |question: &[u16]| crate::answer(&mut *host, Some(level), dimension.as_deref(), question, false));
            }

            // ---- the client

            /// The client's own player, and whether they jump and sneak now.
            fn about_client(host: &dyn ClientHost, player: PlayerRef) -> Compound {
                let mut said = about(player.uuid(), "");
                // As the game's own input has it: whether those keys are held.
                let held = |key: &str| host.mapping(key).ok().flatten().map(|mapping| mapping.down);
                let jumps = held("key.jump").unwrap_or_else(|| host.living(player.entity()).and_then(|l| l.is_jumping(host)) == Some(true));
                let sneaks = held("key.sneak").unwrap_or_else(|| player.entity().is_shift_key_down(host) == Some(true));
                said.insert("jump".into(), Tag::Byte(i8::from(jumps)));
                said.insert("sneak".into(), Tag::Byte(i8::from(sneaks)));
                said
            }

            /// By how much the mod's Java had the client's own player go more, or less, not done yet.
            static PUSHES: Mutex<Vec<[f32; 3]>> = Mutex::new(Vec::new());

            pub fn push(by: [f32; 3]) {
                lock(&PUSHES).push(by);
            }

            fn pushed(host: &mut dyn ClientHost) {
                for by in std::mem::take(&mut *lock(&PUSHES)) {
                    host.push_player(by);
                }
            }

            /// "client_tick_pre", "client_tick_post", "client_logged_in", "client_logged_out", "client_clone": nothing until the client has its player.
            pub fn of_client(host: &mut dyn ClientHost, what: &str) {
                let Some(player) = host.local_player().filter(|_| heard(what)) else {
                    return;
                };
                bridge::client_event(what, about_client(&*host, player), &mut crate::draws::client(&*host));
                pushed(host);
            }

            /// One of Horizon's layers over the world is about to be drawn, a screen of the mod's own open over no menu: whether its listeners leave it out. The crosshair alone is asked about: what a
            /// screen in its middle hides.
            pub fn layer(host: &dyn ClientHost, layer: &str) -> bool {
                if layer != "minecraft:crosshair" || !crate::screens::free(host) || !heard("gui_layer") {
                    return false;
                }
                let Some(player) = host.local_player() else {
                    return false;
                };
                let mut said = about_client(host, player);
                said.insert("layer".into(), Tag::String(layer.into()));
                bridge::client_event("gui_layer", said, &mut crate::draws::client(host)).is_some_and(|done| yes(&done, "cancelled"))
            }

            /// How much wider or narrower one sees for what they do, as the mod's listeners leave it.
            pub fn fov(host: &dyn ClientHost, event: &mut ComputeFovModifierEvent<'_>) {
                let Some(player) = host.local_player().filter(|_| heard("fov")) else {
                    return;
                };
                let mut said = about_client(host, player);
                said.insert("fov".into(), float(event.modifier));
                if let Some(fov) = bridge::client_event("fov", said, &mut crate::draws::client(host)).and_then(|done| real(&done, "fov")) {
                    event.modifier = fov;
                }
            }

            /// The keys one goes by, as the mod's listeners leave them.
            pub fn movement(host: &dyn ClientHost, event: &mut MovementInputEvent) {
                let Some(player) = host.local_player().filter(|_| heard("movement")) else {
                    return;
                };
                let mut said = about_client(host, player);
                let keys = [event.forward_key, event.backward_key, event.left_key, event.right_key, event.jump, event.sneak];
                let bits = |keys: [bool; 6]| keys.iter().enumerate().map(|(i, down)| i32::from(*down) << i).sum::<i32>();
                said.insert("jump".into(), Tag::Byte(event.jump.into()));
                said.insert("sneak".into(), Tag::Byte(event.sneak.into()));
                said.insert("keys".into(), Tag::Int(bits(keys)));
                said.insert("forward".into(), float(event.forward));
                said.insert("strafe".into(), float(event.strafe));
                let Some(done) = bridge::client_event("movement", said, &mut crate::draws::client(host)) else {
                    return;
                };
                if let Some(Tag::Int(now)) = done.get(&"keys".into()) {
                    let on = |i: i32| now >> i & 1 == 1;
                    (event.forward_key, event.backward_key, event.left_key, event.right_key, event.jump, event.sneak) = (on(0), on(1), on(2), on(3), on(4), on(5));
                }
                if let (Some(forward), Some(strafe)) = (real(&done, "forward"), real(&done, "strafe")) {
                    (event.forward, event.strafe) = (forward, strafe);
                }
            }

            /// The colour of the fog about to be drawn, as the mod's listeners leave it.
            pub fn fog_color(host: &dyn ClientHost, partial: f32, rgb: &mut [f32; 3]) {
                let Some(player) = host.local_player().filter(|_| heard("fog_color")) else {
                    return;
                };
                let mut said = about_client(host, player);
                said.insert("partial".into(), float(partial));
                for (key, part) in ["r", "g", "b"].iter().zip(*rgb) {
                    said.insert((*key).into(), float(part));
                }
                if let Some(done) = bridge::client_event("fog_color", said, &mut crate::draws::client(host)) {
                    if let [Some(r), Some(g), Some(b)] = ["r", "g", "b"].map(|key| real(&done, key)) {
                        *rgb = [r, g, b].map(|c| c.clamp(0.0, 1.0));
                    }
                }
            }

            /// From where to where it is: what the eye is in's, or how far one sees.
            pub fn fog(host: &dyn ClientHost, partial: f32, kind: &FogType, fog: &mut FogData) {
                let Some(player) = host.local_player().filter(|_| heard("fog")) else {
                    return;
                };
                let kind = match kind {
                    FogType::Water => "WATER",
                    FogType::Lava => "LAVA",
                    FogType::PowderSnow => "POWDER_SNOW",
                    _ => "NONE",
                };
                let mut said = about_client(host, player);
                said.insert("partial".into(), float(partial));
                said.insert("type".into(), Tag::String(kind.into()));
                let (near, far) = if kind == "NONE" { (fog.render_distance_start, fog.render_distance_end) } else { (fog.environmental_start, fog.environmental_end) };
                said.insert("near".into(), float(near));
                said.insert("far".into(), float(far));
                said.insert("sky".into(), float(fog.sky_end));
                let Some(done) = bridge::client_event("fog", said, &mut crate::draws::client(host)) else {
                    return;
                };
                if let (Some(near), Some(far)) = (real(&done, "near"), real(&done, "far")) {
                    if kind == "NONE" {
                        (fog.render_distance_start, fog.render_distance_end) = (near, far);
                    } else {
                        (fog.environmental_start, fog.environmental_end) = (near, far);
                    }
                }
                if let Some(sky) = real(&done, "sky") {
                    fog.sky_end = sky;
                }
            }

            /// The wheel turned, in the game: whether the mod's listeners took it.
            pub fn scrolled(host: &mut dyn ClientHost, event: &MouseScrollingEvent) -> Flow {
                let Some(player) = host.local_player().filter(|_| heard("scrolled")) else {
                    return Flow::Continue;
                };
                let mut said = about_client(&*host, player);
                said.insert("dx".into(), double(event.scroll[0]));
                said.insert("dy".into(), double(event.scroll[1]));
                for (key, down) in ["left", "middle", "right"].iter().zip(event.buttons) {
                    said.insert((*key).into(), Tag::Byte(i8::from(down)));
                }
                said.insert("x".into(), double(f64::from(event.cursor[0])));
                said.insert("y".into(), double(f64::from(event.cursor[1])));
                let done = bridge::client_event("scrolled", said, &mut crate::draws::client(&*host));
                pushed(host);
                if done.is_some_and(|done| yes(&done, "cancelled")) { Flow::Cancel } else { Flow::Continue }
            }

            /// The game's data was read again: what was answered of it is asked anew.
            pub fn reloaded() {
                lock(&KEPT).retain(|question, _| !bridge::of_data_text(question));
            }

            /// The world has closed.
            pub fn gone() {
                lock(&KEPT).clear();
                lock(&WANTED).clear();
                lock(&LATER).clear();
                lock(&PLAYERS).clear();
            }
            """;
}
