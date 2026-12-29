package horizonneo;

/**
 * `src/entities.rs` of an SDK package: what the mod's Java asks of Horizon's entities, players, rays and drops (game/'s HorizonEntities,
 * HorizonFacts, HorizonStack, HorizonWorld), answered through Horizon's API; `lib.rs`'s `answer` hands it the questions it knows.
 */
final class EntitiesRust {
    private EntitiesRust() {}

    static final String FILE = "src/entities.rs";

    /** Apart, for a constant's size (65535 bytes at most). */
    static String text(String mod) {
        return String.join("", ANSWERS, FACTS, RAYS).replace("{MOD}", mod);
    }

    private static final String ANSWERS = """
            //! What the mod's Java asks of the entities of Horizon's world (its HorizonEntities): who is there, what they are and do, what they
            //! wear, what harms them; of its players besides; what a ray meets, what a block drops. Numbers that aren't whole go as their bits.
            use crate::{bridge, types};
            use mod_api::{
                LeashHolder, LightLayer, ActiveEffect, ArrowPickup, AttachmentCodec, AttachmentType, AttributeDisplay, AttributeModifier, AttributeOperation, AttributeTooltip, BlockFace, BlockKey,
                BlockShapeKind, BlockState, ClientHost, ClipBlock, ClipFluid, Compound, EntityRef, EntityUuid, EquipmentSlot, ExplosionInteraction,
                ExplosionSettings, CriterionContext, CriterionTest, CriterionTestError, GameMode, GameRuleValue, Hand, Holder, Host, HostBlockStates, Identifier, ItemStack, LevelRef, MobCategory,
                MobRef, ModifierLifetime, PackType, PathType, PlayerRef, Registrar, Sentiment, ServerHost, SoundSource, StatType, SupportType,
                Tag, TeamColorSetting, TeamRef, TicketController, TicketOwner, ScoreHolder,
            };

            /// What the Java of one of the mod's own entities saves of itself (HorizonEntities.tick), saved with it in Horizon's world.
            pub static OWN_SAVED: AttachmentType<Compound> = AttachmentType {
                namespace: "{MOD}",
                name: "java_entity",
                default: Compound::new,
                codec: Some(AttachmentCodec { encode: |kept| Ok(kept.clone()), decode: |kept| Ok(kept.clone()) }),
                copy_on_death: false,
                sync: false,
            };

            /// NeoForge's attributes the mod's code names and Horizon hasn't (types.rs, ATTRIBUTES), as the package's own, on the game's player: what the mod's items add to one is summed and told as
            /// any other's.
            pub fn register_attributes(registrar: &mut dyn Registrar) {
                for &(name, own, base, least, most, reads) in types::ATTRIBUTES {
                    let mut tooltip = AttributeTooltip::default();
                    tooltip.display = match reads {
                        1 => AttributeDisplay::Percentage,
                        2 => AttributeDisplay::Boolean,
                        _ => AttributeDisplay::Ranged,
                    };
                    if let Err(e) = registrar.declare_attribute(own, base, least, most, true, Sentiment::Positive, tooltip) {
                        bridge::said(format!("the attribute {name} couldn't be declared: {e:?}"));
                    }
                }
                if !types::ATTRIBUTES.is_empty() {
                    let all = types::ATTRIBUTES.iter().map(|a| (format!("{MOD}:{}", a.1), None)).collect();
                    if let Err(e) = registrar.modify_entity_attributes("minecraft:player", all) {
                        bridge::said(format!("players couldn't be given NeoForge's attributes: {e:?}"));
                    }
                }
            }

            /// An attribute's name in Horizon's registry (`there`), or, of one named there, the mod's Java's.
            pub fn attribute(name: &str, there: bool) -> String {
                match types::ATTRIBUTES.iter().find(|a| if there { a.0 == name } else { name.strip_prefix("{MOD}:") == Some(a.1) }) {
                    Some(a) if there => format!("{MOD}:{}", a.1),
                    Some(a) => a.0.to_string(),
                    None => name.to_string(),
                }
            }

            fn own_attribute(host: &dyn Host, player: PlayerRef, name: &str) -> Option<f64> {
                types::ATTRIBUTES.iter().find(|a| a.0 == name)?;
                host.living(player.entity())?.attribute_value(host, &attribute(name, true))
            }

            /// Whether a player may fly by NeoForge's attribute alone (IPlayerExtension.mayFly), not as one who is in creative or looks on.
            pub fn by_attribute(host: &dyn Host, player: PlayerRef) -> bool {
                own_attribute(host, player, "neoforge:creative_flight").is_some_and(|value| value > 0.0) && !matches!(player.game_mode(host), None | Some(GameMode::Creative | GameMode::Spectator))
            }

            /// Those who had that attribute at their last tick, and whether they flew.
            static FLIERS: std::sync::Mutex<std::collections::BTreeMap<u128, bool>> = std::sync::Mutex::new(std::collections::BTreeMap::new());

            /// Horizon's players take off by their abilities alone, and fall unhurt by them: they are theirs for as long as they have the attribute. As observed of NeoForge's (essais' explore Flight):
            /// one who hasn't it any more flies no longer at the next tick; one who comes back from creative with it flies on.
            pub fn flies(host: &mut dyn ServerHost, player: PlayerRef) {
                let Some(value) = own_attribute(&*host, player, "neoforge:creative_flight") else {
                    return;
                };
                let (by, Some(mut now)) = (by_attribute(&*host, player), player.abilities(&*host)) else {
                    return;
                };
                let mut fliers = FLIERS.lock().unwrap_or_else(|e| e.into_inner());
                if value > 0.0 {
                    let flew = fliers.get(&player.uuid()).copied().unwrap_or(false);
                    if by && !now.may_fly {
                        now.may_fly = true;
                        now.flying |= flew;
                        player.set_abilities(&mut *host, now);
                    }
                    fliers.insert(player.uuid(), now.flying);
                } else if fliers.remove(&player.uuid()).is_some() && now.may_fly && !matches!(player.game_mode(&*host), Some(GameMode::Creative | GameMode::Spectator)) {
                    now.may_fly = false;
                    now.flying = false;
                    player.set_abilities(&mut *host, now);
                }
            }

            /// Those whose swimming NeoForge's attribute changes, in the water: by how much, and how far their own speed counts there; a client's own player beside its server's.
            static SWIMS: std::sync::Mutex<std::collections::BTreeMap<(bool, u32), [f32; 2]>> = std::sync::Mutex::new(std::collections::BTreeMap::new());

            pub fn swims(host: &dyn Host, player: PlayerRef, client: bool) {
                let Some(by) = own_attribute(host, player, "neoforge:swim_speed") else {
                    return;
                };
                let entity = player.entity();
                let mut swims = SWIMS.lock().unwrap_or_else(|e| e.into_inner());
                swims.remove(&(client, entity.id()));
                if by == 1.0 || !entity.fluid_heights(host).is_some_and(|all| all.iter().any(|f| f.0 == "minecraft:water")) {
                    return;
                }
                let mut counts = host.living(entity).and_then(|l| l.attribute_value(host, "minecraft:water_movement_efficiency")).unwrap_or(0.0) as f32;
                // A client says of nobody whether they stand on something: whether anything is just under its own player.
                let stands = entity.on_ground(host).or_else(|| {
                    let [[x0, y0, z0], [x1, _, z1]] = entity.bounding_box(host)?;
                    Some(!player.level(host)?.collision_boxes(host, [x0, y0 - 0.001, z0, x1, y0, z1])?.is_empty())
                });
                if stands != Some(true) {
                    counts *= 0.5;
                }
                if counts > 0.0 {
                    swims.insert((client, entity.id()), [by as f32, counts]);
                }
            }

            /// The speed of one of those that has their travel in the water go as many times as fast: it goes by 0.02 and that much of what their speed is above it (horizon-world's
            /// living_fluid.rs, travel_in_water), which NeoForge multiplies whole.
            pub fn swum(entity: u32, client: bool, speed: f32) -> f32 {
                match SWIMS.lock().unwrap_or_else(|e| e.into_inner()).get(&(client, entity)) {
                    Some([by, counts]) => 0.02 + (by * (0.02 + (speed - 0.02) * counts) - 0.02) / counts,
                    None => speed,
                }
            }

            /// A question's answer: a text, or none for what isn't asked here (Err) and what can't be told (Ok(None)).
            type Told = Result<Option<String>, ()>;

            /// An entity by what the Java names it by: Horizon's number, "p" and a player's UUID, "u" and any's UUID.
            fn named(host: &dyn ServerHost, key: &str) -> Option<EntityRef> {
                let uuid = |text: &str| u128::from_str_radix(&text.replace('-', ""), 16).ok();
                match key.split_at_checked(1)? {
                    ("p", rest) => Some(host.player(uuid(rest)?)?.entity()),
                    ("u", rest) => host.entity_by_uuid(EntityUuid(uuid(rest)?)),
                    _ => host.entity(key.parse().ok()?),
                }
            }

            fn player(host: &dyn ServerHost, key: &str) -> Option<PlayerRef> {
                host.player(u128::from_str_radix(&key.strip_prefix('p')?.replace('-', ""), 16).ok()?)
            }

            pub fn slot(name: &str) -> Option<EquipmentSlot> {
                Some(match name {
                    "mainhand" => EquipmentSlot::MainHand,
                    "offhand" => EquipmentSlot::OffHand,
                    "feet" => EquipmentSlot::Feet,
                    "legs" => EquipmentSlot::Legs,
                    "chest" => EquipmentSlot::Chest,
                    "head" => EquipmentSlot::Head,
                    "body" => EquipmentSlot::Body,
                    "saddle" => EquipmentSlot::Saddle,
                    _ => return None,
                })
            }

            fn hand(name: &str) -> Hand {
                if name == "off_hand" { Hand::Off } else { Hand::Main }
            }

            fn real(text: &str) -> Option<f64> {
                text.parse().ok()
            }

            fn small(bits: &str) -> Option<f32> {
                Some(f32::from_bits(bits.parse::<i32>().ok()? as u32))
            }

            fn bits(value: f64) -> i64 {
                value.to_bits() as i64
            }

            /// A stack the Java names by its text ("-": nothing).
            fn stack(host: &dyn ServerHost, text: &str) -> Option<Option<ItemStack>> {
                if text == "-" { Some(None) } else { host.item_from_snbt(text).map(Some) }
            }

            /// A stack handed to the Java as a tag (bridge.rs, hand), Horizon's own form of a saved one; nothing: an empty compound.
            fn hand_stack(host: &dyn ServerHost, stack: Option<ItemStack>) -> Option<String> {
                bridge::hand(Tag::Compound(stack.and_then(|s| s.to_nbt(host)).unwrap_or_default()));
                Some("tag".to_string())
            }

            fn statistic(kind: &str) -> Option<StatType> {
                Some(match kind {
                    "mined" => StatType::Mined,
                    "crafted" => StatType::Crafted,
                    "used" => StatType::Used,
                    "broken" => StatType::Broken,
                    "picked_up" => StatType::PickedUp,
                    "dropped" => StatType::Dropped,
                    "killed" => StatType::Killed,
                    "killed_by" => StatType::KilledBy,
                    "custom" => StatType::Custom,
                    _ => return None,
                })
            }

            /// A question's answer, if it is one of these (Err: another's). `level`: the one the mod's block entities are in.
            pub fn answer(host: &mut dyn ServerHost, level: Option<LevelRef>, question: &str) -> Told {
                let (what, rest) = question.split_once(' ').unwrap_or((question, ""));
                // Those with a stack's text last, which has spaces of its own.
                let texts = |n: usize| -> Vec<&str> { rest.splitn(n, ' ').collect() };
                let done = match what {
                    "equip" => match texts(3).as_slice() {
                        [who, worn, item] => equip(host, who, worn, item),
                        _ => None,
                    },
                    "setslot" => match texts(3).as_slice() {
                        [who, n, item] => set_slot(host, who, n, item),
                        _ => None,
                    },
                    // The conditions of a player's open criteria of a trigger, a line each; those of these conditions passed; those an item passes.
                    "criteria" => match texts(2).as_slice() {
                        [who, trigger] => {
                            let all = std::sync::Arc::new(Test::Told(std::sync::Mutex::new(Vec::new())));
                            fires(host, who, trigger, all.clone()).map(|_| match &*all {
                                Test::Told(all) => all.lock().unwrap_or_else(|e| e.into_inner()).join("\\n"),
                                _ => String::new(),
                            })
                        }
                        _ => None,
                    },
                    "grant" => match texts(3).as_slice() {
                        [who, trigger, all] => fires(host, who, trigger, std::sync::Arc::new(Test::These(all.split('\\n').map(str::to_string).collect()))).map(|done| done.to_string()),
                        _ => None,
                    },
                    "grantitem" => match texts(4).as_slice() {
                        [who, trigger, key, item] => stack(&*host, item).flatten().and_then(|item| fires(host, who, trigger, std::sync::Arc::new(Test::Item(key.to_string(), item)))).map(|done| done.to_string()),
                        _ => None,
                    },
                    "setitem" => match texts(2).as_slice() {
                        [which, item] => set_item(host, which, item),
                        _ => None,
                    },
                    "additem" => match texts(9).as_slice() {
                        [x, y, z, dx, dy, dz, delay, target, item] => add_item(host, level, [x, y, z], [dx, dy, dz], delay, target, item),
                        _ => None,
                    },
                    "loot" => match texts(6).as_slice() {
                        [table, x, y, z, whom, tool] => loot(host, level, table, [x, y, z], whom, tool),
                        _ => None,
                    },
                    "drops" => match texts(5).as_slice() {
                        [x, y, z, breaker, tool] => drops(host, level, [x, y, z], breaker, tool),
                        _ => None,
                    },
                    // One without a word more has none, not an empty one.
                    _ => return plain(host, level, what, &rest.split(' ').filter(|_| !rest.is_empty()).collect::<Vec<_>>()),
                };
                Ok(done)
            }

            fn equip(host: &mut dyn ServerHost, who: &str, worn: &str, item: &str) -> Option<String> {
                let living = host.living(named(host, who)?)?;
                let item = stack(host, item)?;
                Some(living.set_equipment(&mut *host, slot(worn)?, item).ok()?.to_string())
            }

            fn set_slot(host: &mut dyn ServerHost, who: &str, n: &str, item: &str) -> Option<String> {
                let who = player(host, who)?;
                let item = stack(host, item)?;
                Some(who.set_inventory_slot(&mut *host, n.parse().ok()?, item).is_ok().to_string())
            }

            /// An item's stack on the ground changed; nothing left of it, it goes.
            fn set_item(host: &mut dyn ServerHost, which: &str, item: &str) -> Option<String> {
                let entity = named(host, which)?;
                let there = host.item_entity(entity)?;
                Some(match stack(host, item)? {
                    None => entity.discard(&mut *host),
                    Some(item) => there.set_stack(&mut *host, item).ok()?,
                }.to_string())
            }

            fn add_item(host: &mut dyn ServerHost, level: Option<LevelRef>, at: [&str; 3], motion: [&str; 3], delay: &str, target: &str, item: &str) -> Option<String> {
                let [x, y, z] = at;
                let motion = [real(motion[0])?, real(motion[1])?, real(motion[2])?];
                let item = stack(host, item)??;
                let delay = delay.parse::<i32>().ok()?.max(0) as u32;
                let Some(made) = level?.spawn_item_with_motion(&mut *host, real(x)?, real(y)?, real(z)?, item, motion, delay).ok()? else {
                    return Some("-".to_string());
                };
                if target != "-" {
                    let target = u128::from_str_radix(&target.replace('-', ""), 16).ok()?;
                    host.item_entity(made)?.set_target(&mut *host, Some(target));
                }
                Some(made.id().to_string())
            }

            /// What the block there drops, its stacks handed as a list.
            fn drops(host: &mut dyn ServerHost, level: Option<LevelRef>, at: [&str; 3], breaker: &str, tool: &str) -> Option<String> {
                let pos = [at[0].parse().ok()?, at[1].parse().ok()?, at[2].parse().ok()?];
                let breaker = if breaker == "-" { None } else { named(host, breaker) };
                let tool = stack(host, tool)?;
                let dropped = level?.block_drops(&mut *host, pos, tool.as_ref(), breaker).ok()??;
                bridge::hand(Tag::List(dropped.iter().filter_map(|s| s.to_nbt(&*host)).map(Tag::Compound).collect()));
                Some("tag".to_string())
            }

            /// The controllers the mod's chunk tickets are held under (HorizonTickets): each's id in the mod's Java, whether it validates them.
            static CONTROLLERS: std::sync::OnceLock<Vec<(String, bool, TicketController)>> = std::sync::OnceLock::new();
            /// The one of those kept for some ticks alone (HorizonTickets.REGION).
            const REGION: &str = "horizon_region";
            /// Whose tickets the mod hasn't validated yet, by level and controller: a machine whose chunk isn't there yet. A level not looked at yet has none here.
            static UNSEEN: std::sync::Mutex<std::collections::BTreeMap<(String, String), Vec<TicketOwner>>> = std::sync::Mutex::new(std::collections::BTreeMap::new());

            pub fn register_tickets(registrar: &mut dyn Registrar) {
                let mut own = bridge::ticket_controllers();
                own.push((REGION.to_string(), false));
                let own = own.into_iter().map(|(id, validates)| {
                    let controller = registrar.register_ticket_controller(&id, validates);
                    (id, validates, controller)
                });
                let _ = CONTROLLERS.set(own.collect());
            }

            fn controller_of(id: &str) -> Option<TicketController> {
                CONTROLLERS.get()?.iter().find(|c| c.0 == id).map(|c| c.2)
            }

            /// "b1,2,3", a block; "e" and a UUID, an entity.
            fn owner_of(text: &str) -> Option<TicketOwner> {
                if let Some(at) = text.strip_prefix('b') {
                    let mut at = at.split(',').map(|n| n.parse::<i32>());
                    return Some(TicketOwner::Block([at.next()?.ok()?, at.next()?.ok()?, at.next()?.ok()?]));
                }
                u128::from_str_radix(&text.strip_prefix('e')?.replace('-', ""), 16).ok().map(TicketOwner::Entity)
            }

            fn owner_text(owner: &TicketOwner) -> String {
                match owner {
                    TicketOwner::Block(at) => format!("b{},{},{}", at[0], at[1], at[2]),
                    TicketOwner::Entity(id) => {
                        let id = format!("{id:032x}");
                        format!("e{}-{}-{}-{}-{}", &id[..8], &id[8..12], &id[12..16], &id[16..20], &id[20..])
                    }
                }
            }

            fn force(host: &mut dyn ServerHost, level: Option<LevelRef>, controller: &str, owner: &str, at: [&str; 2], add: bool, ticking: bool) -> Option<bool> {
                let (controller, owner) = (controller_of(controller)?, owner_of(owner)?);
                let chunk = level?.chunk_ref(&*host, [at[0].parse().ok()?, at[1].parse().ok()?])?;
                Some(chunk.set_mod_forced(host, controller, owner, add, ticking))
            }

            fn release(host: &mut dyn ServerHost, level: LevelRef, controller: TicketController, whose: impl Fn(&TicketOwner) -> bool) {
                for (held, at, ticking) in level.mod_forced_chunks(&*host, controller).unwrap_or_default() {
                    if whose(&held) && let Some(chunk) = level.chunk_ref(&*host, at) {
                        chunk.set_mod_forced(host, controller, held, false, ticking);
                    }
                }
            }

            /// The tickets a level has loaded that the mod is to validate now: NeoForge asks it before the level's first tick, each owner's chunk loaded as
            /// it is looked at; here each owner's as its chunk is there, before it ticks. Those kept for some ticks alone when the world was last closed go.
            pub fn unseen_tickets(host: &mut dyn ServerHost, level: LevelRef, dimension: &str) -> Vec<(&'static str, String)> {
                let mut out = Vec::new();
                for (id, validates, controller) in CONTROLLERS.get().into_iter().flatten() {
                    let key = (dimension.to_string(), id.clone());
                    let known = UNSEEN.lock().unwrap_or_else(|e| e.into_inner()).get(&key).cloned();
                    let owners = match known {
                        Some(owners) if owners.is_empty() => continue,
                        Some(owners) => owners,
                        None if id == REGION => {
                            release(host, level, *controller, |_| true);
                            Vec::new()
                        }
                        None if !validates => Vec::new(),
                        None => {
                            let mut owners: Vec<TicketOwner> = Vec::new();
                            for (owner, _, _) in level.mod_forced_chunks(&*host, *controller).unwrap_or_default() {
                                if !owners.contains(&owner) {
                                    owners.push(owner);
                                }
                            }
                            owners
                        }
                    };
                    let (now, later): (Vec<_>, Vec<_>) = owners.into_iter().partition(|owner| match owner {
                        TicketOwner::Block(at) => level.chunk_ref(&*host, [at[0] >> 4, at[2] >> 4]).is_some_and(|c| c.loaded(&*host)),
                        TicketOwner::Entity(_) => true,
                    });
                    UNSEEN.lock().unwrap_or_else(|e| e.into_inner()).insert(key, later);
                    if now.is_empty() {
                        continue;
                    }
                    let mut tickets = String::new();
                    for (owner, at, ticking) in level.mod_forced_chunks(&*host, *controller).unwrap_or_default() {
                        if now.contains(&owner) {
                            tickets.push_str(&format!("{} {} {} {}\\n", owner_text(&owner), at[0], at[1], ticking));
                        }
                    }
                    out.push((id.as_str(), tickets));
                }
                out
            }

            /// The server has stopped: the next one's levels are looked at again.
            pub fn tickets_gone() {
                UNSEEN.lock().unwrap_or_else(|e| e.into_inner()).clear();
            }

            /// Why a command of the mod's failed, told who ran it: a player in their chat, else the server's log.
            pub fn command_fails(host: &mut dyn ServerHost, json: &str) {
                let Ok(Some(text)) = host.text_from_json(json) else {
                    return;
                };
                match host.players().acting_player() {
                    Some(player) => {
                        let _ = player.tell(host, text);
                    }
                    None => bridge::said(format!("a command failed: {json}")),
                }
            }

            /// A block's position in a question.
            fn place(x: &str, y: &str, z: &str) -> Option<[i32; 3]> {
                Some([x.parse().ok()?, y.parse().ok()?, z.parse().ok()?])
            }

            /// How many ticks a second the world goes by (/tick rate), its bits.
            pub static TICK_RATE: std::sync::atomic::AtomicU32 = std::sync::atomic::AtomicU32::new(0x41A0_0000);

            /// Whether the mod's Java begins an item's use now (its own say: living_entity_use_item_start).
            pub static USING: std::sync::atomic::AtomicBool = std::sync::atomic::AtomicBool::new(false);

            /// The players whose main hand is the left one, as their clients said (client_information_updated).
            static LEFT_HANDED: std::sync::Mutex<Vec<u128>> = std::sync::Mutex::new(Vec::new());

            pub fn main_hand(player: u128, left: bool) {
                let mut all = LEFT_HANDED.lock().unwrap_or_else(|e| e.into_inner());
                all.retain(|p| *p != player);
                if left {
                    all.push(player);
                }
            }

            /// How a player's open criteria of a trigger are tested: told, none passing; those of these conditions; or those an item passes, under that key of theirs.
            enum Test {
                Told(std::sync::Mutex<Vec<String>>),
                These(Vec<String>),
                Item(String, ItemStack),
            }

            impl CriterionTest for Test {
                fn test(&self, open: &dyn CriterionContext) -> Result<bool, CriterionTestError> {
                    Ok(match self {
                        Test::Told(all) => {
                            all.lock().unwrap_or_else(|e| e.into_inner()).push(open.conditions_json());
                            false
                        }
                        Test::These(all) => all.contains(&open.conditions_json()),
                        Test::Item(key, stack) => open.item(key, stack),
                    })
                }
            }

            /// Fires a trigger for a player: false when they can't be reached.
            fn fires(host: &mut dyn ServerHost, who: &str, trigger: &str, test: std::sync::Arc<Test>) -> Option<bool> {
                let trigger = Identifier::parse(trigger).ok()?;
                Some(player(&mut *host, who)?.trigger_criterion(host, &trigger, test).is_ok())
            }

            fn plain(host: &mut dyn ServerHost, level: Option<LevelRef>, what: &str, words: &[&str]) -> Told {
                Ok(match (what, words) {
                    ("mainarm", [key]) => player(host, key).map(|p| {
                        let left = LEFT_HANDED.lock().unwrap_or_else(|e| e.into_inner()).contains(&p.uuid());
                        if left { "left" } else { "right" }.to_string()
                    }),
                    ("lefthanded", [key]) => named(host, key).map(|e| (host.mob(e).and_then(|m| m.left_handed(&*host)) == Some(true)).to_string()),
                    ("highestfluid", [key]) => named(host, key).map(|e| e.fluid_heights(&*host).and_then(|all| all.into_iter().next()).map_or("-".to_string(), |(id, _)| id)),
                    ("advancement", [id]) => Some(Identifier::parse(id).ok().and_then(|id| host.advancement(&id)).is_some().to_string()),
                    ("advancementdone", [key, id]) => player(host, key).and_then(|p| {
                        let line = format!("execute if entity @a[name={},advancements={{{id}=true}}]", p.name(&*host)?);
                        Some(host.commands().run_command_with_output(&line).success.to_string())
                    }),
                    ("commandsays", json) => Some(host.text_from_json(&json.join(" ")).ok().flatten().is_some_and(|text| host.commands().feedback(text).is_ok()).to_string()),
                    ("commandfails", json) => {
                        command_fails(host, &json.join(" "));
                        Some("true".to_string())
                    }
                    ("forcechunk", [controller, owner, x, z, add, ticking]) => force(host, level, controller, owner, [x, z], *add == "true", *ticking == "true").map(|changed| changed.to_string()),
                    ("releasechunks", [controller, owner]) => controller_of(controller).zip(owner_of(owner)).zip(level).map(|((controller, owner), level)| {
                        release(host, level, controller, |held| *held == owner);
                        "true".to_string()
                    }),
                    ("haslevel", [id]) => Some(host.level(id).is_some().to_string()),
                    ("seed", []) => level.and_then(|l| l.seed(&*host)).map(|s| s.to_string()),
                    ("blockupdated", [x, y, z]) => level.zip(place(x, y, z)).map(|(l, at)| l.send_block_updated(&mut *host, at).to_string()),
                    ("ticksblocks", [x, y, z]) => level.zip(place(x, y, z)).map(|(l, at)| (l.should_tick_blocks_at(&*host, at) == Some(true)).to_string()),
                    ("setweather", [clear, weather, rains, thunders]) => {
                        let ticks = |t: &str| t.parse::<i32>().unwrap_or(0);
                        level.map(|l| l.set_weather(&mut *host, ticks(clear), ticks(weather), *rains == "true", *thunders == "true").to_string())
                    }
                    ("flow", [x, y, z]) => level.zip(place(x, y, z)).map(|(l, at)| l.fluid_tick(&mut *host, at).to_string()),
                    ("teleportlevel", [key, to, x, y, z, yaw, pitch]) => named(host, key).and_then(|e| {
                        let turned = [yaw.parse().ok()?, pitch.parse().ok()?];
                        Some(e.teleport_to_level(&mut *host, to, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?], Some(turned)).to_string())
                    }),
                    ("setname", [key, name @ ..]) => named(host, key).map(|e| {
                        let name = if name.is_empty() { None } else { host.text_from_json(&name.join(" ")).ok().flatten() };
                        e.set_custom_name(&mut *host, name).unwrap_or(false).to_string()
                    }),
                    ("showname", [key, shown]) => named(host, key).map(|e| e.set_custom_name_visible(&mut *host, *shown == "true").to_string()),
                    ("glidingticks", [key]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| l.gliding_ticks(&*host)).map(|t| t.to_string()),
                    ("permission", [key]) => player(host, key).and_then(|p| p.permission_level(&*host)).map(|l| l.to_string()),
                    ("awardrecipes", [key, ids @ ..]) => player(host, key).and_then(|p| p.award_recipes(&mut *host, ids)).map(|n| n.to_string()),
                    ("sendparticles", [x, y, z, count, dx, dy, dz, speed, kind @ ..]) => {
                        let number = |t: &str| t.parse::<f64>().ok();
                        let mut sent = || {
                            let options = crate::draws::particle(kind)?;
                            let (at, spread) = ([number(x)?, number(y)?, number(z)?], [number(dx)?, number(dy)?, number(dz)?]);
                            Some(level?.send_particles(&mut *host, &options, None, at, spread, number(speed)?, count.parse().ok()?))
                        };
                        Some(sent().unwrap_or(false).to_string())
                    }
                    // ---- who is there
                    ("entity", [key]) => Some(named(host, key).and_then(|e| facts(host, e)).unwrap_or_else(|| "-".to_string())),
                    ("entitymore", [key]) => Some(named(host, key).and_then(|e| more(host, e)).unwrap_or_else(|| "-".to_string())),
                    ("entityname", [key]) => Some(named(host, key).and_then(|e| name(host, e)).unwrap_or_else(|| "-".to_string())),
                    ("entitiesin", [x0, y0, z0, x1, y1, z1]) => entities_in(host, level, [x0, y0, z0], [x1, y1, z1]),
                    ("online", _) => {
                        let all = host.players().server_players();
                        Some(lines(host, all.into_iter().map(|p| p.entity()).collect()))
                    }
                    ("tickrate", []) => Some(f32::from_bits(TICK_RATE.load(std::sync::atomic::Ordering::Relaxed)).to_string()),
                    ("players", _) => level.and_then(|l| l.online_players(&*host)).map(|all| lines(host, all.into_iter().map(|p| p.entity()).collect())),
                    ("entitytype", [id]) => entity_type(host, level, id),
                    ("riders", [key]) => named(host, key).and_then(|e| e.passengers(&*host)).map(|all| lines(host, all)),
                    ("rider", [key]) => named(host, key).map(|e| {
                        let one = e.controlling_passenger(&*host).map(|l| l.entity());
                        lines(host, one.into_iter().collect())
                    }),
                    ("ridden", [key]) => named(host, key).map(|e| {
                        let one = e.vehicle(&*host);
                        lines(host, one.into_iter().collect())
                    }),
                    ("owner", [key]) => named(host, key).map(|e| owner(host, e).and_then(|o| facts(host, o)).unwrap_or_else(|| "-".to_string())),
                    ("target", [key]) => named(host, key).map(|e| {
                        let after = host.mob(e).and_then(|m| m.target(&*host)).map(|l| l.entity());
                        after.and_then(|a| facts(host, a)).unwrap_or_else(|| "-".to_string())
                    }),
                    // ---- what one does, or is made to
                    ("teleport", [key, x, y, z, turn @ ..]) => moved(host, key, [x, y, z], turn),
                    ("turn", [key, yaw, pitch]) => named(host, key).and_then(|e| Some(e.set_rotation(&mut *host, yaw.parse().ok()?, pitch.parse().ok()?).to_string())),
                    ("motion", [key, x, y, z]) => motion(host, key, [x, y, z]),
                    ("fire", [key, ticks]) => named(host, key).and_then(|e| Some(e.set_remaining_fire_ticks(&mut *host, ticks.parse().ok()?).to_string())),
                    ("air", [key, air]) => named(host, key).and_then(|e| Some(set_air(host, e, key.starts_with('p'), air.parse().ok()?).to_string())),
                    ("resetfall", [key]) => named(host, key).map(|e| e.reset_fall_distance(&mut *host).to_string()),
                    // One of the mod's own that lives: its Java moves it and is heard for it, its body here doing nothing by itself.
                    ("puppet", [key]) => mob(host, key).map(|m| {
                        m.entity().set_no_gravity(&mut *host, true);
                        m.entity().set_silent(&mut *host, true);
                        m.set_no_ai(&mut *host, true).to_string()
                    }),
                    // How wide and high it is now, and where its eyes are: asked back as its body's size (`size`).
                    ("size", [key, wide, high, eyes]) => named(host, key).and_then(|e| {
                        sized(e.id(), Some([wide.parse().ok()?, high.parse().ok()?, eyes.parse().ok()?]));
                        Some(e.refresh_dimensions(&mut *host).to_string())
                    }),
                    ("setbaby", [key, young]) => mob(host, key).map(|m| m.set_baby(&mut *host, *young == "true").to_string()),
                    // What holds one of Horizon's (makeStuckInBlock): of use where a block of the mod's is asked of what is in it (`held`).
                    ("stuck", [key, x, y, z]) => named(host, key).and_then(|e| {
                        let much = [real(x)?, real(y)?, real(z)?];
                        STUCK.lock().unwrap_or_else(|e| e.into_inner()).insert(e.id(), (much, TICKS.load(std::sync::atomic::Ordering::Relaxed)));
                        Some("true".to_string())
                    }),
                    // ---- who struck whom, and when, by the count of its own ticks
                    ("attacker", [key]) => named(host, key).map(|e| {
                        let by = host.living(e).and_then(|l| l.last_attacker(&*host));
                        by.and_then(|by| facts(host, by)).unwrap_or_else(|| "-".to_string())
                    }),
                    ("attacked", [key]) => named(host, key).map(|e| {
                        let ago = STRUCK.lock().unwrap_or_else(|e| e.into_inner()).get(&e.id()).map(|at| TICKS.load(std::sync::atomic::Ordering::Relaxed) - at);
                        ago.zip(e.tick_count(&*host)).map_or(0, |(ago, now)| now - ago).to_string()
                    }),
                    ("credit", [key]) => named(host, key).map(|e| {
                        let by = host.living(e).and_then(|l| l.kill_credit(&*host));
                        by.and_then(|by| facts(host, by)).unwrap_or_else(|| "-".to_string())
                    }),
                    ("struck", [key]) => named(host, key).map(|e| {
                        let whom = host.living(e).and_then(|l| l.last_hurt_mob(&*host)).map(|(whom, _)| whom);
                        whom.and_then(|whom| facts(host, whom)).unwrap_or_else(|| "-".to_string())
                    }),
                    ("struckat", [key]) => named(host, key).map(|e| host.living(e).and_then(|l| l.last_hurt_mob(&*host)).map_or(0, |(_, at)| at).to_string()),
                    // Horizon says no more of two's teams than whether one may harm the other; and nothing of a mob of its own that panics.
                    ("allied", [key, other]) => named(host, key).zip(named(host, other)).map(|(e, other)| (e.entities_team_damage_allowed(&*host, other) == Some(false)).to_string()),
                    ("panics", [_]) => Some("false".to_string()),
                    ("leashed", [key]) => named(host, key).map(|e| e.leash_holder(&*host).is_some_and(|by| !matches!(by, LeashHolder::Unleashed)).to_string()),
                    // ---- the light there, the sky's and the blocks'; a block's cracks, by who breaks it
                    ("lights", [x, y, z]) => level.zip(place(x, y, z)).map(|(l, at)| {
                        let light = |of| l.brightness(&*host, of, at);
                        light(LightLayer::Sky).zip(light(LightLayer::Block)).map_or("-".to_string(), |(sky, blocks)| format!("{sky} {blocks}"))
                    }),
                    ("cracks", [who, x, y, z, how]) => level.zip(place(x, y, z)).and_then(|(l, at)| Some(l.set_break_progress(&mut *host, who.parse().ok()?, at, how.parse().ok()?).to_string())),
                    // Where its Java has it now, how it and its head are turned, whether it stands on something, and how it goes, for what pushes it.
                    ("follow", [key, x, y, z, yaw, pitch, head, stands, vx, vy, vz]) => named(host, key).and_then(|e| {
                        let at = [real(x)?, real(y)?, real(z)?];
                        let turned = [yaw.parse().ok()?, pitch.parse().ok()?];
                        let done = e.teleport_to(&mut *host, at, Some(turned));
                        e.set_head_yaw(&mut *host, head.parse().ok()?);
                        let stands = *stands == "true";
                        if e.on_ground(&*host).is_some_and(|now| now != stands) {
                            e.move_self(&mut *host, [0.0, if stands { -0.001 } else { 0.0001 }, 0.0]);
                            e.reset_fall_distance(&mut *host);
                        }
                        e.set_velocity(&mut *host, [real(vx)?, real(vy)?, real(vz)?]);
                        Some(done.to_string())
                    }),
                    ("turnhead", [key, yaw]) => named(host, key).and_then(|e| Some(e.set_head_yaw(&mut *host, yaw.parse().ok()?).to_string())),
                    ("fluidsin", numbers) => level.and_then(|l| Some(fluids_in(&*host, l, box_of(numbers)?))),
                    ("settarget", [key, whom]) => mob(host, key).map(|m| {
                        let whom = if *whom == "-" { None } else { named(host, whom).and_then(|e| host.living(e)) };
                        m.set_target(&mut *host, whom).to_string()
                    }),
                    ("wantedpos", [key, x, y, z, speed]) => mob(host, key).and_then(|m| Some(m.set_wanted_position(&mut *host, [real(x)?, real(y)?, real(z)?], real(speed)?).unwrap_or(false).to_string())),
                    ("noai", [key, none]) => mob(host, key).map(|m| m.set_no_ai(&mut *host, *none == "true").to_string()),
                    ("aggressive", [key, is]) => mob(host, key).map(|m| m.set_aggressive(&mut *host, *is == "true").to_string()),
                    ("lefthand", [key, is]) => mob(host, key).map(|m| m.set_left_handed(&mut *host, *is == "true").to_string()),
                    ("restrict", [key, x, y, z, far]) => mob(host, key).zip(place(x, y, z)).and_then(|(m, at)| Some(m.restrict_to(&mut *host, at, far.parse().ok()?).to_string())),
                    ("unrestrict", [key]) => mob(host, key).map(|m| m.clear_restriction(&mut *host).to_string()),
                    // Its marks: false where Horizon keeps none for its kind.
                    ("flag", [key, which, on]) => named(host, key).map(|e| {
                        let on = *on == "true";
                        match *which {
                            "nogravity" => e.set_no_gravity(&mut *host, on),
                            "invulnerable" => e.set_invulnerable(&mut *host, on),
                            "silent" => e.set_silent(&mut *host, on),
                            "invisible" => e.set_invisible(&mut *host, on),
                            "glowing" => e.set_glowing(&mut *host, on),
                            "sprinting" => host.living(e).is_some_and(|l| l.set_sprinting(&mut *host, on)),
                            _ => false,
                        }
                        .to_string()
                    }),
                    ("number", [key, which]) => named(host, key).and_then(|e| number(host, e, which)),
                    ("setnumber", [key, which, value]) => named(host, key).and_then(|e| set_number(host, e, which, value)).map(|done| done.to_string()),
                    ("entitytags", [key]) => named(host, key).map(|e| e.tags(&*host).unwrap_or_default().join("\n")),
                    ("tagentity", [key, how, tag @ ..]) => named(host, key).map(|e| {
                        let tag = tag.join(" ");
                        if *how == "add" { e.add_tag(&mut *host, &tag) } else { e.remove_tag(&mut *host, &tag) }.to_string()
                    }),
                    ("moveself", [key, x, y, z]) => named(host, key).and_then(|e| Some(e.move_self(&mut *host, [real(x)?, real(y)?, real(z)?]).to_string())),
                    ("entityevent", [key, n]) => named(host, key).and_then(|e| Some(e.broadcast_event(&mut *host, n.parse().ok()?).to_string())),
                    // All Horizon saves of it, as `/data get entity` says it; and what of it is loaded again, as `/data merge entity` does.
                    ("entitydata", [key]) => named(host, key).and_then(|e| e.nbt(&mut *host)).map(|saved| {
                        bridge::hand(Tag::Compound(saved));
                        "tag".to_string()
                    }),
                    ("mergedata", [key, data @ ..]) => named(host, key).and_then(|e| e.uuid(&mut *host)).map(|uuid| {
                        let id = format!("{uuid:032x}");
                        let line = format!("data merge entity {}-{}-{}-{}-{} {}", &id[..8], &id[8..12], &id[12..16], &id[16..20], &id[20..], data.join(" "));
                        host.commands().run_command_with_output(&line).success.to_string()
                    }),
                    // One of the game's arrows: whether it is critical, how many it goes through, who picks it up, what it harms by.
                    ("arrow", [key]) => named(host, key).and_then(|e| host.projectile(e)).and_then(|p| {
                        let who = match p.pickup(&*host)? {
                            ArrowPickup::Allowed => "ALLOWED",
                            ArrowPickup::CreativeOnly => "CREATIVE_ONLY",
                            _ => "DISALLOWED",
                        };
                        Some(format!("{} {} {who} {}", p.critical(&*host) == Some(true), p.pierce_level(&*host).unwrap_or(0), bits(p.base_damage(&*host).unwrap_or(2.0))))
                    }),
                    ("setarrow", [key, what, value]) => named(host, key).and_then(|e| host.projectile(e)).and_then(|p| {
                        Some(match *what {
                            "critical" => p.set_critical(&mut *host, *value == "true"),
                            "pierce" => p.set_pierce_level(&mut *host, value.parse().ok()?).is_ok(),
                            "damage" => p.set_base_damage(&mut *host, f64::from_bits(value.parse::<i64>().ok()? as u64)),
                            "pickup" => {
                                let who = match *value {
                                    "ALLOWED" => ArrowPickup::Allowed,
                                    "CREATIVE_ONLY" => ArrowPickup::CreativeOnly,
                                    _ => ArrowPickup::Disallowed,
                                };
                                p.set_pickup(&mut *host, who)
                            }
                            _ => return None,
                        }.to_string())
                    }),
                    // Whose it is, given it: nobody ("-"), or one of the world's.
                    ("setowner", [key, who]) => named(host, key).and_then(|e| host.projectile(e)).map(|p| {
                        let owner = if *who == "-" { None } else { named(host, who) };
                        p.set_owner(&mut *host, owner).to_string()
                    }),
                    ("difficulty", []) => level.and_then(|l| l.difficulty(&*host)).map(str::to_string),
                    ("localdifficulty", [x, y, z]) => level.zip(place(x, y, z)).and_then(|(l, at)| l.local_difficulty(&*host, at)).map(|d| format!("{} {}", d.base, d.effective.to_bits() as i32)),
                    ("discard", [key]) => named(host, key).map(|e| e.discard(&mut *host).to_string()),
                    ("unride", [key]) => named(host, key).map(|e| e.stop_riding(&mut *host).to_string()),
                    ("immune", [key, kind]) => named(host, key).map(|e| immune(host, e, kind).to_string()),
                    ("hurt", [key, kind, amount, by, direct]) => hurt(host, key, kind, amount, by, direct),
                    ("summon", all) => level.and_then(|l| l.dimension().id(&*host)).map(|dimension| {
                        let line = format!("execute in {dimension} run summon {}", all.join(" "));
                        host.commands().run_command_with_output(&line).success.to_string()
                    }),
                    ("lightning", [x, y, z, only]) => level.and_then(|l| Some(l.strike_lightning(&mut *host, [real(x)?, real(y)?, real(z)?], *only == "true").to_string())),
                    // ---- the mod's own that live: made there, meant by its Java
                    ("addown", [kind, most, least, x, y, z, yaw, pitch, mx, my, mz]) => add_own(host, level, kind, [most, least], [x, y, z], [yaw, pitch], [mx, my, mz]),
                    ("ownsaved", [key]) => named(host, key).and_then(|e| {
                        let saved = match OWN_SAVED.get_existing(host.attachments(), Holder::Entity(e.id())) {
                            Ok(saved) => saved.unwrap_or_default(),
                            Err(e) => {
                                bridge::said(format!("what an entity of the mod's was saved with can't be read: {e:?}"));
                                Compound::new()
                            }
                        };
                        bridge::hand(Tag::Compound(saved));
                        Some("tag".to_string())
                    }),
                    ("nogoals", [key]) => mob(host, key).map(|m| {
                        let kinds = |all: Option<Vec<mod_api::MobGoalEntry>>| all.unwrap_or_default().into_iter().map(|g| g.id).collect::<std::collections::BTreeSet<_>>();
                        for id in kinds(m.goals(&*host)) {
                            m.remove_goal(&mut *host, id);
                        }
                        for id in kinds(m.target_goals(&*host)) {
                            m.remove_target_goal(&mut *host, id);
                        }
                        "true".to_string()
                    }),
                    ("navmalus", [key, kind, malus]) => mob(host, key).and_then(|m| Some(m.set_pathfinding_malus(&mut *host, path_type(kind)?, malus.parse().ok()?).to_string())),
                    ("navfloat", [key, can]) => mob(host, key).map(|m| m.set_can_float(&mut *host, *can == "true").to_string()),
                    ("navto", [key, x, y, z, speed]) => mob(host, key).and_then(|m| Some(m.move_to(&mut *host, [real(x)?, real(y)?, real(z)?], real(speed)?).to_string())),
                    ("navdone", [key]) => mob(host, key).and_then(|m| m.is_done(&*host)).map(|done| done.to_string()),
                    ("navstop", [key]) => mob(host, key).map(|m| m.stop(&mut *host).to_string()),
                    ("lookat", [key, x, y, z]) => mob(host, key).and_then(|m| Some(m.look_at(&mut *host, [real(x)?, real(y)?, real(z)?]).to_string())),
                    ("jump", [key]) => mob(host, key).map(|m| m.jump(&mut *host).to_string()),
                    ("floats", [key]) => named(host, key).map(|e| {
                        // Horizon's own FloatGoal: in lava, or in water higher than what one jumps from (its eyes' height, when below 0.4: none).
                        let jumps = if e.eye_height(&*host).unwrap_or(1.0) < 0.4 { 0.0 } else { 0.4 };
                        let deep = e.fluid_heights(&*host).unwrap_or_default().iter().any(|(fluid, high)| fluid == "minecraft:water" && *high > jumps);
                        (deep || e.is_in_lava(&*host) == Some(true)).to_string()
                    }),
                    ("loots", [key]) => mob(host, key).and_then(|m| m.can_pick_up_loot(&*host)).map(|yes| yes.to_string()),
                    ("persists", [key]) => mob(host, key).map(|m| m.set_persistence_required(&mut *host).to_string()),
                    ("climbing", [key]) => named(host, key).and_then(|e| host.living(e)).map(|l| l.is_climbing(&*host).unwrap_or(false).to_string()),
                    ("sees", [key, other]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| {
                        let whom = named(host, other)?;
                        l.has_line_of_sight(&*host, whom).map(|sees| sees.to_string())
                    }),
                    // ---- the living
                    ("shearable", [key]) => sheared(host, key, false),
                    ("shear", [key, ..]) => sheared(host, key, true),
                    ("equipment", [key, worn]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| {
                        let there = l.equipment(&*host, slot(worn)?);
                        hand_stack(host, there)
                    }),
                    ("using", [key]) => named(host, key).and_then(|e| host.living(e)).map(|l| match l.used_item_hand(&*host) {
                        None => "-".to_string(),
                        Some(hand) => format!("{} {}", if matches!(hand, Hand::Off) { "off_hand" } else { "main_hand" }, l.item_use_remaining(&*host).unwrap_or(0)),
                    }),
                    ("use", [key, which]) => named(host, key).and_then(|e| host.living(e)).map(|l| {
                        USING.store(true, std::sync::atomic::Ordering::Relaxed);
                        let began = l.start_using_item(&mut *host, hand(which));
                        USING.store(false, std::sync::atomic::Ordering::Relaxed);
                        began.to_string()
                    }),
                    ("release", [key]) => named(host, key).and_then(|e| host.living(e)).map(|l| l.release_using_item(&mut *host).to_string()),
                    ("swing", [key, which, itself]) => named(host, key).and_then(|e| host.living(e)).map(|l| l.swing(&mut *host, hand(which), *itself == "true").to_string()),
                    ("health", [key, amount]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| Some(l.set_health(&mut *host, small(amount)?).to_string())),
                    ("heal", [key, amount]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| Some(l.heal(&mut *host, small(amount)?).to_string())),
                    ("wear", [key, worn, points]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| {
                        l.hurt_and_break(&mut *host, slot(worn)?, points.parse().ok()?);
                        Some("true".to_string())
                    }),
                    ("attribute", [key, name]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| l.attribute_value(&*host, &attribute(name, true))).map(|v| bits(v).to_string()),
                    ("attributebase", [key, name]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| l.attribute_base(&*host, &attribute(name, true))).map(|v| bits(v).to_string()),
                    ("setattributebase", [key, name, value]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| {
                        Some(l.set_attribute_base(&mut *host, name, f64::from_bits(value.parse::<i64>().ok()? as u64)).to_string())
                    }),
                    ("modifiers", [key, name]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| l.attribute_modifiers(&*host, &attribute(name, true))).map(|all| modifier_lines(&all)),
                    ("addmodifier", [key, name, id, amount, how, kept]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| {
                        let operation = match *how {
                            "0" => AttributeOperation::AddValue,
                            "1" => AttributeOperation::AddMultipliedBase,
                            "2" => AttributeOperation::AddMultipliedTotal,
                            _ => return None,
                        };
                        let modifier = AttributeModifier::new(Identifier::parse(id).ok()?, f64::from_bits(amount.parse::<i64>().ok()? as u64), operation);
                        let lasts = if *kept == "true" { ModifierLifetime::Permanent } else { ModifierLifetime::Transient };
                        Some(l.add_attribute_modifier(&mut *host, &attribute(name, true), modifier, lasts).to_string())
                    }),
                    ("removemodifier", [key, name, id]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| {
                        Some(l.remove_attribute_modifier(&mut *host, &attribute(name, true), &Identifier::parse(id).ok()?).to_string())
                    }),
                    // ---- an item on the ground
                    ("itementity", [key]) => Some(named(host, key).and_then(|e| host.item_entity(e)).and_then(|i| Some(format!("{} {}", i.pickup_delay(&*host)?, i.age(&*host)?))).unwrap_or_else(|| "-".to_string())),
                    ("itemstack", [key]) => named(host, key).and_then(|e| host.item_entity(e)).and_then(|i| {
                        let there = i.stack(&*host);
                        hand_stack(host, there)
                    }),
                    ("pickup", [key, delay]) => named(host, key).and_then(|e| host.item_entity(e)).and_then(|i| Some(i.set_pickup_delay(&mut *host, delay.parse().ok()?).to_string())),
                    ("target", [key, whose]) => named(host, key).and_then(|e| host.item_entity(e)).and_then(|i| {
                        let whose = if *whose == "-" { None } else { Some(u128::from_str_radix(&whose.replace('-', ""), 16).ok()?) };
                        Some(i.set_target(&mut *host, whose).to_string())
                    }),
                    // ---- players
                    // One who may fly by NeoForge's attribute has no such ability there.
                    ("abilities", [key]) => player(host, key).and_then(|p| Some((p, p.abilities(&*host)?))).map(|(p, a)| format!("{} {} {} {} {}", a.may_fly && !by_attribute(&*host, p), a.flying, a.invulnerable, a.instabuild, a.may_build)),
                    ("setabilities", [key, may_fly, flying, invulnerable, instabuild, may_build]) => player(host, key).and_then(|p| {
                        let mut now = p.abilities(&*host)?;
                        now.may_fly = *may_fly == "true" || by_attribute(&*host, p);
                        now.flying = *flying == "true";
                        now.invulnerable = *invulnerable == "true";
                        now.instabuild = *instabuild == "true";
                        now.may_build = *may_build == "true";
                        Some(p.set_abilities(&mut *host, now).to_string())
                    }),
                    ("inventory", [key]) => player(host, key).and_then(|p| {
                        let mut all = Compound::new();
                        all.insert("selected".into(), Tag::Int(p.selected_slot(&*host).unwrap_or(0) as i32));
                        for (n, item) in p.inventory_slots(&*host)? {
                            if let Some(saved) = item.to_nbt(&*host) {
                                all.insert(n.to_string().as_str().into(), Tag::Compound(saved));
                            }
                        }
                        bridge::hand(Tag::Compound(all));
                        Some("tag".to_string())
                    }),
                    ("fed", [key]) => player(host, key).and_then(|p| fed(&*host, p)),
                    ("levels", [key]) => player(host, key).and_then(|p| p.experience(&*host)).map(|e| e.level.to_string()),
                    ("givelevels", [key, n]) => player(host, key).and_then(|p| Some(p.give_levels(&mut *host, n.parse().ok()?).to_string())),
                    // Of one who just died (radiation tires whom it kills) Horizon keeps nothing of it, and nobody asks for it again: who comes back is fed anew.
                    ("feed", [key, how, amount @ ..]) => player(host, key).map(|p| (feed(host, p, how, amount) == Some(true) || host.living(p.entity()).and_then(|l| l.alive(&*host)) == Some(false)).to_string()),
                    ("cooldown", [key, item]) => player(host, key).and_then(|p| {
                        let group = host.item_cooldown_group(&ItemStack::of(host.item_key(&Identifier::parse(item).ok()?)?));
                        Some((p.item_cooldown_percent(&*host, &group)?.to_bits() as i32).to_string())
                    }),
                    ("setcooldown", [key, item, ticks]) => player(host, key).and_then(|p| {
                        let group = host.item_cooldown_group(&ItemStack::of(host.item_key(&Identifier::parse(item).ok()?)?));
                        let ticks = ticks.parse::<i32>().ok()?;
                        Some(if ticks > 0 { p.set_item_cooldown(&mut *host, &group, ticks) } else { p.remove_item_cooldown(&mut *host, &group) }.to_string())
                    }),
                    ("statistic", [key, kind, id]) => player(host, key).and_then(|p| p.stat(&*host, statistic(kind)?, id)).map(|n| n.to_string()),
                    ("canharm", [key, other]) => player(host, key).and_then(|p| p.can_harm(&*host, player(host, other)?)).map(|b| b.to_string()),
                    ("effects", [key]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| l.effects(&*host)).map(|all| effect_lines(&*host, &all)),
                    ("effect", [key, about @ ..]) => effect(host, key, about, true),
                    ("addeffect", [key, about @ ..]) => effect(host, key, about, false),
                    ("removeeffect", [key, id]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| {
                        let id = host.effect_key(id)?;
                        Some(l.remove_effect(&mut *host, id).to_string())
                    }),
                    ("knowsrecipe", [key, id]) => player(host, key).and_then(|p| p.has_discovered_recipe(&*host, id)).map(|b| b.to_string()),
                    ("playerbreaks", [key, x, y, z, _drops]) => player(host, key).and_then(|p| Some(p.destroy_block(&mut *host, whole([x, y, z])?, false).to_string())),
                    // ---- the level
                    ("sturdy", [x, y, z, face]) => level.and_then(|l| {
                        let face = match *face {
                            "down" => BlockFace::Down,
                            "up" => BlockFace::Up,
                            "north" => BlockFace::North,
                            "south" => BlockFace::South,
                            "west" => BlockFace::West,
                            _ => BlockFace::East,
                        };
                        l.block_face_sturdy(&*host, whole([x, y, z])?, face, SupportType::Full).map(|b| b.to_string())
                    }),
                    ("inborder", [x, z]) => level.and_then(|l| l.world_border(&*host)).and_then(|[x0, z0, x1, z1]| {
                        let (x, z) = (real(x)?, real(z)?);
                        Some((x >= x0 && x < x1 && z >= z0 && z < z1).to_string())
                    }),
                    ("explode", [x, y, z, about @ ..]) => level.and_then(|l| explode(host, l, None, [x, y, z], about)),
                    ("explodeblock", [bx, by, bz, x, y, z, about @ ..]) => level.and_then(|l| explode(host, l, Some(whole([bx, by, bz])?), [x, y, z], about)),
                    ("tnt", [x, y, z, angle]) => level.and_then(|l| lit(host, l, whole([x, y, z])?, real(angle)?)),
                    ("clip", [x0, y0, z0, x1, y1, z1, shape, fluid]) => level.and_then(|l| clip(&*host, l, [x0, y0, z0], [x1, y1, z1], shape, fluid)),
                    ("levelevent", [id, x, y, z, about]) => level.and_then(|l| level_event(host, l, id, [x, y, z], about)),
                    ("worn", [id]) => worn_on(&*host, id),
                    ("resource", [id]) => Some(match Identifier::parse(id).ok().and_then(|id| host.resource(PackType::ServerData, &id)) {
                        Some(file) => format!("={}", String::from_utf8_lossy(&file)),
                        None => "-".to_string(),
                    }),
                    ("intag", [registry, id, tag]) => in_tag(&*host, registry, id, tag),
                    _ => return of_blocks(host, level, what, words),
                })
            }

            fn mob(host: &dyn ServerHost, key: &str) -> Option<MobRef> {
                host.mob(named(host, key)?)
            }

            /// A number Horizon keeps of an entity, by the name the Java gives it (Entity.number). 1.21.1's `invulnerableTime` is two of them here: how long the living take no blow after one,
            /// and how long another kind takes none at all.
            fn number(host: &mut dyn ServerHost, e: EntityRef, which: &str) -> Option<String> {
                let yes = |is: Option<bool>| i32::from(is == Some(true)).to_string();
                Some(match which {
                    "falldistance" => e.fall_distance(&*host).unwrap_or(0.0).to_string(),
                    "invulnerabletime" => e.damage_cooldown_time(&*host).or_else(|| e.invulnerable_time(&*host)).unwrap_or(0).to_string(),
                    "horizontalcollision" => yes(e.horizontal_collision(&*host)),
                    "verticalcollision" => yes(e.vertical_collision(&*host)),
                    "portalcooldown" => e.portal_cooldown(&*host).unwrap_or(0).to_string(),
                    "frozen" => e.ticks_frozen(&*host).unwrap_or(0).to_string(),
                    "arrows" => host.living(e)?.arrow_count(&mut *host).unwrap_or(0).to_string(),
                    "stingers" => host.living(e)?.stinger_count(&mut *host).unwrap_or(0).to_string(),
                    "absorption" => host.living(e)?.absorption(&*host).unwrap_or(0.0).to_string(),
                    "noactiontime" => host.mob(e)?.no_action_time(&*host).unwrap_or(0).to_string(),
                    _ => return None,
                })
            }

            fn set_number(host: &mut dyn ServerHost, e: EntityRef, which: &str, value: &str) -> Option<bool> {
                Some(match which {
                    "falldistance" => e.set_fall_distance(&mut *host, real(value)?),
                    "invulnerabletime" if host.living(e).is_some() => e.set_damage_cooldown_time(&mut *host, value.parse().ok()?),
                    "invulnerabletime" => e.set_invulnerable_time(&mut *host, value.parse().ok()?),
                    "portalcooldown" => e.set_portal_cooldown(&mut *host, value.parse().ok()?),
                    "frozen" => e.set_ticks_frozen(&mut *host, value.parse().ok()?),
                    "arrows" => host.living(e)?.set_arrow_count(&mut *host, value.parse().ok()?),
                    "stingers" => host.living(e)?.set_stinger_count(&mut *host, value.parse().ok()?),
                    "absorption" => host.living(e)?.set_absorption(&mut *host, value.parse().ok()?),
                    "noactiontime" => host.mob(e)?.set_no_action_time(&mut *host, value.parse().ok()?),
                    _ => return None,
                })
            }

            /// One of the mod's own, made in Horizon's world as its Java made it: its UUID, where it is, how it is turned and goes. Its number, "-" when it
            /// can't be there.
            fn add_own(host: &mut dyn ServerHost, level: Option<LevelRef>, kind: &str, uuid: [&str; 2], at: [&str; 3], turn: [&str; 2], motion: [&str; 3]) -> Option<String> {
                let (most, least) = (uuid[0].parse::<i64>().ok()?, uuid[1].parse::<i64>().ok()?);
                let turn = [turn[0].parse::<f32>().ok()?, turn[1].parse::<f32>().ok()?];
                let motion = [real(motion[0])?, real(motion[1])?, real(motion[2])?];
                let mut all = Compound::new();
                all.insert("UUID".into(), Tag::IntArray(vec![(most >> 32) as i32, most as i32, (least >> 32) as i32, least as i32].into()));
                all.insert("Rotation".into(), Tag::List(turn.map(|v| Tag::Float(v.to_bits())).into()));
                all.insert("Motion".into(), Tag::List(motion.map(|v| Tag::Double(v.to_bits())).into()));
                let dimension = level?.dimension().id(&*host)?;
                let made = host.summon(&dimension, kind, [real(at[0])?, real(at[1])?, real(at[2])?], all);
                Some(made.map_or_else(|| "-".to_string(), |id| id.to_string()))
            }

            /// What a step of a mob's way is, by 1.21.1's name for it, as Horizon (Minecraft 26.3) names it: the same list in the same order, some
            /// named anew, one more at its end.
            fn path_type(name: &str) -> Option<PathType> {
                Some(match name {
                    "BLOCKED" => PathType::Blocked,
                    "OPEN" => PathType::Open,
                    "WALKABLE" => PathType::Walkable,
                    "WALKABLE_DOOR" => PathType::WalkableDoor,
                    "TRAPDOOR" => PathType::Trapdoor,
                    "POWDER_SNOW" => PathType::PowderSnow,
                    "FENCE" => PathType::Fence,
                    "LAVA" => PathType::Lava,
                    "WATER" => PathType::Water,
                    "WATER_BORDER" => PathType::WaterBorder,
                    "RAIL" => PathType::Rail,
                    "UNPASSABLE_RAIL" => PathType::UnpassableRail,
                    "DANGER_FIRE" => PathType::FireInNeighbor,
                    "DAMAGE_FIRE" => PathType::Fire,
                    "DANGER_OTHER" => PathType::DamagingInNeighbor,
                    "DAMAGE_OTHER" => PathType::Damaging,
                    "DOOR_OPEN" => PathType::DoorOpen,
                    "DOOR_WOOD_CLOSED" => PathType::DoorWoodClosed,
                    "DOOR_IRON_CLOSED" => PathType::DoorIronClosed,
                    "BREACH" => PathType::Breach,
                    "LEAVES" => PathType::Leaves,
                    "STICKY_HONEY" => PathType::StickyHoney,
                    "COCOA" => PathType::Cocoa,
                    "DAMAGE_CAUTIOUS" => PathType::DamageCautious,
                    "DANGER_TRAPDOOR" => PathType::OnTopOfTrapdoor,
                    "DANGER_POWDER_SNOW" => PathType::OnTopOfPowderSnow,
                    _ => return None,
                })
            }

            fn whole(at: [&str; 3]) -> Option<[i32; 3]> {
                Some([at[0].parse().ok()?, at[1].parse().ok()?, at[2].parse().ok()?])
            }

            /// An effect given ("effect": what one there is now, "addeffect": one more, as LivingEntity.addEffect): its id, the ticks left, how strong, how it
            /// shows. Horizon keeps the longer of two: the one there goes first; with no time left it only goes.
            fn effect(host: &mut dyn ServerHost, key: &str, about: &[&str], instead: bool) -> Option<String> {
                let [id, duration, amplifier, ambient, visible, icon] = about else {
                    return None;
                };
                let living = host.living(named(host, key)?)?;
                let id = host.effect_key(id)?;
                let duration = duration.parse::<i32>().ok()?;
                // What absorbs harm goes with its effect: what was left of it is there again.
                let absorbs = if instead { living.absorption(&*host) } else { None };
                if instead {
                    living.remove_effect(&mut *host, id);
                    if duration == 0 {
                        return Some("true".to_string());
                    }
                }
                let given = ActiveEffect::new(id, duration, amplifier.parse().ok()?, *ambient == "true", *visible == "true", *icon == "true");
                let done = living.add_effect(&mut *host, &given);
                if let Some(left) = absorbs.filter(|left| *left > 0.0) {
                    living.set_absorption(&mut *host, left);
                }
                Some(done.to_string())
            }

            /// An explosion the mod's Java makes, or a block one of its own hit: how far (a float's bits), whether it lights fires, what of the blocks, whose.
            fn explode(host: &mut dyn ServerHost, level: LevelRef, block: Option<[i32; 3]>, at: [&str; 3], about: &[&str]) -> Option<String> {
                let [radius, fire, blocks, whose] = about else {
                    return None;
                };
                let at = [real(at[0])?, real(at[1])?, real(at[2])?];
                let interaction = match *blocks {
                    "none" => ExplosionInteraction::None,
                    "trigger" => ExplosionInteraction::Trigger,
                    _ => ExplosionInteraction::Block,
                };
                let source = if *whose == "-" { None } else { named(host, whose) };
                let (radius, fire) = (small(radius)?, *fire == "true");
                Some(match block {
                    Some(block) => level.explosion_destroy_blocks(&mut *host, &[block], source, at, radius, fire, interaction).is_ok(),
                    None => level.explode(&mut *host, source, at, radius, fire, interaction, ExplosionSettings::default()).is_ok(),
                }.to_string())
            }

            /// TNT lit where its block is (observed: essais' explore Fire): four seconds, a hop up, a little to a side at random (the angle, the Java's).
            fn lit(host: &mut dyn ServerHost, level: LevelRef, [x, y, z]: [i32; 3], angle: f64) -> Option<String> {
                let at = [f64::from(x) + 0.5, f64::from(y), f64::from(z) + 0.5];
                let mut all = Compound::new();
                all.insert("fuse".into(), Tag::Short(80));
                all.insert("Motion".into(), Tag::List([-angle.sin() * 0.02, 0.20000000298023224, -angle.cos() * 0.02].map(|v: f64| Tag::Double(v.to_bits())).into()));
                let dimension = level.dimension().id(&*host)?;
                let made = host.summon(&dimension, "minecraft:tnt", at, all);
                Some(made.is_some().to_string())
            }

            fn moved(host: &mut dyn ServerHost, key: &str, at: [&str; 3], turn: &[&str]) -> Option<String> {
                let entity = named(host, key)?;
                let rotation = match turn {
                    [yaw, pitch] => Some([yaw.parse().ok()?, pitch.parse().ok()?]),
                    _ => None,
                };
                Some(entity.teleport_to(&mut *host, [real(at[0])?, real(at[1])?, real(at[2])?], rotation).to_string())
            }

            /// An entity's motion set; a player's client moves it, and is told.
            fn motion(host: &mut dyn ServerHost, key: &str, to: [&str; 3]) -> Option<String> {
                let to = [real(to[0])?, real(to[1])?, real(to[2])?];
                Some(match player(host, key) {
                    Some(player) => player.set_velocity(&mut *host, to),
                    None => named(host, key)?.set_velocity(&mut *host, to),
                }.to_string())
            }

            fn hurt(host: &mut dyn ServerHost, key: &str, kind: &str, amount: &str, by: &str, direct: &str) -> Option<String> {
                let whom = named(host, key)?;
                let one = |host: &dyn ServerHost, key: &str| if key == "-" { None } else { named(host, key) };
                let (by, direct) = (one(host, by), one(host, direct));
                // What deals it first, then whose it is.
                Some(whom.hurt(&mut *host, kind, small(amount)?, direct, by).unwrap_or(false).to_string())
            }

            /// Whether that kind of harm does nothing to it (Entity.isInvulnerableTo). A player's own answer isn't Horizon's to give before the harm:
            /// theirs is that they are never to be harmed, or that a rule spares them (observed: 1.21.1's Player.isInvulnerableTo; essais' explore Players).
            fn immune(host: &dyn ServerHost, entity: EntityRef, kind: &str) -> bool {
                if let Some(answer) = entity.invulnerable_to_damage(host, kind) {
                    return answer;
                }
                let tagged = |tag: &str| host.registry_entry("minecraft:damage_type", kind).and_then(|e| host.registry_entry_in_tag(&e, tag)) == Some(true);
                if entity.permanently_invulnerable(host) == Some(true) && !tagged("minecraft:bypasses_invulnerability") {
                    return true;
                }
                let spared = |rule: &str| match entity.level(host).and_then(|l| l.game_rule(host, rule).ok().flatten()) {
                    Some(GameRuleValue::Bool(on)) => !on,
                    _ => false,
                };
                tagged("minecraft:is_drowning") && spared("drowning_damage")
                    || tagged("minecraft:is_fall") && spared("fall_damage")
                    || tagged("minecraft:is_fire") && (entity.fire_immune(host) == Some(true) || spared("fire_damage"))
                    || tagged("minecraft:is_freezing") && spared("freeze_damage")
            }

            fn feed(host: &mut dyn ServerHost, who: PlayerRef, how: &str, amount: &[&str]) -> Option<bool> {
                Some(match (how, amount) {
                    ("level", [n]) => who.set_food_level(&mut *host, n.parse().ok()?),
                    ("saturation", [n]) => who.set_saturation(&mut *host, small(n)?),
                    ("exhaustion", [n]) => who.set_exhaustion(&mut *host, small(n)?),
                    ("tire", [n]) => {
                        // FoodData.addExhaustion itself, whoever they are: PlayerRef::add_exhaustion spares those that take no harm.
                        let now = who.food(&*host)?.exhaustion;
                        who.set_exhaustion(&mut *host, (now + small(n)?).min(40.0))
                    }
                    ("eat", [food, saturation]) => {
                        // Horizon's multiplies its modifier by the food and by two, as the game does: that was done already.
                        let food = food.parse::<i32>().ok()?;
                        let now = who.food(&*host)?;
                        let level = (now.level + food).clamp(0, 20);
                        who.set_food_level(&mut *host, level) && who.set_saturation(&mut *host, (now.saturation + small(saturation)?).clamp(0.0, level as f32))
                    }
                    _ => return None,
                })
            }

            """;

    private static final String FACTS = """
            // ---- what one is

            fn lines(host: &mut dyn ServerHost, all: Vec<EntityRef>) -> String {
                all.into_iter().filter_map(|e| facts(host, e)).collect::<Vec<_>>().join("\\n")
            }

            /// Those whose box meets that one; the players who only watch, whom Horizon leaves out, last.
            fn entities_in(host: &mut dyn ServerHost, level: Option<LevelRef>, from: [&str; 3], to: [&str; 3]) -> Option<String> {
                let level = level?;
                let (from, to) = ([real(from[0])?, real(from[1])?, real(from[2])?], [real(to[0])?, real(to[1])?, real(to[2])?]);
                let mut all = level.entities_in(&*host, from, to)?;
                for watching in level.online_players(&*host).unwrap_or_default() {
                    let entity = watching.entity();
                    let meets = |b: [[f64; 3]; 2]| (0..3).all(|i| b[0][i] < to[i].max(from[i]) && b[1][i] > from[i].min(to[i]));
                    if watching.is_spectator(&*host) == Some(true) && entity.bounding_box(&*host).is_some_and(meets) {
                        all.push(entity);
                    }
                }
                Some(lines(host, all))
            }

            fn owner(host: &dyn ServerHost, entity: EntityRef) -> Option<EntityRef> {
                host.projectile(entity).and_then(|p| p.owner(host)).or_else(|| host.item_entity(entity).and_then(|i| i.owner(host)))
            }

            /// HorizonFacts' line: its number, its type, its UUID's halves, its letters, where it is, its box.
            fn facts(host: &mut dyn ServerHost, entity: EntityRef) -> Option<String> {
                // Its UUID is given it here when it has none yet, as it would be saved with.
                let uuid = entity.uuid(&mut *host)?;
                let player = entity_player(&*host, entity);
                let thrown = host.projectile(entity).is_some();
                facts_of(&*host, entity, uuid, player, thrown)
            }

            /// As facts, on either side: `player` when it is one's, `thrown` when it is a projectile.
            pub fn facts_of(host: &dyn Host, entity: EntityRef, uuid: u128, player: Option<PlayerRef>, thrown: bool) -> Option<String> {
                facts_known(host, entity, uuid, player, thrown).map(|known| known.0)
            }

            /// The same, and which of its letters weren't Horizon's to say here: a client's own copy of its player doesn't tell whether they sprint, stand on something or are in the water.
            pub fn facts_known(host: &dyn Host, entity: EntityRef, uuid: u128, player: Option<PlayerRef>, thrown: bool) -> Option<(String, String)> {
                let kind = entity.kind(host)?.id(host);
                let living = host.living(entity);
                let (mut is, mut unsaid) = (String::from("_"), String::new());
                let mut say = |letter: char, yes: Option<bool>| match yes {
                    Some(true) => is.push(letter),
                    Some(false) => {}
                    None => unsaid.push(letter),
                };
                let part = kind == "minecraft:ender_dragon" && living.is_none();
                say('P', Some(player.is_some()));
                say('L', Some(living.is_some()));
                say('M', Some(host.mob(entity).is_some()));
                say('I', Some(host.item_entity(entity).is_some()));
                say('J', Some(thrown));
                say('D', Some(part));
                say('A', Some(living.map_or(true, |l| l.alive(host) != Some(false))));
                say('S', entity.spectator(host));
                say('F', entity.fire_immune(host));
                say('C', entity.is_crouching(host));
                say('K', entity.is_shift_key_down(host));
                say('R', entity.is_sprinting(host));
                say('W', entity.is_in_water(host));
                say('V', entity.is_in_lava(host));
                say('G', entity.on_ground(host));
                say('N', entity.no_gravity(host));
                say('U', entity.permanently_invulnerable(host));
                say('Q', entity.is_silent(host));
                say('T', entity.is_passenger(host));
                say('O', entity.is_vehicle(host));
                say('Y', entity.is_invisible(host));
                say('w', entity.pose(host).map(|p| p == "swimming"));
                say('g', entity.glowing(host));
                if let Some(l) = living {
                    say('B', l.baby(host));
                    say('Z', l.is_sleeping(host));
                    say('H', l.is_gliding(host));
                    say('E', l.is_blocking(host));
                }
                say('f', player.and_then(|p| p.is_fake(host)));
                let at = entity.position(host)?;
                // Horizon keeps no box of some: as wide and high as they are, around where they stand.
                let around = || {
                    let [wide, high] = entity.dimensions(host).unwrap_or([0.0, 0.0]);
                    [[at[0] - wide / 2.0, at[1], at[2] - wide / 2.0], [at[0] + wide / 2.0, at[1] + high, at[2] + wide / 2.0]]
                };
                let [low, high] = entity.bounding_box(host).unwrap_or_else(around);
                let numbers: Vec<String> = at.iter().chain(&low).chain(&high).map(|v| bits(*v).to_string()).collect();
                let dimension = entity.level(host).and_then(|l| l.dimension().id(host)).map(|d| format!(" {d}")).unwrap_or_default();
                Some((format!("{} {kind} {} {} {is} {}{dimension}", entity.id(), (uuid >> 64) as i64, uuid as i64, numbers.join(" ")), unsaid))
            }

            /// Where an item is worn, by its name; "-" for one that isn't.
            fn worn_on(host: &dyn Host, id: &str) -> Option<String> {
                let key = host.item_key(&Identifier::parse(id).ok()?)?;
                let slot = host.item_default_component(key, "minecraft:equippable").and_then(|e| e.get("slot").cloned());
                Some(if let Some(Tag::String(slot)) = slot { String::from_utf16_lossy(&slot.0) } else { "-".to_string() })
            }

            fn in_tag(host: &dyn Host, registry: &str, id: &str, tag: &str) -> Option<String> {
                let registry = if registry.contains(':') { registry.to_string() } else { format!("minecraft:{registry}") };
                host.registry_entry(&registry, id).and_then(|e| host.registry_entry_in_tag(&e, tag)).map(|b| b.to_string())
            }

            /// The modifiers of an attribute, a line each: the id, the amount, how.
            fn modifier_lines(all: &[AttributeModifier]) -> String {
                let line = |m: &AttributeModifier| {
                    let how = match m.operation {
                        AttributeOperation::AddValue => 0,
                        AttributeOperation::AddMultipliedBase => 1,
                        AttributeOperation::AddMultipliedTotal => 2,
                        // One of a later version's: not one the Java has.
                        _ => return String::new(),
                    };
                    format!("{} {} {how}", m.id, bits(m.amount))
                };
                all.iter().map(line).filter(|l| !l.is_empty()).collect::<Vec<_>>().join("\\n")
            }

            fn effect_lines(host: &dyn Host, all: &[ActiveEffect]) -> String {
                let line = |e: &ActiveEffect| format!("{} {} {} {} {} {}", e.id.id(host), e.duration, e.amplifier, e.ambient, e.visible, e.show_icon);
                all.iter().map(line).collect::<Vec<_>>().join("\\n")
            }

            fn fed(host: &dyn Host, player: PlayerRef) -> Option<String> {
                player.food(host).map(|f| format!("{} {} {}", f.level, f.saturation.to_bits() as i32, f.exhaustion.to_bits() as i32))
            }

            /// What the client of another game's server is asked that a world played alone asks its server (events.rs, of_server), as that client's own copy has it: what it isn't told is as it is of most:
            /// nobody rides, climbs or is aimed at.
            pub fn of_guest(host: &dyn ClientHost, question: &[u16]) -> Option<Vec<u16>> {
                let asked = String::from_utf16_lossy(question);
                let words: Vec<&str> = asked.split(' ').collect();
                let uuid = |key: &str| u128::from_str_radix(&key.strip_prefix('p')?.replace('-', ""), 16).ok();
                let own = |key: &str| host.local_player().filter(|p| uuid(key) == Some(p.uuid()) || p.entity().id().to_string() == key);
                let entity = |key: &str| own(key).map(|p| p.entity()).or_else(|| host.entity(key.parse().ok()?));
                let living = |key: &str| entity(key).and_then(|e| host.living(e));
                let said = match words.as_slice() {
                    ["attribute", key, name] => bits(living(key)?.attribute_value(host, &attribute(name, true))?).to_string(),
                    ["attributebase", key, name] => bits(living(key)?.attribute_base(host, &attribute(name, true))?).to_string(),
                    ["modifiers", key, name] => modifier_lines(&living(key)?.attribute_modifiers(host, &attribute(name, true))?),
                    ["effects", key] => effect_lines(host, &living(key).and_then(|l| l.effects(host)).unwrap_or_default()),
                    ["fed", key] => fed(host, own(key)?)?,
                    ["entityname", key] => entity(key).and_then(|e| Some(format!("{} {}", i32::from(own(key).is_some()), e.name(host)?))).unwrap_or_else(|| "-".to_string()),
                    ["highestfluid", key] => entity(key)?.fluid_heights(host).and_then(|all| all.into_iter().next()).map_or("-".to_string(), |(id, _)| id),
                    ["glidingticks", key] => living(key).and_then(|l| l.gliding_ticks(host)).unwrap_or(0).to_string(),
                    ["using", key] => match living(key).and_then(|l| Some((l.used_item_hand(host)?, l))) {
                        None => "-".to_string(),
                        Some((hand, l)) => format!("{} {}", if matches!(hand, Hand::Off) { "off_hand" } else { "main_hand" }, l.item_use_remaining(host).unwrap_or(0)),
                    },
                    ["climbing", key] => (living(key).and_then(|l| l.is_climbing(host)) == Some(true)).to_string(),
                    ["haslevel", id] => (host.local_player()?.level(host)?.dimension().id(host)?.to_string() == *id).to_string(),
                    ["floats" | "lefthanded" | "advancementdone" | "knowsrecipe" | "canharm" | "loots" | "persists", ..] => "false".to_string(),
                    ["riders" | "rider" | "ridden", _] => String::new(),
                    ["owner" | "target" | "itementity", _] => "-".to_string(),
                    ["worn", id] => worn_on(host, id)?,
                    ["intag", registry, id, tag] => in_tag(host, registry, id, tag)?,
                    ["cooldown" | "statistic" | "permission" | "seed", ..] => "0".to_string(),
                    _ => return None,
                };
                Some(said.encode_utf16().collect())
            }

            /// Those facts, what wasn't said there being what their server's (`theirs`) say of it.
            pub fn with_servers((facts, unsaid): (String, String), theirs: Option<Vec<u16>>) -> String {
                let theirs = theirs.map(|said| String::from_utf16_lossy(&said)).unwrap_or_default();
                let Some(letters) = theirs.split(' ').nth(4) else {
                    return facts;
                };
                let more: String = unsaid.chars().filter(|letter| letters.contains(*letter)).collect();
                facts.split(' ').enumerate().map(|(i, word)| if i == 4 { format!("{word}{more}") } else { word.to_string() }).collect::<Vec<_>>().join(" ")
            }

            fn entity_player(host: &dyn ServerHost, entity: EntityRef) -> Option<PlayerRef> {
                let level = entity.level(host)?;
                level.online_players(host)?.into_iter().find(|p| p.entity() == entity)
            }

            const DYES: [&str; 16] = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"];

            /// Whether shears cut anything of an entity now ("shearable"), or that cut ("shear"): its sound, what falls of it handed to who asks, what it is without; as Horizon's own do
            /// (its dispenser.rs, shear_entity, MIT), for the four kinds of 1.21.1's: a sheep, a bogged, a snow golem, a mooshroom, which is a cow then.
            fn sheared(host: &mut dyn ServerHost, key: &str, cuts: bool) -> Option<String> {
                let entity = named(host, key)?;
                let kind = entity.kind(&*host)?.id(&*host);
                let living = host.living(entity)?;
                let (lives, grown) = (living.alive(&*host) != Some(false), living.baby(&*host) != Some(true));
                let mut saved = entity.nbt(&mut *host)?;
                let byte = |name: &str| match saved.get(&name.into()) {
                    Some(Tag::Byte(n)) => *n,
                    _ => 0,
                };
                let (may, table, sound, then) = match kind.as_str() {
                    "minecraft:sheep" => (byte("Sheared") == 0 && grown, format!("sheep/{}", DYES[(byte("Color") & 15) as usize]), "sheep", Some(("Sheared", 1))),
                    "minecraft:bogged" => (byte("sheared") == 0, "bogged".to_string(), "bogged", Some(("sheared", 1))),
                    "minecraft:snow_golem" => (byte("Pumpkin") != 0, "snow_golem".to_string(), "snow_golem", Some(("Pumpkin", 0))),
                    "minecraft:mooshroom" => {
                        let brown = matches!(saved.get(&"Type".into()), Some(Tag::String(t)) if t.to_string_lossy() == "brown");
                        (grown, format!("mooshroom/{}", if brown { "brown" } else { "red" }), "mooshroom", None)
                    }
                    _ => (false, String::new(), "", None),
                };
                if !cuts {
                    return Some((may && lives).to_string());
                }
                let mut dropped = Vec::new();
                if may && lives {
                    let (level, at) = (entity.level(&*host)?, entity.position(&*host)?);
                    let shears = ItemStack::of(host.item_key(&Identifier::parse("minecraft:shears").ok()?)?);
                    entity.play_sound(&mut *host, &format!("minecraft:entity.{sound}.shear"), 1.0, 1.0);
                    dropped = level.roll_loot(&mut *host, &format!("minecraft:shearing/{table}"), at, Some(&shears), Some(entity)).ok().flatten().unwrap_or_default();
                    match then {
                        Some((name, now)) => {
                            entity.merge_nbt(&mut *host, Compound::from([(name.into(), Tag::Byte(now))]));
                        }
                        None => {
                            // Another entity takes its place, as it stands.
                            for own in ["Type", "UUID", "stew_effects"] {
                                saved.remove(&own.into());
                            }
                            let dimension = level.dimension().id(&*host)?;
                            if host.summon(&dimension, "minecraft:cow", at, saved).is_none() {
                                dropped.clear();
                            } else {
                                entity.discard(&mut *host);
                            }
                        }
                    }
                }
                bridge::hand(Tag::List(dropped.iter().filter_map(|s| s.to_nbt(&*host)).map(Tag::Compound).collect()));
                Some("tag".to_string())
            }

            /// Its name ("entityname"): "1" when it was given one (a player's is theirs), "0" when it is its type's; then its plain text.
            fn name(host: &mut dyn ServerHost, entity: EntityRef) -> Option<String> {
                let text = entity.name(&*host)?;
                let given = entity_player(&*host, entity).is_some() || entity.nbt(&mut *host).is_some_and(|all| all.contains_key(&"CustomName".into()));
                Some(format!("{} {text}", i32::from(given)))
            }

            /// The players whose air was set, by their entity: how many times, and when it was last set one short. Horizon tells a player's client of their air when it isn't what it last told it, and
            /// that client counts it down by itself under water: air held at 300, as by a scuba tank, would run out there alone (seen in the game, 2026-12-25). So one time in ten it is set one short, which
            /// is told; the mod's Java, asking a tick later, hears what it would be otherwise.
            static AIR: std::sync::Mutex<std::collections::BTreeMap<u32, (u32, Option<i64>)>> = std::sync::Mutex::new(std::collections::BTreeMap::new());

            fn time_of(host: &dyn Host, entity: EntityRef) -> Option<i64> {
                entity.level(host)?.game_time(host)
            }

            fn set_air(host: &mut dyn ServerHost, entity: EntityRef, player: bool, air: i32) -> bool {
                let now = time_of(&*host, entity);
                let short = player && air > 1 && {
                    let mut all = AIR.lock().unwrap_or_else(|e| e.into_inner());
                    let (times, at) = all.entry(entity.id()).or_default();
                    *times += 1;
                    *at = now.filter(|_| *times % 10 == 0);
                    at.is_some()
                };
                entity.set_air_supply(host, air - i32::from(short))
            }

            /// By how much the air of one was set short a tick ago.
            fn short_of(host: &dyn Host, entity: EntityRef) -> i32 {
                let at = AIR.lock().unwrap_or_else(|e| e.into_inner()).get(&entity.id()).and_then(|a| a.1);
                i32::from(at.is_some_and(|at| time_of(host, entity).is_some_and(|now| (at..=at + 1).contains(&now))))
            }

            /// The rest of what one is ("entitymore"), as HorizonFacts reads it.
            pub fn more(host: &dyn Host, entity: EntityRef) -> Option<String> {
                more_with(host, entity, None)
            }

            /// The same, what isn't Horizon's to say there (a client's own copy of its player, of the air they have left) being what their server's (`theirs`) says of it.
            pub fn more_with(host: &dyn Host, entity: EntityRef, theirs: Option<Vec<u16>>) -> Option<String> {
                let theirs = theirs.map(|said| String::from_utf16_lossy(&said)).unwrap_or_default();
                let told = |i: usize, unsaid: bool| if unsaid { theirs.split(' ').nth(i).map(str::to_string) } else { None };
                let living = host.living(entity);
                let unsaid = [
                    (0..3, entity.velocity(host).is_none()),
                    (3..5, entity.rotation(host).is_none()),
                    (5..6, entity.head_yaw(host).is_none()),
                    (6..7, entity.body_yaw(host).is_none()),
                    (7..8, entity.eye_height(host).is_none()),
                    (8..9, entity.fire_ticks(host).is_none()),
                    (9..10, entity.air_supply(host).is_none()),
                    (10..11, entity.max_air_supply(host).is_none()),
                    (11..12, entity.tick_count(host).is_none()),
                    (12..13, living.and_then(|l| l.health(host)).is_none()),
                    (13..14, living.and_then(|l| l.max_health(host)).is_none()),
                    (14..15, living.and_then(|l| l.absorption(host)).is_none()),
                    (15..16, entity.sound_source(host).is_none()),
                ];
                let said = more_of(host, entity)?;
                let fields = said.split(' ').enumerate().map(|(i, field)| told(i, unsaid.iter().any(|u| u.1 && u.0.contains(&i))).unwrap_or_else(|| field.to_string()));
                Some(fields.collect::<Vec<_>>().join(" "))
            }

            fn more_of(host: &dyn Host, entity: EntityRef) -> Option<String> {
                let most = entity.max_air_supply(host).unwrap_or(300);
                let living = host.living(entity);
                let [vx, vy, vz] = entity.velocity(host).unwrap_or_default().map(bits);
                let [yaw, pitch] = entity.rotation(host).unwrap_or_default().map(|a| a.to_bits() as i32);
                let small = |v: Option<f32>| v.unwrap_or(0.0).to_bits() as i32;
                let head = small(entity.head_yaw(host));
                let sounds = match entity.sound_source(host) {
                    Some(SoundSource::Hostile) => "hostile",
                    Some(SoundSource::Players) => "player",
                    Some(SoundSource::Ambient) => "ambient",
                    Some(SoundSource::Weather) => "weather",
                    _ => "neutral",
                };
                Some(format!(
                    "{vx} {vy} {vz} {yaw} {pitch} {head} {} {} {} {} {} {} {} {} {} {sounds}",
                    entity.body_yaw(host).map_or(head, |a| a.to_bits() as i32),
                    (entity.eye_height(host).unwrap_or(0.0) as f32).to_bits() as i32,
                    entity.fire_ticks(host).unwrap_or(-1),
                    entity.air_supply(host).map_or(300, |air| (air + short_of(host, entity)).min(most)),
                    most,
                    entity.tick_count(host).unwrap_or(0),
                    small(living.and_then(|l| l.health(host))),
                    small(living.and_then(|l| l.max_health(host))),
                    small(living.and_then(|l| l.absorption(host))),
                ))
            }

            /// A type's category, whether it doesn't burn, its size ("entitytype"), of one of its entities: a type itself isn't asked of.
            fn entity_type(host: &dyn ServerHost, level: Option<LevelRef>, id: &str) -> Option<String> {
                let one = level?.all_entities(host)?.into_iter().find(|e| e.kind(host).is_some_and(|k| k.id(host) == id))?;
                let category = match one.classification(host)? {
                    MobCategory::Monster => "monster",
                    MobCategory::Creature => "creature",
                    MobCategory::Ambient => "ambient",
                    MobCategory::Axolotls => "axolotls",
                    MobCategory::UndergroundWaterCreature => "underground_water_creature",
                    MobCategory::WaterCreature => "water_creature",
                    MobCategory::WaterAmbient => "water_ambient",
                    MobCategory::Misc => "misc",
                    _ => return None,
                };
                let [wide, high] = one.dimensions(host)?.map(|v| (v as f32).to_bits() as i32);
                Some(format!("{category} {} {wide} {high}", one.fire_immune(host)?))
            }

            """;

    private static final String RAYS = """
            /// A section of a chunk whole: its states, then how many of which in a row, along x, then z, then y (HorizonSections); "-" where it isn't loaded.
            fn box_of(numbers: &[&str]) -> Option<[f64; 6]> {
                let all: Vec<f64> = numbers.iter().filter_map(|n| n.parse().ok()).collect();
                all.try_into().ok()
            }

            /// A roll of a loot table where that is, with that tool, for that one ("-": none).
            fn loot(host: &mut dyn ServerHost, level: Option<LevelRef>, table: &str, at: [&str; 3], whom: &str, tool: &str) -> Option<String> {
                let at = [at[0].parse().ok()?, at[1].parse().ok()?, at[2].parse().ok()?];
                let whom = if whom == "-" { None } else { named(host, whom) };
                let tool = stack(host, tool)?;
                let rolled = level?.roll_loot(&mut *host, table, at, tool.as_ref(), whom).ok()??;
                bridge::hand(Tag::List(rolled.iter().filter_map(|s| s.to_nbt(&*host)).map(Tag::Compound).collect()));
                Some("tag".to_string())
            }

            /// What is asked of a level's blocks besides: `plain` is as long as a text may be here.
            fn of_blocks(host: &mut dyn ServerHost, level: Option<LevelRef>, what: &str, words: &[&str]) -> Told {
                Ok(match (what, words) {
                    // One of the game's ticks now, as its time comes.
                    ("blocktick", [x, y, z]) => level.zip(whole([x, y, z])).map(|(l, at)| l.block_tick(&mut *host, at).to_string()),
                    ("blocksof", about) => level.and_then(|l| blocks_of(host, l, about)),
                    ("section", [x, y, z]) => level.and_then(|l| section(host, l, whole([x, y, z])?, 16)),
                    ("cube", [x, y, z]) => level.and_then(|l| section(host, l, whole([x, y, z])?, 8)),
                    ("validspawn", [state, kind]) => host.block_state_id(&crate::ours(state)).and_then(|s| host.block_states().is_valid_spawn(s, kind)).map(|may| may.to_string()),
                    // The blocks alone, as one who isn't there meets them.
                    ("collides", numbers) => level.and_then(|l| l.has_collisions(&*host, box_of(numbers)?)).map(|met| met.to_string()),
                    ("boxes", numbers) => level.and_then(|l| {
                        let all = l.collision_boxes(&*host, box_of(numbers)?)?;
                        let boxes = all.iter().flatten().map(|v| v.to_string()).collect::<Vec<_>>().join(" ");
                        Some(boxes + &snow_in(&*host, l, box_of(numbers)?))
                    }),
                    ("sectionempty", [x, y, z]) => level.and_then(|l| Some(section_empty(host, l, whole([x, y, z])?).to_string())),
                    ("shape", [x, y, z, how, state]) => level.and_then(|l| {
                        let kind = match *how {
                            "collision" => BlockShapeKind::Collision,
                            "visual" => BlockShapeKind::Visual,
                            _ => BlockShapeKind::Outline,
                        };
                        let boxes = l.block_shape(&*host, host.block_state_id(&crate::ours(state))?, whole([x, y, z])?, kind)?;
                        Some(boxes.iter().map(|b| b.map(|v| v.to_string()).join(" ")).collect::<Vec<_>>().join(";"))
                    }),
                    ("unleash", [key, falls]) => named(host, key).map(|e| e.detach_leash(&mut *host, *falls == "true").to_string()),
                    // Of a server's own data alone: a client's packs have none.
                    ("datafiles", [folder, suffix]) => Some(host.list_resources(PackType::ServerData, folder, suffix).iter().map(|id| id.to_string()).collect::<Vec<_>>().join(",")),
                    ("nameshown", [key]) => named(host, key).and_then(|e| e.custom_name_visible(&*host)).map(|shown| shown.to_string()),
                    ("titles", [key, how, about @ ..]) => player(host, key).and_then(|p| titles(host, p, how, about)),
                    ("bossbar", [id, how, about @ ..]) => boss_bar(host, id, how, about).map(|done| done.to_string()),
                    ("team", [how, of]) => Some(team(host, how, of).unwrap_or_else(|| "-".to_string())),
                    _ => return Err(()),
                })
            }

            /// What shows over a player's screen: a title, the line under it, one over their hotbar, how long they last.
            fn titles(host: &mut dyn ServerHost, player: PlayerRef, how: &str, about: &[&str]) -> Option<String> {
                let done = match (how, about) {
                    ("times", [come, stay, go]) => player.title_times(host, come.parse().ok()?, stay.parse().ok()?, go.parse().ok()?),
                    ("clear", [reset]) => player.clear_title(host, *reset == "true"),
                    (_, json) => {
                        let text = host.text_from_json(&json.join(" ")).ok().flatten()?;
                        match how {
                            "title" => player.title(host, text),
                            "subtitle" => player.subtitle(host, text),
                            _ => player.action_bar(host, text),
                        }
                        .ok()?
                    }
                };
                Some(done.to_string())
            }

            /// The bars the mod's Java has made since this world is open: Horizon would keep them with it.
            fn bar_name(id: &str) -> String {
                format!("{MOD}:horizon_bar/{id}")
            }

            fn boss_bar(host: &mut dyn ServerHost, id: &str, how: &str, about: &[&str]) -> Option<bool> {
                let name = bar_name(id);
                if how == "new" {
                    let text = host.text_from_json(&about.join(" ")).ok().flatten()?;
                    let bar = host.create_boss_bar(&name, text).ok()??;
                    return Some(bar.set_max(host, 100_000));
                }
                let bar = host.boss_bar(&name)?;
                let (one, yes) = (about.first().copied().unwrap_or(""), about.first() == Some(&"true"));
                Some(match how {
                    "name" => {
                        let text = host.text_from_json(&about.join(" ")).ok().flatten()?;
                        bar.set_name(host, text).ok()?
                    }
                    "value" => bar.set_value(host, one.parse().ok()?),
                    "color" => bar.set_color(host, mod_api::BossBarColor::from_name(one)?),
                    "overlay" => bar.set_overlay(host, mod_api::BossBarOverlay::from_name(one)?),
                    "visible" => bar.set_visible(host, yes),
                    "darken" => bar.set_darken_screen(host, yes),
                    "music" => bar.set_play_boss_music(host, yes),
                    "fog" => bar.set_create_world_fog(host, yes),
                    "add" => {
                        let who = player(host, one)?;
                        bar.add_player(host, who)
                    }
                    "drop" => {
                        let who = player(host, one)?;
                        bar.remove_player(host, who)
                    }
                    "remove" => bar.remove(host),
                    _ => return None,
                })
            }

            /// A world opens: the bars an earlier server of the mod's left in it go, as NeoForge's do with their server.
            pub fn forget_bars(host: &mut dyn ServerHost) {
                let ours = bar_name("");
                for bar in host.boss_bars() {
                    if bar.id(&*host).is_some_and(|id| id.starts_with(&ours)) {
                        bar.remove(host);
                    }
                }
            }

            /// A team, by its name, by one of its own, or what it is: Horizon gives none its name.
            fn team(host: &dyn ServerHost, how: &str, of: &str) -> Option<String> {
                static KNOWN: std::sync::Mutex<Vec<TeamRef>> = std::sync::Mutex::new(Vec::new());
                let mut known = KNOWN.lock().unwrap_or_else(|e| e.into_inner());
                if how == "is" {
                    let team = known.get(of.parse::<usize>().ok()?)?.clone();
                    let color = match team.clone().color(host)? {
                        TeamColorSetting::Color(color) => color.name(),
                        _ => "-",
                    };
                    return Some(format!("{} {color}", team.friendly_fire(host)?));
                }
                let found = if how == "named" { host.team(of)? } else { host.team_of(&ScoreHolder::Name(of.to_string()))? };
                let at = known.iter().position(|t| *t == found).unwrap_or_else(|| {
                    known.push(found);
                    known.len() - 1
                });
                Some(at.to_string())
            }

            /// Where some blocks are in the chunks of a box that are loaded: each three numbers.
            fn blocks_of(host: &dyn ServerHost, level: LevelRef, about: &[&str]) -> Option<String> {
                let [x0, z0, x1, z1, blocks] = about else {
                    return None;
                };
                let [x0, z0, x1, z1] = [x0, z0, x1, z1].map(|n| n.parse::<i32>().unwrap_or(0));
                let keys: Vec<BlockKey> = blocks.split(',').filter_map(|id| host.block_key(id)).collect();
                let mut all = Vec::new();
                for z in z0..=z1 {
                    for x in x0..=x1 {
                        let Some(chunk) = level.chunk_ref(host, [x, z]).filter(|c| c.loaded(host)) else {
                            continue;
                        };
                        let sections: std::collections::BTreeSet<i32> = keys.iter().filter_map(|k| chunk.sections_with_block(host, *k)).flatten().collect();
                        for section in sections {
                            for n in 0..4096 {
                                let at = [x * 16 + n % 16, section * 16 + n / 256, z * 16 + n / 16 % 16];
                                if level.block_state(host, at).is_some_and(|s| keys.contains(&s.block())) {
                                    all.extend(at.map(|n| n.to_string()));
                                }
                            }
                        }
                    }
                }
                Some(all.join(" "))
            }

            fn section(host: &dyn ServerHost, level: LevelRef, at: [i32; 3], wide: i32) -> Option<String> {
                if !level.is_loaded(host, at) {
                    return Some("-".to_string());
                }
                let (mut states, mut rows): (Vec<BlockState>, Vec<(usize, u32)>) = (Vec::new(), Vec::new());
                for n in 0..wide * wide * wide {
                    let state = level.block_state(host, [at[0] + n % wide, at[1] + n / (wide * wide), at[2] + n / wide % wide])?;
                    if let Some((which, many)) = rows.last_mut().filter(|(which, _)| states[*which] == state) {
                        let _ = which;
                        *many += 1;
                        continue;
                    }
                    let which = states.iter().position(|s| *s == state).unwrap_or_else(|| {
                        states.push(state);
                        states.len() - 1
                    });
                    rows.push((which, 1));
                }
                let names: Vec<String> = states.into_iter().map(|s| host.block_state_string(s).map(crate::without_arms)).collect::<Option<_>>()?;
                let rows: Vec<String> = rows.iter().map(|(which, many)| format!("{many}:{which}")).collect();
                Some(format!("{}|{}", names.join(";"), rows.join(",")))
            }

            /// Whether there is only air in one; none is loaded there: only air, too.
            /// The size of each of the mod's own that live, as its Java says it is now, by its number: young, grown, larger or smaller; none once it is gone.
            static SIZES: std::sync::Mutex<std::collections::BTreeMap<u32, [f32; 3]>> = std::sync::Mutex::new(std::collections::BTreeMap::new());

            pub fn sized(entity: u32, size: Option<[f32; 3]>) {
                let mut all = SIZES.lock().unwrap_or_else(|e| e.into_inner());
                match size {
                    Some(size) => all.insert(entity, size),
                    None => all.remove(&entity),
                };
            }

            pub fn size(entity: u32) -> Option<[f32; 3]> {
                SIZES.lock().unwrap_or_else(|e| e.into_inner()).get(&entity).copied()
            }

            /// Who was held by a block, how much, and at which of the server's ticks.
            static STUCK: std::sync::Mutex<std::collections::BTreeMap<u32, ([f64; 3], i32)>> = std::sync::Mutex::new(std::collections::BTreeMap::new());

            /// How much one is held back by the blocks it is in, as the mod's Java said of them this turn or the last.
            pub fn held_back(entity: u32) -> Option<[f64; 3]> {
                let now = TICKS.load(std::sync::atomic::Ordering::Relaxed);
                STUCK.lock().unwrap_or_else(|e| e.into_inner()).get(&entity).filter(|(_, at)| now - at <= 1).map(|s| s.0)
            }

            /// The server's ticks, and at which each was last struck by another, for as long as that is remembered.
            pub static TICKS: std::sync::atomic::AtomicI32 = std::sync::atomic::AtomicI32::new(0);
            static STRUCK: std::sync::Mutex<std::collections::BTreeMap<u32, i32>> = std::sync::Mutex::new(std::collections::BTreeMap::new());

            pub fn struck(entity: u32) {
                STRUCK.lock().unwrap_or_else(|e| e.into_inner()).insert(entity, TICKS.load(std::sync::atomic::Ordering::Relaxed));
            }

            /// A tick of the server's is over.
            pub fn ticked() {
                let now = TICKS.fetch_add(1, std::sync::atomic::Ordering::Relaxed);
                if now % 100 == 0 {
                    STRUCK.lock().unwrap_or_else(|e| e.into_inner()).retain(|_, at| now - *at <= 100);
                }
                STUCK.lock().unwrap_or_else(|e| e.into_inner()).retain(|_, (_, at)| now - *at < 1);
            }

            /// Where there is powder snow in a box, after "|": it stops some alone, which its Java says.
            fn snow_in(host: &dyn ServerHost, level: LevelRef, b: [f64; 6]) -> String {
                static SNOW: std::sync::OnceLock<Option<BlockKey>> = std::sync::OnceLock::new();
                let Some(snow) = SNOW.get_or_init(|| host.block_key("minecraft:powder_snow")) else {
                    return String::new();
                };
                let mut at = Vec::new();
                for x in b[0].floor() as i32..=b[3].floor() as i32 {
                    for y in b[1].floor() as i32..=b[4].floor() as i32 {
                        for z in b[2].floor() as i32..=b[5].floor() as i32 {
                            if level.block(host, [x, y, z]) == Some(*snow) {
                                at.push(format!("{x} {y} {z}"));
                            }
                        }
                    }
                }
                if at.is_empty() { String::new() } else { format!("|{}", at.join(" ")) }
            }

            /// How high each fluid stands in a box, from its bottom.
            fn fluids_in(host: &dyn ServerHost, level: LevelRef, b: [f64; 6]) -> String {
                let mut deep: std::collections::BTreeMap<String, f64> = std::collections::BTreeMap::new();
                for x in b[0].floor() as i32..b[3].ceil() as i32 {
                    for y in b[1].floor() as i32..b[4].ceil() as i32 {
                        for z in b[2].floor() as i32..b[5].ceil() as i32 {
                            let Some(high) = level.fluid_height(host, [x, y, z]).filter(|h| *h > 0.0) else {
                                continue;
                            };
                            let top = f64::from(y as f32 + high);
                            let Some(state) = level.fluid_state(host, [x, y, z]).filter(|s| top >= b[1] && !s.is_empty()) else {
                                continue;
                            };
                            let there = deep.entry(state.fluid.id(host)).or_insert(0.0);
                            *there = there.max(top - b[1]);
                        }
                    }
                }
                deep.iter().map(|(id, high)| format!("{id} {high}")).collect::<Vec<_>>().join(";")
            }

            fn section_empty(host: &dyn ServerHost, level: LevelRef, at: [i32; 3]) -> bool {
                let mut air: Option<BlockState> = None;
                !level.is_loaded(host, at)
                    || (0..4096).all(|n| {
                        let Some(state) = level.block_state(host, [at[0] + (n & 15), at[1] + (n >> 8), at[2] + (n >> 4 & 15)]) else {
                            return true;
                        };
                        if air == Some(state) {
                            return true;
                        }
                        let is = host.block_state_string(state).is_none_or(|s| matches!(s.as_str(), "minecraft:air" | "minecraft:cave_air" | "minecraft:void_air"));
                        if is {
                            air = Some(state);
                        }
                        is
                    })
            }

            // ---- rays

            /// Level.clip: the first block whose shape the ray meets ("x y z face", where, whether from inside), or "-". Horizon's own for the blocks; the
            /// fluids a ray may stop at besides are looked for along it, up to there. A ray that leaves what is loaded is a miss from there on.
            pub fn clip(host: &dyn Host, level: LevelRef, from: [&str; 3], to: [&str; 3], shape: &str, fluid: &str) -> Option<String> {
                let (from, to) = ([real(from[0])?, real(from[1])?, real(from[2])?], [real(to[0])?, real(to[1])?, real(to[2])?]);
                let blocks = if shape == "outline" { ClipBlock::Outline } else { ClipBlock::Collider };
                let shapes = if shape == "outline" { BlockShapeKind::Outline } else { BlockShapeKind::Collision };
                let mut hit = match level.clip(host, from, to, blocks, ClipFluid::None) {
                    Some(hit) if hit.miss || hit.world_border => None,
                    Some(hit) => {
                        let face = match hit.face {
                            BlockFace::Down => "down",
                            BlockFace::Up => "up",
                            BlockFace::North => "north",
                            BlockFace::South => "south",
                            BlockFace::West => "west",
                            _ => "east",
                        };
                        Some((hit.block, face, hit.location, hit.inside))
                    }
                    // It couldn't: a column that isn't loaded, a shape that moves. Block by block, then.
                    None => cells(from, to).into_iter().take_while(|cell| level.is_loaded(host, *cell) || !in_height(host, level, *cell)).find_map(|cell| {
                        let state = level.block_state(host, cell)?;
                        let boxes = level.block_shape(host, state, cell, shapes)?;
                        first(&boxes, cell, from, to).map(|(face, at, inside)| (cell, face, at, inside))
                    }),
                };
                if fluid != "none" {
                    let far = |at: &[f64; 3]| (0..3).map(|i| (at[i] - from[i]).powi(2)).sum::<f64>();
                    let end = hit.as_ref().map_or(to, |h| h.2);
                    let wet = cells(from, end).into_iter().filter(|cell| level.is_loaded(host, *cell)).find_map(|cell| {
                        let state = level.fluid_state(host, cell).filter(|s| !s.is_empty())?;
                        let stops = match fluid {
                            "source_only" => state.source,
                            "water" => host.fluid_in_tag(&state.fluid.id(host), "minecraft:water") == Some(true),
                            _ => true,
                        };
                        let boxes = if stops { level.fluid_shape(host, cell)? } else { return None };
                        first(&boxes, cell, from, to).map(|(face, at, inside)| (cell, face, at, inside))
                    });
                    if let Some(wet) = wet {
                        if hit.as_ref().is_none_or(|h| far(&wet.2) < far(&h.2)) {
                            hit = Some(wet);
                        }
                    }
                }
                Some(match hit {
                    None => "-".to_string(),
                    Some(([x, y, z], face, at, inside)) => format!("{x} {y} {z} {face} {} {} {} {inside}", bits(at[0]), bits(at[1]), bits(at[2])),
                })
            }

            fn in_height(host: &dyn Host, level: LevelRef, cell: [i32; 3]) -> bool {
                level.height(host).is_some_and(|(low, height)| cell[1] >= low && cell[1] < low + height)
            }

            /// The blocks a segment goes through, in order.
            fn cells(from: [f64; 3], to: [f64; 3]) -> Vec<[i32; 3]> {
                // The game's own begins and ends a hair outside the segment, so that one along a face is in the block it leaves.
                let hair = |a: f64, b: f64| a + (b - a) * -1.0e-7;
                let (a, b): ([f64; 3], [f64; 3]) = (std::array::from_fn(|i| hair(from[i], to[i])), std::array::from_fn(|i| hair(to[i], from[i])));
                let mut cell: [i32; 3] = a.map(|v| v.floor() as i32);
                let mut all = vec![cell];
                let way: [f64; 3] = std::array::from_fn(|i| b[i] - a[i]);
                let step = way.map(|w| if w > 0.0 { 1 } else if w < 0.0 { -1 } else { 0 });
                let each: [f64; 3] = std::array::from_fn(|i| if step[i] == 0 { f64::MAX } else { f64::from(step[i]) / way[i] });
                let mut next: [f64; 3] = std::array::from_fn(|i| {
                    let part = a[i] - a[i].floor();
                    if step[i] == 0 { f64::MAX } else { each[i] * if step[i] > 0 { 1.0 - part } else { part } }
                });
                while next.iter().any(|n| *n <= 1.0) && all.len() < 4096 {
                    let i = if next[0] < next[1] { if next[0] < next[2] { 0 } else { 2 } } else if next[1] < next[2] { 1 } else { 2 };
                    cell[i] += step[i];
                    next[i] += each[i];
                    all.push(cell);
                }
                all
            }

            /// Where a ray first meets one of a block's boxes: through which face, the point, whether it began inside.
            fn first(boxes: &[[f64; 6]], cell: [i32; 3], from: [f64; 3], to: [f64; 3]) -> Option<(&'static str, [f64; 3], bool)> {
                let way: [f64; 3] = std::array::from_fn(|i| to[i] - from[i]);
                if boxes.is_empty() || way.iter().map(|w| w * w).sum::<f64>() < 1.0e-7 {
                    return None;
                }
                let faces = [["west", "east"], ["down", "up"], ["north", "south"]];
                // From a hair along the ray: a ray that begins in a shape meets it there, on the face it comes from.
                let inner: [f64; 3] = std::array::from_fn(|i| from[i] + way[i] * 0.001 - f64::from(cell[i]));
                if boxes.iter().any(|b| (0..3).all(|i| inner[i] >= b[i] && inner[i] < b[i + 3])) {
                    let i = (0..3).fold(0, |most, i| if way[i].abs() > way[most].abs() { i } else { most });
                    let face = faces[i][usize::from(way[i] < 0.0)];
                    return Some((face, std::array::from_fn(|i| inner[i] + f64::from(cell[i])), true));
                }
                let mut best: Option<(f64, &'static str)> = None;
                for b in boxes {
                    for i in 0..3 {
                        if way[i] == 0.0 {
                            continue;
                        }
                        let side = if way[i] > 0.0 { b[i] } else { b[i + 3] } + f64::from(cell[i]);
                        let part = (side - from[i]) / way[i];
                        let on = |k: usize| {
                            let at = from[k] + part * way[k] - f64::from(cell[k]);
                            b[k] - 1.0e-7 < at && at < b[k + 3] + 1.0e-7
                        };
                        if part > 0.0 && part < best.map_or(1.0, |x| x.0) && on((i + 1) % 3) && on((i + 2) % 3) {
                            best = Some((part, faces[i][usize::from(way[i] < 0.0)]));
                        }
                    }
                }
                best.map(|(part, face)| (face, std::array::from_fn(|i| from[i] + part * way[i]), false))
            }

            // ---- a level's events

            /// Level.levelEvent for no one: a sound or particles by number, `about` a state for those that are about one, else a number.
            fn level_event(host: &mut dyn ServerHost, level: LevelRef, id: &str, at: [&str; 3], about: &str) -> Option<String> {
                let pos = [at[0].parse().ok()?, at[1].parse().ok()?, at[2].parse().ok()?];
                let id: i32 = id.parse().ok()?;
                let data = if matches!(id, 2001 | 2014 | 3008) { number_of(host, about)? } else { about.parse().ok()? };
                Some(level.level_event(&mut *host, id, pos, data).to_string())
            }

            /// The number of a state among all the game has (Block.BLOCK_STATE_REGISTRY's): its blocks' states one after another, in the order they are registered.
            fn number_of(host: &dyn ServerHost, state: &str) -> Option<i32> {
                static FIRST: std::sync::OnceLock<std::collections::HashMap<BlockKey, u32>> = std::sync::OnceLock::new();
                let state = host.block_state_id(&crate::ours(state))?;
                let first = FIRST.get_or_init(|| {
                    let states = host.block_states();
                    let mut next = 0;
                    host.block_keys()
                        .into_iter()
                        .map(|key| {
                            let first = next;
                            next += states.states_of(key).map_or(0, |all| all.len());
                            (key, first)
                        })
                        .collect()
                });
                Some((first.get(&state.block())? + u32::from(state.ordinal())) as i32)
            }
            """;
}
