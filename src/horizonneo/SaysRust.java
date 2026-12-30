package horizonneo;

/**
 * `says.rs` of the SDK package: what the game asks of the mod's items, blocks and entities besides its events, when their classes say it (HorizonSays): how fast a tool digs, what a comparator
 * reads, whether redstone turns to a block, how a block is turned in a structure... asked of the mod's Java, through Horizon's hooks for NeoForge's methods of the same names.
 */
final class SaysRust {
    private SaysRust() {}

    static final String FILE = "src/says.rs";

    static String module(String id) {
        return TEMPLATE.replace("{MOD}", id);
    }

    private static final String TEMPLATE = """
            //! What the game asks of the mod's items, blocks and entities besides its events, when their classes say it (types.rs, USED_ITEMS' and USED_BLOCKS' bits):
            //! asked of the mod's Java (bridge.rs, event: HorizonSays). Where it can't say, Horizon's own answer stays. Written by horizon-port-neoforge.
            use std::collections::BTreeSet;
            use std::sync::{Mutex, MutexGuard, OnceLock};

            use mod_api::{
                AnalogOutputEvent, BlockKey, BlockPart, BlockPathTypeEvent, BlockSignalEvent, BlockState, BlockUpdateFlags, ClientHost, CloneItemStackEvent, Compound, DamageItemEvent, Direction, EndermanAngerEvent, EquipmentSlot, ExplosionResistanceEvent, FireOddsEvent,
                Hand, HasAnalogOutputEvent, Host, HostBlockStates, HostSide, IsNotReplaceableByPickActionEvent, ItemDecorationsEvent, IsPathfindableEvent, IsPiglinCurrencyEvent, IsSignalSourceEvent, ItemStack, LeftClickBlockEvent, LevelDimension, LevelHost, LevelRef, LightEmissionEvent,
                LivingDamagePostEvent, LivingIncomingDamageEvent, LivingDeathEvent, LivingRef, MakesPiglinsNeutralEvent, PathComputationType, PathType, PlayerBreakSpeedEvent, PlayerHarvestCheckEvent, PlayerRef, RotateEvent, ServerHost, ShouldCauseBlockBreakResetEvent,
                ShouldCauseReequipAnimationEvent, ShouldRedstoneWireConnectToEvent, StateForPlacementEvent, StructureRotation, Tag, WorldgenHost,
            };

            use crate::{bridge, draws, types, Looked};

            // USED_ITEMS' bits.
            const SPEED: u32 = 1 << 16;
            const REEQUIPS: u32 = 1 << 17;
            const BREAKS_ANEW: u32 = 1 << 18;
            const KEPT: u32 = 1 << 19;
            const CURRENCY: u32 = 1 << 20;
            const NEUTRAL: u32 = 1 << 21;
            const MASK: u32 = 1 << 22;
            const WEARS: u32 = 1 << 23;
            const HARVESTS: u32 = 1 << 24;
            const GLIDES: u32 = 1 << 25;

            // USED_BLOCKS' bits.
            const ATTACKED: u32 = 1;
            const COMPARED: u32 = 2;
            const CONNECTS: u32 = 4;
            const SIGNALS: u32 = 8;
            const CLONES: u32 = 32;
            const RESISTS: u32 = 64;
            const SHINES: u32 = 128;
            const OPEN: u32 = 256;
            const PATHS: u32 = 512;
            const GIVES: u32 = 1024;
            const TURNS: u32 = 2048;

            fn item_uses(stack: &ItemStack, host: &dyn Host) -> u32 {
                let id = stack.item().id(host);
                types::USED_ITEMS.iter().find(|u| u.0 == id).map_or(0, |u| u.1)
            }

            pub fn block_uses(state: &str) -> u32 {
                let id = state.split('[').next().unwrap_or(state);
                types::USED_BLOCKS.iter().find(|u| u.0 == id).map_or(0, |u| u.1)
            }

            type World<'a> = &'a mut dyn FnMut(&[u16]) -> Option<Vec<u16>>;

            pub fn with(mut about: Compound, key: &str, value: Tag) -> Compound {
                about.insert(key.into(), value);
                about
            }

            pub fn text(value: &str) -> Tag {
                Tag::String(value.into())
            }

            pub fn of_stack(saved: Compound) -> Compound {
                with(Compound::new(), "stack", Tag::Compound(saved))
            }

            pub fn of_block(state: &str, at: [i32; 3]) -> Compound {
                let about = with(Compound::new(), "state", text(state));
                with(with(with(about, "x", Tag::Int(at[0])), "y", Tag::Int(at[1])), "z", Tag::Int(at[2]))
            }

            pub fn of_player(about: Compound, uuid: u128, name: &str) -> Compound {
                with(with(with(about, "most", Tag::Long((uuid >> 64) as i64)), "least", Tag::Long(uuid as i64)), "name", text(name))
            }

            /// One who lives: a player by their UUID and name, any other by its number.
            fn of_living(about: Compound, living: LivingRef, host: &dyn Host) -> Compound {
                let _ = host;
                match crate::events::known(living.entity().id()) {
                    Some((uuid, name)) => of_player(about, uuid, &name),
                    None => with(about, "entity", Tag::Int(living.entity().id() as i32)),
                }
            }

            pub fn get<'a>(from: &'a Option<Compound>, key: &str) -> Option<&'a Tag> {
                from.as_ref()?.get(&key.into())
            }

            pub fn yes(from: Option<Compound>) -> Option<bool> {
                if let Some(Tag::Byte(b)) = get(&from, "yes") { Some(*b != 0) } else { None }
            }

            fn number(from: Option<Compound>) -> Option<i32> {
                if let Some(Tag::Int(n)) = get(&from, "number") { Some(*n) } else { None }
            }

            pub fn real(from: Option<Compound>) -> Option<f32> {
                if let Some(Tag::Float(bits)) = get(&from, "real") { Some(f32::from_bits(*bits)) } else { None }
            }

            pub fn said(from: Option<Compound>) -> Option<String> {
                if let Some(Tag::String(s)) = get(&from, "text") { Some(String::from_utf16_lossy(&s.0)) } else { None }
            }

            /// Direction's number in the game: down, up, north, south, west, east.
            fn side(direction: Direction) -> Tag {
                Tag::Int(match direction {
                    Direction::Down => 0,
                    Direction::Up => 1,
                    Direction::North => 2,
                    Direction::South => 3,
                    Direction::West => 4,
                    Direction::East => 5,
                })
            }

            /// What the mod's Java asks as Horizon asks it something of a level that can only be read, which it names.
            pub fn reads(host: &dyn LevelHost, dimension: LevelDimension) -> impl FnMut(&[u16]) -> Option<Vec<u16>> + '_ {
                move |question: &[u16]| if is_dimension(question) { Some(dimension.key().id().encode_utf16().collect()) } else { crate::read(host, question) }
            }

            fn is_dimension(question: &[u16]) -> bool {
                question.len() == 9 && "dimension".bytes().zip(question).all(|(a, b)| u16::from(a) == *b)
            }

            /// The same, of a host that has them all: that level's own, then the game's data.
            fn looks<'a>(host: &'a dyn Host, dimension: &'a str) -> impl FnMut(&[u16]) -> Option<Vec<u16>> + 'a {
                let level = host.level(dimension);
                move |question: &[u16]| {
                    if is_dimension(question) {
                        return Some(dimension.encode_utf16().collect());
                    }
                    let text = String::from_utf16_lossy(question);
                    let words: Vec<&str> = text.split(' ').collect();
                    let there = level.and_then(|level| crate::there(host, level, &words));
                    there.map(|answer| answer.encode_utf16().collect()).or_else(|| crate::asked(host, question))
                }
            }

            // ---- tools

            /// The one who digs, what they hold, and the state of the block, on either side.
            fn digs(side: &HostSide<'_>, who: u32, at: [i32; 3]) -> Option<(PlayerRef, ItemStack, String)> {
                let host: &dyn Host = match side {
                    HostSide::Server(host) => &**host,
                    HostSide::Client(host) => *host,
                };
                let player = match side {
                    HostSide::Server(host) => host.players().server_players().into_iter().find(|p| p.entity().id() == who),
                    HostSide::Client(host) => host.local_player().filter(|p| p.entity().id() == who),
                }?;
                let held = host.living(player.entity())?.hand_item(host, Hand::Main)?;
                if item_uses(&held, host) & (SPEED | HARVESTS) == 0 {
                    return None;
                }
                let state = player.level(host)?.block_state(host, at).and_then(|s| host.block_state_string(s)).map(crate::without_arms)?;
                Some((player, held, state))
            }

            fn of_tool(side: HostSide<'_>, what: &str, held: &ItemStack, state: &str) -> Option<Compound> {
                match side {
                    HostSide::Server(host) => {
                        let about = with(of_stack(held.to_nbt(&*host)?), "state", text(state));
                        let dimension = host.dimension();
                        let level = host.level(dimension);
                        bridge::event(what, about, &mut |question: &[u16]| crate::answer(&mut *host, level, Some(dimension), question, false))
                    }
                    HostSide::Client(host) => {
                        let about = with(of_stack(held.to_nbt(host)?), "state", text(state));
                        bridge::client_event(what, about, &mut draws::client(host))
                    }
                }
            }

            /// How fast a tool of the mod's digs a block, when its class says it (Item.getDestroySpeed): Horizon has it dig as a hand does, 1 (its content names no speed), then changes that by what
            /// else the player has; one faster than a hand has their efficiency besides (horizon-items, destroy_speed).
            pub fn tool_speed(host: HostSide<'_>, event: &mut PlayerBreakSpeedEvent) {
                let Some((player, held, state)) = digs(&host, event.player, event.pos) else {
                    return;
                };
                let more = {
                    let host: &dyn Host = match &host {
                        HostSide::Server(host) => &**host,
                        HostSide::Client(host) => *host,
                    };
                    if item_uses(&held, host) & SPEED == 0 {
                        return;
                    }
                    host.living(player.entity()).and_then(|l| l.attribute_value(host, "minecraft:mining_efficiency")).unwrap_or(0.0) as f32
                };
                static SPEEDS: Looked<Option<f32>> = Looked::new();
                let key = format!("{state} {:?} {:?}", held.item(), held.components());
                if let Some(speed) = SPEEDS.get(key, || real(of_tool(host, "item_speed", &held, &state))) {
                    event.new_speed *= if speed > 1.0 { speed + more } else { speed };
                }
            }

            /// Whether a block that needs a tool gives its drops to one of the mod's: by its rules, some of which Horizon doesn't read (NeoForge's own sets of blocks), or as its class says.
            pub fn harvests(host: HostSide<'_>, event: &mut PlayerHarvestCheckEvent) {
                if event.can_harvest {
                    return;
                }
                let Some((_, held, state)) = digs(&host, event.player, event.pos) else {
                    return;
                };
                static HARVESTED: Looked<Option<bool>> = Looked::new();
                let key = format!("{state} {:?} {:?}", held.item(), held.components());
                if let Some(yes) = HARVESTED.get(key, || yes(of_tool(host, "item_harvests", &held, &state))) {
                    event.can_harvest = yes;
                }
            }

            /// Someone begins to break a block of the mod's (Block.attack: a bin gives what it holds): not in creative, where it goes at once.
            pub fn attacked(host: &mut dyn ServerHost, event: &LeftClickBlockEvent) {
                let Some(state) = host.block_state_string(event.state).map(crate::without_arms).filter(|s| block_uses(s) & ATTACKED != 0) else {
                    return;
                };
                let Some(player) = host.players().acting_player().filter(|p| p.is_creative(&*host) != Some(true)) else {
                    return;
                };
                let about = of_player(of_block(&state, event.pos), player.uuid(), &player.name(&*host).unwrap_or_default());
                let dimension = host.dimension();
                let level = host.level(dimension);
                bridge::event("block_attack", about, &mut |question: &[u16]| crate::answer(&mut *host, level, Some(dimension), question, true));
            }

            // ---- what one wears

            /// An enderman a player looks at doesn't mind one whose head says so (IItemExtension.isEnderMask).
            pub fn hidden(host: &dyn Host, event: &EndermanAngerEvent) -> bool {
                let head = host.living(event.player.entity()).and_then(|l| l.equipment(host, EquipmentSlot::Head));
                let Some(saved) = head.filter(|s| item_uses(s, host) & MASK != 0).and_then(|s| s.to_nbt(host)) else {
                    return false;
                };
                let about = of_player(of_stack(saved), event.player.uuid(), &event.player.name(host).unwrap_or_default());
                yes(bridge::event("item_mask", about, &mut looks(host, host.dimension()))) == Some(true)
            }

            /// What a stack says when one doesn't glide with it, though its item is a glider (the package's content declares it one, ItemContent): the component taken out.
            const NO_GLIDER: &str = "!minecraft:glider";

            /// A player's tick ended: what they wear on their chest lets them glide while its class says so (IItemExtension.canElytraFly: by its modules, its energy), and is told of each tick they do.
            pub fn glides(host: &mut dyn ServerHost, player: PlayerRef) {
                let Some(living) = host.living(player.entity()) else {
                    return;
                };
                let Some(chest) = living.equipment(&*host, EquipmentSlot::Chest).filter(|s| item_uses(s, &*host) & GLIDES != 0) else {
                    return;
                };
                let Some(saved) = chest.to_nbt(&*host) else {
                    return;
                };
                let (uuid, name) = (player.uuid(), player.name(&*host).unwrap_or_default());
                let level = player.level(&*host);
                let dimension = level.and_then(|l| l.dimension().id(&*host)).map(|d| d.to_string());
                let can = yes(bridge::event("item_glides", of_player(of_stack(saved.clone()), uuid, &name), &mut |question: &[u16]| crate::answer(&mut *host, level, dimension.as_deref(), question, false)));
                let could = !matches!(saved.get(&"components".into()), Some(Tag::Compound(c)) if c.contains_key(&NO_GLIDER.into()));
                if can.is_some_and(|can| can != could) {
                    let mut saved = saved.clone();
                    let mut components = if let Some(Tag::Compound(c)) = saved.remove(&"components".into()) { c } else { Compound::new() };
                    if could {
                        components.insert(NO_GLIDER.into(), Tag::Compound(Compound::new()));
                    } else {
                        components.remove(&NO_GLIDER.into());
                    }
                    if !components.is_empty() {
                        saved.insert("components".into(), Tag::Compound(components));
                    }
                    let stack = ItemStack::from_nbt(&*host, &saved);
                    if let Err(e) = player.set_inventory_slot(&mut *host, 38, stack) {
                        bridge::said(format!("what a player wears couldn't be written: {e:?}"));
                    }
                }
                if living.is_gliding(&*host) == Some(true) {
                    let ticks = living.gliding_ticks(&*host).unwrap_or(0);
                    let about = with(of_player(of_stack(saved), uuid, &name), "ticks", Tag::Int(ticks));
                    bridge::event("item_glided", about, &mut |question: &[u16]| crate::answer(&mut *host, level, dimension.as_deref(), question, false));
                }
            }

            /// Whether that block is a cauldron of the game's, and the stack one the mod has something for there (CauldronInteraction).
            pub fn cauldron(host: &dyn Host, stack: &ItemStack, at: [i32; 3]) -> bool {
                static ITEMS: OnceLock<Vec<String>> = OnceLock::new();
                let items = ITEMS.get_or_init(|| {
                    let ids = said(bridge::event("cauldrons", Compound::new(), &mut |question: &[u16]| crate::asked(host, question))).unwrap_or_default();
                    ids.split(',').map(str::to_string).collect()
                });
                let id = stack.item().id(host);
                items.iter().any(|i| *i == id) && {
                    let state = host.level(host.dimension()).and_then(|l| l.block_state(host, at)).and_then(|s| host.block_state_string(s)).unwrap_or_default();
                    state.starts_with("minecraft:") && state.split('[').next().unwrap_or("").ends_with("cauldron")
                }
            }

            // ---- the items' part (lib.rs, Stacks)

            pub fn reequips(uses: u32, host: &dyn ClientHost, event: &mut ShouldCauseReequipAnimationEvent<'_>) {
                let Some((old, now)) = event.old.filter(|_| uses & REEQUIPS != 0).and_then(|old| Some((old.to_nbt(host)?, event.stack.to_nbt(host)?))) else {
                    return;
                };
                let about = with(with(of_stack(old), "now", Tag::Compound(now)), "changed", Tag::Byte(event.slot_changed.into()));
                if let Some(yes) = yes(bridge::client_event("item_reequips", about, &mut draws::client(host))) {
                    event.reequip = yes;
                }
            }

            pub fn breaks_anew(uses: u32, host: &dyn ClientHost, event: &mut ShouldCauseBlockBreakResetEvent<'_>) {
                // Nothing in hand now: it does, whatever the item says.
                let Some((old, now)) = event.held.filter(|_| uses & BREAKS_ANEW != 0).and_then(|now| Some((event.stack.to_nbt(host)?, now.to_nbt(host)?))) else {
                    return;
                };
                if let Some(yes) = yes(bridge::client_event("item_breaks_anew", with(of_stack(old), "now", Tag::Compound(now)), &mut draws::client(host))) {
                    event.reset = yes;
                }
            }

            pub fn kept(uses: u32, host: &dyn Host, event: &mut IsNotReplaceableByPickActionEvent<'_>) {
                let Some(saved) = (uses & KEPT != 0).then(|| event.stack.to_nbt(host)).flatten() else {
                    return;
                };
                let name = host.player(event.player).and_then(|p| p.name(host)).unwrap_or_default();
                let about = with(of_player(of_stack(saved), event.player, &name), "slot", Tag::Int(event.slot as i32));
                if let Some(yes) = yes(bridge::event("item_kept", about, &mut looks(host, host.dimension()))) {
                    event.not_replaceable = yes;
                }
            }

            pub fn currency(uses: u32, host: &dyn Host, event: &mut IsPiglinCurrencyEvent<'_>) {
                if let Some(saved) = (uses & CURRENCY != 0).then(|| event.stack.to_nbt(host)).flatten() {
                    if let Some(yes) = yes(bridge::event("item_currency", of_stack(saved), &mut |question: &[u16]| crate::asked(host, question))) {
                        event.currency = yes;
                    }
                }
            }

            pub fn neutral(uses: u32, host: &dyn Host, event: &mut MakesPiglinsNeutralEvent<'_>) {
                // A client whose server is another game's has no piglin to calm.
                if crate::away() {
                    return;
                }
                if let Some(saved) = (uses & NEUTRAL != 0).then(|| event.stack.to_nbt(host)).flatten() {
                    let about = of_living(of_stack(saved), event.wearer, host);
                    if let Some(yes) = yes(bridge::event("item_neutral", about, &mut looks(host, host.dimension()))) {
                        event.neutral = yes;
                    }
                }
            }

            /// The wear a stack takes (IItemExtension.damageItem).
            pub fn wears(uses: u32, host: &mut dyn ServerHost, event: &mut DamageItemEvent<'_>) {
                let Some(saved) = (uses & WEARS != 0).then(|| event.stack.to_nbt(&*host)).flatten() else {
                    return;
                };
                let about = with(of_stack(saved), "amount", Tag::Int(event.amount));
                let about = if let Some(living) = event.entity { of_living(about, living, &*host) } else { about };
                let dimension = host.dimension();
                let level = host.level(dimension);
                if let Some(amount) = number(bridge::event("item_wears", about, &mut |question: &[u16]| crate::answer(&mut *host, level, Some(dimension), question, false))) {
                    event.amount = amount;
                }
            }

            /// What the mod draws over a stack's icon, once Horizon drew its own bar and count (NeoForge's IItemDecorator), kept by the stack.
            pub fn decorated(host: &dyn ClientHost, event: &mut ItemDecorationsEvent<'_>) {
                static WHICH: OnceLock<Vec<String>> = OnceLock::new();
                let which = WHICH.get_or_init(|| {
                    let ids = said(bridge::client_event("icon_items", Compound::new(), &mut draws::client(host))).unwrap_or_default();
                    ids.split(',').map(str::to_string).collect()
                });
                let id = event.stack.item().id(host);
                if !which.iter().any(|w| *w == id) {
                    return;
                }
                let Some(saved) = event.stack.to_nbt(host) else {
                    return;
                };
                static DRAWN: Looked<Vec<bridge::Drawn>> = Looked::new();
                let pieces = DRAWN.get(format!("{saved:?}"), || bridge::decorations(saved.clone(), &mut draws::client(host)));
                crate::screens::paint(host, &mut *event.draw, &pieces, [event.x, event.y]);
            }

            // ---- the blocks' part

            /// The part of the mod's blocks whose class says something the game asks of it.
            pub struct Says(pub u32);

            /// What a state alone says, kept by it.
            fn of_state(what: &str, state: &str, about: Compound, world: World<'_>) -> Option<bool> {
                static KNOWN: Looked<Option<bool>> = Looked::new();
                KNOWN.get(format!("{what} {state} {:?}", about.get(&"how".into())), || yes(bridge::event(what, about, world)))
            }

            fn text_of(host: &dyn LevelHost, state: BlockState) -> Option<String> {
                host.state_string(state).map(crate::without_arms)
            }

            #[mod_api::horizon_part]
            impl BlockPart for Says {
                /// The state it is put there in, as its own code gave it when its item was used (Block.getStateForPlacement: which way it faces).
                fn state_for_placement(&self, _: &dyn LevelHost, event: &mut StateForPlacementEvent<'_>) -> Option<Option<BlockState>> {
                    // Asked more than once for one block put down (whether it may go there, then as it goes): the answer holds until something else is used (placed_none).
                    let (at, state) = (*lock(&PLACED))?;
                    let there = event.context.pos;
                    (at == [there.x, there.y, there.z] && state.block() == event.state.block()).then_some(Some(state))
                }

                /// How it burns (getFireSpreadSpeed, getFlammability): as the mod said, or not at all; its template's own odds aren't its. Asked for each state once: hundreds of times a fire's tick.
                fn fire_odds(&self, host: &dyn LevelHost, event: &mut FireOddsEvent) -> Option<(i32, i32)> {
                    static KNOWN: Looked<Option<i32>> = Looked::new();
                    let state = text_of(host, event.state)?;
                    let odds = KNOWN.get(state.clone(), || number(bridge::event("block_burns", of_block(&state, [0; 3]), &mut |question: &[u16]| crate::read(host, question))))?;
                    Some((odds / 1000, odds % 1000))
                }

                /// Whether comparators read it (hasAnalogOutputSignal), and what they do (getAnalogOutputSignal).
                fn has_analog_output(&self, host: &dyn LevelHost, event: &mut HasAnalogOutputEvent) {
                    let Some(state) = (self.0 & COMPARED != 0).then(|| text_of(host, event.state)).flatten() else {
                        return;
                    };
                    if let Some(yes) = of_state("block_compared", &state, of_block(&state, [0; 3]), &mut |question: &[u16]| crate::read(host, question)) {
                        event.output = yes;
                    }
                }

                fn analog_output(&self, host: &dyn LevelHost, event: &mut AnalogOutputEvent) {
                    let Some(state) = (self.0 & COMPARED != 0).then(|| text_of(host, event.state)).flatten() else {
                        return;
                    };
                    let at = [event.pos.x, event.pos.y, event.pos.z];
                    if let Some(output) = number(bridge::event("block_output", of_block(&state, at), &mut reads(host, event.dimension))) {
                        event.output = output;
                    }
                }

                /// Whether redstone dust beside it turns to it (canConnectRedstone).
                fn should_redstone_wire_connect_to(&self, host: &dyn LevelHost, event: &mut ShouldRedstoneWireConnectToEvent) {
                    let Some(state) = (self.0 & CONNECTS != 0).then(|| text_of(host, event.state)).flatten() else {
                        return;
                    };
                    let mut about = of_block(&state, [event.pos.x, event.pos.y, event.pos.z]);
                    if let Some(direction) = event.direction {
                        about = with(about, "side", side(direction));
                    }
                    if let Some(yes) = yes(bridge::event("block_connects", about, &mut reads(host, event.dimension))) {
                        event.connected = yes;
                    }
                }

                /// Whether it gives a signal (isSignalSource), and which (getSignal, getDirectSignal: asked with the side of the one that reads it).
                fn is_signal_source(&self, host: &dyn LevelHost, event: &mut IsSignalSourceEvent) {
                    let Some(state) = (self.0 & SIGNALS != 0).then(|| text_of(host, event.state)).flatten() else {
                        return;
                    };
                    if let Some(yes) = of_state("block_powers", &state, of_block(&state, [0; 3]), &mut |question: &[u16]| crate::read(host, question)) {
                        event.source = yes;
                    }
                }

                fn block_signal(&self, host: &dyn LevelHost, event: &mut BlockSignalEvent) {
                    let Some(state) = (self.0 & SIGNALS != 0).then(|| text_of(host, event.state)).flatten() else {
                        return;
                    };
                    if of_state("block_powers", &state, of_block(&state, [0; 3]), &mut |question: &[u16]| crate::read(host, question)) != Some(true) {
                        return;
                    }
                    let about = with(of_block(&state, [event.pos.x, event.pos.y, event.pos.z]), "side", side(event.face.opposite()));
                    if let Some(signal) = number(bridge::event("block_signal", with(about, "direct", Tag::Byte(event.direct.into())), &mut reads(host, event.dimension))) {
                        event.signal = signal;
                    }
                }

                /// The stack one picks of it (getCloneItemStack).
                fn clone_item_stack(&self, host: &dyn Host, event: &mut CloneItemStackEvent<'_>) -> Option<ItemStack> {
                    if self.0 & CLONES == 0 {
                        return None;
                    }
                    let state = host.block_state_string(event.state).map(crate::without_arms)?;
                    let about = of_block(&state, [event.pos.x, event.pos.y, event.pos.z]);
                    let picked = bridge::event("block_clone", about, &mut looks(host, event.dimension.key().id()));
                    let Some(Tag::Compound(saved)) = get(&picked, "stack") else {
                        return None;
                    };
                    ItemStack::from_nbt(host, saved)
                }

                /// How well it resists an explosion where it is (getExplosionResistance).
                fn explosion_resistance(&self, host: &dyn LevelHost, event: &mut ExplosionResistanceEvent<'_>) -> Option<f32> {
                    if self.0 & RESISTS == 0 {
                        return None;
                    }
                    let state = text_of(host, event.state)?;
                    real(bridge::event("block_resists", of_block(&state, [event.pos.x, event.pos.y, event.pos.z]), &mut |question: &[u16]| crate::read(host, question)))
                }

                /// The light it gives where it is (getLightEmission: a tank's fluid's), for a block whose light is dynamic in the content.
                fn light_emission(&self, host: &dyn Host, event: &mut LightEmissionEvent) -> Option<u8> {
                    if self.0 & SHINES == 0 {
                        return None;
                    }
                    let state = host.block_state_string(event.state).map(crate::without_arms)?;
                    let about = of_block(&state, [event.pos.x, event.pos.y, event.pos.z]);
                    number(bridge::event("block_light", about, &mut looks(host, event.dimension.key().id()))).and_then(|light| light.clamp(0, 15).try_into().ok())
                }

                /// Whether what goes that way passes through it (isPathfindable), and what one who finds its way makes of it (getBlockPathType).
                fn is_pathfindable(&self, host: &dyn Host, event: &mut IsPathfindableEvent) {
                    let Some(state) = (self.0 & OPEN != 0).then(|| host.block_state_string(event.state).map(crate::without_arms)).flatten() else {
                        return;
                    };
                    let how = match event.kind {
                        PathComputationType::Land => "LAND",
                        PathComputationType::Water => "WATER",
                        PathComputationType::Air => "AIR",
                    };
                    let about = with(of_block(&state, [0; 3]), "how", text(how));
                    if let Some(yes) = of_state("block_open", &state, about, &mut |question: &[u16]| crate::asked(host, question)) {
                        event.pathfindable = yes;
                    }
                }

                fn block_path_type(&self, host: &dyn Host, event: &mut BlockPathTypeEvent) -> Option<PathType> {
                    if self.0 & PATHS == 0 {
                        return None;
                    }
                    let state = host.block_state_string(event.state).map(crate::without_arms)?;
                    let about = of_block(&state, [event.pos.x, event.pos.y, event.pos.z]);
                    let name = said(bridge::event("block_path", about, &mut looks(host, host.dimension())))?;
                    PATH_TYPES.iter().find(|t| t.0 == name).map(|t| t.1)
                }

                /// How a structure that is turned puts it (rotate), as it was found when the server started (turns).
                fn rotate(&self, _: &dyn WorldgenHost, event: &mut RotateEvent<'_>) {
                    let how = match event.rotation {
                        StructureRotation::Clockwise90 => 0,
                        StructureRotation::Clockwise180 => 1,
                        StructureRotation::Counterclockwise90 => 2,
                        _ => return,
                    };
                    if self.0 & TURNS != 0 {
                        if let Some(turned) = lock(&TURNED).iter().find(|t| t.0 == event.state).map(|t| t.1[how]) {
                            *event.rotated = turned;
                        }
                    }
                }
            }

            fn lock<T>(m: &Mutex<T>) -> MutexGuard<'_, T> {
                m.lock().unwrap_or_else(|e| e.into_inner())
            }

            /// The block a player's item is about to put somewhere, where and in which state.
            static PLACED: Mutex<Option<([i32; 3], BlockState)>> = Mutex::new(None);

            /// What flowed there, gone before it comes.
            static PARTED: Mutex<Option<(&str, [i32; 3], BlockState)>> = Mutex::new(None);

            /// Horizon asks a mod in which state its block goes, but not where a fluid flows (where one stands still, it does): what flows there goes first,
            /// which nobody is told of, the block coming at once.
            pub fn places(host: &mut dyn ServerHost, level: LevelRef, at: [i32; 3], state: &str) {
                *lock(&PLACED) = host.block_state_id(&crate::ours(state)).map(|state| (at, state));
                let Some(there) = level.block_state(&*host, at) else {
                    return;
                };
                // A fluid's block has its level alone, 0 where it is a source.
                let flows = host.block_state_string(there).is_some_and(|s| s.split_once("[level=").is_some_and(|(_, level)| level != "0]" && !level.contains(',')));
                if let (true, Some(air)) = (flows, host.block_state_id("minecraft:air")) {
                    if let Ok(true) = level.set_block(host, at, air, BlockUpdateFlags::KNOWN_SHAPE) {
                        *lock(&PARTED) = Some((host.dimension(), at, there));
                    }
                }
            }

            /// What was used is done with: what flowed where its block was to go is there again if none came.
            pub fn placed_none(host: &mut dyn ServerHost) {
                *lock(&PLACED) = None;
                let Some((dimension, at, flowed)) = lock(&PARTED).take() else {
                    return;
                };
                let Some(level) = host.level(dimension) else {
                    return;
                };
                if level.block_state(&*host, at).and_then(|s| host.block_state_string(s)).is_some_and(|s| s == "minecraft:air") {
                    if let Err(e) = level.set_block(host, at, flowed, BlockUpdateFlags::CLIENTS | BlockUpdateFlags::KNOWN_SHAPE) {
                        bridge::said(format!("what flowed at {at:?} couldn't be put back: {e:?}"));
                    }
                }
            }

            /// The mod's blocks that are turned their own way, as Horizon knows them; each of their states that is another once turned, by a quarter, a half and three quarters.
            static TURNING: Mutex<Vec<BlockKey>> = Mutex::new(Vec::new());
            static TURNED: Mutex<Vec<(BlockState, [BlockState; 3])>> = Mutex::new(Vec::new());

            /// A block's part is given it.
            pub fn declared(key: BlockKey, uses: u32) {
                if uses & TURNS != 0 {
                    lock(&TURNING).push(key);
                }
            }

            /// Where structures are placed nothing is asked of the mod's Java: how each state is turned is asked as the server starts.
            pub fn turns(host: &dyn Host) {
                let mut all = Vec::new();
                for key in lock(&TURNING).iter() {
                    for state in host.block_states().states_of(*key).iter().flat_map(|all| all.iter()) {
                        let Some(own) = host.block_state_string(state).filter(|s| s.contains('[')) else {
                            continue;
                        };
                        let theirs = crate::without_arms(own.clone());
                        // Those of one with arms are turned as it is without.
                        if theirs != own && !theirs.contains("facing") {
                            continue;
                        }
                        let turned = ["CLOCKWISE_90", "CLOCKWISE_180", "COUNTERCLOCKWISE_90"].map(|how| {
                            let about = with(of_block(&theirs, [0; 3]), "how", text(how));
                            let now = said(bridge::event("block_turned", about, &mut |question: &[u16]| crate::asked(host, question)));
                            now.and_then(|t| host.block_state_id(&crate::ours(&t))).unwrap_or(state)
                        });
                        if turned != [state; 3] {
                            all.push((state, turned));
                        }
                    }
                }
                *lock(&TURNED) = all;
            }

            /// The experience a block of the mod's gives broken (getExpDrop), what broke it told by its tool.
            pub fn gives(host: &dyn LevelHost, dimension: LevelDimension, state: BlockState, at: [i32; 3], tool: Option<Compound>) -> Option<u32> {
                let state = text_of(host, state).filter(|s| block_uses(s) & GIVES != 0)?;
                let about = with(of_block(&state, at), "stack", Tag::Compound(tool.unwrap_or_default()));
                number(bridge::event("block_experience", about, &mut reads(host, dimension))).and_then(|n| n.try_into().ok())
            }

            /// 1.21.1's path types that 26.3 has too, by their names.
            const PATH_TYPES: &[(&str, PathType)] = &[
                ("BLOCKED", PathType::Blocked),
                ("OPEN", PathType::Open),
                ("WALKABLE", PathType::Walkable),
                ("WALKABLE_DOOR", PathType::WalkableDoor),
                ("TRAPDOOR", PathType::Trapdoor),
                ("POWDER_SNOW", PathType::PowderSnow),
                ("FENCE", PathType::Fence),
                ("LAVA", PathType::Lava),
                ("WATER", PathType::Water),
                ("WATER_BORDER", PathType::WaterBorder),
                ("RAIL", PathType::Rail),
                ("UNPASSABLE_RAIL", PathType::UnpassableRail),
                ("DOOR_OPEN", PathType::DoorOpen),
                ("DOOR_WOOD_CLOSED", PathType::DoorWoodClosed),
                ("DOOR_IRON_CLOSED", PathType::DoorIronClosed),
                ("BREACH", PathType::Breach),
                ("LEAVES", PathType::Leaves),
                ("STICKY_HONEY", PathType::StickyHoney),
                ("COCOA", PathType::Cocoa),
                ("DAMAGE_CAUTIOUS", PathType::DamageCautious),
            ];

            /// The harms the mod's own have had and weren't told of yet (their class's onDamageTaken): whose, what of.
            static HARMED: Mutex<Vec<(u32, Compound)>> = Mutex::new(Vec::new());

            /// One of the mod's own was harmed: there nothing can be changed; it is told so as it is about to die of it (survives), or as the level's tick ends (healed).
            pub fn harmed(event: &LivingDamagePostEvent<'_>) {
                let Some(entity) = u32::try_from(event.entity).ok().filter(|_| event.kind.starts_with("{MOD}:")) else {
                    return;
                };
                let mut about = with(Compound::new(), "entity", Tag::Int(event.entity));
                crate::events::source(&mut about, event.source);
                let about = with(about, "original", Tag::Float(event.container.original().to_bits()));
                lock(&HARMED).push((entity, with(about, "amount", Tag::Float(event.container.health_damage().to_bits()))));
            }

            /// A harm is coming to one of the mod's own that live: by how much, as its class lets it through; whether it lets nothing.
            pub fn hurt(event: &mut LivingIncomingDamageEvent<'_>) -> bool {
                if !event.kind.starts_with("{MOD}:") {
                    return false;
                }
                let mut about = with(Compound::new(), "entity", Tag::Int(event.entity));
                crate::events::source(&mut about, event.source);
                let about = with(about, "amount", Tag::Float(event.container.new_damage().to_bits()));
                let Some(lets) = bridge::event("entity_hurt", about, &mut crate::events::kept).and_then(|out| match get(&Some(out), "real") {
                    Some(Tag::Float(bits)) => Some(f32::from_bits(*bits)),
                    _ => None,
                }) else {
                    return false;
                };
                if lets >= 0.0 && lets != event.container.new_damage() {
                    event.container.set_new_damage(lets);
                }
                lets < 0.0
            }

            /// One of the mod's own dies: what its class does then, its listeners told of it; None for another's. Whether it does die.
            pub fn dies(host: &mut dyn ServerHost, event: &LivingDeathEvent<'_>) -> Option<bool> {
                if !event.kind.starts_with("{MOD}:") {
                    return None;
                }
                let mut about = with(Compound::new(), "entity", Tag::Int(event.entity as i32));
                crate::events::source(&mut about, event.source);
                let level = host.entity(event.entity)?.level(&*host);
                let dimension = level.and_then(|l| l.dimension().id(&*host)).map(|d| d.to_string());
                yes(bridge::event("entity_dies", about, &mut |question: &[u16]| crate::answer(&mut *host, level, dimension.as_deref(), question, false)))
            }

            fn tell(host: &mut dyn ServerHost, entity: u32, about: Compound) -> Option<bool> {
                let level = host.entity(entity)?.level(&*host);
                let dimension = level.and_then(|l| l.dimension().id(&*host)).map(|d| d.to_string());
                yes(bridge::event("entity_harmed", about, &mut |question: &[u16]| crate::answer(&mut *host, level, dimension.as_deref(), question, false)))
            }

            /// One of the mod's own is about to die of a harm: not when its class gave it its health back once told of it (NeoForge tells it before the game looks).
            pub fn survives(host: &mut dyn ServerHost, event: &LivingDeathEvent<'_>) -> bool {
                let told = {
                    let mut all = lock(&HARMED);
                    all.iter().position(|h| h.0 == event.entity).map(|at| all.remove(at).1)
                };
                told.is_some_and(|about| tell(host, event.entity, about) == Some(true))
            }

            /// Those that didn't die of it are told so.
            pub fn healed(host: &mut dyn ServerHost) {
                let all = std::mem::take(&mut *lock(&HARMED));
                for (entity, about) in all {
                    tell(host, entity, about);
                }
            }

            /// Whom Horizon asked the breath of since the last look; and those whose eyes were in a fluid of the mod's one drowns in at that look.
            static BREATHS: Mutex<(Vec<u32>, BTreeSet<u32>)> = Mutex::new((Vec::new(), BTreeSet::new()));

            /// Whether an entity breathes where it is, as far as the mod's own fluids go: Horizon knows water alone, and its hook can't look at the world, which each tick's end
            /// does (`under`).
            pub fn breathes(entity: u32) -> bool {
                if types::DROWNS.is_empty() {
                    return true;
                }
                let mut breaths = lock(&BREATHS);
                breaths.0.push(entity);
                !breaths.1.contains(&entity)
            }

            /// Who, of those that breathe, has their eyes in one of them.
            pub fn under(host: &mut dyn ServerHost) {
                let asked = std::mem::take(&mut lock(&BREATHS).0);
                if !asked.is_empty() {
                    let under = asked.into_iter().filter(|&id| drowns(&mut *host, id) == Some(true)).collect();
                    lock(&BREATHS).1 = under;
                }
            }

            /// Eyes below its surface, by however little; then nobody breathes, fish and the dead no more than others, but one with the effects that let one, and a player who can't be
            /// hurt (observed in NeoForge's server: essais' explore Drown and Drown2).
            fn drowns(host: &mut dyn ServerHost, id: u32) -> Option<bool> {
                let entity = host.entity(id)?;
                let [x, y, z] = entity.eye_position(&*host)?;
                let at = [x.floor() as i32, y.floor() as i32, z.floor() as i32];
                let level = entity.level(&*host)?;
                static BLOCKS: OnceLock<Vec<BlockKey>> = OnceLock::new();
                let blocks = BLOCKS.get_or_init(|| types::DROWNS.iter().filter_map(|id| host.block_key(id)).collect());
                if !blocks.contains(&level.block(&*host, at)?) || y >= f64::from(at[1]) + f64::from(level.fluid_height(&*host, at)?) {
                    return Some(false);
                }
                let effects = host.living(entity).and_then(|l| l.effects(&*host)).unwrap_or_default();
                let helped = effects.iter().any(|e| ["minecraft:water_breathing", "minecraft:conduit_power"].contains(&e.id.id(&*host).as_str()));
                let safe = entity.uuid(&mut *host).and_then(|uuid| host.player(uuid)).and_then(|p| p.abilities(&*host)).is_some_and(|a| a.invulnerable);
                Some(!helped && !safe)
            }

            /// The stack one picks of an entity of the mod's own (IEntityExtension.getPickedResult), put in their hand as the game does in creative; false for one of another's.
            pub fn picked(host: &mut dyn ServerHost, player: u128, entity: i32) -> bool {
                let Some(it) = u32::try_from(entity).ok().and_then(|id| host.entity(id)).filter(|e| e.kind(&*host).is_some_and(|k| k.id(&*host).starts_with("{MOD}:"))) else {
                    return false;
                };
                let (level, dimension) = (it.level(&*host), host.dimension());
                let about = with(Compound::new(), "entity", Tag::Int(entity));
                let picked = bridge::event("entity_picked", about, &mut |question: &[u16]| crate::answer(&mut *host, level, Some(dimension), question, false));
                let Some(Tag::Compound(saved)) = get(&picked, "stack") else {
                    return false;
                };
                let (Some(stack), Some(player)) = (ItemStack::from_nbt(&*host, saved), host.player(player)) else {
                    return false;
                };
                if player.is_creative(&*host) == Some(true) {
                    let slot = player.selected_slot(&*host).unwrap_or(0) as u32;
                    if let Err(e) = player.set_inventory_slot(&mut *host, slot, Some(stack)) {
                        bridge::said(format!("what was picked couldn't be put in a hand: {e:?}"));
                    }
                }
                true
            }

            /// Whether an entity of the mod's stays though no player is near (Mob.removeWhenFarAway).
            pub fn stays(host: &dyn Host, kind: &str, entity: u32) -> bool {
                kind.starts_with("{MOD}:") && {
                    let about = with(with(Compound::new(), "entity", Tag::Int(entity as i32)), "far", Tag::Double(1e9f64.to_bits()));
                    yes(bridge::event("entity_goes", about, &mut looks(host, host.dimension()))) == Some(false)
                }
            }
            """;
}
