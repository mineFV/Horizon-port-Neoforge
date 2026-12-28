package horizonneo;

/**
 * `here.rs` of the SDK package: the mod's menus with no block of Horizon's under them: an item's, an entity's, a second one of a machine's. Horizon's client shows a menu type of a package's own only over
 * a block of its own, so Horizon opens a chest for them, whose clicks do nothing by themselves: the mod's Java has the whole menu, and answers each click as its own server does
 * (HorizonBridge.menuClick); the mod's own screen is drawn in the place of the chest's (screens.rs, whole).
 */
final class HereRust {
    private HereRust() {}

    static final String FILE = "src/here.rs";
    /** For the mod `id`. */
    static String module(String id) {
        return TEMPLATE.replace("{MOD}", id);
    }

    private static final String TEMPLATE = """
            //! The mod's menus with no block of Horizon's under them: an item's, an entity's, a second one of a machine's. Horizon opens a chest for them, whose
            //! clicks do nothing by themselves: each is the mod's Java's to answer, which has the whole menu; what its slots hold is written in the
            //! chest's, and the stack on the cursor. The mod's own screen is drawn in the chest's place (screens.rs, whole). Written by horizon-port-neoforge.
            use std::collections::BTreeMap;
            use std::sync::{Mutex, MutexGuard};

            use mod_api::{Compound, HostTransaction, ItemPlace, ItemResource, ItemStack, LevelRef, MenuClickedEvent, MenuReplace, PlayerRef, ServerHost, Tag};

            use crate::bridge;

            /// One that is open: its window, the slots its chest has, what each of the mod's holds as last written, how many ticks it has been open for.
            struct Open {
                window: i32,
                slots: usize,
                own: Vec<Compound>,
                ticks: u32,
            }

            static OPEN: Mutex<BTreeMap<u128, Open>> = Mutex::new(BTreeMap::new());
            /// What each has on the cursor, as the last tick of the server left it: Horizon doesn't tell its client of a stack put there (seen in the game at 2b77287).
            static CURSOR: Mutex<BTreeMap<u128, Compound>> = Mutex::new(BTreeMap::new());
            /// What the client's screen clicked of slots Horizon doesn't draw, for the server's next tick.
            static PRESSED: Mutex<Vec<(u128, i32)>> = Mutex::new(Vec::new());

            fn lock<T>(m: &Mutex<T>) -> MutexGuard<'_, T> {
                m.lock().unwrap_or_else(|e| e.into_inner())
            }

            /// The mod's Java has opened a menu for that player: Horizon opens one over it; false when it can't, said.
            pub fn open(host: &mut dyn ServerHost, level: Option<LevelRef>, player: PlayerRef) -> bool {
                let uuid = player.uuid();
                let dimension = host.dimension();
                let laid = bridge::menu_layout(uuid, &mut |question: &[u16]| crate::answer(&mut *host, level, Some(dimension), question, true));
                let Some(laid) = laid else {
                    return false;
                };
                let Ok(Some(title)) = host.text_from_json(&laid.title) else {
                    bridge::said(format!("{}: Horizon can't read its title", laid.kind));
                    return false;
                };
                // As many rows as hold its own slots, six at most: its screen is the mod's own, a chest where that isn't drawn.
                let rows = laid.own.len().div_ceil(9).clamp(1, 6);
                crate::OPENING.store(true, std::sync::atomic::Ordering::Relaxed);
                let opened = host.open_menu(uuid, rows as u8, title, Vec::new(), MenuReplace::InPlace);
                crate::OPENING.store(false, std::sync::atomic::Ordering::Relaxed);
                match opened {
                    Ok(Some(window)) => {
                        lock(&OPEN).insert(uuid, Open { window, slots: rows * 9, own: Vec::new(), ticks: 0 });
                        show(host, level, player, false);
                        true
                    }
                    other => {
                        bridge::said(format!("{}: its menu couldn't be opened: {other:?}", laid.kind));
                        false
                    }
                }
            }

            /// Puts a stack in a place of the menu's, in the place of what is there.
            pub fn put(host: &mut dyn ServerHost, place: &ItemPlace, stack: Option<ItemStack>) -> bool {
                host.transaction::<(), ()>(|host, tx| {
                    if let Some(there) = place.stack(host) {
                        if place.extract(host, tx, &ItemResource::of(&there), there.count()) != there.count() {
                            return Err(());
                        }
                    }
                    if let Some(stack) = stack {
                        if place.insert(host, tx, &ItemResource::of(&stack), stack.count()) != stack.count() {
                            return Err(());
                        }
                    }
                    Ok(())
                })
                .is_ok()
            }

            /// What the slots of its own hold, written in Horizon's where that changed; it closes when the mod's is to (looked at when `check`).
            fn show(host: &mut dyn ServerHost, level: Option<LevelRef>, player: PlayerRef, check: bool) {
                let uuid = player.uuid();
                let dimension = host.dimension();
                let Some(menu) = player.container_menu(&*host) else {
                    return;
                };
                let shown = bridge::menu_shown(uuid, check, &mut |question: &[u16]| crate::answer(&mut *host, level, Some(dimension), question, true));
                let Some(own) = shown else {
                    lock(&OPEN).remove(&uuid);
                    menu.close_container(host);
                    return;
                };
                let changed: Vec<(usize, Compound)> = {
                    let open = lock(&OPEN);
                    let Some(open) = open.get(&uuid) else {
                        return;
                    };
                    own.iter().enumerate().take(open.slots).filter(|(i, now)| open.own.get(*i).map_or(!now.is_empty(), |was| was != *now)).map(|(i, now)| (i, now.clone())).collect()
                };
                for (i, now) in changed {
                    let stack = if now.is_empty() { None } else { ItemStack::from_nbt(&*host, &now) };
                    if !put(host, &ItemPlace::MenuSlot { menu, slot: i }, stack) {
                        bridge::said(format!("what a slot of its menu holds couldn't be shown: {i}"));
                    }
                }
                if let Some(open) = lock(&OPEN).get_mut(&uuid) {
                    open.own = own;
                }
            }

            /// A click in one of them: as the mod's own menu answers it.
            pub fn clicked(host: &mut dyn ServerHost, event: &MenuClickedEvent) {
                let Some(slots) = lock(&OPEN).get(&event.uuid).filter(|open| open.window == event.window).map(|open| open.slots as i32) else {
                    return;
                };
                // Of a client that shows the chest: a place of it past the menu's own is none.
                let own = lock(&OPEN).get(&event.uuid).map_or(0, |open| open.own.len() as i32);
                let slot = match event.slot - slots {
                    _ if event.slot < 0 => -999,
                    n if n < 0 && event.slot >= own => return,
                    n if n < 0 => event.slot,
                    // Of the player's: three rows, then the hotbar.
                    n if n < 27 => 1000 + 9 + n,
                    n => 1000 + n - 27,
                };
                click(host, event.uuid, slot, event.button, event.mode);
            }

            fn click(host: &mut dyn ServerHost, uuid: u128, slot: i32, button: i32, mode: i32) {
                let Some(player) = host.player(uuid) else {
                    return;
                };
                let (level, dimension) = (player.level(&*host), host.dimension());
                let Some(menu) = player.container_menu(&*host) else {
                    return;
                };
                let carried = menu.carried(&*host).flatten().and_then(|stack| stack.to_nbt(&*host)).unwrap_or_default();
                let done = bridge::menu_click(uuid, slot, [button, mode], carried.clone(), &mut |question: &[u16]| crate::answer(&mut *host, level, Some(dimension), question, true));
                let Some(now) = done else {
                    return;
                };
                if now != carried {
                    let stack = if now.is_empty() { None } else { ItemStack::from_nbt(&*host, &now) };
                    if !put(host, &ItemPlace::PlayerCursor { menu }, stack) {
                        bridge::said("what is on the cursor couldn't be changed".to_string());
                    }
                }
                show(host, level, player, false);
            }

            /// Whether that player has one of them open.
            pub fn is_open(uuid: u128) -> bool {
                lock(&OPEN).contains_key(&uuid)
            }

            /// What is on the cursor of one of them, for the screen of the player who has it open; None for another menu's.
            pub fn carried(uuid: u128) -> Option<Compound> {
                is_open(uuid).then(|| lock(&CURSOR).get(&uuid).cloned().unwrap_or_default())
            }

            /// The mod's screen clicked a slot that Horizon has none of (a window's), by HorizonScreens.click's number.
            pub fn press(uuid: u128, number: i32) {
                lock(&PRESSED).push((uuid, number));
            }

            /// A tick of the server's ends: menus the mod opened otherwise than by a use Horizon asked about (a button of its screen's) are opened, those open kept in step.
            pub fn ticked(host: &mut dyn ServerHost) {
                let level = host.level(crate::OVERWORLD);
                // With a world to answer of: a thread of the mod's may hold what this turn waits for.
                for uuid in bridge::menus_opened(&mut |question: &[u16]| crate::answer(&mut *host, level, Some(crate::OVERWORLD), question, false)) {
                    if let Some(player) = host.player(uuid) {
                        let level = player.level(&*host);
                        if !open(host, level, player) {
                            let dimension = level.and_then(|l| l.dimension().id(&*host)).map(|d| d.to_string());
                            bridge::menu_closed(uuid, &mut |question: &[u16]| crate::answer(&mut *host, level, dimension.as_deref(), question, false));
                        }
                    }
                }
                for (uuid, number) in std::mem::take(&mut *lock(&PRESSED)) {
                    if number & 1 << 30 != 0 {
                        // The last number is beside them all (HorizonScreens.click).
                        let slot = match number >> 12 & 0x3FFF {
                            0x3FFF => -999,
                            n => 100_000 + n,
                        };
                        click(host, uuid, slot, number & 255, number >> 8 & 15);
                    }
                }
                cursors(host);
                let all: Vec<(u128, u32)> = lock(&OPEN)
                    .iter_mut()
                    .map(|(uuid, open)| {
                        open.ticks += 1;
                        (*uuid, open.ticks)
                    })
                    .collect();
                for (uuid, ticks) in all {
                    match host.player(uuid) {
                        Some(player) => {
                            let level = player.level(&*host);
                            show(host, level, player, ticks % 10 == 0);
                            let now = player.container_menu(&*host).and_then(|menu| menu.carried(&*host)).flatten().and_then(|stack| stack.to_nbt(&*host)).unwrap_or_default();
                            let changed = lock(&CURSOR).insert(uuid, now.clone()).as_ref() != Some(&now);
                            if changed && !crate::plays_here(&*host, uuid) {
                                crate::told::cursor(host, uuid, now);
                            }
                        }
                        None => {
                            lock(&OPEN).remove(&uuid);
                            lock(&CURSOR).remove(&uuid);
                        }
                    }
                }
            }

            /// What a message of the mod's screen put on a player's cursor, or took from it (a stack out of a QIO, a gauge dropper filled), is on Horizon's.
            fn cursors(host: &mut dyn ServerHost) {
                let Some(all) = bridge::event("cursors", Compound::new(), &mut |_| None) else {
                    return;
                };
                for (uuid, now) in all {
                    let uuid = u128::from_str_radix(&uuid.to_string_lossy().replace('-', ""), 16).ok();
                    let (Some(player), Tag::Compound(now)) = (uuid.and_then(|uuid| host.player(uuid)), now) else {
                        continue;
                    };
                    let Some(menu) = player.container_menu(&*host) else {
                        continue;
                    };
                    let stack = if now.is_empty() { None } else { ItemStack::from_nbt(&*host, &now) };
                    if !put(host, &ItemPlace::PlayerCursor { menu }, stack) {
                        bridge::said("what is on the cursor couldn't be changed".to_string());
                    }
                }
            }

            /// A menu a mod opened closed: false when another of the mod's has taken its place since (Horizon says it closed once the other is open), whose Java's stays.
            pub fn closed(uuid: u128, window: i32) -> bool {
                let mut open = lock(&OPEN);
                if open.get(&uuid).is_some_and(|open| open.window != window) {
                    return false;
                }
                open.remove(&uuid);
                lock(&CURSOR).remove(&uuid);
                true
            }

            /// The server has stopped.
            pub fn gone() {
                lock(&OPEN).clear();
                lock(&CURSOR).clear();
                lock(&PRESSED).clear();
            }
            """;
}
