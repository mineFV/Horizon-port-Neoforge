package horizonneo;

/**
 * `blocks.rs` of the SDK package: what the game has the mod's blocks do, where their classes do it (types.rs, DOES): their ticks, what goes through them, falls on them, steps on them or is thrown
 * at them, how they are put, held and changed by their neighbours, how they grow. Asked of the mod's Java (HorizonSays, "block_..."): at once where a hook waits for the answer; what a hook only
 * tells, and gives no whole world for, at the end of the level's turn.
 */
final class BlocksRust {
    private BlocksRust() {}

    static final String FILE = "src/blocks.rs";

    /** For the mod `id`. */
    static String module(String id) {
        return TEMPLATE.replace("{MOD}", id);
    }

    private static final String TEMPLATE = """
            //! What the game has the mod's blocks do, where their classes do it (types.rs, DOES' bits): asked of the mod's Java (bridge.rs, event: HorizonSays).
            //! Written by horizon-port-neoforge.
            use std::collections::BTreeSet;
            use std::sync::{Mutex, MutexGuard};

            use mod_api::{
                AffectNeighborsAfterRemovalEvent, BlockAnimateTickEvent, BlockPart, BlockPos, BlockState, BlockStepOnEvent, CanSurviveEvent, ClientHost, Compound, Direction, EntityInsideEvent, EntityWrite, InsideEffect,
                FallOnEvent, Flow, InteractionResult, IsBonemealSuccessEvent, IsValidBonemealTargetEvent, LevelHost, LevelRandomHost, LevelRef, LevelSide, LevelTicksHost, LevelWriteHost,
                NeighborChangedEvent, OnDestroyedByPlayerEvent, OnPlaceEvent, PerformBonemealEvent, ProjectileImpactEvent, RandomTickEvent, ServerHost, SetPlacedByEvent, Tag, TickBlockEvent, UpdateShapeEvent,
                UseItemOnEvent, UseWithoutItemEvent,
            };

            use crate::says::{of_block, of_player, of_stack, real, said, text, with, yes};
            use crate::{bridge, entities, says, types};

            // DOES' bits.
            const USED: u32 = 1;
            const RANDOM: u32 = 1 << 1;
            const TICKS: u32 = 1 << 2;
            const INSIDE: u32 = 1 << 3;
            const FALLS: u32 = 1 << 4;
            const STEPS: u32 = 1 << 5;
            const PLACED: u32 = 1 << 6;
            const HEARS: u32 = 1 << 7;
            const SHAPED: u32 = 1 << 8;
            const BY: u32 = 1 << 9;
            const MEAL: u32 = 1 << 10;
            const TAKEN: u32 = 1 << 11;
            const LEFT: u32 = 1 << 12;
            const SHOT: u32 = 1 << 13;
            const ANIMATES: u32 = 1 << 14;
            const SURVIVES: u32 = 1 << 15;

            fn lock<T>(m: &Mutex<T>) -> MutexGuard<'_, T> {
                m.lock().unwrap_or_else(|e| e.into_inner())
            }

            /// The part of the mod's blocks whose class does something: what, whether it has a block entity, and whether that one ticks or has a menu of Horizon's, whose own part tells what is done to
            /// it (lib.rs, Machine).
            pub struct Does {
                uses: u32,
                kept: bool,
                machine: bool,
            }

            impl Does {
                pub fn of(block: &str, uses: u32) -> Self {
                    let kind = types::TYPES.iter().find(|t| t.1.contains(&block));
                    let machine = kind.is_some_and(|t| t.2.contains(&block)) || types::CONTAINERS.iter().any(|c| c.0 == block) || types::FILLERS.contains(&block);
                    Does { uses, kept: kind.is_some(), machine }
                }
            }

            /// What is to be done as the level's turn ends: which question, of which block, in which state, where; whether it must still be there.
            struct Later {
                dimension: String,
                what: &'static str,
                at: [i32; 3],
                state: String,
                there: bool,
                about: Compound,
            }

            static LATER: Mutex<Vec<Later>> = Mutex::new(Vec::new());
            /// What was gone through this turn, by whom: once for each place, however many steps of its way lead there.
            static WENT: Mutex<BTreeSet<(i32, [i32; 3])>> = Mutex::new(BTreeSet::new());

            fn place(pos: BlockPos) -> [i32; 3] {
                [pos.x, pos.y, pos.z]
            }

            fn text_of(host: &dyn LevelHost, state: BlockState) -> Option<String> {
                host.state_string(state).map(crate::without_arms)
            }

            fn later(host: &dyn LevelHost, dimension: &str, what: &'static str, at: [i32; 3], state: BlockState, there: bool, about: Compound) {
                if let Some(state) = text_of(host, state) {
                    lock(&LATER).push(Later { dimension: dimension.to_string(), what, at, state, there, about });
                }
            }

            /// The end of a level's turn: what was told of its blocks meanwhile.
            pub fn turn_ends(host: &mut dyn ServerHost, level: LevelRef) {
                let Some(dimension) = level.dimension().id(&*host).map(|d| d.to_string()) else {
                    return;
                };
                lock(&WENT).clear();
                steps(&*host, &dimension);
                // What one makes the next hear is done with it, or at the next turn.
                for _ in 0..8 {
                    let mine: Vec<Later> = {
                        let mut all = lock(&LATER);
                        let (mine, others) = std::mem::take(&mut *all).into_iter().partition(|l| l.dimension == dimension);
                        *all = others;
                        mine
                    };
                    if mine.is_empty() {
                        return;
                    }
                    for one in mine {
                        if one.there {
                            let now = level.block_state(&*host, one.at).and_then(|s| host.block_state_string(s)).map(crate::without_arms);
                            if now.as_deref() != Some(one.state.as_str()) {
                                continue;
                            }
                        }
                        let mut about = of_block(&one.state, one.at);
                        about.extend(one.about);
                        bridge::event(one.what, about, &mut |question: &[u16]| crate::answer(&mut *host, Some(level), Some(&dimension), question, false));
                    }
                }
            }

            /// Who stepped on what this turn: the level, their number, the block's state and its place. The game says no more than that then.
            static STEPPED: Mutex<Vec<(String, i32, BlockState, [i32; 3])>> = Mutex::new(Vec::new());

            /// A block is stepped on: of the mod's, or not, which the end of the level's turn tells.
            pub fn stepped(event: &BlockStepOnEvent<'_>) {
                if types::DOES.iter().any(|d| d.1 & STEPS != 0) && !ours(event.kind) {
                    lock(&STEPPED).push((event.dimension.to_string(), event.entity, event.state, event.position));
                }
            }

            fn steps(host: &dyn ServerHost, dimension: &str) {
                let mine: Vec<_> = {
                    let mut all = lock(&STEPPED);
                    let (mine, others) = std::mem::take(&mut *all).into_iter().partition(|s| s.0 == dimension);
                    *all = others;
                    mine
                };
                for (_, entity, state, at) in mine {
                    let Some(state) = host.block_state_string(state).map(crate::without_arms).filter(|s| uses(s) & STEPS != 0) else {
                        continue;
                    };
                    let about = with(Compound::new(), "entity", Tag::Int(entity));
                    lock(&LATER).push(Later { dimension: dimension.to_string(), what: "block_steps", at, state, there: true, about });
                }
            }

            /// Whether the game is to say what is hit by something thrown.
            pub fn is_shot_at() -> bool {
                types::DOES.iter().any(|d| d.1 & SHOT != 0)
            }

            /// Something thrown or shot is about to hit a block: the mod's is told once it has. One of the mod's own that flies tells it itself.
            pub fn shot(host: &dyn ServerHost, event: &ProjectileImpactEvent<'_>) {
                if event.cancelled || event.entity.is_some() || event.kind.starts_with("{MOD}:") {
                    return;
                }
                let state = host.level(event.dimension).and_then(|l| l.block_state(host, event.block)).and_then(|s| host.block_state_string(s)).map(crate::without_arms);
                let Some(state) = state.filter(|s| uses(s) & SHOT != 0) else {
                    return;
                };
                let mut about = with(Compound::new(), "entity", Tag::Int(event.projectile as i32));
                about = with(about, "side", Tag::Int(side_of(event.face)));
                for (key, v) in ["hx", "hy", "hz"].into_iter().zip(event.at) {
                    about = with(about, key, Tag::Double(v.to_bits()));
                }
                lock(&LATER).push(Later { dimension: event.dimension.to_string(), what: "block_shot", at: event.block, state, there: true, about });
            }

            pub fn side_of(face: [i32; 3]) -> i32 {
                [[0, -1, 0], [0, 1, 0], [0, 0, -1], [0, 0, 1], [-1, 0, 0], [1, 0, 0]].iter().position(|f| *f == face).unwrap_or(1) as i32
            }

            /// The client shows a block now and then (Block.animateTick: its smoke, its sparks).
            pub fn animated(host: &dyn ClientHost, event: &BlockAnimateTickEvent<'_>) {
                let animated = ANIMATED.get_or_init(|| types::DOES.iter().filter(|d| d.1 & ANIMATES != 0).filter_map(|d| host.block_key(d.0)).collect());
                if animated.contains(&event.state.block()) {
                    if let Some(state) = host.block_state_string(event.state).map(crate::without_arms) {
                        bridge::client_event("block_animates", of_block(&state, event.pos), &mut crate::draws::client(host));
                    }
                }
            }

            static ANIMATED: std::sync::OnceLock<Vec<mod_api::BlockKey>> = std::sync::OnceLock::new();

            fn uses(state: &str) -> u32 {
                let id = state.split('[').next().unwrap_or(state);
                types::DOES.iter().find(|d| d.0 == id).map_or(0, |d| d.1)
            }

            /// Whether one of that kind is moved by the mod's Java, which tells blocks of it itself.
            fn ours(kind: &str) -> bool {
                types::ENTITIES.iter().any(|e| e.1 && e.0 == kind)
            }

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

            #[mod_api::horizon_part]
            impl BlockPart for Does {
                /// Used with what a hand holds, then with none (BlockState.useItemOn, useWithoutItem).
                fn use_item_on(&self, host: &mut dyn ServerHost, event: &mut UseItemOnEvent<'_>) -> Option<InteractionResult> {
                    if self.uses & USED == 0 || self.machine {
                        return None;
                    }
                    crate::item_used(host, 0, event.click.player, event.click.hand, event.click.pos, Some(&event.click.hit))
                }

                fn use_without_item(&self, host: &mut dyn ServerHost, event: &mut UseWithoutItemEvent<'_>) -> Option<InteractionResult> {
                    if self.uses & USED == 0 || self.machine {
                        return None;
                    }
                    crate::item_used(host, 4, event.click.player, mod_api::Hand::Main, event.click.pos, Some(&event.click.hit))
                }

                fn random_tick(&self, host: &mut dyn LevelWriteHost, event: &mut RandomTickEvent) -> Flow {
                    if self.uses & RANDOM == 0 {
                        return Flow::Continue;
                    }
                    later(&*host, event.dimension.key().id(), "block_random", place(event.pos), event.state, true, Compound::new());
                    Flow::Cancel
                }

                fn tick_block(&self, host: &mut dyn LevelWriteHost, event: &mut TickBlockEvent) -> Flow {
                    if self.uses & TICKS == 0 {
                        return Flow::Continue;
                    }
                    later(&*host, event.dimension.key().id(), "block_ticked", place(event.pos), event.state, true, Compound::new());
                    Flow::Cancel
                }

                /// One is in it. What holds it back was said as its Java was last asked, the turn before: said again each turn it is there.
                fn entity_inside(&self, host: &mut dyn LevelRandomHost, event: &mut EntityInsideEvent<'_>) {
                    if self.uses & INSIDE == 0 || ours(event.kind) {
                        return;
                    }
                    if let Some(by) = entities::held_back(event.entity as u32) {
                        event.run_before(InsideEffect::Freeze, EntityWrite::StuckIn(by));
                    }
                    if host.is_client_side() || !lock(&WENT).insert((event.entity, place(event.pos))) {
                        return;
                    }
                    later(&*host, event.dimension, "block_inside", place(event.pos), event.state, true, with(Compound::new(), "entity", Tag::Int(event.entity)));
                }

                /// One fell on it: how much of the harm its class lets through (Block.fallOn).
                fn fall_on(&self, host: &mut dyn LevelRandomHost, event: &mut FallOnEvent<'_>) {
                    if self.uses & FALLS == 0 || ours(event.kind) {
                        return;
                    }
                    let Some(state) = text_of(&*host, event.state) else {
                        return;
                    };
                    let about = with(of_block(&state, place(event.pos)), "entity", Tag::Int(event.entity));
                    let about = with(about, "far", Tag::Float((event.distance as f32).to_bits()));
                    let told = bridge::event("block_falls", about, &mut crate::events::kept);
                    let far = match says::get(&told, "far") {
                        Some(Tag::Float(bits)) => f32::from_bits(*bits),
                        _ => return,
                    };
                    let part = real(told).unwrap_or(1.0);
                    if event.damage > 0.0 && (part != 1.0 || far != event.distance as f32) {
                        // As the game counts it: what is over three blocks, rounded up once it is lessened; of one who bears more or less, in the same proportion.
                        let over = event.distance as f32 - 3.0;
                        event.damage = if over.ceil() == event.damage { ((far - 3.0) * part).ceil() } else { (event.damage * part * far / event.distance as f32).ceil() }.max(0.0);
                    }
                }

                fn on_place(&self, host: &mut dyn LevelWriteHost, event: &mut OnPlaceEvent) -> Flow {
                    if self.uses & PLACED != 0 {
                        let old = text_of(&*host, event.old).unwrap_or_else(|| "minecraft:air".to_string());
                        let about = with(with(Compound::new(), "other", text(&old)), "moved", Tag::Byte(event.moved.into()));
                        later(&*host, event.dimension.key().id(), "block_placed", place(event.pos), event.state, false, about);
                    }
                    Flow::Continue
                }

                /// It is there no more, for a block without a block entity: the other's own part says so (bridge.rs, removed).
                fn affect_neighbors_after_removal(&self, host: &dyn LevelHost, event: &mut AffectNeighborsAfterRemovalEvent<'_>) {
                    if self.uses & LEFT != 0 && !self.kept {
                        let now = host.block_state(place(event.pos)).and_then(|s| text_of(host, s)).unwrap_or_else(|| "minecraft:air".to_string());
                        let about = with(with(Compound::new(), "other", text(&now)), "moved", Tag::Byte(event.moved.into()));
                        later(host, event.dimension.key().id(), "block_left", place(event.pos), event.state, false, about);
                    }
                }

                fn neighbor_changed(&self, host: &mut dyn LevelTicksHost, event: &mut NeighborChangedEvent) {
                    if self.uses & HEARS == 0 || self.kept {
                        return;
                    }
                    if let Some(block) = host.block_state_default(event.changed).and_then(|s| host.state_block(s).map(str::to_string)) {
                        let at = place(event.pos);
                        let from = crate::told_by(event.dimension, at).unwrap_or(at);
                        let about = with(with(with(Compound::new(), "ox", Tag::Int(from[0])), "oy", Tag::Int(from[1])), "oz", Tag::Int(from[2]));
                        later(&*host, event.dimension.key().id(), "block_hears", at, event.state, true, with(with(about, "block", text(&block)), "moved", Tag::Byte(event.moved.into())));
                    }
                }

                /// What it makes of a neighbour's new state (updateShape): another state of its own, or air, nothing left of it.
                fn update_shape(&self, host: &mut dyn LevelTicksHost, event: &mut UpdateShapeEvent) -> Option<BlockState> {
                    if self.uses & SHAPED == 0 || self.kept {
                        return None;
                    }
                    let (state, other) = (text_of(&*host, event.state)?, text_of(&*host, event.neighbour)?);
                    let about = with(with(of_block(&state, place(event.pos)), "side", side(event.direction)), "other", text(&other));
                    let from = place(event.neighbour_pos);
                    let about = with(with(with(about, "ox", Tag::Int(from[0])), "oy", Tag::Int(from[1])), "oz", Tag::Int(from[2]));
                    let made = said(bridge::event("block_shape", about, &mut says::reads(&*host, event.dimension)))?;
                    if made == state { None } else { host.block_state_id(&crate::ours(&made)) }
                }

                fn can_survive(&self, host: &dyn LevelHost, event: &mut CanSurviveEvent) -> Option<bool> {
                    if self.uses & SURVIVES == 0 {
                        return None;
                    }
                    let state = text_of(host, event.state)?;
                    yes(bridge::event("block_survives", of_block(&state, place(event.pos)), &mut says::reads(host, event.dimension)))
                }

                /// Put there by someone, from a stack: with a block entity that ticks, once that one is made (bridge.rs, placed).
                fn set_placed_by(&self, host: &mut dyn ServerHost, event: &mut SetPlacedByEvent<'_>) {
                    if self.uses & BY == 0 || self.kept {
                        return;
                    }
                    let Some(state) = host.block_state_string(event.state).map(crate::without_arms) else {
                        return;
                    };
                    let mut about = event.stack.and_then(|s| s.to_nbt(&*host)).map_or_else(Compound::new, of_stack);
                    about.extend(of_block(&state, event.pos));
                    if let Some(placer) = event.placer {
                        about = match crate::events::known(placer.id()) {
                            Some((uuid, name)) => of_player(about, uuid, &name),
                            None => with(about, "entity", Tag::Int(placer.id() as i32)),
                        };
                    }
                    let level = event.level;
                    let dimension = level.dimension().id(&*host).map(|d| d.to_string());
                    bridge::event("block_by", about, &mut |question: &[u16]| crate::answer(&mut *host, Some(level), dimension.as_deref(), question, false));
                }

                /// Bone meal: whether it takes any, whether it grows of it this time, and how.
                fn is_valid_bonemeal_target(&self, side: LevelSide<'_>, event: &mut IsValidBonemealTargetEvent) -> Option<bool> {
                    if self.uses & MEAL == 0 {
                        return None;
                    }
                    let host = match side {
                        LevelSide::Server(host) | LevelSide::Client(host) => host,
                    };
                    let state = text_of(host, event.state)?;
                    yes(bridge::event("block_meal", of_block(&state, place(event.pos)), &mut says::reads(host, event.dimension)))
                }

                fn is_bonemeal_success(&self, host: &mut dyn LevelRandomHost, event: &mut IsBonemealSuccessEvent) {
                    if self.uses & MEAL != 0 {
                        if let Some(state) = text_of(&*host, event.state) {
                            if let Some(works) = yes(bridge::event("block_meal_works", of_block(&state, place(event.pos)), &mut says::reads(&*host, event.dimension))) {
                                event.success = works;
                            }
                        }
                    }
                }

                fn perform_bonemeal(&self, host: &mut dyn LevelWriteHost, event: &mut PerformBonemealEvent) {
                    if self.uses & MEAL != 0 {
                        later(&*host, event.dimension.key().id(), "block_grows", place(event.pos), event.state, true, Compound::new());
                    }
                }

                /// A player is about to take it down (Block.playerWillDestroy); Horizon does.
                fn on_destroyed_by_player(&self, host: &mut dyn ServerHost, event: &mut OnDestroyedByPlayerEvent<'_>) -> Option<bool> {
                    if self.uses & TAKEN != 0 {
                        let state = host.block_state_string(event.state).map(crate::without_arms)?;
                        let name = host.player(event.player).and_then(|p| p.name(&*host)).unwrap_or_default();
                        let dimension = host.dimension();
                        let level = host.level(dimension);
                        bridge::event("block_taken", of_player(of_block(&state, event.pos), event.player, &name), &mut |question: &[u16]| {
                            crate::answer(&mut *host, level, Some(dimension), question, false)
                        });
                    }
                    None
                }
            }
            """;
}
