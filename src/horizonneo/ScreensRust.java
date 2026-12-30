package horizonneo;

/**
 * `screens.rs` of the SDK package: the mod's own screens over its machines' menus, which its translated Java draws and answers
 * (bridge.rs, screen and input; HorizonScreens): what it draws painted through Horizon's API, the mouse and the keys handed to it
 * first, and what its Java asks of the player's client.
 */
final class ScreensRust {
    private ScreensRust() {}

    static final String FILE = "src/screens.rs";

    /** For the mod `id`. */
    static String module(String id) {
        return TEMPLATE.replace("{MOD}", id);
    }

    private static final String TEMPLATE = """
            //! The mod's own screens over its machines' menus. The mod's Java draws them (bridge.rs, screen): a frame of one is
            //! asked for once, as Horizon draws the menu's panel; what it draws under the slots is painted then, what it draws over
            //! them once Horizon has drawn the slots' items. The mouse and the keys are the screen's first, and Horizon's when it
            //! hands them back: the slots are Horizon's menu's. A screen the Java can't draw is a plain panel. In single player
            //! alone: another client has no machine of the mod's to draw. Written by horizon-port-neoforge.
            use std::collections::{BTreeMap, HashMap};
            use std::sync::atomic::{AtomicBool, AtomicI32, AtomicU32, Ordering};
            use std::sync::{Mutex, MutexGuard};

            use mod_api::client::hud_layout::{Blend, PoseOp};
            use mod_api::text::{Text, TextContent};
            use mod_api::{CameraType, ClientModifiers, KeyConflictContext, KeyRegistration, Registrar, ClientHost, DrawContext, GuiDraw, GuiLayer, GuiLayerPlacement, ItemStack, ScreenDrawEvent, ScreenView, SoundAttenuation, SoundPlay, SoundRef, SoundSource, SoundState};

            use crate::bridge::{self, Drawn, Piece};
            use crate::types;

            /// The screen open now: how far Horizon puts it from where the Java does (both centre it, on sizes of their own), what is
            /// left to paint over the slots in this frame.
            #[derive(Default)]
            struct Open {
                shift: [f32; 2],
                over: Vec<Drawn>,
            }

            static OPEN: Mutex<Open> = Mutex::new(Open { shift: [0.0; 2], over: Vec::new() });
            /// The blocks whose menu the mod's Java opened with a screen of its own (`opens`), each as large as it was last.
            static OWN: Mutex<BTreeMap<String, [i32; 2]>> = Mutex::new(BTreeMap::new());
            /// The client's ticks since the last frame and since the game began, the part of a tick gone (its bits).
            static TICKS: AtomicI32 = AtomicI32::new(0);
            pub static ALL_TICKS: AtomicU32 = AtomicU32::new(0);
            static PARTIAL: AtomicU32 = AtomicU32::new(0);
            /// The sounds the mod's Java plays, by the number it knows each by: Horizon's; and the last number given.
            static SOUNDS: Mutex<(u32, BTreeMap<u32, SoundRef>)> = Mutex::new((0, BTreeMap::new()));
            /// Whether the mod's screen asked to be closed.
            static CLOSES: AtomicBool = AtomicBool::new(false);
            /// The mod's client opens a screen of its own, over no menu ("openscreen": true), or closes it ("closescreen"): done at the client's next tick.
            static FREE: Mutex<Option<bool>> = Mutex::new(None);
            /// Whether the mod's Java has a screen of its own open. Horizon says which menu a screen that closes was over, not whose: an item's own may be closed by its server first (here.rs).
            static SHOWN: AtomicBool = AtomicBool::new(false);
            /// What the mod's screen clicked of its own menu ("menubutton"), sent to the server at the client's next tick.
            static BUTTONS: Mutex<Vec<i32>> = Mutex::new(Vec::new());

            fn lock<T>(m: &Mutex<T>) -> MutexGuard<'_, T> {
                m.lock().unwrap_or_else(|e| e.into_inner())
            }

            /// The mod's Java opened the menu of a `block`: with a screen of its own, that large (0 by 0: not known), or without.
            pub fn opens(block: &str, own: Option<[i32; 2]>) {
                let mut blocks = lock(&OWN);
                match own {
                    Some(size) => blocks.insert(block.to_string(), size),
                    None => blocks.remove(block),
                };
            }

            /// On another game's server: how large the mod's own screen is over the menu that one opened for this client last (HorizonAfar.menu); None: over none.
            static AFAR: Mutex<Option<[i32; 2]>> = Mutex::new(None);

            pub fn afar(menu: Option<[i32; 2]>) {
                *lock(&AFAR) = menu;
                *lock(&HELD) = None;
            }

            /// There, how large it was over each block's menu when it was last seen: a menu is laid out before its server's word of it is read.
            static SIZES: Mutex<BTreeMap<String, [i32; 2]>> = Mutex::new(BTreeMap::new());

            /// What its Horizon menu held in its slots but the player's as the mod's Java was last told.
            static HELD: Mutex<Option<mod_api::Compound>> = Mutex::new(None);

            /// The client's own menu over that one shows what it holds.
            fn follow(host: &dyn ClientHost, menu: mod_api::MenuRef) {
                let own = menu.slot_count(host).unwrap_or(0).saturating_sub(36);
                let mut now = mod_api::Compound::new();
                for i in 0..own {
                    if let Some(stack) = menu.slot(host, i).flatten().and_then(|stack| stack.to_nbt(host)) {
                        now.insert(i.to_string().as_str().into(), mod_api::Tag::Compound(stack));
                    }
                }
                let mut held = lock(&HELD);
                if held.as_ref() != Some(&now) {
                    *held = Some(now.clone());
                    drop(held);
                    bridge::client_slots(now, &mut crate::draws::client(host));
                }
            }

            /// Whether the menu of a `block` is drawn by the mod's own screen, its background and labels its own: how large then.
            pub fn own(block: &str) -> Option<[i32; 2]> {
                if crate::away() {
                    let now = *lock(&AFAR);
                    return now.or_else(|| lock(&SIZES).get(block).copied()).or(Some([0, 0]));
                }
                lock(&OWN).get(block).copied()
            }

            /// Whether the screen is over a menu of the mod's with no block (here.rs): the chest Horizon opened for it, on the client of the one who plays here.
            fn alone(host: &dyn ClientHost, screen: &ScreenView<'_>) -> bool {
                screen.menu.is_some_and(|menu| menu.starts_with("minecraft:generic_9x"))
                    && if crate::away() { lock(&AFAR).is_some() } else { host.local_player().is_some_and(|player| crate::here::is_open(player.uuid())) }
            }

            /// Whether a screen of the mod's own is open, over no menu.
            pub fn free(host: &dyn ClientHost) -> bool {
                host.mod_screen() == Some("{MOD}")
            }

            /// Whether the screen is one of the menus the package declares, one of those, or the mod's own over none.
            fn mine(host: &dyn ClientHost, screen: &ScreenView<'_>) -> bool {
                screen.menu.is_some_and(|menu| types::MENU_TYPES.contains(&menu)) || alone(host, screen) || free(host)
            }

            /// The mod's own screen over a menu with no block, the whole of it, in the place of the chest's: false when it isn't one, or can't be drawn.
            pub fn whole(host: &dyn ClientHost, screen: &ScreenView<'_>, draw: &mut dyn DrawContext) -> bool {
                if !alone(host, screen) {
                    return false;
                }
                all(host, draw)
            }

            /// All that a screen draws which is the mod's alone.
            fn all(host: &dyn ClientHost, draw: &mut dyn DrawContext) -> bool {
                let Some(made) = made(host, draw.size(), host.cursor()) else {
                    return false;
                };
                *lock(&OPEN) = Open::default();
                paint(host, draw, &made.under, [0.0; 2]);
                paint(host, draw, &made.over, [0.0; 2]);
                if made.closes {
                    CLOSES.store(true, Ordering::Relaxed);
                }
                true
            }

            /// What the mod's screen draws now, the window that large, the mouse there.
            fn made(host: &dyn ClientHost, size: [f32; 2], mouse: [f32; 2]) -> Option<bridge::Frame> {
                let player = host.local_player()?;
                let size = size.map(|n| n.ceil() as i32);
                let at = mouse.map(|n| n.floor() as i32);
                let ticks = TICKS.swap(0, Ordering::Relaxed).clamp(0, 20);
                let partial = f32::from_bits(PARTIAL.load(Ordering::Relaxed));
                let held = host.modifiers().bits as i32;
                let menu = player.container_menu(host);
                if let Some(menu) = menu.filter(|_| crate::away() && lock(&AFAR).is_some()) {
                    follow(host, menu);
                }
                let carried = crate::here::carried(player.uuid())
                    .or_else(crate::told::carried)
                    .or_else(|| menu.and_then(|menu| menu.carried(host)).flatten().and_then(|stack| stack.to_nbt(host)))
                    .unwrap_or_default();
                let made = bridge::screen(player.uuid(), size, at, partial, ticks, held, carried, &mut crate::draws::client(host));
                if made.is_some() {
                    SHOWN.store(true, Ordering::Relaxed);
                }
                made
            }

            /// A tick of the client's; the mod's screen closes when it asked to.
            pub fn ticked(host: &mut dyn ClientHost) {
                TICKS.fetch_add(1, Ordering::Relaxed);
                ALL_TICKS.fetch_add(1, Ordering::Relaxed);
                for number in std::mem::take(&mut *lock(&BUTTONS)) {
                    if let Some(player) = host.local_player().map(|player| player.uuid()).filter(|uuid| crate::here::is_open(*uuid)) {
                        crate::here::press(player, number);
                        continue;
                    }
                    let menu = host.local_player().and_then(|player| player.container_menu(&*host));
                    if !menu.is_some_and(|menu| menu.click_button(host, number)) {
                        bridge::said("a click on a slot of its screen couldn't be sent to the server".to_string());
                    }
                }
                if CLOSES.swap(false, Ordering::Relaxed) {
                    if free(&*host) {
                        host.mod_screen_close("{MOD}");
                    } else {
                        host.close_screen();
                    }
                }
                let wants = lock(&FREE).take();
                match wants {
                    Some(true) if host.mod_screen_open("{MOD}") => SHOWN.store(true, Ordering::Relaxed),
                    Some(true) => closed(&*host),
                    Some(false) => host.mod_screen_close("{MOD}"),
                    // Nothing is over the world any more: whatever closed it, its Java has none open either (what a key does there depends on it).
                    None if host.playing() && SHOWN.load(Ordering::Relaxed) => closed(&*host),
                    None => {}
                }
            }

            /// A frame begins, `partial` of a tick gone.
            pub fn frame(partial: f32) {
                PARTIAL.store(partial.to_bits(), Ordering::Relaxed);
                *lock(&HUD) = None;
            }

            /// What the mod draws over the world in this frame, each thing by its name; None until the first is asked for.
            static HUD: Mutex<Option<Vec<(String, Vec<Drawn>)>>> = Mutex::new(None);

            /// Where each of them goes, as Horizon starts. Horizon draws the hearts, the armour, the food and the air as one, and the experience, the jump and where players are as another.
            pub fn layers(layers: &mut Vec<GuiLayer>) {
                for line in bridge::layers() {
                    let words: Vec<&str> = line.split('\\t').collect();
                    let [id, how, other] = words.as_slice() else {
                        continue;
                    };
                    let other = match other.strip_prefix("minecraft:") {
                        Some("armor_level" | "food_level" | "air_level") => "minecraft:player_health",
                        Some("jump_meter" | "experience_bar" | "experience_level") => "minecraft:contextual_info_bar",
                        // Neither is one of Horizon's: what the camera sees through is under them all, what tells of the game itself over them.
                        Some("camera_overlays" | "demo_overlay" | "debug_overlay" | "saving_indicator" | "spectator_tooltip") => "",
                        _ => other,
                    };
                    let placement = match (*how, other) {
                        ("above", "") => GuiLayerPlacement::AboveAll,
                        ("above", _) => GuiLayerPlacement::Above(other.to_string()),
                        (_, "") => GuiLayerPlacement::BelowAll,
                        _ => GuiLayerPlacement::Below(other.to_string()),
                    };
                    layers.push(GuiLayer { id: id.to_string(), placement });
                }
            }

            /// One of them is drawn.
            pub fn layer(host: &dyn ClientHost, name: &str, draw: &mut dyn DrawContext) {
                if !name.starts_with("{MOD}:") {
                    return;
                }
                let Some(player) = host.local_player() else {
                    return;
                };
                if lock(&HUD).is_none() {
                    let size = draw.size().map(|n| n.ceil() as i32);
                    // How high the hearts, the armour, the food and the air come (Horizon's hud_layout.rs), for one who has any.
                    let (mut left, mut right) = (39, 39);
                    let living = host.living(player.entity()).filter(|_| player.is_creative(host) == Some(false) && player.is_spectator(host) == Some(false));
                    if let Some(living) = living {
                        let most = living.max_health(host).unwrap_or(20.0).max(living.health(host).unwrap_or(0.0)) + living.absorption(host).unwrap_or(0.0);
                        let rows = (most / 20.0).ceil() as i32;
                        left += (rows - 1) * (12 - rows).max(3) + 10;
                        if living.attribute_value(host, "minecraft:armor").is_some_and(|armor| armor.floor() > 0.0) {
                            left += 10;
                        }
                        right += 10;
                        let (air, most) = (player.entity().air_supply(host).unwrap_or(300), player.entity().max_air_supply(host).unwrap_or(300));
                        if air < most {
                            right += 10;
                        }
                    }
                    let drawn = bridge::hud(player.uuid(), size, f32::from_bits(PARTIAL.load(Ordering::Relaxed)), [left, right, 0], &mut crate::draws::client(host));
                    *lock(&HUD) = Some(drawn);
                }
                let pieces = lock(&HUD).as_mut().and_then(|all| all.iter_mut().find(|l| l.0 == name).map(|l| std::mem::take(&mut l.1))).unwrap_or_default();
                paint(host, draw, &pieces, [0.0; 2]);
            }

            /// The mod's own screen over the menu of the block, as Horizon draws the menu's panel: false when it isn't one.
            pub fn draw(host: &dyn ClientHost, event: &mut ScreenDrawEvent<'_>) -> bool {
                let Some(size) = own(event.block) else {
                    return false;
                };
                if crate::away() && size[0] > 0 && lock(&SIZES).get(event.block) != Some(&size) {
                    lock(&SIZES).insert(event.block.to_string(), size);
                }
                let shift = lock(&OPEN).shift;
                let mouse = host.cursor();
                match made(host, event.draw.size(), [mouse[0] - shift[0], mouse[1] - shift[1]]) {
                    Some(made) => {
                        let shift = [event.origin[0] - made.corner[0] as f32, event.origin[1] - made.corner[1] as f32];
                        paint(host, &mut *event.draw, &made.under, shift);
                        let mut open = lock(&OPEN);
                        open.shift = shift;
                        open.over = made.over;
                        if made.closes {
                            CLOSES.store(true, Ordering::Relaxed);
                        }
                    }
                    None => {
                        lock(&OPEN).over.clear();
                        plain(host, event);
                    }
                }
                true
            }

            /// What the mod's screen draws over the slots, once Horizon has drawn their items.
            pub fn over(host: &dyn ClientHost, screen: &ScreenView<'_>, draw: &mut dyn DrawContext) {
                if free(host) {
                    // One that can't be drawn isn't left open over the game.
                    if !all(host, draw) {
                        CLOSES.store(true, Ordering::Relaxed);
                    }
                    return;
                }
                if !mine(host, screen) {
                    return;
                }
                let (pieces, shift) = {
                    let mut open = lock(&OPEN);
                    (std::mem::take(&mut open.over), open.shift)
                };
                paint(host, draw, &pieces, shift);
            }

            /// The plain panel Horizon draws for a mod's menu, when the mod's own screen can't be drawn: its slots' frames, its title
            /// and the inventory's name.
            fn plain(host: &dyn ClientHost, event: &mut ScreenDrawEvent<'_>) {
                let Some(&(_, size, slots, inventory)) = types::SCREENS.iter().find(|s| s.0 == event.block) else {
                    return;
                };
                let [x, y] = event.origin;
                event.draw.fill([x, y, size[0], size[1]], 0xFF00_0000);
                event.draw.fill([x + 1.0, y + 1.0, size[0] - 2.0, size[1] - 2.0], 0xFFC6_C6C6);
                let own = (0..36).map(|i| {
                    let row = if i < 9 { 58.0 } else { ((i - 9) / 9) as f32 * 18.0 };
                    [inventory[0] + (i % 9) as f32 * 18.0, inventory[1] + row]
                });
                for at in own.chain(slots.iter().copied().flatten()) {
                    event.draw.fill([x + at[0] - 1.0, y + at[1] - 1.0, 18.0, 18.0], 0xFF37_3737);
                    event.draw.fill([x + at[0], y + at[1], 17.0, 17.0], 0xFFFF_FFFF);
                    event.draw.fill([x + at[0], y + at[1], 16.0, 16.0], 0xFF8B_8B8B);
                }
                if let Some(title) = host.screen_title() {
                    event.draw.text(&title, [x + 8.0, y + 6.0], 0xFF40_4040, false);
                }
                let name = host.translate("container.inventory").unwrap_or_else(|| "Inventory".to_string());
                event.draw.text(&name, [x + 8.0, y + inventory[1] - 11.0], 0xFF40_4040, false);
            }

            /// A text of the mod's from its JSON form, kept once read: a screen draws the same ones each frame.
            fn text_of(host: &dyn ClientHost, json: &str) -> Option<Text> {
                static READ: Mutex<Option<HashMap<String, Option<Text>>>> = Mutex::new(None);
                let mut read = lock(&READ);
                let read = read.get_or_insert_with(HashMap::new);
                if let Some(text) = read.get(json) {
                    return text.clone();
                }
                let text = host.text_from_json(json).ok().flatten();
                if text.is_none() {
                    bridge::said(format!("a text of its screen isn't one Horizon reads: {json}"));
                }
                if read.len() > 4096 {
                    read.clear();
                }
                read.insert(json.to_string(), text.clone());
                text
            }

            /// Where Horizon has a texture the mod names `mod:gui/bar.png` or `mod:textures/gui/x.png`: the package keeps it under
            /// `textures/gui/`, one from elsewhere under `textures/gui/horizon/`.
            fn texture_name(id: &str) -> String {
                let (space, path) = id.split_once(':').unwrap_or(("minecraft", id));
                let path = path.strip_suffix(".png").unwrap_or(path);
                let path = path.strip_prefix("textures/").unwrap_or(path);
                match (space, path.starts_with("gui/")) {
                    ("minecraft", _) => types::moved(path).to_string(),
                    (_, true) => format!("{space}:{path}"),
                    (_, false) => format!("{space}:gui/horizon/{path}"),
                }
            }

            /// A part of a texture stretched over a rectangle: a square of 64 pixels moved and scaled there, its place in the texture
            /// in 65536ths, which are exact for the sizes textures have.
            fn stretched(texture: String, to: [f32; 4], of: [f32; 4], color: u32, out: &mut Vec<GuiDraw>) {
                const PARTS: f32 = 65536.0;
                out.push(GuiDraw::Push(vec![PoseOp::Translate(to[0], to[1]), PoseOp::Scale((to[2] - to[0]) / 64.0, (to[3] - to[1]) / 64.0)]));
                out.push(GuiDraw::Blit {
                    texture: texture.into(),
                    blend: Blend::Textured,
                    x: 0,
                    y: 0,
                    w: 64,
                    h: 64,
                    uv: [of[0] * PARTS, of[1] * PARTS],
                    src: [((of[2] - of[0]) * PARTS).round() as i32, ((of[3] - of[1]) * PARTS).round() as i32],
                    tex: [65536, 65536],
                    color,
                });
                out.push(GuiDraw::Pop);
            }

            /// The pieces to paint, by their number, each texture's with its place: tiles of a single texel side by side (a gauge's
            /// background is thousands) are one, that texel over them all. A texture's size is the package's (types.rs, TEXTURES).
            fn joined(pieces: &[Drawn]) -> Vec<(usize, [f32; 4])> {
                let mut out: Vec<(usize, [f32; 4])> = Vec::with_capacity(pieces.len());
                let mut known: (&str, [f32; 2]) = ("", [0.0; 2]);
                for (i, piece) in pieces.iter().enumerate() {
                    let Piece::Texture(id, r, of, color) = &piece.what else {
                        out.push((i, [0.0; 4]));
                        continue;
                    };
                    if known.0 != id {
                        let size = types::TEXTURES.binary_search_by(|t| t.0.cmp(id)).map_or([0.0; 2], |k| [types::TEXTURES[k].1 as f32, types::TEXTURES[k].2 as f32]);
                        known = (id, size);
                    }
                    let size = known.1;
                    // Whether it shows one texel across, and one down.
                    let one = [0, 1].map(|k| size[k] > 0.0 && (of[k + 2] - of[k]).abs() * size[k] <= 1.001);
                    let mut now = *r;
                    while let Some(&(k, before)) = out.last() {
                        let alike = matches!(&pieces[k].what, Piece::Texture(id2, _, of2, color2) if id2 == id && of2 == of && color2 == color)
                            && pieces[k].clip == piece.clip && pieces[k].scale == piece.scale && pieces[k].at == piece.at;
                        let beside = one[0] && before[1] == now[1] && before[3] == now[3] && (before[2] == now[0] || now[2] == before[0]);
                        let below = one[1] && before[0] == now[0] && before[2] == now[2] && (before[3] == now[1] || now[3] == before[1]);
                        if !alike || !beside && !below {
                            break;
                        }
                        now = [before[0].min(now[0]), before[1].min(now[1]), before[2].max(now[2]), before[3].max(now[3])];
                        out.pop();
                    }
                    out.push((i, now));
                }
                out
            }

            /// Paints pieces of the mod's screen in their order, moved by `shift`.
            pub fn paint(host: &dyn ClientHost, draw: &mut dyn DrawContext, pieces: &[Drawn], shift: [f32; 2]) {
                let mut waiting: Vec<GuiDraw> = Vec::new();
                let mut clip = None;
                let flush = |draw: &mut dyn DrawContext, waiting: &mut Vec<GuiDraw>| {
                    if !waiting.is_empty() {
                        if let Err(e) = draw.gui_paint(waiting) {
                            bridge::said(format!("a part of its screen can't be painted: {e:?}"));
                        }
                        waiting.clear();
                    }
                };
                for (i, joined) in joined(pieces) {
                    let piece = &pieces[i];
                    if piece.clip != clip {
                        flush(&mut *draw, &mut waiting);
                        if clip.is_some() {
                            let _ = draw.pop_clip();
                        }
                        clip = piece.clip;
                        if let Some([x0, y0, x1, y1]) = clip {
                            let cut = [x0 as f32 + shift[0], y0 as f32 + shift[1], (x1 - x0) as f32, (y1 - y0) as f32];
                            if let Err(e) = draw.push_clip(cut) {
                                bridge::said(format!("a part of its screen can't be cut: {e:?}"));
                            }
                        }
                    }
                    let (scale, at) = (piece.scale, piece.at);
                    let place = |x: f32, y: f32| [at[0] + scale[0] * x + shift[0], at[1] + scale[1] * y + shift[1]];
                    let rect = |r: &[f32; 4]| {
                        let ([x0, y0], [x1, y1]) = (place(r[0], r[1]), place(r[2], r[3]));
                        [x0, y0, x1, y1]
                    };
                    match &piece.what {
                        Piece::Fill(r, top, bottom) => {
                            let [x0, y0, x1, y1] = rect(r);
                            flush(&mut *draw, &mut waiting);
                            if top == bottom {
                                draw.fill([x0, y0, x1 - x0, y1 - y0], *top);
                            } else {
                                draw.fill_gradient([x0, y0, x1 - x0, y1 - y0], *top, *bottom);
                            }
                        }
                        Piece::Quads(quads) => {
                            flush(&mut *draw, &mut waiting);
                            for (corners, color) in quads {
                                draw.quad(corners.map(|[x, y]| place(x, y)), *color);
                            }
                        }
                        Piece::Texture(id, _, of, color) => stretched(texture_name(id), rect(&joined), *of, *color, &mut waiting),
                        Piece::Atlas(id, r, of, color) => match types::ATLAS.iter().find(|a| a.0 == id) {
                            // An animated texture is its frames one under the other: the one shown now.
                            Some(&(_, texture, frames, time)) => {
                                let now = (ALL_TICKS.load(Ordering::Relaxed) / time.max(1) % frames.max(1)) as f32;
                                let of = [of[0], (of[1] + now) / frames.max(1) as f32, of[2], (of[3] + now) / frames.max(1) as f32];
                                stretched(texture.to_string(), rect(r), of, *color, &mut waiting);
                            }
                            // The game's own (water, lava): whole, cut to the part wanted.
                            None => {
                                let [x0, y0, x1, y1] = rect(r);
                                let (across, down) = ((x1 - x0) / (of[2] - of[0]), (y1 - y0) / (of[3] - of[1]));
                                let whole = [x0 - of[0] * across, y0 - of[1] * down].map(|n| n.round() as i32);
                                let (x, y, w, h) = (whole[0], whole[1], across.round() as i32, down.round() as i32);
                                let is = types::moved(id.strip_prefix("minecraft:").unwrap_or(id));
                                // Some are the interface's own now (the empty slots of an armour bar).
                                let sprite = match is.strip_prefix("gui/sprites/") {
                                    Some(sprite) => GuiDraw::Sprite { sprite: sprite.to_string().into(), x, y, w, h, region: None, color: *color, blend: Blend::Textured },
                                    None => GuiDraw::AtlasSprite { sprite: is.to_string().into(), x, y, w, h, color: *color },
                                };
                                if *of == [0.0, 0.0, 1.0, 1.0] {
                                    waiting.push(sprite);
                                } else if x1 > x0 && y1 > y0 {
                                    flush(&mut *draw, &mut waiting);
                                    if draw.push_clip([x0, y0, x1 - x0, y1 - y0]).is_ok() {
                                        waiting.push(sprite);
                                        flush(&mut *draw, &mut waiting);
                                        let _ = draw.pop_clip();
                                    }
                                }
                            }
                        },
                        Piece::Sprite(id, r, color) => {
                            let [x0, y0, x1, y1] = rect(r);
                            waiting.push(GuiDraw::Sprite {
                                sprite: match id.strip_prefix("minecraft:") {
                                    Some(path) => types::moved(&format!("gui/sprites/{path}")).trim_start_matches("gui/sprites/").to_string(),
                                    None => id.to_string(),
                                }
                                .into(),
                                x: x0.round() as i32,
                                y: y0.round() as i32,
                                w: (x1 - x0).round() as i32,
                                h: (y1 - y0).round() as i32,
                                region: None,
                                color: *color,
                                blend: Blend::Textured,
                            });
                        }
                        Piece::Text(json, p, color, shadow) => {
                            if let Some(text) = text_of(host, json) {
                                let [x, y] = place(p[0], p[1]);
                                waiting.push(GuiDraw::Push(vec![PoseOp::Translate(x, y), PoseOp::Scale(scale[0], scale[1])]));
                                waiting.push(GuiDraw::Text { text, x: 0, y: 0, color: *color, shadow: *shadow });
                                waiting.push(GuiDraw::Pop);
                            }
                        }
                        Piece::Item(saved, p, icon, _, _) => {
                            if !icon {
                                continue;
                            }
                            // What goes over the icon follows it: drawn with it.
                            let over = pieces.get(i + 1).and_then(|next| match &next.what {
                                Piece::Item(other, q, false, true, given) if other == saved && q == p && next.at == at => Some(given.clone()),
                                _ => None,
                            });
                            let Some(stack) = ItemStack::from_nbt(host, saved) else {
                                continue;
                            };
                            flush(&mut *draw, &mut waiting);
                            let to = place(p[0], p[1]);
                            if scale == [1.0, 1.0] {
                                match over {
                                    Some(given) => draw.gui_draw_item_with(&stack, to, given.as_deref()),
                                    None => draw.gui_draw_item_with(&stack, to, Some("")),
                                }
                            } else {
                                draw.item_stack(&stack, to, 16.0 * scale[0]);
                            }
                        }
                        Piece::Tooltip(lines, p, _) => {
                            flush(&mut *draw, &mut waiting);
                            let lines: Vec<Text> = lines.iter().filter_map(|l| text_of(host, l)).collect();
                            let [x, y] = place(p[0], p[1]);
                            // Horizon puts a tooltip 12 to the right of the mouse and 12 over it.
                            if let Err(e) = draw.gui_tooltip(&lines, [x - 12.0, y + 12.0]) {
                                bridge::said(format!("a tooltip of its screen can't be drawn: {e:?}"));
                            }
                        }
                    }
                }
                flush(&mut *draw, &mut waiting);
                if clip.is_some() {
                    let _ = draw.pop_clip();
                }
            }

            /// What the player does over the mod's screen (bridge.rs, input's kinds), the mouse where it is: whether it took it.
            fn input(host: &dyn ClientHost, screen: &ScreenView<'_>, kind: i32, which: i32, delta: [f64; 2], held: u32) -> bool {
                let drawn = if crate::away() { lock(&AFAR).is_some() } else { !lock(&OWN).is_empty() };
                if !mine(host, screen) || !drawn && !alone(host, screen) && !free(host) {
                    return false;
                }
                let shift = lock(&OPEN).shift;
                let mouse = [(screen.mouse[0] - shift[0]) as f64, (screen.mouse[1] - shift[1]) as f64];
                bridge::input(kind, mouse, which, 0, delta, held as i32, &mut crate::draws::client(host))
            }

            pub fn pressed(host: &dyn ClientHost, screen: &ScreenView<'_>, button: i32, held: u32) -> bool {
                input(host, screen, 0, button, [0.0; 2], held)
            }

            pub fn released(host: &dyn ClientHost, screen: &ScreenView<'_>, button: i32, held: u32) -> bool {
                input(host, screen, 1, button, [0.0; 2], held)
            }

            pub fn dragged(host: &dyn ClientHost, screen: &ScreenView<'_>, button: i32, delta: [f32; 2], held: u32) -> bool {
                input(host, screen, 2, button, [delta[0] as f64, delta[1] as f64], held)
            }

            pub fn scrolled(host: &dyn ClientHost, screen: &ScreenView<'_>, scroll: [f64; 2], held: u32) -> bool {
                input(host, screen, 3, 0, scroll, held)
            }

            pub fn key(host: &dyn ClientHost, screen: &ScreenView<'_>, key: &str, held: u32) -> bool {
                KEYS.iter().find(|k| k.0 == key).is_some_and(|k| input(host, screen, 4, k.1, [0.0; 2], held))
            }

            pub fn typed(host: &dyn ClientHost, screen: &ScreenView<'_>, c: char, held: u32) -> bool {
                u16::try_from(c as u32).is_ok_and(|c| input(host, screen, 5, i32::from(c), [0.0; 2], held))
            }

            /// The screen closes, whoever closes it.
            pub fn closing(host: &dyn ClientHost, screen: &ScreenView<'_>) {
                if SHOWN.load(Ordering::Relaxed) || mine(host, screen) {
                    closed(host);
                }
            }

            /// The mod's Java is told that its screen is closed.
            fn closed(host: &dyn ClientHost) {
                SHOWN.store(false, Ordering::Relaxed);
                *lock(&OPEN) = Open::default();
                crate::told::closed();
                bridge::screen_closed(&mut crate::draws::client(host));
            }

            /// What the mod's Java asks of the player's client: a text's width ("textwidth json") and its lines at a width
            /// ("textsplit width json": each in JSON, a line each), whether the language goes from right to left ("bidi"), the
            /// clipboard ("clipboard", "setclipboard text"), whether a key is down, by GLFW's number ("keydown n"), a sound of the
            /// interface's ("soundstart", then "soundstate", "soundfade" and "soundstop" of its number), the level's time ("time"), a click for its menu's server ("menubutton
            /// number"); and what `texts` answers.
            pub fn client(host: &dyn ClientHost) -> impl FnMut(&[u16]) -> Option<Vec<u16>> + '_ {
                let mut others = crate::texts(host);
                move |question: &[u16]| {
                    let asked = String::from_utf16_lossy(question);
                    let (what, about) = asked.split_once(' ').unwrap_or((&asked, ""));
                    let answer = match what {
                        "textwidth" => host.text_width(&text_of(host, about)?).ok()?.to_string(),
                        "afarmenu" => {
                            afar(about.split_once(' ').and_then(|(w, h)| Some([w.parse().ok()?, h.parse().ok()?])));
                            "true".to_string()
                        }
                        "textsplit" => {
                            let (width, json) = about.split_once(' ')?;
                            let lines = host.text_split(&text_of(host, json)?, width.parse().ok()?).ok()?;
                            lines.iter().map(|l| json_of(host, l)).collect::<Vec<_>>().join("\\n")
                        }
                        "option" => match about {
                            "brightness" => host.graphics_options().brightness.to_string(),
                            "particles" => host.graphics_options().particles.to_string(),
                            "volume" => host.audio_options().master_volume.to_string(),
                            "subtitles" => host.gui_options().show_subtitles.to_string(),
                            "camera" => match host.camera_type() {
                                CameraType::FirstPerson => "FIRST_PERSON",
                                CameraType::ThirdPersonBack => "THIRD_PERSON_BACK",
                                CameraType::ThirdPersonFront => "THIRD_PERSON_FRONT",
                            }
                            .to_string(),
                            _ => return None,
                        },
                        "mainarm" => if host.gui_options().main_hand_left { "left" } else { "right" }.to_string(),
                        "tickrate" => f32::from_bits(crate::entities::TICK_RATE.load(Ordering::Relaxed)).to_string(),
                        "bidi" => host.translate("language.code").is_some_and(|l| ["ar_", "fa_", "he_", "yi_"].iter().any(|r| l.starts_with(r))).to_string(),
                        "clipboard" => host.clipboard_text().unwrap_or_default(),
                        "setclipboard" => host.set_clipboard_text(about).to_string(),
                        // One of the game's own keys: the one the player has it on (as OWN_KEYS numbers them), whether it is held.
                        "binding" => {
                            let bound = host.all_keybinds().into_iter().find(|k| k.owner.is_empty() && k.id == about)?.key;
                            match MOUSE_BUTTONS.iter().position(|b| *b == bound) {
                                Some(button) => (1000 + button).to_string(),
                                None => KEYS.iter().find(|k| k.0 == bound).map_or(-1, |k| k.1).to_string(),
                            }
                        }
                        "held" => host.mapping(about).ok().flatten()?.down.to_string(),
                        "keyname" => key_name(about.parse().ok()?).to_string(),
                        // Its sign: a letter's or a digit's; none for one the game has words for.
                        "keysign" => {
                            let name = key_name(about.parse().ok()?);
                            if host.translate(name).is_some() { String::new() } else { name.rsplit('.').next().unwrap_or(name).to_uppercase() }
                        }
                        "keydown" => {
                            let n: i32 = about.parse().ok()?;
                            KEYS.iter().find(|k| k.1 == n).is_some_and(|k| host.is_key_down(k.0)).to_string()
                        }
                        "soundstart" => {
                            let words: Vec<&str> = about.split(' ').collect();
                            let [id, source, volume, pitch, x, y, z, looping, delay, fades, relative] = words.as_slice() else {
                                return None;
                            };
                            let mut sound = SoundPlay::ui(id);
                            sound.source = match *source {
                                "music" => SoundSource::Music,
                                "record" => SoundSource::Records,
                                "weather" => SoundSource::Weather,
                                "block" => SoundSource::Blocks,
                                "hostile" => SoundSource::Hostile,
                                "neutral" => SoundSource::Neutral,
                                "player" => SoundSource::Players,
                                "ambient" => SoundSource::Ambient,
                                "voice" => SoundSource::Voice,
                                _ => SoundSource::Master,
                            };
                            sound.volume = volume.parse().ok()?;
                            sound.pitch = pitch.parse().ok()?;
                            sound.position = [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?];
                            sound.looping = *looping == "true";
                            sound.delay = delay.parse().ok()?;
                            sound.attenuation = if *fades == "true" { SoundAttenuation::Linear } else { SoundAttenuation::None };
                            sound.relative = *relative == "true";
                            let Some(played) = host.play_local_sound(&sound, 0) else {
                                return Some("-".encode_utf16().collect());
                            };
                            let mut sounds = lock(&SOUNDS);
                            sounds.0 += 1;
                            let number = sounds.0;
                            sounds.1.insert(number, played);
                            number.to_string()
                        }
                        "soundstop" => lock(&SOUNDS).1.remove(&about.parse().ok()?)?.stop(host).to_string(),
                        "soundfade" => {
                            let words: Vec<&str> = about.split(' ').collect();
                            let [number, volume, ticks] = words.as_slice() else {
                                return None;
                            };
                            let sound = lock(&SOUNDS).1.get(&number.parse().ok()?).copied()?;
                            sound.fade(host, volume.parse().ok()?, ticks.parse().ok()?).to_string()
                        }
                        "soundstate" => {
                            let number = about.parse().ok()?;
                            let mut sounds = lock(&SOUNDS);
                            match sounds.1.get(&number).and_then(|s| s.state(host)) {
                                Some(SoundState::Stopped) | None => {
                                    sounds.1.remove(&number);
                                    "over".to_string()
                                }
                                _ => "on".to_string(),
                            }
                        }
                        "openscreen" => {
                            *lock(&FREE) = Some(true);
                            "true".to_string()
                        }
                        "closescreen" => {
                            *lock(&FREE) = Some(false);
                            "true".to_string()
                        }
                        "menubutton" => {
                            lock(&BUTTONS).push(about.parse().ok()?);
                            "true".to_string()
                        }
                        "time" => host.local_player()?.level(host)?.game_time(host)?.to_string(),
                        _ => return others(question),
                    };
                    Some(answer.encode_utf16().collect())
                }
            }

            /// A text of Horizon's in the game's JSON form, for the Java to hand back: its letters and its style (what `text_split`
            /// gives has nothing else left to say).
            pub fn json_of(host: &dyn ClientHost, text: &Text) -> String {
                let mut out = String::from("{\\"text\\":");
                match &text.content {
                    TextContent::Literal(s) => quoted(s, &mut out),
                    _ => {
                        let mut alone = text.clone();
                        alone.children.clear();
                        quoted(&host.text_string(&alone).unwrap_or_default(), &mut out);
                    }
                }
                let style = &text.style;
                if let Some(color) = &style.color {
                    out.push_str(",\\"color\\":");
                    quoted(color, &mut out);
                }
                for (name, on) in [
                    ("bold", style.bold),
                    ("italic", style.italic),
                    ("underlined", style.underlined),
                    ("strikethrough", style.strikethrough),
                    ("obfuscated", style.obfuscated),
                ] {
                    if let Some(on) = on {
                        out.push_str(&format!(",\\"{name}\\":{on}"));
                    }
                }
                if !text.children.is_empty() {
                    let children: Vec<String> = text.children.iter().map(|c| json_of(host, c)).collect();
                    out.push_str(&format!(",\\"extra\\":[{}]", children.join(",")));
                }
                out.push('}');
                out
            }

            fn quoted(s: &str, out: &mut String) {
                out.push('"');
                for c in s.chars() {
                    match c {
                        '"' => out.push_str("\\\\\\""),
                        '\\\\' => out.push_str("\\\\\\\\"),
                        c if (c as u32) < 32 => out.push_str(&format!("\\\\u{:04x}", c as u32)),
                        c => out.push(c),
                    }
                }
                out.push('"');
            }

            /// One of the mod's own keys, listed in the player's controls: its id there, whether it is down, what it is bound to (its key's number, a mouse's button 1000 and
            /// on, and what is held with it), as its Java was last told.
            struct OwnKey {
                id: String,
                down: bool,
                bound: (i32, u32),
                /// Whether it counts while playing alone.
                game: bool,
            }

            static OWN_KEYS: Mutex<Vec<OwnKey>> = Mutex::new(Vec::new());

            const MOUSE_BUTTONS: [&str; 8] = ["key.mouse.left", "key.mouse.right", "key.mouse.middle", "key.mouse.4", "key.mouse.5", "key.mouse.6", "key.mouse.7", "key.mouse.8"];

            fn key_name(number: i32) -> &'static str {
                match number {
                    1000.. => MOUSE_BUTTONS.get(number as usize - 1000).copied().unwrap_or("key.keyboard.unknown"),
                    _ => KEYS.iter().find(|k| k.1 == number).map_or("key.keyboard.unknown", |k| k.0),
                }
            }

            fn key_number(name: &str) -> i32 {
                match MOUSE_BUTTONS.iter().position(|b| *b == name) {
                    Some(button) => 1000 + button as i32,
                    None => KEYS.iter().find(|k| k.0 == name).map_or(-1, |k| k.1),
                }
            }

            /// As the package registers: the mod's keys go in the controls, each with its own words.
            pub fn register_keys(registrar: &mut dyn Registrar) {
                let mut own: Vec<OwnKey> = Vec::new();
                for line in bridge::keys() {
                    let words: Vec<&str> = line.split('\\t').collect();
                    let [label, number, held, when, category] = words.as_slice() else {
                        continue;
                    };
                    let (Ok(number), Ok(held)) = (number.parse::<i32>(), held.parse::<u32>()) else {
                        continue;
                    };
                    let mut id: String = label.rsplit('.').next().unwrap_or("").chars().map(|c| if c.is_ascii_alphanumeric() { c.to_ascii_lowercase() } else { '_' }).collect();
                    while id.is_empty() || own.iter().any(|o| o.id == id) {
                        id.push('_');
                    }
                    let context = match *when {
                        "1" => KeyConflictContext::InGame,
                        "2" => KeyConflictContext::Gui,
                        _ => KeyConflictContext::Universal,
                    };
                    let key = KeyRegistration::new(&id, key_name(number)).label(label).modifiers(ClientModifiers::new(held)).category(category).context(context);
                    registrar.register_key_mapping(key);
                    own.push(OwnKey { id, down: false, bound: (number, held), game: *when == "1" });
                }
                *lock(&OWN_KEYS) = own;
            }

            /// The client went on by a tick: what became of the mod's keys since, told its Java.
            pub fn keys_ticked(host: &mut dyn ClientHost) {
                let mut told = String::new();
                for (i, key) in lock(&OWN_KEYS).iter_mut().enumerate() {
                    if let Some((name, held)) = host.mod_key("{MOD}", &key.id) {
                        let bound = (key_number(&name), held.bits & 7);
                        if bound != key.bound {
                            key.bound = bound;
                            told.push_str(&format!("bound {i} {} {}\\n", bound.0, bound.1));
                        }
                    }
                    // Held, by its mapping; or by its key alone, where the mapping doesn't hear of it (a window that hasn't the focus, driven by its control socket: 2026-12-24).
                    let alone = || key.bound.0 < 1000 && host.modifiers().bits & 7 == key.bound.1 && (!key.game || host.playing()) && host.is_key_down(key_name(key.bound.0));
                    let down = host.is_down("{MOD}", &key.id) || alone();
                    if down != key.down {
                        key.down = down;
                        told.push_str(&format!("{} {i}\\n", if down { "down" } else { "up" }));
                    }
                }
                tell_keys(host, told);
            }

            /// A key held repeats, as the player's keyboard does it: the game tells the mod's again.
            pub fn key_repeats(host: &mut dyn ClientHost, name: &str) {
                let number = key_number(name);
                let told: String = lock(&OWN_KEYS).iter().enumerate().filter(|(_, k)| k.down && k.bound.0 == number).map(|(i, _)| format!("down {i}\\n")).collect();
                tell_keys(host, told);
            }

            fn tell_keys(host: &mut dyn ClientHost, told: String) {
                if let (false, Some(player)) = (told.is_empty(), host.local_player()) {
                    bridge::keys_now(player.uuid(), told, &mut crate::draws::client(&*host));
                }
            }

            /// Which of the mod's keys, and of those held with others, are down now, whatever is open: what a tooltip may depend on.
            pub fn held(host: &dyn ClientHost) -> String {
                let down: Vec<String> = lock(&OWN_KEYS).iter().enumerate().filter(|(_, k)| k.bound.0 < 1000 && host.is_key_down(key_name(k.bound.0))).map(|(i, _)| i.to_string()).collect();
                format!("{} {} {}", host.modifiers().bits, down.join(","), host.gui_options().advanced_item_tooltips)
            }

            /// The keys, by the game's names and GLFW's numbers.
            const KEYS: &[(&str, i32)] = &[
            {KEYS}
            ];
            """.replace("{KEYS}", keys());

    private static String keys() {
        StringBuilder b = new StringBuilder();
        for (char c = 'a'; c <= 'z'; c++) key(b, String.valueOf(c), c - 32);
        for (char c = '0'; c <= '9'; c++) key(b, String.valueOf(c), c);
        for (int i = 1; i <= 25; i++) key(b, "f" + i, 289 + i);
        for (int i = 0; i <= 9; i++) key(b, "keypad." + i, 320 + i);
        String[] others = {"space 32", "apostrophe 39", "comma 44", "minus 45", "period 46", "slash 47", "semicolon 59", "equal 61", "left.bracket 91", "backslash 92", "right.bracket 93", "grave.accent 96",
            "world.1 161", "world.2 162", "escape 256", "enter 257", "tab 258", "backspace 259", "insert 260", "delete 261", "right 262", "left 263", "down 264", "up 265", "page.up 266", "page.down 267",
            "home 268", "end 269", "caps.lock 280", "scroll.lock 281", "num.lock 282", "print.screen 283", "pause 284", "keypad.decimal 330", "keypad.divide 331", "keypad.multiply 332", "keypad.subtract 333",
            "keypad.add 334", "keypad.enter 335", "keypad.equal 336", "left.shift 340", "left.control 341", "left.alt 342", "left.win 343", "right.shift 344", "right.control 345", "right.alt 346",
            "right.win 347", "menu 348"};
        for (String o : others) key(b, o.substring(0, o.indexOf(' ')), Integer.parseInt(o.substring(o.indexOf(' ') + 1)));
        return b.toString().stripTrailing();
    }

    private static void key(StringBuilder b, String name, int number) {
        b.append("    (\"key.keyboard.").append(name).append("\", ").append(number).append("),\n");
    }
}
