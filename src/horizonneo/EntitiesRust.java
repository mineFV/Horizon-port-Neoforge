package horizonneo;

/**
 * `src/entities.rs` of an SDK package: what the mod's Java asks of Horizon's entities, players, rays and drops (game/'s HorizonEntities,
 * HorizonFacts, HorizonStack, HorizonWorld), answered through Horizon's API; `lib.rs`'s `answer` hands it the questions it knows.
 */
final class EntitiesRust {
    private EntitiesRust() {}

    static final String FILE = "src/entities.rs";

    /** Apart, for a constant's size (65535 bytes at most). */
    static String text() {
        return ANSWERS + FACTS + RAYS;
    }

    private static final String ANSWERS = """
            //! What the mod's Java asks of the entities of Horizon's world (its HorizonEntities): who is there, what they are and do, what they
            //! wear, what harms them; of its players besides; what a ray meets, what a block drops. Numbers that aren't whole go as their bits.
            use crate::bridge;
            use mod_api::{
                ActiveEffect, AttributeModifier, AttributeOperation, BlockFace, BlockKey, BlockShapeKind, BlockState, ClipBlock, ClipFluid, Compound,
                EntityRef, EntityUuid, EquipmentSlot, ExplosionInteraction, ExplosionSettings, GameRuleValue, Hand, HostBlockStates, Identifier, ItemStack, LevelRef,
                MobCategory, ModifierLifetime, PackType, PlayerRef, ServerHost, SoundSource, StatType, SupportType, Tag,
            };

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

            fn slot(name: &str) -> Option<EquipmentSlot> {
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
                    "setitem" => match texts(2).as_slice() {
                        [which, item] => set_item(host, which, item),
                        _ => None,
                    },
                    "additem" => match texts(9).as_slice() {
                        [x, y, z, dx, dy, dz, delay, target, item] => add_item(host, level, [x, y, z], [dx, dy, dz], delay, target, item),
                        _ => None,
                    },
                    "drops" => match texts(5).as_slice() {
                        [x, y, z, breaker, tool] => drops(host, level, [x, y, z], breaker, tool),
                        _ => None,
                    },
                    _ => return plain(host, level, what, &rest.split(' ').collect::<Vec<_>>()),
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

            fn plain(host: &mut dyn ServerHost, level: Option<LevelRef>, what: &str, words: &[&str]) -> Told {
                Ok(match (what, words) {
                    // ---- who is there
                    ("entity", [key]) => Some(named(host, key).and_then(|e| facts(host, e)).unwrap_or_else(|| "-".to_string())),
                    ("entitymore", [key]) => Some(named(host, key).and_then(|e| more(host, e)).unwrap_or_else(|| "-".to_string())),
                    ("entityname", [key]) => Some(named(host, key).and_then(|e| name(host, e)).unwrap_or_else(|| "-".to_string())),
                    ("entitiesin", [x0, y0, z0, x1, y1, z1]) => entities_in(host, level, [x0, y0, z0], [x1, y1, z1]),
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
                    ("air", [key, air]) => named(host, key).and_then(|e| Some(e.set_air_supply(&mut *host, air.parse().ok()?).to_string())),
                    ("resetfall", [key]) => named(host, key).map(|e| e.reset_fall_distance(&mut *host).to_string()),
                    ("discard", [key]) => named(host, key).map(|e| e.discard(&mut *host).to_string()),
                    ("unride", [key]) => named(host, key).map(|e| e.stop_riding(&mut *host).to_string()),
                    ("immune", [key, kind]) => named(host, key).map(|e| immune(host, e, kind).to_string()),
                    ("hurt", [key, kind, amount, by, direct]) => hurt(host, key, kind, amount, by, direct),
                    ("lightning", [x, y, z, only]) => level.and_then(|l| Some(l.strike_lightning(&mut *host, [real(x)?, real(y)?, real(z)?], *only == "true").to_string())),
                    // ---- the living
                    ("equipment", [key, worn]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| {
                        let there = l.equipment(&*host, slot(worn)?);
                        hand_stack(host, there)
                    }),
                    ("using", [key]) => named(host, key).and_then(|e| host.living(e)).map(|l| match l.used_item_hand(&*host) {
                        None => "-".to_string(),
                        Some(hand) => format!("{} {}", if matches!(hand, Hand::Off) { "off_hand" } else { "main_hand" }, l.item_use_remaining(&*host).unwrap_or(0)),
                    }),
                    ("use", [key, which]) => named(host, key).and_then(|e| host.living(e)).map(|l| l.start_using_item(&mut *host, hand(which)).to_string()),
                    ("release", [key]) => named(host, key).and_then(|e| host.living(e)).map(|l| l.release_using_item(&mut *host).to_string()),
                    ("swing", [key, which, itself]) => named(host, key).and_then(|e| host.living(e)).map(|l| l.swing(&mut *host, hand(which), *itself == "true").to_string()),
                    ("health", [key, amount]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| Some(l.set_health(&mut *host, small(amount)?).to_string())),
                    ("heal", [key, amount]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| Some(l.heal(&mut *host, small(amount)?).to_string())),
                    ("wear", [key, worn, points]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| {
                        l.hurt_and_break(&mut *host, slot(worn)?, points.parse().ok()?);
                        Some("true".to_string())
                    }),
                    ("attribute", [key, name]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| l.attribute_value(&*host, name)).map(|v| bits(v).to_string()),
                    ("attributebase", [key, name]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| l.attribute_base(&*host, name)).map(|v| bits(v).to_string()),
                    ("setattributebase", [key, name, value]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| {
                        Some(l.set_attribute_base(&mut *host, name, f64::from_bits(value.parse::<i64>().ok()? as u64)).to_string())
                    }),
                    ("modifiers", [key, name]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| l.attribute_modifiers(&*host, name)).map(|all| {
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
                    }),
                    ("addmodifier", [key, name, id, amount, how, kept]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| {
                        let operation = match *how {
                            "0" => AttributeOperation::AddValue,
                            "1" => AttributeOperation::AddMultipliedBase,
                            "2" => AttributeOperation::AddMultipliedTotal,
                            _ => return None,
                        };
                        let modifier = AttributeModifier::new(Identifier::parse(id).ok()?, f64::from_bits(amount.parse::<i64>().ok()? as u64), operation);
                        let lasts = if *kept == "true" { ModifierLifetime::Permanent } else { ModifierLifetime::Transient };
                        Some(l.add_attribute_modifier(&mut *host, name, modifier, lasts).to_string())
                    }),
                    ("removemodifier", [key, name, id]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| {
                        Some(l.remove_attribute_modifier(&mut *host, name, &Identifier::parse(id).ok()?).to_string())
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
                    ("abilities", [key]) => player(host, key).and_then(|p| p.abilities(&*host)).map(|a| format!("{} {} {} {} {}", a.may_fly, a.flying, a.invulnerable, a.instabuild, a.may_build)),
                    ("setabilities", [key, may_fly, flying, invulnerable, instabuild, may_build]) => player(host, key).and_then(|p| {
                        let mut now = p.abilities(&*host)?;
                        now.may_fly = *may_fly == "true";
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
                    ("fed", [key]) => player(host, key).and_then(|p| p.food(&*host)).map(|f| format!("{} {} {}", f.level, f.saturation.to_bits() as i32, f.exhaustion.to_bits() as i32)),
                    ("feed", [key, how, amount @ ..]) => player(host, key).and_then(|p| feed(host, p, how, amount)).map(|done| done.to_string()),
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
                    ("effects", [key]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| l.effects(&*host)).map(|all| {
                        let line = |e: &ActiveEffect| format!("{} {} {} {} {} {}", e.id.id(&*host), e.duration, e.amplifier, e.ambient, e.visible, e.show_icon);
                        all.iter().map(line).collect::<Vec<_>>().join("\\n")
                    }),
                    ("effect", [key, about @ ..]) => effect(host, key, about, true),
                    ("addeffect", [key, about @ ..]) => effect(host, key, about, false),
                    ("removeeffect", [key, id]) => named(host, key).and_then(|e| host.living(e)).and_then(|l| {
                        let id = host.effect_key(id)?;
                        Some(l.remove_effect(&mut *host, id).to_string())
                    }),
                    ("knowsrecipe", [key, id]) => player(host, key).and_then(|p| p.has_discovered_recipe(&*host, id)).map(|b| b.to_string()),
                    ("playerbreaks", [key, x, y, z, _drops]) => player(host, key).and_then(|p| Some(p.destroy_block(&mut *host, whole([x, y, z])?, false).to_string())),
                    // ---- the level
                    ("section", [x, y, z]) => level.and_then(|l| section(host, l, whole([x, y, z])?)),
                    ("sectionempty", [x, y, z]) => level.and_then(|l| Some(section_empty(host, l, whole([x, y, z])?).to_string())),
                    ("shape", [x, y, z, how, state]) => level.and_then(|l| {
                        let kind = if *how == "collision" { BlockShapeKind::Collision } else { BlockShapeKind::Outline };
                        let boxes = l.block_shape(&*host, host.block_state_id(state)?, whole([x, y, z])?, kind)?;
                        Some(boxes.iter().map(|b| b.map(|v| v.to_string()).join(" ")).collect::<Vec<_>>().join(";"))
                    }),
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
                    ("inborder", [x, z]) => level.and_then(|l| l.world_border(&*host)).and_then(|[cx, cz, wide, _]| {
                        let within = |v: f64, middle: f64| v >= middle - wide / 2.0 && v < middle + wide / 2.0;
                        Some((within(real(x)?, cx) && within(real(z)?, cz)).to_string())
                    }),
                    ("explode", [x, y, z, about @ ..]) => level.and_then(|l| explode(host, l, None, [x, y, z], about)),
                    ("explodeblock", [bx, by, bz, x, y, z, about @ ..]) => level.and_then(|l| explode(host, l, Some(whole([bx, by, bz])?), [x, y, z], about)),
                    ("tnt", [x, y, z, angle]) => level.and_then(|l| lit(host, l, whole([x, y, z])?, real(angle)?)),
                    ("clip", [x0, y0, z0, x1, y1, z1, shape, fluid]) => level.and_then(|l| clip(host, l, [x0, y0, z0], [x1, y1, z1], shape, fluid)),
                    ("levelevent", [id, x, y, z, about]) => level.and_then(|l| level_event(host, l, id, [x, y, z], about)),
                    ("worn", [id]) => Identifier::parse(id).ok().and_then(|id| host.item_key(&id)).map(|key| {
                        let slot = host.item_default_component(key, "minecraft:equippable").and_then(|e| e.get("slot").cloned());
                        if let Some(Tag::String(slot)) = slot { String::from_utf16_lossy(&slot.0) } else { "-".to_string() }
                    }),
                    ("resource", [id]) => Some(match Identifier::parse(id).ok().and_then(|id| host.resource(PackType::ServerData, &id)) {
                        Some(file) => format!("={}", String::from_utf8_lossy(&file)),
                        None => "-".to_string(),
                    }),
                    ("intag", [registry, id, tag]) => {
                        let registry = if registry.contains(':') { registry.to_string() } else { format!("minecraft:{registry}") };
                        host.registry_entry(&registry, id).and_then(|e| host.registry_entry_in_tag(&e, tag)).map(|b| b.to_string())
                    }
                    _ => return Err(()),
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
                Some(whom.hurt(&mut *host, kind, small(amount)?, by, direct).unwrap_or(false).to_string())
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
                let host: &dyn ServerHost = &*host;
                let kind = entity.kind(host)?.id(host);
                let living = host.living(entity);
                let player = entity_player(host, entity);
                let mut is = String::from("_");
                let mut say = |letter: char, yes: Option<bool>| {
                    if yes == Some(true) {
                        is.push(letter);
                    }
                };
                let part = kind == "minecraft:ender_dragon" && living.is_none();
                say('P', Some(player.is_some()));
                say('L', Some(living.is_some()));
                say('M', Some(host.mob(entity).is_some()));
                say('I', Some(host.item_entity(entity).is_some()));
                say('J', Some(host.projectile(entity).is_some()));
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
                if let Some(l) = living {
                    say('B', l.baby(host));
                    say('Z', l.is_sleeping(host));
                    say('H', l.is_gliding(host));
                    say('E', l.is_blocking(host));
                }
                say('f', player.and_then(|p| p.is_fake(host)));
                let at = entity.position(host)?;
                let [low, high] = entity.bounding_box(host)?;
                let numbers: Vec<String> = at.iter().chain(&low).chain(&high).map(|v| bits(*v).to_string()).collect();
                Some(format!("{} {kind} {} {} {is} {}", entity.id(), (uuid >> 64) as i64, uuid as i64, numbers.join(" ")))
            }

            fn entity_player(host: &dyn ServerHost, entity: EntityRef) -> Option<PlayerRef> {
                let level = entity.level(host)?;
                level.online_players(host)?.into_iter().find(|p| p.entity() == entity)
            }

            /// Its name ("entityname"): "1" when it was given one (a player's is theirs), "0" when it is its type's; then its plain text.
            fn name(host: &mut dyn ServerHost, entity: EntityRef) -> Option<String> {
                let text = entity.name(&*host)?;
                let given = entity_player(&*host, entity).is_some() || entity.nbt(&mut *host).is_some_and(|all| all.contains_key(&"CustomName".into()));
                Some(format!("{} {text}", i32::from(given)))
            }

            /// The rest of what one is ("entitymore"), as HorizonFacts reads it.
            fn more(host: &dyn ServerHost, entity: EntityRef) -> Option<String> {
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
                    entity.air_supply(host).unwrap_or(300),
                    entity.max_air_supply(host).unwrap_or(300),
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
            fn section(host: &dyn ServerHost, level: LevelRef, at: [i32; 3]) -> Option<String> {
                if !level.is_loaded(host, at) {
                    return Some("-".to_string());
                }
                let (mut states, mut rows): (Vec<BlockState>, Vec<(usize, u32)>) = (Vec::new(), Vec::new());
                for n in 0..4096 {
                    let state = level.block_state(host, [at[0] + (n & 15), at[1] + (n >> 8), at[2] + (n >> 4 & 15)])?;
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
                let names: Vec<String> = states.into_iter().map(|s| host.block_state_string(s)).collect::<Option<_>>()?;
                let rows: Vec<String> = rows.iter().map(|(which, many)| format!("{many}:{which}")).collect();
                Some(format!("{}|{}", names.join(";"), rows.join(",")))
            }

            /// Whether there is only air in one; none is loaded there: only air, too.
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
            fn clip(host: &dyn ServerHost, level: LevelRef, from: [&str; 3], to: [&str; 3], shape: &str, fluid: &str) -> Option<String> {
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

            fn in_height(host: &dyn ServerHost, level: LevelRef, cell: [i32; 3]) -> bool {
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
                let state = host.block_state_id(state)?;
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
