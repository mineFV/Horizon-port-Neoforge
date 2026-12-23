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
            use mod_api::{ClientHost, DrawContext, GuiDraw, ItemStack, ScreenDrawEvent, ScreenView, SoundPlay, SoundSource};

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
            static ALL_TICKS: AtomicU32 = AtomicU32::new(0);
            static PARTIAL: AtomicU32 = AtomicU32::new(0);
            /// Whether the mod's screen asked to be closed.
            static CLOSES: AtomicBool = AtomicBool::new(false);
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

            /// Whether the menu of a `block` is drawn by the mod's own screen, its background and labels its own: how large then.
            pub fn own(block: &str) -> Option<[i32; 2]> {
                lock(&OWN).get(block).copied()
            }

            /// Whether the screen is one of the menus the package declares.
            fn mine(screen: &ScreenView<'_>) -> bool {
                screen.menu.is_some_and(|menu| types::MENU_TYPES.contains(&menu))
            }

            /// A tick of the client's; the mod's screen closes when it asked to.
            pub fn ticked(host: &mut dyn ClientHost) {
                TICKS.fetch_add(1, Ordering::Relaxed);
                ALL_TICKS.fetch_add(1, Ordering::Relaxed);
                for number in std::mem::take(&mut *lock(&BUTTONS)) {
                    let menu = host.local_player().and_then(|player| player.container_menu(&*host));
                    if !menu.is_some_and(|menu| menu.click_button(host, number)) {
                        bridge::said("a click on a slot of its screen couldn't be sent to the server".to_string());
                    }
                }
                if CLOSES.swap(false, Ordering::Relaxed) {
                    host.close_screen();
                }
            }

            /// A frame begins, `partial` of a tick gone.
            pub fn frame(partial: f32) {
                PARTIAL.store(partial.to_bits(), Ordering::Relaxed);
            }

            /// The mod's own screen over the menu of the block, as Horizon draws the menu's panel: false when it isn't one.
            pub fn draw(host: &dyn ClientHost, event: &mut ScreenDrawEvent<'_>) -> bool {
                if own(event.block).is_none() {
                    return false;
                }
                let Some(player) = host.local_player() else {
                    return false;
                };
                let size = event.draw.size().map(|n| n.ceil() as i32);
                let shift = lock(&OPEN).shift;
                let mouse = host.cursor();
                let at = [(mouse[0] - shift[0]).floor() as i32, (mouse[1] - shift[1]).floor() as i32];
                let ticks = TICKS.swap(0, Ordering::Relaxed).clamp(0, 20);
                let partial = f32::from_bits(PARTIAL.load(Ordering::Relaxed));
                let held = host.modifiers().bits as i32;
                let menu = player.container_menu(host);
                let carried = menu.and_then(|menu| menu.carried(host)).flatten().and_then(|stack| stack.to_nbt(host)).unwrap_or_default();
                match bridge::screen(player.uuid(), size, at, partial, ticks, held, carried, &mut client(host)) {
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
                if !mine(screen) {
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
                    ("minecraft", _) => path.to_string(),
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
            fn paint(host: &dyn ClientHost, draw: &mut dyn DrawContext, pieces: &[Drawn], shift: [f32; 2]) {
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
                                let sprite = GuiDraw::AtlasSprite {
                                    sprite: id.strip_prefix("minecraft:").unwrap_or(id).to_string().into(),
                                    x: whole[0],
                                    y: whole[1],
                                    w: across.round() as i32,
                                    h: down.round() as i32,
                                    color: *color,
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
                                sprite: id.strip_prefix("minecraft:").unwrap_or(id).to_string().into(),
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
                if !mine(screen) || lock(&OWN).is_empty() {
                    return false;
                }
                let shift = lock(&OPEN).shift;
                let mouse = [(screen.mouse[0] - shift[0]) as f64, (screen.mouse[1] - shift[1]) as f64];
                bridge::input(kind, mouse, which, 0, delta, held as i32, &mut client(host))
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
                if mine(screen) {
                    *lock(&OPEN) = Open::default();
                    bridge::screen_closed(&mut client(host));
                }
            }

            /// What the mod's Java asks of the player's client: a text's width ("textwidth json") and its lines at a width
            /// ("textsplit width json": each in JSON, a line each), whether the language goes from right to left ("bidi"), the
            /// clipboard ("clipboard", "setclipboard text"), whether a key is down, by GLFW's number ("keydown n"), a sound of the
            /// interface's ("playsound id source volume pitch"), the level's time ("time"), a click for its menu's server ("menubutton
            /// number"); and what `texts` answers.
            pub fn client(host: &dyn ClientHost) -> impl FnMut(&[u16]) -> Option<Vec<u16>> + '_ {
                let mut others = crate::texts(host);
                move |question: &[u16]| {
                    let asked = String::from_utf16_lossy(question);
                    let (what, about) = asked.split_once(' ').unwrap_or((&asked, ""));
                    let answer = match what {
                        "textwidth" => host.text_width(&text_of(host, about)?).ok()?.to_string(),
                        "textsplit" => {
                            let (width, json) = about.split_once(' ')?;
                            let lines = host.text_split(&text_of(host, json)?, width.parse().ok()?).ok()?;
                            lines.iter().map(|l| json_of(host, l)).collect::<Vec<_>>().join("\\n")
                        }
                        "bidi" => host.translate("language.code").is_some_and(|l| ["ar_", "fa_", "he_", "yi_"].iter().any(|r| l.starts_with(r))).to_string(),
                        "clipboard" => host.clipboard_text().unwrap_or_default(),
                        "setclipboard" => host.set_clipboard_text(about).to_string(),
                        "keydown" => {
                            let n: i32 = about.parse().ok()?;
                            KEYS.iter().find(|k| k.1 == n).is_some_and(|k| host.is_key_down(k.0)).to_string()
                        }
                        "playsound" => {
                            let words: Vec<&str> = about.split(' ').collect();
                            let [id, source, volume, pitch] = words.as_slice() else {
                                return None;
                            };
                            let mut sound = SoundPlay::ui(id);
                            if *source == "master" {
                                sound.source = SoundSource::Master;
                            }
                            sound.volume = volume.parse().ok()?;
                            sound.pitch = pitch.parse().ok()?;
                            host.play_local_sound(&sound, 0).is_some().to_string()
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
            fn json_of(host: &dyn ClientHost, text: &Text) -> String {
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
