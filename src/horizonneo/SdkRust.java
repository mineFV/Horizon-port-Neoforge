package horizonneo;

import java.util.List;

/**
 * The code of an SDK package, Horizon's native mod format since about 2026-11-18 (its docs: docs/modding/src/how-to/
 * native-mods/02-the-package.md): one crate on `horizon-mod-api` (lib `mod_api`), never on the game, whose `impl Hooks`
 * attaches the mod's parts. Here: `lib.rs` declares each block entity type of the mod's for the blocks that make it in
 * NeoForge, with a Part (`types.rs`, the types `dump` found); a type whose ticker one block gives ticks on the server,
 * where the mod's own Java, translated (`java.rs`), ticks it through the bridge (`bridge.rs`, BridgeRust.SDK_NBT), and
 * what that Java asks of the world is answered from the level. Every call into the API was type-checked against the
 * SDK of nightly-2026-11-22-2b77287 with its Rust, 1.99.1.
 */
final class SdkRust {
    private SdkRust() {}

    /** The package's sources, by their path in it. */
    static final String LIB = "src/lib.rs", BRIDGE = "src/bridge.rs", TYPES = "src/types.rs", JAVA = "src/java.rs";

    /** One block entity type: its id, the blocks that make it, the block the mod's Java makes it with when it ticks (null: it doesn't tick here). */
    record Type(String id, List<String> blocks, String ticker) {}

    /** A type left out of the package, and why. */
    record LeftOut(String id, String why) {}

    /** A recipe serializer of the mod's that the package registers raw (the game keeps its recipes as JSON), and its recipe type. */
    record Serializer(String id, String type) {}

    /**
     * `types.rs`: the block entity types declared, and in a comment the ones left out with why; the recipe serializers
     * registered raw, each with its recipe type.
     */
    static String types(List<Type> types, List<LeftOut> leftOut, List<Serializer> serializers) {
        return types(types, leftOut, serializers, List.of());
    }

    /** As types(types, leftOut, serializers), with the machines' menus the package declares (Menus). */
    static String types(List<Type> types, List<LeftOut> leftOut, List<Serializer> serializers, List<Menus.Menu> menus) {
        return types(types, leftOut, serializers, menus, List.of(), List.of(), List.of());
    }

    /**
     * As types(types, leftOut, serializers, menus), with the creative tabs whose stacks the package lists itself
     * (SdkPack.Tab with an id) and the mod's data component types the package registers.
     */
    static String types(List<Type> types, List<LeftOut> leftOut, List<Serializer> serializers, List<Menus.Menu> menus, List<SdkPack.Tab> tabs,
            List<String> components, List<String> placed) {
        return types(types, leftOut, serializers, menus, tabs, components, placed, SdkPack.ItemLooks.NONE);
    }

    /** As the above, with the mod's items whose own code draws their bar or their tooltip's lines (SdkPack.ItemLooks). */
    static String types(List<Type> types, List<LeftOut> leftOut, List<Serializer> serializers, List<Menus.Menu> menus, List<SdkPack.Tab> tabs,
            List<String> components, List<String> placed, SdkPack.ItemLooks looks) {
        StringBuilder b = new StringBuilder();
        b.append("// Each block entity type of the mod's, as NeoForge made them in a server (`dump`'s machines file): its id, the\n");
        b.append("// blocks whose newBlockEntity makes it, and the block the mod's Java makes it with when it ticks on the server (one\n");
        b.append("// block makes the type, and its ticker runs there); None: it doesn't tick here. Written by horizon-port-neoforge.\n");
        if (!leftOut.isEmpty()) {
            b.append("//\n// Left out, each with why (the game refuses a declaration it can't take, and then doesn't start):\n");
            for (LeftOut l : leftOut) b.append("//   ").append(l.id()).append(": ").append(l.why()).append('\n');
        }
        b.append("pub const TYPES: &[(&str, &[&str], Option<&str>)] = &[\n");
        for (Type t : types) {
            b.append("    (").append(Machines.rust(t.id())).append(", &[");
            for (int i = 0; i < t.blocks().size(); i++) b.append(i == 0 ? "" : ", ").append(Machines.rust(t.blocks().get(i)));
            b.append("], ").append(t.ticker() == null ? "None" : "Some(" + Machines.rust(t.ticker()) + ")").append("),\n");
        }
        b.append("];\n\n");
        b.append("/// Each recipe serializer of the mod's whose recipes the package carries, with its recipe type, as NeoForge had them\n");
        b.append("/// (`dump`'s facts): registered raw, the game keeps their recipes as JSON for the mod to read.\n");
        b.append("pub const RECIPE_SERIALIZERS: &[(&str, &str)] = &[\n");
        for (Serializer r : serializers) b.append("    (").append(Machines.rust(r.id())).append(", ").append(Machines.rust(r.type())).append("),\n");
        b.append("];\n\n");
        b.append("/// Each block whose block entity keeps its item slots in Horizon (its container: as many as its item handler with no\n");
        b.append("/// side has in NeoForge), with the mod menu type its use opens (data/<ns>/horizon/menu/): its menu as NeoForge made it\n");
        b.append("/// for a player using the block (`dump`). No face reaches its slots: hoppers and pipes aren't wired yet.\n");
        b.append("pub const CONTAINERS: &[(&str, usize, &str)] = &[\n");
        for (Menus.Menu m : menus) b.append("    (").append(Machines.rust(m.block())).append(", ").append(m.slots()).append(", ").append(Machines.rust(m.type())).append("),\n");
        b.append("];\n\n");
        b.append("/// Each of those blocks' screens, laid out as NeoForge's menu lays it out: its size, where each slot of its container\n");
        b.append("/// is (None: the menu doesn't show it), the player inventory's first column and row.\n");
        b.append("pub const SCREENS: &[(&str, [f32; 2], &[Option<[f32; 2]>], [f32; 2])] = &[\n");
        for (Menus.Menu m : menus) {
            b.append("    (").append(Machines.rust(m.block())).append(", ").append(pair(m.size())).append(", &[");
            for (int i = 0; i < m.places().size(); i++) {
                int[] at = m.places().get(i);
                b.append(i == 0 ? "" : ", ").append(at == null ? "None" : "Some(" + pair(at) + ")");
            }
            b.append("], ").append(pair(m.inventory())).append("),\n");
        }
        b.append("];\n\n");
        b.append("/// The blocks whose screen draws an energy gauge as the mod's own GUI draws it (Menus.GAUGES), and where: its top left.\n");
        b.append("pub const GAUGES: &[(&str, [f32; 2])] = &[\n");
        for (Menus.Menu m : menus) {
            if (m.gauge() != null) b.append("    (").append(Machines.rust(m.block())).append(", ").append(pair(new int[] {m.gauge().x(), m.gauge().y()})).append("),\n");
        }
        b.append("];\n\n");
        b.append("/// The mod menu types the package declares, the menus of the blocks above.\n");
        b.append("pub const MENU_TYPES: &[&str] = &[\n");
        for (String type : new java.util.TreeSet<>(menus.stream().map(Menus.Menu::type).toList())) b.append("    ").append(Machines.rust(type)).append(",\n");
        b.append("];\n\n");
        b.append("/// Each creative tab of the mod's whose stacks the package lists itself (its file lists none): the stacks in the order\n");
        b.append("/// NeoForge built the tab, each as the game saved it (SNBT, `dump`), components and all (a filled energy cube).\n");
        b.append("pub const TAB_STACKS: &[(&str, &[&str])] = &[\n");
        for (SdkPack.Tab t : tabs) {
            if (t.id() == null) continue;
            b.append("    (").append(Machines.rust(t.id())).append(", &[\n");
            for (String snbt : t.stacks()) b.append("        ").append(Machines.rust(snbt)).append(",\n");
            b.append("    ]),\n");
        }
        b.append("];\n\n");
        b.append("/// The mod's data component types, as NeoForge registered them (`dump`): registered with Horizon as NBT component\n");
        b.append("/// types, so that a stack keeps them (an energy cube's energy).\n");
        b.append("pub const COMPONENT_TYPES: &[&str] = &[\n");
        for (String c : components) b.append("    ").append(Machines.rust(c)).append(",\n");
        b.append("];\n\n");
        b.append("/// The items of the blocks whose block entity ticks here (as `dump` found each block's item): placing one hands its\n");
        b.append("/// stack to the mod's block entity, which takes its components (an energy cube's energy) before its first tick.\n");
        b.append("pub const PLACED_ITEMS: &[&str] = &[\n");
        for (String item : placed) b.append("    ").append(Machines.rust(item)).append(",\n");
        b.append("];\n\n");
        b.append("/// The mod's items whose own code draws the bar under them (their class overrides Item.isBarVisible): their Java\n");
        b.append("/// gives it.\n");
        b.append("pub const BAR_ITEMS: &[&str] = &[\n");
        for (String item : looks.bars()) b.append("    ").append(Machines.rust(item)).append(",\n");
        b.append("];\n\n");
        b.append("/// The mod's items whose own code adds lines to their tooltip (their class overrides Item.appendHoverText): their\n");
        b.append("/// Java gives them.\n");
        b.append("pub const TOOLTIP_ITEMS: &[&str] = &[\n");
        for (String item : looks.tooltips()) b.append("    ").append(Machines.rust(item)).append(",\n");
        return b.append("];\n").toString();
    }

    /** Two whole numbers as a Rust [f32; 2]. */
    private static String pair(int[] p) {
        return "[" + p[0] + ".0, " + p[1] + ".0]";
    }

    /** `lib.rs`, for the mod `id` (`name` and `version` as its manifest gives them). */
    static String lib(String id, String name, String version) {
        return LIB_TEMPLATE.replace("{NAME}", name + " " + version).replace("{MOD}", id);
    }

    private static final String LIB_TEMPLATE = """
            //! {NAME} for Horizon, made by horizon-port-neoforge from the NeoForge mod: its content (assets/, data/), and its
            //! block entities run by the mod's own Java, translated from its bytecode (java.rs), through the bridge (bridge.rs).
            //! Each block entity type of the mod's is declared for the blocks that make it in NeoForge (types.rs, from `dump`),
            //! with a Part: a type whose ticker one block gives ticks on the server, the mod's Java ticking it; the others are
            //! made empty and do nothing yet. A ticking machine whose use opens a menu in NeoForge has its item slots in
            //! Horizon (its container), kept in step with the Java's each tick, and that menu: its slots where NeoForge's menu
            //! puts them, each taking what the mod's menu slot takes. No energy, tanks or faces are declared yet. The mod's
            //! recipes of its own types are kept as JSON (raw serializers); README.md says what of its content the package
            //! leaves out.
            #![deny(unsafe_code)]

            use mod_api::{
                AffectNeighborsAfterRemovalEvent, BlockEntityPart, BlockEntityTickEvent, BlockEntityTickReply, BlockEntityTicksEvent,
                BlockPart, BuildCreativeModeTabContentsEvent, ClientHost, ComponentTypesEvent, Compound, DrawContext, Host, Hooks,
                HostBlockStates, HostSide, InteractionResult, ItemBarEvent, ItemPart, ItemStack, LevelHost, LevelRef, MenuContainer,
                MenuPart, MenuSlotRulesEvent, ModContainer, NeighbourUpdate, OnBlockPlacedByEvent, OnChunkUnloadedEvent, Registrar,
                RegistrationContext, Screen, ScreenDrawEvent, ScreenEvent, ScreenTooltipEvent, ServerHost, ServerTickEvent, ServerTickPhase,
                TooltipEvent, UseWithoutItemEvent,
            };

            // The translation is private: what the hooks never reach is left out of the build.
            #[allow(dead_code)]
            mod java;
            #[allow(dead_code)]
            mod bridge;
            mod types;

            #[derive(Default)]
            struct Mod;

            #[mod_api::horizon_mod]
            impl Hooks for Mod {
                /// Each block entity type, declared for its blocks, with its Part; each recipe type of the mod's, and its
                /// serializers registered raw: the game refuses a recipe whose serializer no one registered. Each machine's
                /// container and menu type, and the menu types' Part.
                fn register(&self, registrar: &mut dyn Registrar, _: &RegistrationContext) {
                    let mut kinds = std::collections::BTreeSet::new();
                    for &(serializer, kind) in types::RECIPE_SERIALIZERS {
                        if kinds.insert(kind) {
                            registrar.register_recipe_type(kind);
                        }
                        registrar.register_raw_recipe_serializer(serializer, kind);
                    }
                    for &(id, blocks, ticker) in types::TYPES {
                        let key = registrar.block_entity_type(id).blocks(blocks).build();
                        if let Err(e) = registrar.block_entity_part(&key, Machine { block: ticker }) {
                            eprintln!("[{MOD}] {id}: its part couldn't be attached: {e:?}");
                        }
                    }
                    for &(block, slots, menu) in types::CONTAINERS {
                        let key = registrar.block_key(block);
                        let container = ModContainer { slots, menu: Some(menu.to_string()), ..Default::default() };
                        registrar.block_container(&key, container);
                    }
                    for &menu in types::MENU_TYPES {
                        registrar.menu_part(menu, Slots);
                    }
                    let mut items: Vec<&str> = types::PLACED_ITEMS.iter().chain(types::BAR_ITEMS).chain(types::TOOLTIP_ITEMS).copied().collect();
                    items.sort_unstable();
                    items.dedup();
                    for item in items {
                        let key = registrar.item_key(item);
                        let part = Stacks {
                            placed: types::PLACED_ITEMS.contains(&item),
                            bar: types::BAR_ITEMS.contains(&item),
                            tooltip: types::TOOLTIP_ITEMS.contains(&item),
                        };
                        registrar.item_part(key, part);
                    }
                }

                /// The mod's data component types (types.rs, as NeoForge registered them), as NBT component types: a stack
                /// keeps them, as the game keeps a component its type's codec reads (an energy cube's energy).
                fn component_types(&self, _: &RegistrationContext, event: &mut ComponentTypesEvent<'_>) {
                    for &id in types::COMPONENT_TYPES {
                        if !event.types.iter().any(|t| t == id) {
                            event.types.push(id.to_string());
                        }
                    }
                }

                /// A creative tab of the mod's whose stacks the package lists itself (types.rs): its stacks, in the order
                /// NeoForge built the tab, each read back as the game saved it, components and all (a filled energy cube).
                /// Its file lists no item, so that these come in that order.
                fn build_creative_mode_tab_contents(&self, host: &mut dyn ClientHost, event: &mut BuildCreativeModeTabContentsEvent<'_>) {
                    let Some(&(_, stacks)) = types::TAB_STACKS.iter().find(|t| t.0 == event.tab) else {
                        return;
                    };
                    for &snbt in stacks {
                        match host.item_from_snbt(snbt) {
                            Some(stack) => event.items.push(stack),
                            None => eprintln!("[{MOD}] {}: a stack of its tab can't be read: {snbt}", event.tab),
                        }
                    }
                }

                /// The server's tick, its start (NeoForge's ServerTickEvent.Pre, before any level ticks) and its end (.Post,
                /// after the last), with whether the world runs this tick: the mod's listeners on the game's bus run
                /// (bridge.rs, server_tick), Mekanism's cable networks among them. Which level the host holds here isn't
                /// defined: what they ask of the world is answered from the level the mod's block entities tick in, when
                /// they tick in one (`ticked_in`: the Java keeps one level for all; none before any has ticked), a block's
                /// property not set (the host's own level, which `set` writes, isn't one here).
                fn server_tick(&self, host: &mut dyn ServerHost, event: &mut ServerTickEvent<'_>) {
                    let (post, running) = match event.phase {
                        ServerTickPhase::ServerTickStart { world_running } => (false, world_running),
                        ServerTickPhase::ServerTickEnd { world_running } => (true, world_running),
                        _ => return,
                    };
                    let dimension = ticked_in();
                    let level = dimension.and_then(|d| host.level(d));
                    let mut world = |question: &[u16]| answer(&mut *host, level, dimension, question, false);
                    bridge::server_tick(post, running, &mut world);
                }
            }

            /// The dimensions the mod's block entities have ticked in, each once.
            static TICKED_IN: std::sync::Mutex<Vec<&'static str>> = std::sync::Mutex::new(Vec::new());

            /// A block entity of the mod's ticks in this dimension.
            fn ticks_in(dimension: &'static str) {
                let mut kept = TICKED_IN.lock().unwrap_or_else(|e| e.into_inner());
                if !kept.contains(&dimension) {
                    kept.push(dimension);
                }
            }

            /// The one dimension the mod's block entities have ticked in: None before any has, and once they have in two
            /// (the bridge's Java keeps one level for all, so the server's tick can't tell which a question is about).
            fn ticked_in() -> Option<&'static str> {
                let kept = TICKED_IN.lock().unwrap_or_else(|e| e.into_inner());
                if kept.len() == 1 { Some(kept[0]) } else { None }
            }

            /// What the mod's Java asks of the world (HorizonWorld), answered from `level`, of the dimension `dimension`:
            /// "block x y z", the state there as `BlockStateParser.serialize` writes it ("id[key=value,...]"); "set x y z
            /// key value flags", a property of the block there set as Level.setBlock does ("true" when it changed), only
            /// while a block entity of the level ticks (`ticking`: the host's own level is its level then); "loaded x z",
            /// whether the chunk at those chunk coordinates is loaded; "isloaded x y z", whether a block's position is
            /// (Level.isLoaded); "bounds x y z", whether it is within the world's bounds (Level.isInWorldBounds);
            /// "height", this level's lowest y and height; "dimension", this level's key; "time", its game time;
            /// "outputsignal x y z", the comparators beside it told its output changed (Level.updateNeighbourForOutputSignal,
            /// as Horizon's own update_neighbors does it); "blockentity id", whether that block has a block entity
            /// (BlockState.hasBlockEntity for a block of the game's: Horizon's has_block_entity, for the block's first
            /// state). And of the server, wherever it is asked: "hastime", whether its tick still has time
            /// (ConfigHost::server_has_time, which Horizon gives as ServerTickEvent.hasTime's); "viewdistance", its view
            /// distance in chunks (ConfigServerHost::server_view_distance: PlayerList.getViewDistance's).
            fn answer(host: &mut dyn ServerHost, level: Option<LevelRef>, dimension: Option<&'static str>, question: &[u16], ticking: bool) -> Option<Vec<u16>> {
                let question = String::from_utf16_lossy(question);
                let words: Vec<&str> = question.split(' ').collect();
                let answer = match words.as_slice() {
                    ["hastime"] => host.server_has_time().to_string(),
                    ["viewdistance"] => host.server_view_distance()?.to_string(),
                    _ => {
                        let level = level?;
                        match words.as_slice() {
                            ["block", x, y, z] => {
                                let state = level.block_state(&*host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?])?;
                                host.block_state_string(state)?
                            }
                            ["set", x, y, z, key, value, flags] if ticking => host
                                .set_block_property_with([x.parse().ok()?, y.parse().ok()?, z.parse().ok()?], key, value, flags.parse().ok()?)
                                .to_string(),
                            ["loaded", x, z] => level
                                .chunk_ref(&*host, [x.parse().ok()?, z.parse().ok()?])
                                .is_some_and(|chunk| chunk.loaded(&*host))
                                .to_string(),
                            ["isloaded", x, y, z] => level.is_loaded(&*host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?]).to_string(),
                            ["bounds", x, y, z] => level.in_world_bounds(&*host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?])?.to_string(),
                            ["height"] => {
                                let (min, height) = level.height(&*host)?;
                                format!("{} {}", min, height)
                            }
                            ["outputsignal", x, y, z] => {
                                let pos = [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?];
                                let state = level.block_state(&*host, pos)?;
                                level.update_neighbors(&mut *host, pos, state, NeighbourUpdate::OutputSignal).ok()?.to_string()
                            }
                            ["blockentity", id] => {
                                let states = host.block_states();
                                let state = states.states_of(host.block_key(id)?)?.first();
                                states.has_block_entity(state)?.to_string()
                            }
                            ["dimension"] => dimension?.to_string(),
                            ["time"] => level.game_time(&*host)?.to_string(),
                            _ => return None,
                        }
                    }
                };
                Some(answer.encode_utf16().collect())
            }

            /// The Part of the mod's items that the package answers for (types.rs): those whose block's block entity ticks here
            /// (`placed`: placing one hands its stack to it), and those whose own code draws their bar (`bar`) or adds lines
            /// to their tooltip (`tooltip`): their Java gives them, each kept for the stack it was asked for (Horizon asks
            /// each frame).
            struct Stacks {
                placed: bool,
                bar: bool,
                tooltip: bool,
            }

            #[mod_api::horizon_part]
            impl ItemPart for Stacks {
                /// The block was placed from this stack: the mod's block entity there takes the stack's components (an energy
                /// cube's energy) before its first tick, as the game's BlockItem.place gives them to it once the block is set
                /// (applyComponentsFromItemStack, then setChanged; the bridge, at its next tick).
                fn on_block_placed_by(&self, host: &mut dyn ServerHost, event: &mut OnBlockPlacedByEvent<'_>) {
                    if !self.placed {
                        return;
                    }
                    match event.stack.to_nbt(&*host) {
                        Some(stack) => bridge::placed(event.pos, stack),
                        None => bridge::said(format!("the stack placed at {:?} has no saved form", event.pos)),
                    }
                }

                /// The bar under the stack, as the mod's item draws it (bridge.rs, item_bar: Item.isBarVisible, getBarWidth,
                /// getBarColor); Horizon's own when its Java couldn't say.
                fn item_bar(&self, host: &dyn ClientHost, event: &mut ItemBarEvent<'_>) {
                    if !self.bar {
                        return;
                    }
                    let Some(stack) = event.stack.to_nbt(host) else {
                        return;
                    };
                    static BARS: Looked<Option<Option<(i32, u32)>>> = Looked::new();
                    if let Some(bar) = BARS.get(format!("{stack:?}"), || bridge::item_bar(&stack)) {
                        *event.bar = bar;
                    }
                }

                /// The item's own lines in the stack's tooltip, as the mod's item adds them (bridge.rs, item_tooltip:
                /// Item.appendHoverText), each a text in the game's JSON form, which Horizon reads, its translations in the
                /// player's language and its styles as the mod set them.
                fn tooltip(&self, host: &dyn ClientHost, event: &mut TooltipEvent<'_>) {
                    if !self.tooltip {
                        return;
                    }
                    let Some(stack) = event.stack.to_nbt(host) else {
                        return;
                    };
                    static TOOLTIPS: Looked<Option<Vec<String>>> = Looked::new();
                    let language = host.translate("language.code").unwrap_or_default();
                    let lines = TOOLTIPS.get(format!("{language} {stack:?}"), || bridge::item_tooltip(&stack, &mut texts(host)));
                    for line in lines.unwrap_or_default() {
                        if let Ok(Some(text)) = host.text_from_json(&line) {
                            event.lines.push((text, u32::MAX));
                        }
                    }
                }
            }

            /// What the mod's Java gave for a stack (its saved form, and what else it depends on), kept: Horizon asks for an
            /// item's bar and tooltip each frame it draws them. Forgotten once it holds 4096.
            struct Looked<T>(std::sync::Mutex<Option<std::collections::HashMap<String, T>>>);

            impl<T: Clone> Looked<T> {
                const fn new() -> Self {
                    Looked(std::sync::Mutex::new(None))
                }

                fn get(&self, key: String, make: impl FnOnce() -> T) -> T {
                    if let Some(found) = self.0.lock().unwrap_or_else(|e| e.into_inner()).as_ref().and_then(|m| m.get(&key)) {
                        return found.clone();
                    }
                    let made = make();
                    let mut kept = self.0.lock().unwrap_or_else(|e| e.into_inner());
                    let map = kept.get_or_insert_with(std::collections::HashMap::new);
                    if map.len() >= 4096 {
                        map.clear();
                    }
                    map.insert(key, made.clone());
                    made
                }
            }

            /// What the mod's Java asks of the client: each translation's text it wasn't given ("text key"), in the player's
            /// language ("=" and the text, or "-" when that language has none); nothing else.
            fn texts(host: &dyn ClientHost) -> impl FnMut(&[u16]) -> Option<Vec<u16>> + '_ {
                move |question: &[u16]| {
                    let question = String::from_utf16_lossy(question);
                    let key = question.strip_prefix("text ")?;
                    let answer = match host.translate(key) {
                        Some(text) => format!("={text}"),
                        None => "-".to_string(),
                    };
                    Some(answer.encode_utf16().collect())
                }
            }

            /// A block entity type's Part: the block the mod's Java makes it with, when it ticks on the server.
            struct Machine {
                block: Option<&'static str>,
            }

            #[mod_api::horizon_part]
            impl BlockPart for Machine {
                /// Using the block opens its menu, as the mod does in its own code (Mekanism's BlockTile.useWithoutItem
                /// and TileEntityMekanism.openGui, read with javap): not while the player sneaks (PASS); once opened,
                /// CONSUME. Horizon's world opens a menu itself only for the game's container blocks. The blocks whose
                /// container names a menu type (types.rs) alone; what the mod's openGui checks besides (its security, a
                /// configurator or a configuration card in hand) isn't asked.
                fn use_without_item(&self, host: &mut dyn ServerHost, event: &mut UseWithoutItemEvent<'_>) -> Option<InteractionResult> {
                    let state = host.block_state_string(event.state)?;
                    let block = state.split('[').next()?.to_string();
                    if !types::CONTAINERS.iter().any(|c| c.0 == block) {
                        return None;
                    }
                    let (pos, uuid) = (event.click.pos, event.click.player);
                    let player = host.player(uuid)?;
                    if player.is_secondary_use_active(&*host) == Some(true) {
                        return Some(InteractionResult::Pass);
                    }
                    let level = host.level(host.dimension())?;
                    let entity = host.block_entity(level, pos)?;
                    match player.open_menu(&mut *host, entity) {
                        Ok(true) => Some(InteractionResult::Consume),
                        other => {
                            bridge::said(format!("{} at {:?}: its menu couldn't be opened: {:?}", block, pos, other));
                            None
                        }
                    }
                }

                /// The block was removed from the world (broken, replaced, pushed): the mod's block entity there goes with
                /// it, as the game removes a block entity with its block; the bridge lets it go at its next tick.
                fn affect_neighbors_after_removal(&self, _: &dyn LevelHost, event: &mut AffectNeighborsAfterRemovalEvent<'_>) {
                    bridge::removed([event.pos.x, event.pos.y, event.pos.z]);
                }
            }

            #[mod_api::horizon_part]
            impl BlockEntityPart for Machine {
                /// It ticks on the server when its block gives a ticker there (`EntityBlock.getTicker`, as `dump` found it).
                fn block_entity_ticks(&self, _: &dyn Host, event: &mut BlockEntityTicksEvent<'_>) {
                    if self.block.is_some() {
                        event.ticks = true;
                    }
                }

                /// Its chunk unloads on the server: the bridge lets the mod's block entity go at its next tick, as the game
                /// drops a chunk's block entities (made again from its saved compound once the chunk is back).
                fn on_chunk_unloaded(&self, side: HostSide<'_>, event: &mut OnChunkUnloadedEvent<'_>) {
                    if let HostSide::Server(_) = side {
                        bridge::removed(event.pos);
                    }
                }

                /// A server tick: the mod's Java ticks the block entity, made from its saved compound, and what it saves is
                /// written back (bridge.rs). Its item slots in Horizon go to the Java first where they changed there, and
                /// those the Java changed come back; a screen with a gauge gets its energy in the menu's data slots. What
                /// the Java asks of the world is answered from this level (`answer`), whose dimension is kept for the
                /// server's tick.
                fn block_entity_tick(&self, host: &mut dyn ServerHost, event: &mut BlockEntityTickEvent<'_>) {
                    let Some(block) = self.block else {
                        *event.reply = BlockEntityTickReply::Unchanged;
                        return;
                    };
                    let id = event.entity.id().to_string();
                    let items: Vec<Option<Compound>> = event.entity.items.iter().map(|s| s.as_ref().and_then(|s| s.to_nbt(&*host))).collect();
                    let energy = types::GAUGES.iter().any(|g| g.0 == block);
                    let ticked = {
                        let dimension = host.dimension();
                        ticks_in(dimension);
                        let level = host.level(dimension);
                        let mut world = |question: &[u16]| answer(&mut *host, level, Some(dimension), question, true);
                        bridge::tick_slots(block, &id, event.pos, &event.entity.nbt, items, energy, &mut world)
                    };
                    let mut changed = false;
                    if let Some(saved) = ticked.nbt {
                        event.entity.nbt = saved;
                        changed = true;
                    }
                    if !ticked.items.is_empty() {
                        let mut now = Vec::new();
                        for (i, item) in ticked.items {
                            let Some(slot) = event.entity.items.get_mut(i) else {
                                continue;
                            };
                            *slot = match item {
                                None => None,
                                Some(saved) => {
                                    let stack = ItemStack::from_nbt(&*host, &saved);
                                    if stack.is_none() {
                                        bridge::said(format!("{} at {:?}: a stack its Java put in its slot {} isn't one Horizon reads", id, event.pos, i));
                                    }
                                    stack
                                }
                            };
                            now.push((i, slot.as_ref().and_then(|s| s.to_nbt(&*host))));
                        }
                        bridge::wrote(event.pos, &now);
                        changed = true;
                    }
                    if let Some((stored, max)) = ticked.energy {
                        let data = gauge_data(stored, max);
                        if event.entity.data != data {
                            event.entity.data = data;
                            changed = true;
                        }
                    }
                    if !changed {
                        *event.reply = BlockEntityTickReply::Unchanged;
                    }
                }

                /// Its screen over its menu, laid out as NeoForge's menu lays it out (types.rs).
                fn screen(&self, _: &dyn Host, event: &mut ScreenEvent<'_>) -> Option<Screen> {
                    let &(_, size, slots, inventory) = types::SCREENS.iter().find(|s| s.0 == event.block)?;
                    Some(Screen {
                        width: size[0],
                        height: size[1],
                        slots: slots.to_vec(),
                        inventory_x: inventory[0],
                        inventory_y: inventory[1],
                        ..Default::default()
                    })
                }

                /// What the mod's GUI draws on its screen that the tool knows: an energy gauge, from the menu's data slots.
                fn screen_draw(&self, _: &dyn ClientHost, event: &mut ScreenDrawEvent<'_>) {
                    if let Some(&(_, at)) = types::GAUGES.iter().find(|g| g.0 == event.block) {
                        energy_gauge(&mut *event.draw, event.origin, at, event.data);
                    }
                }

                /// The text over the mod's energy gauge while the cursor is on the 66 by 50 pixels it is drawn on (left and
                /// top edges in): the energy and the most, as the mod's GUI writes them (gauge_text).
                fn screen_tooltip(&self, host: &dyn ClientHost, event: &mut ScreenTooltipEvent<'_>) {
                    let Some(&(_, at)) = types::GAUGES.iter().find(|g| g.0 == event.block) else {
                        return;
                    };
                    let [x, y] = event.at;
                    if x < at[0] || y < at[1] || x >= at[0] + 66.0 || y >= at[1] + 50.0 {
                        return;
                    }
                    let Some((stored, max)) = gauge_energy(event.data) else {
                        return;
                    };
                    if let Some(text) = gauge_text(host, stored, max) {
                        event.lines.push(text);
                    }
                }
            }

            /// The text Mekanism's energy gauge shows while the cursor is over it, `stored` of `max`: the mod's own Java
            /// makes it (bridge.rs, energy_text: GuiEnergyGauge's text through the glue for its API), each translation in
            /// the player's language (ClientHost::translate answers the Java's "text key"). Kept while neither the energy,
            /// the most nor the language changes: Horizon asks for the tooltip each frame.
            fn gauge_text(host: &dyn ClientHost, stored: i64, max: i64) -> Option<String> {
                static LAST: std::sync::Mutex<Option<(i64, i64, Option<String>, Option<String>)>> = std::sync::Mutex::new(None);
                let language = host.translate("language.code");
                let mut last = LAST.lock().unwrap_or_else(|e| e.into_inner());
                if let Some((s, m, l, text)) = &*last {
                    if *s == stored && *m == max && *l == language {
                        return text.clone();
                    }
                }
                let text = bridge::energy_text(stored, max, &mut texts(host));
                *last = Some((stored, max, language, text.clone()));
                text
            }

            /// The menu types' Part: what a slot of a machine's container takes, as the mod's menu slot takes it (its
            /// Java's answer, bridge.rs: on the server, and for the client's guess in single player, which runs the server).
            struct Slots;

            #[mod_api::horizon_part]
            impl MenuPart for Slots {
                fn menu_slot_rules(&self, host: &dyn Host, event: &mut MenuSlotRulesEvent<'_>) {
                    if !matches!(event.container, MenuContainer::Main) {
                        return;
                    }
                    let Some(pos) = event.context.pos else {
                        return;
                    };
                    let Some(stack) = event.stack.to_nbt(host) else {
                        return;
                    };
                    match bridge::takes(pos, event.slot, &stack) {
                        Some(0) => event.may_place = false,
                        Some(n) => event.max_stack = n,
                        None => {}
                    }
                }
            }

            /// A gauge's energy and the most, as 8 of its menu's data slots, 16 bits each (as the game sends data slots).
            fn gauge_data(stored: i64, max: i64) -> Vec<i32> {
                let mut data = Vec::with_capacity(8);
                for v in [stored, max] {
                    for k in 0..4 {
                        data.push(((v as u64 >> (16 * k)) & 0xFFFF) as i32);
                    }
                }
                data
            }

            /// What gauge_data wrote, read back on the client: None until the server's values arrived.
            fn gauge_energy(data: &[i32]) -> Option<(i64, i64)> {
                if data.len() < 8 {
                    return None;
                }
                let read = |o: usize| (0..4).fold(0u64, |v, k| v | (((data[o + k] as u32 & 0xFFFF) as u64) << (16 * k))) as i64;
                Some((read(0), read(4)))
            }

            /// How many pixels of its `height` Mekanism's energy gauge fills (GuiEnergyGauge.getScaledLevel): none when
            /// empty, all of it at Long.MAX_VALUE, else at least 1, Java's (int) of height times MathUtils.divideToLevel.
            fn gauge_level(stored: i64, max: i64, height: i32) -> i32 {
                if stored == 0 {
                    return 0;
                }
                if stored == i64::MAX {
                    return height;
                }
                let (amount, most) = (stored as f64, max as f64);
                let level = if most == 0.0 || amount > most { 1.0 } else { amount / most };
                std::cmp::max(1, (height as f64 * level) as i32)
            }

            /// Mekanism's energy gauge, as its GUI draws one (GuiEnergyGauge with GaugeType.WIDE, read with javap in
            /// 10.7.19): 66 by 50 at `at` on the screen whose top left is `origin`; its frame (gui/gauge/normal.png,
            /// GuiUtils.renderExtendedTexture: nine slices with 2-pixel sides), the energy's texture tiled up from its
            /// bottom to the gauge's level (GuiUtils.drawTiledSprite, TilingDirection.UP_RIGHT, 16 by 16), then its window
            /// (gui/gauge/wide.png, 64 by 48). The energy's texture shows its first frame: Horizon's screens animate none.
            fn energy_gauge(draw: &mut dyn DrawContext, origin: [f32; 2], at: [f32; 2], data: &[i32]) {
                let (x, y, w, h) = (origin[0] + at[0], origin[1] + at[1], 66.0f32, 50.0f32);
                let frame = [
                    ([0.0, 0.0, 2.0, 2.0], [x, y, 2.0, 2.0]),
                    ([2.0, 0.0, 1.0, 2.0], [x + 2.0, y, w - 4.0, 2.0]),
                    ([3.0, 0.0, 2.0, 2.0], [x + w - 2.0, y, 2.0, 2.0]),
                    ([0.0, 2.0, 2.0, 1.0], [x, y + 2.0, 2.0, h - 4.0]),
                    ([2.0, 2.0, 1.0, 1.0], [x + 2.0, y + 2.0, w - 4.0, h - 4.0]),
                    ([3.0, 2.0, 2.0, 1.0], [x + w - 2.0, y + 2.0, 2.0, h - 4.0]),
                    ([0.0, 3.0, 2.0, 2.0], [x, y + h - 2.0, 2.0, 2.0]),
                    ([2.0, 3.0, 1.0, 2.0], [x + 2.0, y + h - 2.0, w - 4.0, 2.0]),
                    ([3.0, 3.0, 2.0, 2.0], [x + w - 2.0, y + h - 2.0, 2.0, 2.0]),
                ];
                for (src, dst) in frame {
                    draw.sprite("mekanism:gui/gauge/normal", src, dst, None);
                }
                if let Some((stored, max)) = gauge_energy(data) {
                    let level = gauge_level(stored, max, 48);
                    tiled(draw, "mekanism:gui/liquid/energy", [x + 1.0, y + 1.0], 48, 64, level);
                }
                draw.sprite("mekanism:gui/gauge/wide", [0.0, 0.0, 64.0, 48.0], [x + 1.0, y + 1.0, 64.0, 48.0], None);
            }

            /// Mekanism's GuiUtils.drawTiledSprite with TilingDirection.UP_RIGHT and a 16 by 16 texture: `width` by
            /// `height` pixels of it, its tiles laid from (at.x, at.y + offset) rightwards and upwards; a tile cut short
            /// on the right keeps the texture's left columns, one cut short at the top its bottom rows.
            fn tiled(draw: &mut dyn DrawContext, sprite: &str, at: [f32; 2], offset: i32, width: i32, height: i32) {
                if width == 0 || height == 0 {
                    return;
                }
                let (x_tiles, y_tiles) = (width / 16, height / 16);
                let (x_rest, y_rest) = (width - x_tiles * 16, height - y_tiles * 16);
                for xt in 0..=x_tiles {
                    let tile_width = if xt == x_tiles { x_rest } else { 16 };
                    if tile_width == 0 {
                        break;
                    }
                    for yt in 0..=y_tiles {
                        let tile_height = if yt == y_tiles { y_rest } else { 16 };
                        if tile_height == 0 {
                            break;
                        }
                        let top = offset - (yt + 1) * 16 + (16 - tile_height);
                        draw.sprite(
                            sprite,
                            [0.0, (16 - tile_height) as f32, tile_width as f32, tile_height as f32],
                            [at[0] + (xt * 16) as f32, at[1] + top as f32, tile_width as f32, tile_height as f32],
                            None,
                        );
                    }
                }
            }
            """;
}
