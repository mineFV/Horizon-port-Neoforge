package horizonneo;

/**
 * `looks.rs` of the SDK package: how the mod's items look where its own code says it (ItemModels): the pieces its renderer of items draws, made models as Horizon reads its packs and put
 * where it draws them for each stack; the models that change by numbers of the mod's; and the sides of the blocks whose block entity's data draws them (Models.Sided).
 */
final class LooksRust {
    private LooksRust() {}

    static final String FILE = "src/looks.rs";

    /** For the mod `id`. */
    static String module(String id) {
        return TEMPLATE.replace("{MOD}", id).replace("{HEIGHTS}", Integer.toString(ItemModels.HEIGHTS));
    }

    private static final String TEMPLATE = """
            //! How the mod's items look where its own code says it. Its renderer of items is run once as Horizon reads its packs, for the pieces it
            //! draws (`{MOD}:drawn`, a model loader), then for each stack drawn, for where it puts them (a special model of the same name); the models that change by
            //! numbers of the mod's are chosen by its Java (`{MOD}:overrides`). Written by horizon-port-neoforge.
            use mod_api::{
                BakeModelLoaderEvent, BlockEntityDrawContext, ClientHost, Compound, ItemModelTransform, ItemModelUpdateEvent, ItemStack, ModelLoaderQuad, SpecialModelPart, SpecialModelQuad, SpecialModelRenderer, Tag,
                TerrainMaterial, TerrainModelOptions, TerrainShade,
            };

            use crate::bridge::{self, Painted};
            use crate::{draws, types};

            pub const DRAWN: &str = "{MOD}:drawn";
            pub const OVERRIDES: &str = "{MOD}:overrides";
            /// An item whose model the mod's own code makes (ItemModels, made): the same as it is held, and as it is used, which its faces may follow from frame to frame.
            pub const MADE: &str = "{MOD}:made";
            pub const USED: &str = "{MOD}:used";
            /// In how many heights a fluid in an item is drawn (ItemModels.HEIGHTS).
            const HEIGHTS: i32 = {HEIGHTS};

            fn field<'a>(of: &'a Tag, name: &str) -> Option<&'a Tag> {
                if let Tag::Compound(c) = of { c.get(&crate::key(name)) } else { None }
            }

            fn text(of: &Tag, name: &str) -> Option<String> {
                match field(of, name) {
                    Some(Tag::String(s)) => Some(String::from_utf16_lossy(&s.0)),
                    _ => None,
                }
            }

            fn number(of: Option<&Tag>) -> Option<f64> {
                Some(match of? {
                    Tag::Byte(n) => f64::from(*n),
                    Tag::Short(n) => f64::from(*n),
                    Tag::Int(n) => f64::from(*n),
                    Tag::Long(n) => *n as f64,
                    Tag::Float(bits) => f64::from(f32::from_bits(*bits)),
                    Tag::Double(bits) => f64::from_bits(*bits),
                    _ => return None,
                })
            }

            /// What a picture is called among the package's own (draws.rs), without `textures/` nor `.png`.
            fn plain(picture: &str) -> String {
                let (space, path) = picture.split_once(':').unwrap_or(("minecraft", picture));
                let path = path.strip_suffix(".png").unwrap_or(path);
                let path = path.strip_prefix("textures/").unwrap_or(path);
                format!("{space}:{}", if space == "minecraft" { crate::types::moved(path) } else { path })
            }

            /// A face the mod's code draws: its corners, where each is in its picture, which picture, its colour, and whether it is seen from behind too.
            struct Face {
                at: [[f32; 3]; 4],
                uv: [[f32; 2]; 4],
                picture: String,
                sprite: bool,
                color: u32,
                both: bool,
            }

            fn faces(painted: &[Painted]) -> Vec<Face> {
                let mut out = Vec::new();
                for piece in painted.iter().filter(|p| p.kind == 20) {
                    let named: Vec<&str> = piece.text.split('\\n').collect();
                    let sprite = named.first() == Some(&"atlas");
                    let both = piece.numbers.first().is_some_and(|way| way & 8 == 0);
                    for q in 0..piece.places.len() / 20 {
                        let corner = |k: usize| &piece.places[(q * 4 + k) * 5..(q * 4 + k) * 5 + 5];
                        let picture = if sprite { named.get(q + 1).copied().unwrap_or("") } else { piece.text.as_str() };
                        out.push(Face {
                            at: [0, 1, 2, 3].map(|k| [corner(k)[0], corner(k)[1], corner(k)[2]]),
                            uv: [0, 1, 2, 3].map(|k| [corner(k)[3], corner(k)[4]]),
                            picture: plain(picture),
                            sprite,
                            color: piece.numbers.get(1 + q * 8).copied().unwrap_or(-1) as u32,
                            both,
                        });
                    }
                }
                out
            }

            /// Those of the mod's own pictures, each with the place of its colour among those drawn: the tint it takes.
            fn tinted(faces: &[Face]) -> (Vec<(usize, &Face)>, Vec<u32>) {
                let (mut out, mut colors): (Vec<(usize, &Face)>, Vec<(&str, u32)>) = (Vec::new(), Vec::new());
                for face in faces.iter().filter(|f| !f.sprite) {
                    let key = (face.picture.as_str(), face.color);
                    let at = colors.iter().position(|c| *c == key).unwrap_or_else(|| {
                        colors.push(key);
                        colors.len() - 1
                    });
                    out.push((at, face));
                }
                (out, colors.into_iter().map(|c| c.1).collect())
            }

            /// A model of the package's own is baked: the faces the mod's renderer draws of its item's own stack; of a fluid's model (`height`), those of the water in it.
            pub fn bake(event: &mut BakeModelLoaderEvent<'_>) {
                if event.loader != DRAWN {
                    return;
                }
                let Some(item) = text(event.config, "item") else {
                    return;
                };
                let height = number(field(event.config, "height")).unwrap_or(0.0) as i32;
                let painted = bridge::item_drawn(None, &item, height, &mut |_| None);
                let faces = faces(&painted);
                let (own, _) = tinted(&faces);
                let mut put = |face: &Face, texture: String, high: f32, tint_index: usize| {
                    for turned in [false, true] {
                        if turned && !face.both {
                            continue;
                        }
                        let order = if turned { [0, 3, 2, 1] } else { [0, 1, 2, 3] };
                        event.quads.push(ModelLoaderQuad {
                            positions: order.map(|k| face.at[k]),
                            uvs: order.map(|k| [face.uv[k][0], face.uv[k][1] * high]),
                            texture: texture.clone(),
                            cull: None,
                            tint_index: tint_index as i32,
                            shade: true,
                        });
                    }
                };
                if height > 0 {
                    for face in faces.iter().filter(|f| f.sprite) {
                        put(face, "fluid".to_string(), 1.0, 0);
                    }
                } else {
                    for (tint, face) in own {
                        // The model's own file names the whole picture (ItemModels), at the top of a square when it is wider than high.
                        put(face, face.picture.clone(), draws::whole(&face.picture).1, tint);
                    }
                }
                if event.quads.is_empty() {
                    bridge::said(format!("{item}: the mod's renderer draws nothing of it"));
                }
            }

            /// How high the water of a full stack is drawn, from where to where, as its model was baked last.
            fn full_height() -> Option<(f32, f32)> {
                static FULL: std::sync::Mutex<Option<Option<(f32, f32)>>> = std::sync::Mutex::new(None);
                let mut full = FULL.lock().unwrap_or_else(|e| e.into_inner());
                *full.get_or_insert_with(|| {
                    let item = types::FLUID_ITEM?;
                    heights(&faces(&bridge::item_drawn(None, item, HEIGHTS, &mut |_| None)))
                })
            }

            fn heights(faces: &[Face]) -> Option<(f32, f32)> {
                let ys = || faces.iter().filter(|f| f.sprite).flat_map(|f| f.at.iter().map(|p| p[1]));
                let (low, high) = (ys().fold(f32::MAX, f32::min), ys().fold(f32::MIN, f32::max));
                (low < high).then_some((low, high))
            }

            /// The matrix a piece is drawn under, as a special model takes it: its rows.
            fn rows(m: &[f32]) -> [f32; 12] {
                match m.first_chunk::<16>() {
                    Some(m) => std::array::from_fn(|i| m[i % 4 * 4 + i / 4]),
                    None => SpecialModelPart::IDENTITY,
                }
            }

            pub struct Drawn;

            impl SpecialModelRenderer for Drawn {
                fn extract(&self, host: &dyn ClientHost, stack: &ItemStack, config: &Tag) -> Result<Vec<SpecialModelPart>, String> {
                    let Some(tag) = stack.to_nbt(host) else {
                        return Ok(Vec::new());
                    };
                    let painted = bridge::item_drawn(Some(&tag), "", 0, &mut draws::client(host));
                    let mut parts = Vec::new();
                    // The block it is of, its block entity's data as the stack says it.
                    for piece in painted.iter().filter(|p| p.kind == 24) {
                        let (block, look) = piece.text.split_once('\\n').unwrap_or((&piece.text, ""));
                        let at = rows(&piece.matrix);
                        if let Some(model) = text(config, "block") {
                            parts.push(SpecialModelPart::new(model).with_transform(at));
                        }
                        if let Some(sided) = types::SIDED.iter().find(|s| s.0 == block) {
                            parts.extend(sides(sided.1, look).into_iter().map(|name| SpecialModelPart::new(name).with_transform(at)));
                        }
                    }
                    let faces = faces(&painted);
                    if let (Some((low, high)), Some((from, to))) = (heights(&faces), full_height()) {
                        let height = (((high - low) / (to - from) * HEIGHTS as f32).ceil() as i32).clamp(1, HEIGHTS);
                        if let Some(face) = faces.iter().find(|f| f.sprite) {
                            let sprite = draws::sprite(&face.picture).replace(':', "/");
                            parts.push(SpecialModelPart::new(format!("{MOD}:horizon_port/fluid/{sprite}/{height}")).with_tints(vec![face.color]));
                        }
                    }
                    let (own, colors) = tinted(&faces);
                    if let (false, Some(model)) = (own.is_empty(), text(config, "model")) {
                        parts.push(SpecialModelPart::new(model).with_tints(colors));
                    }
                    Ok(parts)
                }
            }

            /// Who has the stack a node was last chosen for in use: whether this client's player, for how long still, and the seed its model is given.
            static USING: std::sync::Mutex<(bool, i32, i32)> = std::sync::Mutex::new((false, 0, 0));

            /// The faces of a model the mod's own code makes, where it is shown, turned as the mod turns it there.
            pub struct Made;

            impl SpecialModelRenderer for Made {
                fn extract(&self, host: &dyn ClientHost, stack: &ItemStack, config: &Tag) -> Result<Vec<SpecialModelPart>, String> {
                    let Some(tag) = stack.to_nbt(host) else {
                        return Ok(Vec::new());
                    };
                    let display = text(config, "display").unwrap_or_default();
                    let used = field(config, "type").is_some() && text(config, "type").as_deref() == Some(USED);
                    let (local, remaining, seed) = if used { *USING.lock().unwrap_or_else(|e| e.into_inner()) } else { (false, 0, 0) };
                    static FACES: crate::Looked<std::sync::Arc<Vec<Face>>> = crate::Looked::new();
                    let key = format!("{display} {used} {local} {remaining} {seed} {tag:?}");
                    let faces = FACES.get(key, || {
                        std::sync::Arc::new(faces(&bridge::item_made(&tag, &display, (local, used, remaining), seed, &mut draws::client(host)).unwrap_or_default()))
                    });
                    let (mut quads, mut colors): (Vec<SpecialModelQuad>, Vec<u32>) = (Vec::new(), Vec::new());
                    for face in faces.iter().filter(|f| f.sprite) {
                        let tint = colors.iter().position(|c| *c == face.color).unwrap_or_else(|| {
                            colors.push(face.color);
                            colors.len() - 1
                        });
                        for turned in [false, true] {
                            if turned && !face.both {
                                continue;
                            }
                            let order = if turned { [0, 3, 2, 1] } else { [0, 1, 2, 3] };
                            let mut quad = SpecialModelQuad::new(order.map(|k| face.at[k]), order.map(|k| face.uv[k]), draws::sprite(&face.picture));
                            quad.tint_index = Some(tint as u32);
                            quads.push(quad);
                        }
                    }
                    Ok(vec![SpecialModelPart::from_quads(quads).with_tints(colors).with_item_transform(ItemModelTransform::IDENTITY)])
                }
            }

            /// An item of the mod's whose code may make its model: whether it does is asked once of each; one that doesn't is drawn from its files.
            fn made(host: &dyn ClientHost, event: &mut ItemModelUpdateEvent<'_>) {
                static OURS: std::sync::Mutex<std::collections::BTreeMap<String, bool>> = std::sync::Mutex::new(std::collections::BTreeMap::new());
                let Some(item) = text(event.config, "item") else {
                    return;
                };
                let known = OURS.lock().unwrap_or_else(|e| e.into_inner()).get(&item).copied();
                let ours = known.unwrap_or_else(|| {
                    let ours = event.stack.to_nbt(host).is_some_and(|tag| bridge::item_made(&tag, "none", (false, false, 0), 0, &mut draws::client(host)).is_some());
                    OURS.lock().unwrap_or_else(|e| e.into_inner()).insert(item, ours);
                    ours
                });
                if !ours {
                    event.models.push("plain".to_string());
                    return;
                }
                let owner = event.owner.map_or((false, false, 0), |o| (o.is_local_player, o.using_this_item, o.use_item_remaining_ticks));
                *USING.lock().unwrap_or_else(|e| e.into_inner()) = (owner.0, owner.2, event.seed);
                let shown = event.display.name();
                // A shelf, which 1.21.1 hasn't, shows it as a frame does.
                let shown = if shown == "on_shelf" { "fixed" } else { shown };
                event.models.push(if owner.1 { format!("{shown}_used") } else { shown.to_string() });
            }

            /// A model that changes by numbers of the mod's: the last of its overrides those of this stack are enough for, as Minecraft 1.21.1 takes it; `base` where none is.
            pub fn choose(host: &dyn ClientHost, event: &mut ItemModelUpdateEvent<'_>) {
                if event.kind == MADE {
                    made(host, event);
                    return;
                }
                if event.kind != OVERRIDES {
                    return;
                }
                let when = match field(event.config, "when") {
                    Some(Tag::List(all)) => all,
                    _ => return,
                };
                let stack = event.stack.to_nbt(host);
                let owner = event.owner.map_or((false, false, 0), |o| (o.is_local_player, o.using_this_item, o.use_item_remaining_ticks));
                static NUMBERS: crate::Looked<Vec<(String, f32)>> = crate::Looked::new();
                let asked = |name: &str| -> Option<f32> {
                    let tag = stack.as_ref()?;
                    let key = format!("{} {owner:?} {} {tag:?}", draws::ticks() / 4, event.seed);
                    let all = NUMBERS.get(key, || bridge::item_numbers(tag, owner, event.seed, &mut draws::client(host)));
                    all.into_iter().find(|n| n.0 == name).map(|n| n.1)
                };
                let component = |id: &str| stack.as_ref().and_then(|s| s.get(&crate::key("components")).and_then(|c| text(c, id)));
                let fits = |one: &Tag| -> bool {
                    if let Some(id) = text(one, "component") {
                        return component(&id).is_some() && component(&id) == text(one, "is");
                    }
                    let Tag::Compound(all) = one else {
                        return false;
                    };
                    // A number the mod gives none of is none at all.
                    all.iter().all(|(name, least)| match (asked(&String::from_utf16_lossy(&name.0)), number(Some(least))) {
                        (Some(given), Some(least)) => given >= least as f32,
                        _ => false,
                    })
                };
                let chosen = (0..when.len()).rev().find(|&i| when.get(i).is_some_and(|one| fits(&one)));
                event.models.push(chosen.map_or("base".to_string(), |i| i.to_string()));
            }

            /// Mekanism's RelativeSide, in its order.
            const RELATIVE: [&str; 6] = ["front", "left", "right", "back", "top", "bottom"];

            /// Every piece the sides of those blocks may be drawn with (types.rs, SIDED).
            pub fn sided_models() -> Vec<String> {
                let mut all = Vec::new();
                for &(_, parts, _) in types::SIDED {
                    for side in RELATIVE {
                        for piece in ["leds", "leds_lit", "port", "port_lit"] {
                            all.push(format!("{parts}/{side}_{piece}"));
                        }
                    }
                }
                all
            }

            /// The pieces of the sides of such a block, by their states in RELATIVE's order (TileEntityEnergyCube.CubeSideState: 0 lets energy out, 1 takes it in, else neither).
            fn sides(parts: &str, look: &str) -> Vec<String> {
                let mut out = Vec::new();
                for (i, side) in RELATIVE.iter().enumerate() {
                    let own: &[&str] = match look.as_bytes().get(i) {
                        Some(b'0') => &["leds_lit", "port_lit"],
                        Some(b'1') => &["leds", "port"],
                        _ => &["leds"],
                    };
                    out.extend(own.iter().map(|piece| format!("{parts}/{side}_{piece}")));
                }
                out
            }

            /// Such a block's sides, drawn by its block entity: turned as its blockstate turns its model for that `facing`. Whether all were.
            pub fn draw_sides(draw: &mut dyn BlockEntityDrawContext, sided: &(&str, &str, &[(&str, i32, i32)]), facing: Option<&str>, look: &str) -> bool {
                let (_, x, y) = sided.2.iter().find(|t| Some(t.0) == facing).copied().unwrap_or(("", 0, 0));
                draw.push();
                draw.rotate_about([0.0, 1.0, 0.0], -y as f32, [0.5; 3]);
                draw.rotate_about([1.0, 0.0, 0.0], -x as f32, [0.5; 3]);
                let pieces = crate::PIECES.lock().unwrap_or_else(|e| e.into_inner());
                let mut whole = true;
                for name in sides(sided.1, look) {
                    let Some(&piece) = pieces.get(&name) else {
                        whole = false;
                        continue;
                    };
                    let mut options = TerrainModelOptions::default();
                    options.material = TerrainMaterial::Cutout;
                    options.shade = TerrainShade::Model;
                    if let Err(e) = draw.terrain_model(piece, options) {
                        bridge::said(format!("{name}: a side's piece couldn't be drawn: {e:?}"));
                        whole = false;
                    }
                }
                draw.pop();
                whole
            }

            /// The models of the coloured faces of the blocks whose block entity draws them (types.rs, TINTED).
            pub fn tinted_models() -> Vec<String> {
                let mut all: Vec<String> = types::TINTED.iter().flat_map(|t| t.1).flat_map(|f| [f.1, f.2]).filter(|m| !m.is_empty()).map(str::to_string).collect();
                all.sort();
                all.dedup();
                all
            }

            /// Such a block's coloured faces, drawn by its block entity: those of its state's variant, turned as its blockstate turns its model, each in its model's own way, in the colour the
            /// mod's Java gave (HorizonBridge.save, or on this client, `here`: by the faces' tint index, the first it gives one for); in none, as they are. Whether all were.
            pub fn draw_tinted(draw: &mut dyn BlockEntityDrawContext, faces: &[(&str, &str, &str, i32, i32)], state: &dyn Fn(&str) -> Option<String>, nbt: &Compound, here: Option<Vec<i32>>) -> bool {
                let its = |key: &str| key.is_empty() || key.split(',').all(|pair| pair.split_once('=').is_some_and(|(name, value)| state(name).as_deref() == Some(value)));
                let Some(&(_, model, other, x, y)) = faces.iter().find(|f| its(f.0)) else {
                    return true;
                };
                // Its data has the property of its data-based model (HorizonModelData).
                let name = if !other.is_empty() && look_text(nbt) == "1" { other } else { model };
                if name.is_empty() {
                    return true;
                }
                let Some(&piece) = crate::PIECES.lock().unwrap_or_else(|e| e.into_inner()).get(name) else {
                    return false;
                };
                let mut options = TerrainModelOptions::default();
                let told = match nbt.get(&crate::key("horizon:tint")) {
                    Some(Tag::IntArray(colors)) => Some(colors.clone()),
                    _ => here,
                };
                if let Some(color) = told.iter().flatten().find(|c| **c != -1) {
                    options = options.with_tint(*color as u32 & 0xFFFFFF);
                }
                draw.push();
                draw.rotate_about([0.0, 1.0, 0.0], -y as f32, [0.5; 3]);
                draw.rotate_about([1.0, 0.0, 0.0], -x as f32, [0.5; 3]);
                let drawn = draw.terrain_model(piece, options);
                draw.pop();
                if let Err(e) = &drawn {
                    bridge::said(format!("{name}: a block's coloured faces couldn't be drawn: {e:?}"));
                }
                drawn.is_ok()
            }

            /// What the server tells the clients of such a block (HorizonBridge.save).
            pub fn look(nbt: &Compound) -> Option<Compound> {
                let mut out = Compound::new();
                for name in ["horizon:look", "horizon:tint"] {
                    if let Some(tag) = nbt.get(&crate::key(name)) {
                        out.insert(crate::key(name), tag.clone());
                    }
                }
                (!out.is_empty()).then_some(out)
            }

            pub fn look_text(nbt: &Compound) -> String {
                match nbt.get(&crate::key("horizon:look")) {
                    Some(Tag::String(s)) => String::from_utf16_lossy(&s.0),
                    _ => String::new(),
                }
            }
            """;
}
