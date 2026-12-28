package horizonneo;

/**
 * `told.rs` of the SDK package: what those who play from other games are told that the mod's Java says nothing of, on a channel of the package's own: what others wear of the mod's, which Horizon's client
 * keeps for itself, and the server's settings, as NeoForge sends them to who joins (observed: essais' explore ConfigSyncs; ConfigSync.syncConfigs, every config of the server's kind, read again there).
 */
final class ToldRust {
    private ToldRust() {}

    static final String FILE = "src/told.rs";
    /** For the mod `id`. */
    static String module(String id) {
        return TEMPLATE.replace("{MOD}", id);
    }

    private static final String TEMPLATE = """
            //! What those who play from other games are told that the mod's Java says nothing of: what others wear of the mod's, which Horizon's client keeps for itself, and this server's settings, as
            //! NeoForge sends them to who joins. Written by horizon-port-neoforge.
            use std::collections::{BTreeMap, BTreeSet};
            use std::sync::atomic::{AtomicBool, AtomicU32, Ordering};
            use std::sync::{Mutex, MutexGuard};

            use mod_api::{Compound, ConfigFile, ConfigKind, EquipmentSlot, Host, IPayloadContext, IPayloadHandler, ItemStack, PayloadBytes, PayloadHandleError, PayloadId, ServerHost, Tag};

            use crate::bridge;

            const SLOTS: [(&str, EquipmentSlot); 4] = [("feet", EquipmentSlot::Feet), ("legs", EquipmentSlot::Legs), ("chest", EquipmentSlot::Chest), ("head", EquipmentSlot::Head)];

            /// Whom others see: who does, whether they are a player, what was last told of what they wear.
            #[derive(Default)]
            struct Seen {
                by: BTreeSet<u128>,
                player: bool,
                wears: Vec<Option<ItemStack>>,
            }

            static SEEN: Mutex<BTreeMap<u32, Seen>> = Mutex::new(BTreeMap::new());
            /// This server's settings by their file, as they were last read.
            static SETTINGS: Mutex<BTreeMap<String, String>> = Mutex::new(BTreeMap::new());
            /// In the game of one of them: whether the server's data has come, or some of it again, and nothing was made of it yet.
            static DATA: AtomicBool = AtomicBool::new(false);
            /// In the game of one of them: what is on the cursor of such a menu, once it was told.
            static CURSOR: Mutex<Option<Compound>> = Mutex::new(None);
            /// In the game of one of them: what others wear, as their server told it.
            static GEAR: Mutex<BTreeMap<u32, Compound>> = Mutex::new(BTreeMap::new());

            fn lock<T>(m: &Mutex<T>) -> MutexGuard<'_, T> {
                m.lock().unwrap_or_else(|e| e.into_inner())
            }

            /// The channel all of it goes by.
            pub fn channel() -> PayloadId {
                PayloadId("{MOD}:told".to_string())
            }

            fn send(host: &mut dyn ServerHost, to: u128, bytes: Vec<u8>) {
                if let Some(Err(e)) = host.player(to).map(|player| player.send_payload(&mut *host, &channel(), PayloadBytes(bytes))) {
                    bridge::said(format!("what others wear, or this server's settings, can't be told to a player's game: {e:?}"));
                }
            }

            // ---- the server's side

            /// What one wears: all four when one is of the mod's, else nothing.
            fn worn_by(host: &dyn Host, entity: u32) -> Vec<Option<ItemStack>> {
                let living = host.entity(entity).and_then(|e| host.living(e));
                let all: Vec<Option<ItemStack>> = SLOTS.iter().map(|(_, slot)| living.and_then(|l| l.equipment(host, *slot))).collect();
                if all.iter().flatten().any(|stack| stack.item().id(host).starts_with("{MOD}:")) { all } else { vec![None; SLOTS.len()] }
            }

            fn tell(host: &mut dyn ServerHost, to: u128, entity: u32, wears: &[Option<ItemStack>]) {
                let mut all = Compound::new();
                for ((name, _), stack) in SLOTS.iter().zip(wears) {
                    if let Some(saved) = stack.as_ref().and_then(|stack| stack.to_nbt(&*host)) {
                        all.insert((*name).into(), Tag::Compound(saved));
                    }
                }
                let Ok(nbt) = Tag::Compound(all).to_network_bytes() else {
                    return;
                };
                let mut bytes = vec![1];
                bytes.extend(entity.to_le_bytes());
                bytes.extend(nbt);
                send(host, to, bytes);
            }

            /// One who plays from another game is sent an entity and its changes from now on, or no more.
            pub fn shown(host: &mut dyn ServerHost, kind: &str, to: u128, entity: u32, shown: bool) {
                if !shown {
                    let mut seen = lock(&SEEN);
                    if let Some(one) = seen.get_mut(&entity) {
                        one.by.remove(&to);
                        if one.by.is_empty() {
                            seen.remove(&entity);
                        }
                    }
                    return;
                }
                let wears = worn_by(&*host, entity);
                {
                    let mut seen = lock(&SEEN);
                    let one = seen.entry(entity).or_insert_with(|| Seen { player: kind == "minecraft:player", wears: wears.clone(), ..Default::default() });
                    one.by.insert(to);
                }
                if wears.iter().any(Option::is_some) {
                    tell(host, to, entity, &wears);
                }
            }

            fn same(a: &[Option<ItemStack>], b: &[Option<ItemStack>]) -> bool {
                a.len() == b.len()
                    && a.iter().zip(b).all(|both| match both {
                        (None, None) => true,
                        (Some(a), Some(b)) => a.same_item(b) && a.same_components(b),
                        _ => false,
                    })
            }

            /// A server's tick ends: those who see one are told of what changed in what they wear, a player's at once, another's within half a second.
            pub fn ticked(host: &mut dyn ServerHost) {
                static TICKS: AtomicU32 = AtomicU32::new(0);
                let all = TICKS.fetch_add(1, Ordering::Relaxed) % 10 == 0;
                let looked: Vec<u32> = lock(&SEEN).iter().filter(|(_, one)| all || one.player).map(|(entity, _)| *entity).collect();
                for entity in looked {
                    let now = worn_by(&*host, entity);
                    let to = {
                        let mut seen = lock(&SEEN);
                        let Some(one) = seen.get_mut(&entity).filter(|one| !same(&one.wears, &now)) else {
                            continue;
                        };
                        one.wears = now.clone();
                        one.by.clone()
                    };
                    for player in to {
                        tell(host, player, entity, &now);
                    }
                }
            }

            /// One of the mod's settings files was read.
            pub fn setting(config: &ConfigFile) {
                if matches!(config.kind, ConfigKind::Server) {
                    lock(&SETTINGS).insert(config.file.clone(), config.text.clone());
                }
            }

            /// One who plays from another game has joined.
            pub fn joined(host: &mut dyn ServerHost, player: u128) {
                let all: Vec<(String, String)> = lock(&SETTINGS).iter().map(|(file, text)| (file.clone(), text.clone())).collect();
                for (file, text) in all {
                    let mut bytes = vec![0];
                    bytes.extend((file.len() as u32).to_le_bytes());
                    bytes.extend(file.as_bytes());
                    bytes.extend(text.as_bytes());
                    send(host, player, bytes);
                }
                tags(host, player);
            }

            /// What is on the cursor of a menu of theirs that has none of Horizon's under it (here.rs).
            pub fn cursor(host: &mut dyn ServerHost, player: u128, carried: Compound) {
                if let Ok(nbt) = Tag::Compound(carried).to_network_bytes() {
                    let mut bytes = vec![3];
                    bytes.extend(nbt);
                    send(host, player, bytes);
                }
            }

            /// The names of the tags of this server's data (lib.rs, TagNames): a client is told what they hold by Horizon, and not which there are.
            fn tags(host: &mut dyn ServerHost, player: u128) {
                let mut bytes = vec![2];
                bytes.extend(crate::tag_names().join("\\n").as_bytes());
                send(host, player, bytes);
            }

            /// This server's data was read again: those who play from other games have its tags and recipes already, and are told to make what they do of them.
            pub fn reloaded(host: &mut dyn ServerHost) {
                let all: Vec<u128> = host.players().server_players().iter().map(|p| p.uuid()).collect();
                for player in all {
                    if !crate::plays_here(&*host, player) {
                        tags(host, player);
                    }
                }
            }

            /// One has left, or this server has stopped (None).
            pub fn left(player: Option<u128>) {
                let mut seen = lock(&SEEN);
                match player {
                    Some(player) => seen.retain(|_, one| {
                        one.by.remove(&player);
                        !one.by.is_empty()
                    }),
                    None => seen.clear(),
                }
            }

            // ---- in the game of one of them

            pub struct Told;

            impl IPayloadHandler for Told {
                fn handle(&self, payload: PayloadBytes, _: &mut dyn IPayloadContext) -> Result<(), PayloadHandleError> {
                    crate::came(true, payload.0);
                    Ok(())
                }
            }

            /// One of them, on the game's own thread (lib.rs, from_server).
            pub fn read(bytes: &[u8]) {
                let four = |bytes: &[u8]| bytes.first_chunk::<4>().map(|n| u32::from_le_bytes(*n));
                match bytes.split_first() {
                    Some((0, rest)) => {
                        let Some((file, text)) = four(rest).and_then(|n| rest.get(4..)?.split_at_checked(n as usize)) else {
                            return;
                        };
                        // As one that was read again: what the mod keeps of the old values goes.
                        bridge::config(&String::from_utf8_lossy(file), &String::from_utf8_lossy(text), true);
                    }
                    Some((1, rest)) => {
                        let (Some(entity), Some(Ok((Tag::Compound(wears), _)))) = (four(rest), rest.get(4..).map(|nbt| Tag::from_network_bytes(nbt, None))) else {
                            return;
                        };
                        if wears.is_empty() {
                            lock(&GEAR).remove(&entity);
                        } else {
                            lock(&GEAR).insert(entity, wears);
                        }
                    }
                    Some((2, rest)) => {
                        crate::tags_named(&String::from_utf8_lossy(rest));
                        DATA.store(true, Ordering::Relaxed);
                    }
                    Some((3, nbt)) => {
                        if let Ok((Tag::Compound(carried), _)) = Tag::from_network_bytes(nbt, None) {
                            *lock(&CURSOR) = Some(carried);
                        }
                    }
                    _ => {}
                }
            }

            /// What is on the cursor of such a menu; None in any other.
            pub fn carried() -> Option<Compound> {
                lock(&CURSOR).clone()
            }

            /// Its screen closed.
            pub fn closed() {
                *lock(&CURSOR) = None;
            }

            /// The server's recipes came (RecipesReceivedEvent), before or after the rest.
            pub fn recipes_came() {
                DATA.store(true, Ordering::Relaxed);
            }

            /// Whether there is anything new of the server's data since it was last asked.
            pub fn data_came() -> bool {
                DATA.swap(false, Ordering::Relaxed)
            }

            /// What another wears in a slot, as the server said.
            pub fn worn(entity: u32, slot: &str) -> Option<Compound> {
                match lock(&GEAR).get(&entity)?.get(&slot.into()) {
                    Some(Tag::Compound(stack)) => Some(stack.clone()),
                    _ => None,
                }
            }

            /// The server is left: nobody there wears anything any more.
            pub fn gone() {
                DATA.store(false, Ordering::Relaxed);
                closed();
                lock(&GEAR).clear();
            }
            """;
}
