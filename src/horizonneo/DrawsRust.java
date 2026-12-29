package horizonneo;

/**
 * `draws.rs` of the SDK package: what the mod's own renderers draw in the world, block entities, entities and particles, which its
 * translated Java writes down once a frame (bridge.rs, world_frame; HorizonPainter), drawn through Horizon's API: what lets nothing
 * through as faces of the block's, what lets what is behind through by a render pipeline for each picture.
 */
final class DrawsRust {
    private DrawsRust() {}

    static final String FILE = "src/draws.rs";
    /** The fragment shaders of the pipelines, by the name each is asked for: a picture in the quad's colour, and the colour alone. */
    static final String[][] SHADERS = {
        {"horizon_port_picture", "// A picture in the quad's colour. Written by horizon-port-neoforge.\nfn pipeline_fragment(in: PipelineInput) -> vec4<f32> {\n    return pipeline_texture(in.uv) * in.color;\n}\n"},
        {"horizon_port_color", "// The quad's colour. Written by horizon-port-neoforge.\nfn pipeline_fragment(in: PipelineInput) -> vec4<f32> {\n    return in.color;\n}\n"},
    };

    /** For the mod `id`. */
    static String module(String id) {
        return TEMPLATE.replace("{MOD}", id);
    }

    private static final String TEMPLATE = """
            //! What the mod's own renderers draw in the world. Once a frame, before Horizon asks what each block entity looks like
            //! (`camera_pose`), the mod's Java draws those that were in view in the last one (bridge.rs, world_frame), its own
            //! entities that Horizon draws none of, and its particles: what it writes down is drawn when Horizon asks. In single
            //! player alone: another client has none of the mod's objects. Written by horizon-port-neoforge.
            use std::collections::{BTreeMap, BTreeSet, HashMap};
            use std::sync::atomic::{AtomicBool, AtomicU32, Ordering};
            use std::sync::{Arc, Mutex, MutexGuard};

            use mod_api::text::Text;
            use mod_api::{
                BlockEntityDrawContext, BlockEntityRenderBoundingBoxEvent, BlockEntitySubmitEvent, CameraPoseEvent, ClientHost, Compound, CrosshairTarget, EntityRef, EquipmentSlot, EntityLayers, EntityRenderLayer, EntityRenderState, EntityRenderer, FogData, GameMode, HumanoidPart, Identifier, LayerTarget, PartPose, PlayerModel, PlayerRef, PosedParts, RenderArmEvent, RenderLivingPreEvent, ItemDisplayContext, ItemResource,
                ItemStack, LightLayer, ModelPart, PackType, ParticleKey, ParticleOptions, PipelineBlend, PipelineQuad, PipelineTexture, RegisterEntityRenderersEvent, Registrar, RegisterRenderPipelinesEvent, RenderLevelStage, RenderLevelStageEvent,
                RenderPipeline, RenderPipelineRef, Tag, TooltipElement, WorldDepth, WorldLine, WorldQuad,
            };

            use crate::bridge::{self, Painted, Seen};
            use crate::types;

            /// How corners are drawn, as HorizonPainter says it: the bits.
            const THROUGH_BY_ALPHA: i32 = 1;
            const ADDED: i32 = 2;
            const LIT: i32 = 4;
            const OVER_ALL: i32 = 16;
            const LINES: i32 = 32;

            /// What is drawn now, and asked of the mod's Java.
            #[derive(Default)]
            struct World {
                /// The block entity types the mod draws, each with how far, once its Java was asked; None before.
                types: Option<BTreeMap<String, f32>>,
                /// Those Horizon asked about in this frame, for the next: the light at each.
                wanted: BTreeMap<[i32; 3], u32>,
                drawn: HashMap<[i32; 3], Vec<Made>>,
                /// How far each draws from its block's corner.
                bounds: HashMap<[i32; 3], [f32; 6]>,
                /// The colours the mod's Java gives a block's faces here, where its server couldn't say them (HorizonBridge.tints); whether they were asked for since they were last drawn.
                tints: HashMap<[i32; 3], (Vec<i32>, bool)>,
                /// The mod's own entities Horizon drew in this frame, for the next, by its number; what was drawn of each; and where each was
                /// at the last two ticks of the client's.
                seen: BTreeMap<u32, Seen>,
                /// Which way the head of each of the mod's own that live was turned as it was last drawn.
                heads: BTreeMap<u32, f32>,
                entities: HashMap<u32, Vec<Made>>,
                places: HashMap<u32, [[f64; 3]; 2]>,
                /// What the player who plays here wears of the mod's, as its Java draws it over them; and what others do, by their numbers, that were drawn lately.
                worn: Worn,
                others: HashMap<u32, Worn>,
                /// How much the sky lights what it is on, and where the eye is, in this frame.
                sky: f32,
                eye: [f64; 3],
                /// What lets what is behind through, in the world, of this frame: drawn once its translucent blocks are.
                late: Vec<Late>,
                /// The pipelines, by picture and by how what is behind shows through; found again once the resources are read.
                pipelines: HashMap<(String, bool), Option<RenderPipelineRef>>,
            }

            /// How far apart the parts of a body are as the mod's Java draws over them (HorizonWorn.APART), and which those are, in its order.
            const APART: f32 = 64.0;
            const PARTS: [HumanoidPart; 6] = [HumanoidPart::Head, HumanoidPart::Body, HumanoidPart::RightArm, HumanoidPart::LeftArm, HumanoidPart::RightLeg, HumanoidPart::LeftLeg];
            /// A player is drawn a little smaller than their model.
            const PLAYER_SCALE: f32 = 0.9375;

            #[derive(Default)]
            struct Worn {
                /// The player's number; the arms of the model Horizon drew them with, once it did (false, a mob's); the client's tick it last did.
                player: Option<u32>,
                slim: Option<bool>,
                seen: u32,
                /// What they wore as it was last asked, and the client's tick then.
                of: Vec<Option<Compound>>,
                at: u32,
                /// The parts of their own body hidden under it; what is drawn over each of PARTS, from that part's own place.
                hidden: Vec<HumanoidPart>,
                parts: Vec<Vec<Painted>>,
                /// What is drawn in the place of their right arm and of their left, as they see them; None: Horizon's own.
                arms: [Option<Vec<Painted>>; 2],
            }

            /// Corners drawn late: of one picture ("": none).
            struct Late {
                picture: String,
                added: bool,
                over_all: bool,
                quads: Vec<PipelineQuad>,
                lines: Vec<WorldLine>,
                /// How far its middle is from the eye: the furthest first.
                far: f64,
            }

            static WORLD: Mutex<Option<World>> = Mutex::new(None);
            /// The client's ticks since the last frame.
            static TICKS: AtomicU32 = AtomicU32::new(0);
            /// All of them.
            static ALL_TICKS: AtomicU32 = AtomicU32::new(0);
            /// The mod drew its own outline of the block looked at in this frame, in the place of Horizon's.
            static OUTLINED: AtomicBool = AtomicBool::new(false);

            /// The fog where the eye is, in a fluid of the mod's: its colour, where it begins and ends.
            static FOG: Mutex<Option<[f32; 5]>> = Mutex::new(None);

            pub fn fog_color(rgb: &mut [f32; 3]) {
                if let Some([r, g, b, ..]) = *lock(&FOG) {
                    *rgb = [r, g, b].map(|c| c.clamp(0.0, 1.0));
                }
            }

            pub fn fog(fog: &mut FogData) {
                if let Some([.., start, end]) = *lock(&FOG) {
                    fog.environmental_start = start;
                    fog.environmental_end = end;
                }
            }

            pub fn outlined() -> bool {
                OUTLINED.load(Ordering::Relaxed)
            }

            fn world() -> MutexGuard<'static, Option<World>> {
                let mut kept = WORLD.lock().unwrap_or_else(|e| e.into_inner());
                kept.get_or_insert_with(World::default);
                kept
            }

            /// The game's own particles the mod's may make (ParticleTypes' stand-in), each requested as the package registers, by its id.
            const PARTICLES: [&str; 3] = ["minecraft:smoke", "minecraft:portal", "minecraft:dust"];
            static KEYS: Mutex<Vec<ParticleKey>> = Mutex::new(Vec::new());
            /// Those its Java made since the client's last tick: what, where, how fast.
            static MADE: Mutex<Vec<(ParticleOptions, [f64; 3], [f64; 3])>> = Mutex::new(Vec::new());

            pub fn register(registrar: &mut dyn Registrar) {
                *lock(&KEYS) = PARTICLES.iter().map(|id| registrar.particle_key(id)).collect();
            }

            fn lock<T>(m: &Mutex<T>) -> MutexGuard<'_, T> {
                m.lock().unwrap_or_else(|e| e.into_inner())
            }

            /// One of them as the mod's Java names it: its id, then a dust's red, green, blue and scale.
            pub fn particle(words: &[&str]) -> Option<ParticleOptions> {
                let named = *words.first()?;
                let key = *lock(&KEYS).get(PARTICLES.iter().position(|id| *id == named)?)?;
                match words {
                    [_, r, g, b, scale] => Some(ParticleOptions::dust(key, [r.parse().ok()?, g.parse().ok()?, b.parse().ok()?], scale.parse().ok()?)),
                    [_] => Some(ParticleOptions::simple(key)),
                    _ => None,
                }
            }

            /// The client went on by a tick.
            pub fn ticked(host: &mut dyn ClientHost) {
                TICKS.fetch_add(1, Ordering::Relaxed);
                let lived = ALL_TICKS.fetch_add(1, Ordering::Relaxed);
                if host.local_player().is_none() && lived > 0 {
                    ALL_TICKS.store(0, Ordering::Relaxed);
                }
                for (options, at, speed) in std::mem::take(&mut *lock(&MADE)) {
                    host.add_particle(&options, at, speed);
                }
            }

            /// How many ticks the client has run in this world.
            pub fn ticks() -> u32 {
                ALL_TICKS.load(Ordering::Relaxed)
            }

            /// Whether the mod draws that block entity type itself; None until its Java said which it does.
            pub fn draws(id: &str) -> Option<bool> {
                Some(world().as_ref()?.types.as_ref()?.contains_key(id))
            }

            /// How far away one of that type is drawn; None when the mod's Java doesn't draw it.
            pub fn distance(id: &str) -> Option<f32> {
                world().as_ref()?.types.as_ref()?.get(id).copied()
            }

            /// The pipelines of the pictures the mod's renderers may draw with (types.rs, PAINTED): each optional: a picture no atlas has draws nothing.
            pub fn pipelines(event: &mut RegisterRenderPipelinesEvent<'_>) {
                for added in [false, true] {
                    let blend = || if added { PipelineBlend::Additive } else { PipelineBlend::Translucent };
                    if let (Some(id), Ok(shader)) = (pipeline("", added), Identifier::parse("{MOD}:horizon_port_color")) {
                        event.pipelines.push(RenderPipeline::new(id, shader, blend(), WorldDepth::Tested).optional());
                    }
                    let squared: Vec<String> = types::SQUARED.iter().map(|s| format!("{}_square", s.0)).collect();
                    for picture in types::PAINTED.iter().map(|p| p.1).chain(squared.iter().map(String::as_str)) {
                        if let (Some(id), Ok(shader), Ok(texture)) = (pipeline(picture, added), Identifier::parse("{MOD}:horizon_port_picture"), Identifier::parse(picture)) {
                            event.pipelines.push(RenderPipeline::new(id, shader, blend(), WorldDepth::Tested).textured(PipelineTexture::Sprite(texture)).optional());
                        }
                    }
                }
            }

            /// The name of a picture's pipeline.
            fn pipeline(picture: &str, added: bool) -> Option<Identifier> {
                Identifier::parse(&format!("{MOD}:{}{}", if added { "added/" } else { "through/" }, picture.replace(':', "/"))).ok()
            }

            /// The mod's own entities that live are drawn by its own renderers (types.rs, ENTITIES); Horizon knows nothing of the others, drawn with the rest (HorizonClient.entities).
            pub fn entities(event: &mut RegisterEntityRenderersEvent<'_>) {
                for own in types::ENTITIES.iter().filter(|e| e.1) {
                    event.renderers.register(own.0.to_string(), Arc::new(Own));
                }
            }

            /// One of the mod's own entities, drawn as its renderer drew it for this frame; and it is drawn for the next.
            struct Own;

            impl EntityRenderer for Own {
                fn submit(&self, state: &EntityRenderState, draw: &mut dyn BlockEntityDrawContext) -> Result<(), String> {
                    let light = draw.light();
                    let pieces = {
                        let mut kept = world();
                        let Some(w) = kept.as_mut() else {
                            return Ok(());
                        };
                        w.seen.insert(state.id, Seen { entity: state.id, turned: state.yaw, light: ours(light) });
                        if let Some(living) = &state.living {
                            w.heads.insert(state.id, living.body_rot + living.y_rot);
                        }
                        w.entities.remove(&state.id)
                    };
                    for piece in pieces.iter().flatten() {
                        paint(draw, piece, light);
                    }
                    Ok(())
                }
            }

            /// The game's way to say a light (the blocks' in the low half), of Horizon's (sixteen times the sky's in the low byte).
            fn ours(light: u32) -> u32 {
                (light >> 8 & 0xFF) | (light & 0xFF) << 16
            }

            /// The resources were read: the pipelines are others.
            pub fn resources() {
                if let Some(w) = world().as_mut() {
                    w.pipelines.clear();
                }
            }

            /// A picture as Horizon's atlas names it: where the package puts it again (types.rs, PAINTED), else its texture's own path.
            pub fn sprite(name: &str) -> String {
                let (space, path) = name.split_once(':').unwrap_or(("minecraft", name));
                let path = path.strip_suffix(".png").unwrap_or(path);
                let path = path.strip_prefix("textures/").unwrap_or(path);
                let name = format!("{space}:{}", if space == "minecraft" { types::moved(path) } else { path });
                match types::PAINTED.binary_search_by(|p| p.0.cmp(name.as_str())) {
                    Ok(i) => types::PAINTED[i].1.to_string(),
                    Err(_) => name,
                }
            }

            /// As sprite, the whole of a picture wider than high too (types.rs, SQUARED); and how much of its height it fills there.
            pub fn whole(name: &str) -> (String, f32) {
                let name = sprite(name);
                match types::SQUARED.iter().find(|s| s.0 == name) {
                    Some(&(_, high)) => (name + "_square", high),
                    None => (name, 1.0),
                }
            }

            /// The same for a face of a block entity's or a living one's, for which Horizon finds a picture of `textures/entity/` as it is, by its name.
            fn own(name: &str) -> (String, f32) {
                match name.split_once(':') {
                    Some(("minecraft", path)) if path.starts_with("entity/") => (format!("minecraft:{}", types::moved(path)), 1.0),
                    Some((_, path)) if path.starts_with("entity/") => (name.to_string(), 1.0),
                    _ => whole(name),
                }
            }

            /// A frame of the world begins: the mod's Java draws what was in view.
            pub fn frame(host: &dyn ClientHost, event: &CameraPoseEvent<'_>) {
                OUTLINED.store(false, Ordering::Relaxed);
                // A frame between its player's death and their return may have no level to ask of: nothing of the mod's in it.
                let Some(player) = host.local_player().filter(|p| p.level(host).is_some()) else {
                    return;
                };
                let first = {
                    let kept = world();
                    kept.as_ref().is_some_and(|w| w.types.is_none())
                };
                let mut answers = client(host);
                if first {
                    let Some(types) = bridge::client_load(&mut answers) else {
                        return;
                    };
                    if let Some(w) = world().as_mut() {
                        w.types = Some(types);
                    }
                    // Its client's listeners are there now.
                    crate::events::listened();
                }
                let ticks = TICKS.swap(0, Ordering::Relaxed) as i32;
                let (wanted, seen) = world().as_mut().map(|w| (std::mem::take(&mut w.wanted), std::mem::take(&mut w.seen))).unwrap_or_default();
                let eye = *event.position;
                // Where each entity is: between its last two places, as Horizon draws it.
                let own = player.entity().id();
                let others: Vec<u32> = world().as_ref().map(|w| w.others.keys().copied().collect()).unwrap_or_default();
                let now: Vec<(u32, [f64; 3])> = seen.keys().chain(std::iter::once(&own)).chain(&others).filter_map(|id| Some((*id, host.entity(*id)?.position(host)?))).collect();
                let Some(drawn) = bridge::world_frame(player.uuid(), eye, [event.yaw, event.pitch], event.partial, ticks, wanted, seen.into_values().collect(), &mut answers) else {
                    return;
                };
                let mut kept = world();
                let Some(w) = kept.as_mut() else {
                    return;
                };
                w.late.clear();
                w.drawn.clear();
                w.sky = sky_light(host);
                w.eye = eye;
                for (pos, pieces) in drawn.blocks {
                    let corner = pos.map(f64::from);
                    let (late, now): (Vec<Painted>, Vec<Painted>) = pieces.into_iter().partition(is_late);
                    for piece in &late {
                        w.late.extend(late_of(w.sky, piece, corner, eye));
                    }
                    if let Some(b) = now.iter().find(|p| p.kind == 23).and_then(|p| p.places.first_chunk::<6>()) {
                        w.bounds.insert(pos, *b);
                    }
                    if let Some(t) = now.iter().find(|p| p.kind == 25) {
                        w.tints.insert(pos, (t.numbers.clone(), true));
                    }
                    w.drawn.insert(pos, now.into_iter().filter_map(|p| made(host, p)).collect());
                }
                w.places.retain(|id, _| now.iter().any(|n| n.0 == *id));
                for (id, at) in now {
                    let places = w.places.entry(id).or_insert([at, at]);
                    if ticks > 0 {
                        *places = [places[1], at];
                    }
                }
                w.entities.clear();
                for (id, pieces) in drawn.entities {
                    let Some([from, to]) = w.places.get(&id).copied() else {
                        continue;
                    };
                    let at = [0, 1, 2].map(|k| from[k] + (to[k] - from[k]) * f64::from(event.partial));
                    let (late, now): (Vec<Painted>, Vec<Painted>) = pieces.into_iter().partition(is_late);
                    for piece in &late {
                        w.late.extend(late_of(w.sky, piece, at, eye));
                    }
                    w.entities.insert(id, now.into_iter().filter_map(|p| made(host, p)).collect());
                }
                // The rest is drawn from the eye.
                for piece in drawn.rest.iter().filter(|p| p.kind == 20) {
                    w.late.extend(late_of(w.sky, piece, eye, eye));
                }
                drop(kept);
                worn(host, player, event.partial);
            }

            /// What the player wears of the mod's, and those drawn lately beside them.
            fn worn(host: &dyn ClientHost, player: PlayerRef, partial: f32) {
                let now = ticks();
                let others: Vec<u32> = {
                    let mut kept = world();
                    let Some(w) = kept.as_mut() else {
                        return;
                    };
                    w.worn.player = Some(player.entity().id());
                    w.others.retain(|id, worn| Some(*id) != w.worn.player && now.wrapping_sub(worn.seen) < 40);
                    w.others.keys().copied().collect()
                };
                dressed(host, player, player.entity(), None, partial);
                for id in others {
                    if let Some(entity) = host.entity(id) {
                        dressed(host, player, entity, Some(id), partial);
                    }
                }
            }

            fn worn_of(w: &mut World, other: Option<u32>) -> Option<&mut Worn> {
                match other {
                    None => Some(&mut w.worn),
                    Some(id) => w.others.get_mut(&id),
                }
            }

            /// What one of them wears of the mod's, asked again when that is something else, and now and then for what changes by itself.
            fn dressed(host: &dyn ClientHost, player: PlayerRef, entity: EntityRef, other: Option<u32>, partial: f32) {
                let now = ticks();
                let Some(slim) = world().as_mut().and_then(|w| worn_of(w, other)?.slim) else {
                    return;
                };
                let living = host.living(entity);
                let has = |(slot, name)| match living {
                    Some(l) => l.equipment(host, slot).and_then(|stack| stack.to_nbt(host)),
                    None => crate::events::worn(entity.id(), name),
                };
                let of: Vec<Option<Compound>> = [(EquipmentSlot::Feet, "feet"), (EquipmentSlot::Legs, "legs"), (EquipmentSlot::Chest, "chest"), (EquipmentSlot::Head, "head")].map(has).into();
                let own = of.iter().flatten().any(|stack| matches!(stack.get(&"id".into()), Some(Tag::String(id)) if id.to_string_lossy().starts_with("{MOD}:")));
                {
                    let mut kept = world();
                    let Some(worn) = kept.as_mut().and_then(|w| worn_of(w, other)) else {
                        return;
                    };
                    if !own {
                        *worn = Worn { player: worn.player, slim: worn.slim, seen: worn.seen, ..Default::default() };
                        return;
                    }
                    // Of what is used up a little each tick, every quarter of a second is enough; what is put on is seen at once.
                    let id = |of: &[Option<Compound>]| of.iter().map(|s| s.as_ref().and_then(|s| s.get(&"id".into()).cloned())).collect::<Vec<_>>();
                    let same = id(&of) == id(&worn.of);
                    let since = now.wrapping_sub(worn.at);
                    if same && !worn.parts.is_empty() && since < if of == worn.of { 20 } else { 5 } {
                        return;
                    }
                }
                let drawn = bridge::worn(player.uuid(), other, slim, partial, &mut client(host));
                let mut kept = world();
                let Some(worn) = kept.as_mut().and_then(|w| worn_of(w, other)) else {
                    return;
                };
                // After the parts, the two arms as they see them.
                let mut parts: Vec<Vec<Painted>> = (0..PARTS.len() + 2).map(|_| Vec::new()).collect();
                let (hidden, own_arms, pieces) = drawn.unwrap_or_default();
                for piece in pieces.into_iter().filter(|p| p.kind == 20) {
                    let named: Vec<&str> = piece.text.split('\\n').collect();
                    let atlas = named.first() == Some(&"atlas");
                    // Each of its faces goes to the part it is near.
                    let mut split: Vec<Option<(Vec<&str>, Vec<f32>, Vec<i32>)>> = (0..PARTS.len() + 2).map(|_| None).collect();
                    for q in 0..piece.places.len() / 20 {
                        let near = (piece.places[q * 20] / APART).round();
                        let Some(there) = split.get_mut((near - 1.0).max(0.0) as usize) else {
                            continue;
                        };
                        let (names, places, numbers) = there.get_or_insert_with(|| (vec!["atlas"], Vec::new(), vec![piece.numbers.first().copied().unwrap_or(0)]));
                        names.push(if atlas { named.get(q + 1).copied().unwrap_or("") } else { "" });
                        for corner in piece.places[q * 20..q * 20 + 20].chunks(5) {
                            places.extend([corner[0] - near * APART, corner[1], corner[2], corner[3], corner[4]]);
                        }
                        numbers.extend((1 + q * 8..9 + q * 8).map(|i| piece.numbers.get(i).copied().unwrap_or(-1)));
                    }
                    for (part, there) in split.into_iter().enumerate() {
                        if let Some((names, places, numbers)) = there {
                            let text = if atlas { names.join("\\n") } else { piece.text.clone() };
                            parts[part].push(Painted { kind: 20, text, stack: None, matrix: Vec::new(), places, numbers });
                        }
                    }
                }
                let hidden = hidden.iter().filter_map(|name| HumanoidPart::ALL.into_iter().find(|part| part.model_name() == name)).collect();
                let mut seen = parts.split_off(PARTS.len()).into_iter();
                let arms = ["right", "left"].map(|arm| seen.next().filter(|_| own_arms.iter().any(|own| own == arm)));
                *worn = Worn { player: worn.player, slim: worn.slim, seen: worn.seen, of, at: now, hidden, parts, arms };
            }

            /// The game's mobs that wear armour, how much larger than their model each is drawn, and its young (26.3's entity models, HorizonWorn.CLOTHED; the armour stand takes no layer).
            const CLOTHED: [(&str, f32, Option<&[[f32; 6]; 6]>); 13] = [
                ("bogged", 1.0, None),
                ("drowned", 1.0, Some(&YOUNG)),
                ("giant", 6.0, None),
                ("husk", 1.0625, Some(&YOUNG)),
                ("parched", 1.0, None),
                ("piglin", 1.0, Some(&YOUNG_PIGLIN)),
                ("piglin_brute", 1.0, None),
                ("skeleton", 1.0, None),
                ("stray", 1.0, None),
                ("wither_skeleton", 1.2, None),
                ("zombie", 1.0, Some(&YOUNG)),
                ("zombie_villager", 1.0, Some(&YOUNG_VILLAGER)),
                ("zombified_piglin", 1.0, Some(&YOUNG_PIGLIN)),
            ];

            /// The boxes of a grown body's parts and of some young ones', from each part's own place, in sixteenths (26.3's entity models): the young of that game are shaped otherwise, so what is over
            /// a grown part is over theirs, as much smaller as it is.
            const GROWN: [[f32; 6]; 6] = [
                [-4.0, -8.0, -4.0, 4.0, 0.0, 4.0], [-4.0, 0.0, -2.0, 4.0, 12.0, 2.0], [-3.0, -2.0, -2.0, 1.0, 10.0, 2.0], [-1.0, -2.0, -2.0, 3.0, 10.0, 2.0], [-2.0, 0.0, -2.0, 2.0, 12.0, 2.0],
                [-2.0, 0.0, -2.0, 2.0, 12.0, 2.0],
            ];
            const YOUNG: [[f32; 6]; 6] = [
                [-3.0, -6.25, -3.0, 3.0, -0.25, 3.0], [-2.0, -2.5, -1.0, 2.0, 2.5, 1.0], [-1.0, -0.5, -1.0, 1.0, 4.5, 1.0], [-1.0, -0.5, -1.0, 1.0, 4.5, 1.0], [-1.0, 0.0, -1.0, 1.0, 4.0, 1.0],
                [-1.0, 0.0, -1.0, 1.0, 4.0, 1.0],
            ];
            const YOUNG_VILLAGER: [[f32; 6]; 6] = [
                [-4.0, -8.0, -3.5, 4.0, 0.0, 3.5], [-2.0, -2.75, -1.5, 2.0, 2.25, 1.5], [-1.0, -0.5, -1.0, 1.0, 4.5, 1.0], [-1.0, -0.5, -1.0, 1.0, 4.5, 1.0], [-1.0, -0.5, -1.0, 1.0, 2.5, 1.0],
                [-1.0, -0.5, -1.0, 1.0, 2.5, 1.0],
            ];
            const YOUNG_PIGLIN: [[f32; 6]; 6] = [
                [-4.5, -6.0, -4.5, 4.5, 0.0, 3.5], [-3.0, -3.0, -1.0, 3.0, 2.0, 2.0], [-1.0, 0.0, -1.5, 1.0, 5.0, 1.5], [-1.0, 0.0, -1.5, 1.0, 5.0, 1.5], [-1.5, 0.0, -1.5, 1.5, 4.0, 1.5],
                [-1.5, 0.0, -1.5, 1.5, 4.0, 1.5],
            ];

            /// Over every player and every mob that wears armour (EntityRenderersEvent.AddLayers): what they wear of the mod's.
            pub fn layers(layers: &mut dyn EntityLayers) {
                for model in layers.player_models() {
                    let slim = model == PlayerModel::Slim;
                    if let Err(e) = layers.add(LayerTarget::Player(model), Arc::new(Over { slim, scale: PLAYER_SCALE, young: None })) {
                        bridge::said(format!("what the mod draws over a player can't be: {e}"));
                    }
                }
                let there = layers.entity_types();
                for (name, scale, young) in CLOTHED {
                    let kind = format!("minecraft:{name}");
                    if !there.contains(&kind) {
                        continue;
                    }
                    if let Err(e) = layers.add(LayerTarget::Entity(kind), Arc::new(Over { slim: false, scale, young })) {
                        bridge::said(format!("what the mod draws over a {name} can't be: {e}"));
                    }
                }
            }

            struct Over {
                slim: bool,
                scale: f32,
                young: Option<&'static [[f32; 6]; 6]>,
            }

            impl EntityRenderLayer for Over {
                fn submit(&self, state: &EntityRenderState, parts: Option<&PosedParts>, draw: &mut dyn BlockEntityDrawContext) -> Result<(), String> {
                    let light = draw.light();
                    let mut kept = world();
                    let Some(w) = kept.as_mut() else {
                        return Ok(());
                    };
                    let Some(parts) = parts else {
                        return Ok(());
                    };
                    // Theirs, asked for before the next frame if it is the first they are drawn in.
                    let worn = if w.worn.player == Some(state.id) { &mut w.worn } else { w.others.entry(state.id).or_default() };
                    (worn.player, worn.slim, worn.seen) = (Some(state.id), Some(self.slim), ticks());
                    let young = self.young.filter(|_| state.living.as_ref().is_some_and(|l| l.is_baby));
                    let scale = if young.is_some() { 1.0 } else { self.scale };
                    let mut late: Vec<Painted> = Vec::new();
                    for (k, pieces) in worn.parts.iter().enumerate() {
                        let Some(posed) = parts.get(PARTS[k]) else {
                            continue;
                        };
                        for piece in pieces {
                            let mut there = Painted { kind: 20, text: piece.text.clone(), stack: None, matrix: Vec::new(), places: piece.places.clone(), numbers: piece.numbers.clone() };
                            for corner in there.places.chunks_mut(5) {
                                let mut place = [corner[0], corner[1], corner[2]];
                                if let Some(young) = young {
                                    let (from, to) = (&GROWN[k], &young[k]);
                                    place = [0, 1, 2].map(|i| ((place[i] * 16.0 - from[i]) / (from[i + 3] - from[i]) * (to[i + 3] - to[i]) + to[i]) / 16.0);
                                }
                                corner[..3].copy_from_slice(&over_part(&posed.pose, place, scale));
                            }
                            // Lit as they are.
                            for i in (2..there.numbers.len()).step_by(2) {
                                there.numbers[i] = ours(light) as i32;
                            }
                            if is_late(&there) {
                                late.push(there);
                            } else {
                                draw.push();
                                faces(draw, &there);
                                draw.pop();
                            }
                        }
                    }
                    draw.set_light(light);
                    // What lets what is behind through is drawn in the world, from where they are, as they are turned.
                    if let Some([from, to]) = w.places.get(&state.id).copied() {
                        let at = [0, 1, 2].map(|k| from[k] + (to[k] - from[k]) * f64::from(state.partial));
                        let (sin, cos) = state.living.as_ref().map_or(state.yaw, |l| l.body_rot).to_radians().sin_cos();
                        let (sky, eye) = (w.sky, w.eye);
                        for mut piece in late {
                            for corner in piece.places.chunks_mut(5) {
                                let [x, z] = [corner[0], corner[2]];
                                corner[0] = x * cos - z * sin;
                                corner[2] = x * sin + z * cos;
                            }
                            w.late.extend(late_of(sky, &piece, at, eye));
                        }
                    }
                    Ok(())
                }
            }

            /// Where a place of a part, in blocks as the game's models have them (down is up, their front behind), is over the entity drawn so much larger: from its feet, up is up, ahead is ahead.
            fn over_part(pose: &PartPose, [x, y, z]: [f32; 3], scale: f32) -> [f32; 3] {
                let [x, y, z] = [x * pose.x_scale, y * pose.y_scale, z * pose.z_scale];
                let turn = |[a, b]: [f32; 2], by: f32| {
                    let (sin, cos) = by.sin_cos();
                    [a * cos - b * sin, a * sin + b * cos]
                };
                let [y, z] = turn([y, z], pose.x_rot);
                let [z, x] = turn([z, x], pose.y_rot);
                let [x, y] = turn([x, y], pose.z_rot);
                let [x, y, z] = [x + pose.x / 16.0, y + pose.y / 16.0, z + pose.z / 16.0];
                [x * scale, (1.501 - y) * scale, -z * scale]
            }

            /// The player's own arm, seen by them: drawn by the mod in the place of Horizon's (its RenderArmEvent).
            pub fn arm(event: &mut RenderArmEvent<'_>) -> bool {
                let kept = world();
                let Some(pieces) = kept.as_ref().and_then(|w| w.worn.arms[usize::from(event.left)].as_ref()) else {
                    return false;
                };
                let light = event.draw.light();
                // Where that arm is in the model, a little away from the body.
                let side = if event.left { 1.0f32 } else { -1.0 };
                let (sin, cos) = (-0.1 * side).sin_cos();
                for piece in pieces {
                    let mut there = Painted { kind: 20, text: piece.text.clone(), stack: None, matrix: Vec::new(), places: piece.places.clone(), numbers: piece.numbers.clone() };
                    for corner in there.places.chunks_mut(5) {
                        let [x, y] = [corner[0], corner[1]];
                        corner[0] = x * cos - y * sin + side * 5.0 / 16.0;
                        corner[1] = x * sin + y * cos + 2.0 / 16.0;
                    }
                    for i in (2..there.numbers.len()).step_by(2) {
                        there.numbers[i] = ours(light) as i32;
                    }
                    event.draw.push();
                    faces(&mut *event.draw, &there);
                    event.draw.pop();
                }
                event.draw.set_light(light);
                true
            }

            /// The parts of their body the mod hides under what they wear (its RenderLivingEvent.Pre).
            pub fn hides(event: &mut RenderLivingPreEvent<'_>) {
                let kept = world();
                let Some(w) = kept.as_ref() else {
                    return;
                };
                let id = event.entity.id;
                let worn = if w.worn.player == Some(id) { Some(&w.worn) } else { w.others.get(&id) };
                for part in worn.iter().flat_map(|worn| &worn.hidden) {
                    event.hidden.hide(*part);
                }
            }

            fn is_late(piece: &Painted) -> bool {
                // What has no picture is a colour alone, which Horizon's blocks' faces can't be.
                piece.kind == 20 && (piece.text.is_empty() || piece.numbers.first().is_some_and(|way| way & (THROUGH_BY_ALPHA | ADDED | LINES) != 0))
            }

            /// The colour (ARGB) in the light a corner has, for what Horizon doesn't light: the game's lightmap by day, dimmer under a dark sky.
            fn in_light(color: u32, light: i32, sky: f32) -> u32 {
                let bright = |level: i32| {
                    let l = (level.clamp(0, 240) as f32) / 240.0;
                    l / (4.0 - 3.0 * l)
                };
                let by = (bright(light & 0xFFFF) * 1.5 + bright(light >> 16 & 0xFFFF) * sky + 0.04).min(1.0);
                let c = |shift: u32| (((color >> shift) & 255) as f32 * by) as u32;
                color & 0xFF00_0000 | c(16) << 16 | c(8) << 8 | c(0)
            }

            /// Corners to be drawn once the translucent blocks are, from their block's corner, the same picture's together.
            fn late_of(sky: f32, piece: &Painted, corner: [f64; 3], eye: [f64; 3]) -> Vec<Late> {
                let way = piece.numbers.first().copied().unwrap_or(0);
                let count = piece.places.len() / 5;
                let place = |i: usize| [0, 1, 2].map(|k| corner[k] + f64::from(piece.places[i * 5 + k]));
                let color = |i: usize| piece.numbers.get(1 + i * 2).copied().unwrap_or(-1) as u32;
                let light = |i: usize| piece.numbers.get(2 + i * 2).copied().unwrap_or(0xF000F0);
                let far = |at: [f64; 3]| (0..3).map(|k| (at[k] - eye[k]).powi(2)).sum::<f64>();
                let depth = if way & OVER_ALL != 0 { WorldDepth::ThroughWalls } else { WorldDepth::Tested };
                if way & LINES != 0 {
                    let lines = (0..count / 2).map(|i| WorldLine::new(place(i * 2), place(i * 2 + 1), color(i * 2), 2.0, depth)).collect();
                    return vec![Late { picture: String::new(), added: false, over_all: false, quads: Vec::new(), lines, far: 0.0 }];
                }
                let named: Vec<&str> = piece.text.split('\\n').collect();
                let atlas = named.first() == Some(&"atlas");
                let mut out: Vec<Late> = Vec::new();
                for q in 0..count / 4 {
                    let picture = if atlas { named.get(q + 1).copied().unwrap_or("") } else { piece.text.as_str() };
                    let (picture, high) = if picture.is_empty() { (String::new(), 1.0) } else { whole(picture) };
                    let at = [0, 1, 2, 3].map(|k| q * 4 + k);
                    let tint = if way & LIT == 0 { color(at[0]) } else { in_light(color(at[0]), light(at[0]), sky) };
                    // One from 0 to 1 repeats at its very edge: a hair within it.
                    let uv = at.map(|i| [piece.places[i * 5 + 3], piece.places[i * 5 + 4]].map(|t| if (0.0..=1.0).contains(&t) { t.clamp(0.00001, 0.99999) } else { t })).map(|[u, v]| [u, v * high]);
                    let corners = at.map(place);
                    let middle = [0, 1, 2].map(|k| corners.iter().map(|c| c[k]).sum::<f64>() / 4.0);
                    let quad = PipelineQuad::new(corners, uv, tint);
                    match out.iter_mut().find(|l| l.picture == picture) {
                        Some(l) => l.quads.push(quad),
                        None => out.push(Late { picture, added: way & ADDED != 0, over_all: way & OVER_ALL != 0, quads: vec![quad], lines: Vec::new(), far: far(middle) }),
                    }
                }
                out
            }

            /// How much the sky lights what it is on now: 1 by day, less by night and in rain.
            fn sky_light(host: &dyn ClientHost) -> f32 {
                let darker = host.local_player().and_then(|p| p.level(host)).and_then(|l| l.get_sky_darken(host)).unwrap_or(0);
                ((1.0 - darker as f32 / 11.0) * 0.8 + 0.2) * 0.95 + 0.05
            }

            /// Once the world's translucent blocks are drawn: what lets what is behind through, the furthest first.
            pub fn late(host: &dyn ClientHost, event: &mut RenderLevelStageEvent<'_>) {
                if event.stage != RenderLevelStage::AfterTranslucentBlocks {
                    return;
                }
                let mut kept = world();
                let Some(w) = kept.as_mut() else {
                    return;
                };
                w.late.sort_by(|a, b| b.far.total_cmp(&a.far));
                for late in &w.late {
                    if !late.lines.is_empty() {
                        let _ = event.draw.lines(&late.lines);
                        continue;
                    }
                    let found = *w.pipelines.entry((late.picture.clone(), late.added)).or_insert_with(|| {
                        let found = pipeline(&late.picture, late.added).and_then(|id| host.render_assets().render_pipeline(&id).ok());
                        if found.is_none() {
                            bridge::said(format!("no way to draw the picture {} so that what is behind shows through: not drawn", late.picture));
                        }
                        found
                    });
                    if late.over_all && !late.picture.is_empty() {
                        bridge::said(format!("{} is drawn over all that is before it in the mod's own renderers, and not here", late.picture));
                    }
                    if let Some(pipeline) = found {
                        if let Err(e) = event.draw.pipeline_quads(pipeline, &late.quads) {
                            bridge::said(format!("{}: {e:?}", late.picture));
                        }
                    } else if late.picture.is_empty() {
                        let depth = if late.over_all { WorldDepth::ThroughWalls } else { WorldDepth::Tested };
                        let quads: Vec<WorldQuad> = late.quads.iter().map(|q| WorldQuad::new(q.corners, q.color, depth)).collect();
                        let _ = event.draw.quads(&quads);
                    }
                }
            }

            /// Where a block entity of the mod's draws: as its renderer last said; anywhere, until it did.
            pub fn bounds(event: &mut BlockEntityRenderBoundingBoxEvent<'_>) {
                let kept = world();
                let known = kept.as_ref().and_then(|w| w.bounds.get(&event.pos));
                *event.bounds = known.copied().unwrap_or([f32::NEG_INFINITY, f32::NEG_INFINITY, f32::NEG_INFINITY, f32::INFINITY, f32::INFINITY, f32::INFINITY]);
            }

            /// A block entity the mod draws, in view: what its renderer drew of it for this frame; and it is drawn for the next.
            pub fn submit(event: &mut BlockEntitySubmitEvent<'_>) {
                let light = event.draw.light();
                let pieces = {
                    let mut kept = world();
                    let Some(w) = kept.as_mut() else {
                        return;
                    };
                    w.wanted.insert(event.pos, ours(light));
                    w.drawn.remove(&event.pos)
                };
                for piece in pieces.iter().flatten() {
                    paint(&mut *event.draw, piece, light);
                }
            }

            /// The colours of a block's faces by their tint index, as the mod's Java gives them on this client; and whether they are of now: asked for again in the next frame otherwise.
            pub fn tints(event: &BlockEntitySubmitEvent<'_>) -> (Vec<i32>, bool) {
                let light = event.draw.light();
                let mut kept = world();
                let Some(w) = kept.as_mut() else {
                    return (Vec::new(), false);
                };
                let known = w.tints.get_mut(&event.pos).map(|(tints, fresh)| (tints.clone(), std::mem::take(fresh)));
                match known {
                    Some((tints, true)) => (tints, true),
                    old => {
                        w.wanted.insert(event.pos, ours(light));
                        (old.unwrap_or_default().0, false)
                    }
                }
            }

            /// A piece as it is drawn when Horizon asks, what only the client can read of it read.
            enum Made {
                Faces(Painted),
                Stack { stack: ItemStack, shown: ItemDisplayContext, matrix: Vec<f32>, light: i32, seed: i32 },
                Words { text: Text, at: [f32; 2], color: u32, light: i32, matrix: Vec<f32> },
            }

            /// Read as the frame begins.
            fn made(host: &dyn ClientHost, piece: Painted) -> Option<Made> {
                let number = |i: usize| piece.numbers.get(i).copied();
                Some(match piece.kind {
                    20 => Made::Faces(piece),
                    21 => {
                        let shown = match piece.text.as_str() {
                            "gui" => ItemDisplayContext::Gui,
                            "ground" => ItemDisplayContext::Ground,
                            "fixed" => ItemDisplayContext::Fixed,
                            "head" => ItemDisplayContext::Head,
                            "thirdperson_righthand" => ItemDisplayContext::ThirdPersonRightHand,
                            "firstperson_righthand" => ItemDisplayContext::FirstPersonRightHand,
                            _ => ItemDisplayContext::None,
                        };
                        let (light, seed) = (number(0).unwrap_or(0xF000F0), number(1).unwrap_or(0));
                        Made::Stack { stack: ItemStack::from_nbt(host, piece.stack.as_ref()?)?, shown, light, seed, matrix: piece.matrix }
                    }
                    22 => {
                        let at = [0, 1].map(|i| piece.places.get(i).copied().unwrap_or(0.0));
                        let (color, light) = (number(0).unwrap_or(-1) as u32, number(3).unwrap_or(0xF000F0));
                        Made::Words { text: host.text_from_json(&piece.text).ok()??, at, color, light, matrix: piece.matrix }
                    }
                    _ => return None,
                })
            }

            /// One piece drawn from the block's corner, or the entity's place.
            fn paint(draw: &mut dyn BlockEntityDrawContext, piece: &Made, here: u32) {
                draw.push();
                match piece {
                    Made::Faces(piece) => faces(draw, piece),
                    Made::Stack { stack, shown, matrix, light, seed } => {
                        if placed(draw, matrix) {
                            draw.set_light(theirs(*light));
                            draw.item(stack, *shown, None, *seed);
                        }
                    }
                    Made::Words { text, at, color, light, matrix } => {
                        if placed(draw, matrix) {
                            draw.set_light(theirs(*light));
                            let _ = draw.text(text, *at, color & 0xFF_FFFF, *light == 0xF000F0, None);
                        }
                    }
                }
                draw.pop();
                draw.set_light(here);
            }

            /// Horizon's way to say a light, of the game's.
            fn theirs(light: i32) -> u32 {
                ((light >> 16 & 0xFF) | (light & 0xFF) << 8) as u32
            }

            /// Faces that let nothing through: each of one picture, in the light it is given.
            fn faces(draw: &mut dyn BlockEntityDrawContext, piece: &Painted) {
                let named: Vec<&str> = piece.text.split('\\n').collect();
                let atlas = named.first() == Some(&"atlas");
                let lit = piece.numbers.first().is_some_and(|way| way & LIT != 0);
                let mut lost = BTreeSet::new();
                for q in 0..piece.places.len() / 20 {
                    let picture = if atlas { named.get(q + 1).copied().unwrap_or("") } else { piece.text.as_str() };
                    let (picture, high) = own(picture);
                    let corner = |k: usize| {
                        let i = (q * 4 + k % 4) * 5;
                        ([piece.places[i], piece.places[i + 1], piece.places[i + 2]], [piece.places[i + 3], piece.places[i + 4]])
                    };
                    let color = piece.numbers.get(1 + q * 8).copied().unwrap_or(-1) as u32;
                    draw.set_light(if lit { theirs(piece.numbers.get(2 + q * 8).copied().unwrap_or(0xF000F0)) } else { 0xF0F0 });
                    // From the corner whose next is straight below or above it in the picture, as Horizon takes a face's.
                    let same = |a: f32, b: f32| (a - b).abs() < 0.0005;
                    let from = (0..2).find(|&k| same(corner(k).1[0], corner(k + 1).1[0]) && same(corner(k + 2).1[0], corner(k + 3).1[0]) && same(corner(k + 1).1[1], corner(k + 2).1[1]));
                    let k = from.unwrap_or(0);
                    let ([u0, v0], [u1, v1]) = (corner(k).1, corner(k + 2).1);
                    if !draw.quad(&picture, [0, 1, 2, 3].map(|i| corner(k + i).0), [u0, v0 * high, u1, v1 * high].map(|t| t * 16.0), color & 0xFF_FFFF) {
                        lost.insert(picture);
                    }
                }
                for picture in lost {
                    bridge::said(format!("Horizon's atlas has no picture {picture}: what the mod draws with it isn't drawn"));
                }
            }

            /// Puts what is drawn next under a whole matrix (its columns): moved, turned, stretched; not one that slants it, said once.
            fn placed(draw: &mut dyn BlockEntityDrawContext, m: &[f32]) -> bool {
                let Some(m) = m.first_chunk::<16>() else {
                    return false;
                };
                let column = |i: usize| [m[i * 4], m[i * 4 + 1], m[i * 4 + 2]];
                let dot = |a: [f32; 3], b: [f32; 3]| a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
                let mut axes = [column(0), column(1), column(2)];
                let mut by = axes.map(|a| dot(a, a).sqrt());
                if by.contains(&0.0) {
                    return false;
                }
                for (a, s) in axes.iter_mut().zip(by) {
                    *a = a.map(|v| v / s);
                }
                if dot(axes[0], axes[1]).abs() > 0.001 || dot(axes[1], axes[2]).abs() > 0.001 || dot(axes[0], axes[2]).abs() > 0.001 {
                    bridge::said("a stack or a text the mod draws slanted isn't drawn".to_string());
                    return false;
                }
                let [x, y, z] = axes;
                let turns = x[0] * (y[1] * z[2] - y[2] * z[1]) - y[0] * (x[1] * z[2] - x[2] * z[1]) + z[0] * (x[1] * y[2] - x[2] * y[1]);
                if turns < 0.0 {
                    axes[0] = axes[0].map(|v| -v);
                    by[0] = -by[0];
                }
                let [x, y, z] = axes;
                let angle = ((x[0] + y[1] + z[2] - 1.0) / 2.0).clamp(-1.0, 1.0).acos();
                draw.translate([m[12], m[13], m[14]]);
                if angle > 0.00001 {
                    let mut axis = [y[2] - z[1], z[0] - x[2], x[1] - y[0]];
                    if std::f32::consts::PI - angle < 0.01 {
                        // Half a turn: the axis is in what stays.
                        let s = [x[0], y[1], z[2]].map(|d| ((d + 1.0) / 2.0).max(0.0).sqrt());
                        let most = if s[0] >= s[1] && s[0] >= s[2] { 0 } else if s[1] >= s[2] { 1 } else { 2 };
                        axis = match most {
                            0 => [s[0], (x[1] + y[0]) / (4.0 * s[0]), (x[2] + z[0]) / (4.0 * s[0])],
                            1 => [(x[1] + y[0]) / (4.0 * s[1]), s[1], (y[2] + z[1]) / (4.0 * s[1])],
                            _ => [(x[2] + z[0]) / (4.0 * s[2]), (y[2] + z[1]) / (4.0 * s[2]), s[2]],
                        };
                    }
                    draw.rotate_about(axis, angle.to_degrees(), [0.0; 3]);
                }
                draw.scale(by);
                true
            }

            /// A player's key ("p" and their UUID), as Horizon has it; 0 for another's.
            fn uuid(key: &str) -> u128 {
                key.strip_prefix('p').and_then(|k| u128::from_str_radix(&k.replace('-', ""), 16).ok()).unwrap_or(0)
            }

            /// What the mod's Java asks as it draws the world: a file of the client's, as a text or its bytes ("asset id", "bytes id"), the light at a block ("light x y z"), the boxes that
            /// stop what moves ("boxes" and a box), a block ("block x y z"); and what a screen may ask (screens.rs).
            /// A part of an entity model layer's, and those under it (EntityModelSet).
            fn layer(part: &ModelPart, name: &str, out: &mut String) {
                let p = part.initial_pose();
                out.push_str(&format!("P {name} {} {} {} {} {} {} {} {}\\n", p.x, p.y, p.z, p.x_rot, p.y_rot, p.z_rot, part.polygons.len(), part.children().count()));
                for face in &part.polygons {
                    out.push_str(&format!("{} {} {}", face.normal[0], face.normal[1], face.normal[2]));
                    for v in &face.vertices {
                        out.push_str(&format!(" {} {} {} {} {}", v.pos[0], v.pos[1], v.pos[2], v.u, v.v));
                    }
                    out.push('\\n');
                }
                for (name, under) in part.children() {
                    layer(under, name, out);
                }
            }

            /// What the mod's Java asks on a client: what its own copy of the world says, else in a world played alone what its server's does (events.rs, of_server), on another game's what of_guest makes of
            /// that copy (entities.rs).
            pub fn client(host: &dyn ClientHost) -> impl FnMut(&[u16]) -> Option<Vec<u16>> + '_ {
                let mut own = of_client(host);
                move |question: &[u16]| own(question).or_else(|| if crate::away() { crate::entities::of_guest(host, question) } else { crate::events::of_server(question) })
            }

            /// The main inventory of the client's own player, by the game's numbers, as the menu they have open shows it: their own (46 slots, the main ones from the 10th, then the hotbar), or another's,
            /// whose last 36 are those.
            fn carried(host: &dyn ClientHost, player: PlayerRef) -> Option<Vec<(i32, ItemStack)>> {
                let menu = player.container_menu(host)?;
                let count = menu.slot_count(host)?;
                let first = if count == 46 { 9 } else { count.checked_sub(36)? };
                let mut all = Vec::new();
                for i in 0..36 {
                    if let Some(stack) = menu.slot(host, first + i)? {
                        all.push((if i < 27 { i as i32 + 9 } else { i as i32 - 27 }, stack));
                    }
                }
                Some(all)
            }

            fn of_client(host: &dyn ClientHost) -> impl FnMut(&[u16]) -> Option<Vec<u16>> + '_ {
                let mut others = crate::screens::client(host);
                move |question: &[u16]| {
                    let asked = String::from_utf16_lossy(question);
                    // A message for the server this client is on, another game.
                    if asked.starts_with("payloadup ") {
                        crate::to_server(&question[10..]);
                        return Some("true".encode_utf16().collect());
                    }
                    let words: Vec<&str> = asked.split(' ').collect();
                    let answer = match words.as_slice() {
                        ["bytes", id] => return Some(host.resource(PackType::ClientResources, &Identifier::parse(id).ok()?)?.into_iter().map(u16::from).collect()),
                        ["particle", x, y, z, dx, dy, dz, kind @ ..] => {
                            let at = [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?];
                            lock(&MADE).push((particle(kind)?, at, [dx.parse().ok()?, dy.parse().ok()?, dz.parse().ok()?]));
                            "true".to_string()
                        }
                        ["loaded", x, z] => {
                            let level = host.local_player()?.level(host)?;
                            let (low, _) = level.height(host)?;
                            level.is_loaded(host, [x.parse::<i32>().ok()? << 4, low, z.parse::<i32>().ok()? << 4]).to_string()
                        }
                        // The mod's own that live and that this client shows near its player, each by its number, and which way its head was turned when it was last drawn (HorizonCopies).
                        ["shown"] => {
                            let player = host.local_player()?;
                            let at = player.entity().position(host)?;
                            let there = player.level(host)?.entities_in(host, at.map(|v| v - 160.0), at.map(|v| v + 160.0)).unwrap_or_default();
                            let own: Vec<EntityRef> = there.into_iter().filter(|e| e.kind(host).is_some_and(|k| types::ENTITIES.iter().any(|own| own.1 && own.0 == k.id(host)))).collect();
                            let mut kept = world();
                            let heads = kept.as_mut().map(|w| {
                                w.heads.retain(|id, _| own.iter().any(|e| e.id() == *id));
                                w.heads.clone()
                            });
                            let head = |e: &EntityRef| heads.as_ref().and_then(|h| h.get(&e.id()).copied()).or_else(|| Some(e.rotation(host)?[0])).unwrap_or(0.0);
                            own.iter().map(|e| format!("{} {}", e.id(), head(e))).collect::<Vec<_>>().join(";")
                        }
                        // The light at a place looked at again (LevelLightEngine.checkBlock): a client of Horizon's has it from its server.
                        ["checklight", ..] => "false".to_string(),
                        // What a ray meets in the client's own copy of the world: what the player looks at, as the mod's own renderers ask it.
                        ["clip", x0, y0, z0, x1, y1, z1, shape, fluid] => crate::entities::clip(host, host.local_player()?.level(host)?, [x0, y0, z0], [x1, y1, z1], shape, fluid)?,
                        ["layer", id] => {
                            let mut out = String::new();
                            layer(&host.bake_layer(id)?, "root", &mut out);
                            out
                        }
                        // On another game's server: a block of the mod's there has a block entity, which its Java makes its own of (HorizonAfar).
                        ["found", x, y, z] if crate::away() => {
                            let pos = [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?];
                            let level = host.local_player()?.level(host)?;
                            let state = crate::without_arms(host.block_state_string(level.block_state(host, pos)?)?);
                            let id = host.block_entity(level, pos)?.kind(host)?.id(host);
                            bridge::found(state.split('[').next()?.to_string(), id, Compound::new());
                            "true".to_string()
                        }
                        // The colour this client gives the faces of a state there, as its biome and the player's options have it.
                        ["blocktint", x, y, z, index, state] => {
                            let state = host.block_state_id(&crate::ours(state))?;
                            host.block_tint_color(state, index.parse().ok()?, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?]).map_or(-1, |rgb| rgb as i32).to_string()
                        }
                        ["surface", map, x, z] => {
                            let heights = host.client_surface_heights(&[(x.parse().ok()?, z.parse().ok()?)], crate::heightmap(map)?).ok()?;
                            heights.first()?.map_or_else(|| "-".to_string(), |y| y.to_string())
                        }
                        ["crosshair"] => match host.crosshair_target() {
                            Some(CrosshairTarget::Block { pos, hit, .. }) => {
                                let face = match hit.face {
                                    [0, -1, 0] => "down",
                                    [0, 0, -1] => "north",
                                    [0, 0, 1] => "south",
                                    [-1, 0, 0] => "west",
                                    [1, 0, 0] => "east",
                                    _ => "up",
                                };
                                let at = hit.point.map(|v| v.to_bits() as i64);
                                format!("{} {} {} {face} {} {} {} {}", pos.x, pos.y, pos.z, hit.inside, at[0], at[1], at[2])
                            }
                            _ => "-".to_string(),
                        },
                        ["fog", about @ ..] => {
                            let of: Vec<f32> = about.iter().filter_map(|w| Some(f32::from_bits(w.parse::<i32>().ok()? as u32))).collect();
                            *lock(&FOG) = of.first_chunk::<5>().copied();
                            "true".to_string()
                        }
                        ["opaque", on] => {
                            *crate::OPAQUE.lock().unwrap_or_else(|e| e.into_inner()) = Some(*on == "true");
                            "true".to_string()
                        }
                        ["nohighlight"] => {
                            OUTLINED.store(true, Ordering::Relaxed);
                            "true".to_string()
                        }
                        ["shape", _, _, _, _, state] => {
                            let boxes = host.state_outline(host.block_state_id(&crate::ours(state))?)?;
                            boxes.iter().map(|b| b.map(|v| v.to_string()).join(" ")).collect::<Vec<_>>().join(";")
                        }
                        // What a client looks at is within the world's border, which Horizon tells its server alone.
                        ["inborder", _, _] => "true".to_string(),
                        ["gamemode"] => match host.local_player()?.game_mode(host)? {
                            GameMode::Creative => "creative",
                            GameMode::Adventure => "adventure",
                            GameMode::Spectator => "spectator",
                            _ => "survival",
                        }
                        .to_string(),
                        ["itemlines", advanced, creative, ..] => {
                            let stack = host.item_from_snbt(asked.splitn(4, ' ').nth(3)?)?;
                            let lines = ItemResource::of(&stack).tooltip(host, *advanced == "true", *creative == "true")?;
                            let line = |line: &TooltipElement| match line {
                                TooltipElement::Text(text, color) => {
                                    let json = crate::screens::json_of(host, text);
                                    let [r, g, b, _] = color.to_le_bytes();
                                    Some(if *color == u32::MAX { json } else { format!(r##"{{"text":"","color":"#{r:02x}{g:02x}{b:02x}","extra":[{json}]}}"##) })
                                }
                                _ => None,
                            };
                            lines.iter().filter_map(line).collect::<Vec<_>>().join("\n")
                        }
                        // What the client's own player does by itself in the mod's Java, its server does.
                        ["server", ..] => {
                            crate::events::later(asked.strip_prefix("server ")?.to_string());
                            "true".to_string()
                        }
                        // The client's own player goes that much more, or less.
                        ["push", x, y, z] => {
                            crate::events::push([x.parse().ok()?, y.parse().ok()?, z.parse().ok()?]);
                            "true".to_string()
                        }
                        ["levels", key] => host.local_player().filter(|p| p.uuid() == uuid(key))?.experience(host)?.level.to_string(),
                        // What the client's own player has: the slots as the game numbers them, the one held first (entities.rs, inventory).
                        ["inventory", key] => {
                            let player = host.local_player().filter(|p| p.uuid() == uuid(key))?;
                            let living = host.living(player.entity())?;
                            let mut all = Compound::new();
                            let held = player.selected_slot(host).unwrap_or(0) as i32;
                            all.insert("selected".into(), Tag::Int(held));
                            for (n, stack) in carried(host, player)? {
                                if let Some(saved) = stack.to_nbt(host) {
                                    all.insert(n.to_string().as_str().into(), Tag::Compound(saved));
                                }
                            }
                            let slots = [(held, EquipmentSlot::MainHand), (36, EquipmentSlot::Feet), (37, EquipmentSlot::Legs), (38, EquipmentSlot::Chest), (39, EquipmentSlot::Head), (40, EquipmentSlot::OffHand)];
                            for (n, slot) in slots {
                                if let Some(saved) = living.equipment(host, slot).and_then(|s| s.to_nbt(host)) {
                                    all.insert(n.to_string().as_str().into(), Tag::Compound(saved));
                                }
                            }
                            bridge::hand(Tag::Compound(all));
                            "tag".to_string()
                        }
                        // What is there, as its server is asked of it (entities.rs, facts): the client's own player by their UUID, any other by its number.
                        ["entity", key] => {
                            let player = host.local_player().filter(|p| p.uuid() == uuid(key) || p.entity().id().to_string() == *key);
                            let entity = match player {
                                Some(p) => p.entity(),
                                None => host.entity(key.parse().ok()?)?,
                            };
                            let known = crate::entities::facts_known(host, entity, player.map_or(0, |p| p.uuid()), player, false)?;
                            if player.is_some() { crate::entities::with_servers(known, crate::events::of_server(question)) } else { known.0 }
                        }
                        // What another wears, as its server told this client; the client's own player's is their inventory's.
                        ["equipment", key, worn] => {
                            let entity = host.entity(key.parse().ok()?)?;
                            let there = match host.living(entity) {
                                Some(living) => living.equipment(host, crate::entities::slot(worn)?).and_then(|stack| stack.to_nbt(host)),
                                // Of another, a client knows what its server told it (told.rs).
                                None if crate::away() => crate::told::worn(entity.id(), worn),
                                None => return None,
                            };
                            bridge::hand(Tag::Compound(there.unwrap_or_default()));
                            "tag".to_string()
                        }
                        ["entitymore", key] => {
                            let player = host.local_player().filter(|p| p.uuid() == uuid(key) || p.entity().id().to_string() == *key);
                            let entity = match player {
                                Some(p) => p.entity(),
                                None => host.entity(key.parse().ok()?)?,
                            };
                            crate::entities::more_with(host, entity, player.and_then(|_| crate::events::of_server(question)))?
                        }
                        ["abilities", key] => {
                            let player = host.local_player().filter(|p| p.uuid() == uuid(key))?;
                            let a = player.abilities(host)?;
                            format!("{} {} {} {} {}", a.may_fly && !crate::entities::by_attribute(host, player), a.flying, a.invulnerable, a.instabuild, a.may_build)
                        }
                        ["asset", id] => String::from_utf8(host.resource(PackType::ClientResources, &Identifier::parse(id).ok()?)?).ok()?,
                        ["lights", x, y, z] => {
                            let level = host.local_player()?.level(host)?;
                            let at = [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?];
                            match level.brightness(host, LightLayer::Sky, at).zip(level.brightness(host, LightLayer::Block, at)) {
                                Some((sky, blocks)) => format!("{sky} {blocks}"),
                                None => "-".to_string(),
                            }
                        }
                        ["light", x, y, z] => {
                            let level = host.local_player()?.level(host)?;
                            let at = [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?];
                            // Where Horizon has none yet (a chunk that comes): none of the blocks', the whole sky's, until it has.
                            (level.brightness(host, LightLayer::Block, at).unwrap_or(0) << 4 | level.brightness(host, LightLayer::Sky, at).unwrap_or(15) << 20).to_string()
                        }
                        ["boxes", numbers @ ..] => {
                            let of: Vec<f64> = numbers.iter().filter_map(|n| n.parse().ok()).collect();
                            let boxes = host.local_player()?.level(host)?.collision_boxes(host, *of.first_chunk::<6>()?)?;
                            boxes.iter().flatten().map(|v| v.to_string()).collect::<Vec<_>>().join(" ")
                        }
                        ["dimension"] => host.local_player()?.level(host)?.dimension().id(host)?,
                        words => {
                            let here = host.local_player().and_then(|p| p.level(host));
                            match here.and_then(|level| crate::there(host, level, words)) {
                                Some(answer) => answer,
                                None => return others(question),
                            }
                        }
                    };
                    Some(answer.encode_utf16().collect())
                }
            }
            """;
}
