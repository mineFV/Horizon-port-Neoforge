package horizonneo;

import java.util.List;
import java.util.Map;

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
        return types(types, leftOut, serializers, menus, tabs, components, placed, looks, List.of());
    }

    /** As the above, with the blocks drawn through Mekanism's transmitter model loader by their block entity (Models.Transmitter). */
    static String types(List<Type> types, List<LeftOut> leftOut, List<Serializer> serializers, List<Menus.Menu> menus, List<SdkPack.Tab> tabs,
            List<String> components, List<String> placed, SdkPack.ItemLooks looks, List<Models.Transmitter> transmitters) {
        return types(types, leftOut, serializers, menus, tabs, components, placed, looks, transmitters, List.of());
    }

    /** As the above, with the blocks drawn by their block entity as a renderer of the mod's draws an entity model layer (Models.Layered). */
    static String types(List<Type> types, List<LeftOut> leftOut, List<Serializer> serializers, List<Menus.Menu> menus, List<SdkPack.Tab> tabs,
            List<String> components, List<String> placed, SdkPack.ItemLooks looks, List<Models.Transmitter> transmitters, List<Models.Layered> layered) {
        return types(types, leftOut, serializers, menus, tabs, components, placed, looks, transmitters, layered, List.of());
    }

    /** As the above, with what each broken block's item takes of its block entity (Drops). */
    static String types(List<Type> types, List<LeftOut> leftOut, List<Serializer> serializers, List<Menus.Menu> menus, List<SdkPack.Tab> tabs,
            List<String> components, List<String> placed, SdkPack.ItemLooks looks, List<Models.Transmitter> transmitters, List<Models.Layered> layered,
            List<Drops.Drop> drops) {
        return types(types, leftOut, serializers, menus, tabs, components, placed, looks, transmitters, layered, drops, Map.of());
    }

    /** As the above, with the blocks that keep item slots without a menu of these, and how many each has (Menus.Read.bare). */
    static String types(List<Type> types, List<LeftOut> leftOut, List<Serializer> serializers, List<Menus.Menu> menus, List<SdkPack.Tab> tabs,
            List<String> components, List<String> placed, SdkPack.ItemLooks looks, List<Models.Transmitter> transmitters, List<Models.Layered> layered,
            List<Drops.Drop> drops, Map<String, Integer> bare) {
        return types(types, leftOut, serializers, menus, tabs, components, placed, looks, transmitters, layered, drops, bare, new ScreenTextures.Read(Map.of(), List.of(), Map.of()));
    }

    /** As the above, with what the mod's own screens draw: the sprites of the blocks' atlas, the sizes of its interface's textures (ScreenTextures). */
    static String types(List<Type> types, List<LeftOut> leftOut, List<Serializer> serializers, List<Menus.Menu> menus, List<SdkPack.Tab> tabs,
            List<String> components, List<String> placed, SdkPack.ItemLooks looks, List<Models.Transmitter> transmitters, List<Models.Layered> layered,
            List<Drops.Drop> drops, Map<String, Integer> bare, ScreenTextures.Read drawn) {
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
        b.append("/// Each block whose block entity keeps its item slots in Horizon without a menu of the package's: how many.\n");
        b.append("pub const SLOTS: &[(&str, usize)] = &[\n");
        bare.forEach((block, n) -> b.append("    (").append(Machines.rust(block)).append(", ").append(n).append("),\n"));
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
        b.append("];\n\n");
        b.append("/// The blocks drawn through Mekanism's transmitter model loader, by their block entity (Models.TRANSMITTER): each\n");
        b.append("/// with the folder of its pieces' models, and whether its model data is the diversion transporter's (no straight\n");
        b.append("/// run's face).\n");
        b.append("pub const TRANSMITTERS: &[(&str, &str, bool)] = &[\n");
        for (Models.Transmitter t : transmitters) {
            b.append("    (").append(Machines.rust(t.block())).append(", ").append(Machines.rust(t.parts())).append(", ").append(t.diversion()).append("),\n");
        }
        b.append("];\n\n");
        b.append("/// The blocks drawn by their block entity as a renderer of the mod's draws an entity model layer (Models.Layered): each\n");
        b.append("/// with the layer, the texture its faces take, and its parts in the order drawn.\n");
        b.append("pub const LAYERED: &[(&str, &str, &str, &[&str])] = &[\n");
        for (Models.Layered l : layered) {
            b.append("    (").append(Machines.rust(l.block())).append(", ").append(Machines.rust(l.layer())).append(", ").append(Machines.rust(l.sprite())).append(", &[");
            for (int i = 0; i < l.parts().size(); i++) b.append(i == 0 ? "" : ", ").append(Machines.rust(l.parts().get(i)));
            b.append("]),\n");
        }
        b.append("];\n\n");
        b.append("/// The blocks whose broken item takes something of their block entity, as their loot table copies it (Drops): the\n");
        b.append("/// block, its block entity's type, the item the table gives, and what it copies (\"name\", the block entity's custom\n");
        b.append("/// name; \"*\", every component; else component types).\n");
        b.append("pub const DROPS: &[(&str, &str, &str, &str)] = &[\n");
        for (Drops.Drop d : drops) {
            b.append("    (").append(Machines.rust(d.block())).append(", ").append(Machines.rust(d.type())).append(", ").append(Machines.rust(d.item())).append(", ")
                    .append(Machines.rust(d.copies())).append("),\n");
        }
        b.append("];\n\n");
        b.append("/// The sprites of the blocks' atlas the mod's own screens may draw (its fluids'): each with the texture the package keeps for\n");
        b.append("/// it where screens find one, how many frames it has one under the other, and how many ticks each is shown.\n");
        b.append("pub const ATLAS: &[(&str, &str, u32, u32)] = &[\n");
        for (ScreenTextures.Sprite s : drawn.atlas()) {
            b.append("    (").append(Machines.rust(s.id())).append(", ").append(Machines.rust(s.texture())).append(", ").append(s.frames()).append(", ").append(s.time()).append("),\n");
        }
        b.append("];\n\n/// The mod's interface textures, by the name its code gives them, in their order: how wide and how high each is.\n");
        b.append("pub const TEXTURES: &[(&str, u32, u32)] = &[\n");
        drawn.sizes().forEach((texture, size) -> b.append("    (").append(Machines.rust(texture)).append(", ").append(size[0]).append(", ").append(size[1]).append("),\n"));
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

    /** In two parts: a constant of Java's is at most 65535 bytes. */
    private static final String LIB_TEMPLATE = String.join("", """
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
                AffectNeighborsAfterRemovalEvent, BiomeSearch, BlockDropsEvent, BlockEntityDrawContext, BlockEntityItemError,
                BlockEntityPart, BlockEntitySubmitEvent, BlockEntityTickEvent, BlockEntityTickReply, BlockEntityTicksEvent,
                BlockEntityUpdateTagEvent, EntityUuid, BlockEntityViewDistanceEvent, BlockPart, BlockState, BlockUpdateFlags,
                BlockClick, BuildCreativeModeTabContentsEvent, ClientHost, ClientTickPostEvent, ComponentTypesEvent, Compound,
                Direction, DrawContext, Flow, GameEventContext, GameRuleValue, Hooks, Host, HostBlockStates, HostSide,
                HostTransaction, Identifier, InteractionResult, ItemBarEvent, ItemKey, ItemPart, ItemStack, LevelDimension,
                LevelHost, LevelRef, LevelTickPostEvent, LevelTickPreEvent, LevelTicksHost, MenuButtonEvent, MenuClosedEvent, MenuContainer,
                MenuPart, MenuSlotRulesEvent, ModContainer, ModelBakingCompletedEvent, ModelPart, ModelRef, NeighborChangedEvent,
                NeighborNotifyEvent, NeighbourUpdate, OnBlockExplodedEvent, OnBlockPlacedByEvent, OnChunkUnloadedEvent,
                OnDestroyedByPlayerEvent, PlayerRef, Registrar, RegistrationContext, RenderFramePreEvent, Screen,
                ScreenCharTypedPreEvent, ScreenClosingEvent, ScreenDrawEvent, ScreenEvent, ScreenKeyPressedPreEvent,
                ScreenMouseButtonPressedPreEvent, ScreenMouseButtonReleasedPreEvent, ScreenMouseDraggedPreEvent,
                ScreenMouseScrolledPreEvent, ScreenRenderForegroundEvent, ScreenTooltipEvent, ServerHost, ServerTickEvent,
                ServerTickPhase, SoundSource, StandaloneModelsEvent, StatType, Tag, TagsUpdateCause, TagsUpdatedEvent, TerrainMaterial,
                TerrainModelOptions, TerrainShade, TooltipEvent, UseWithoutItemEvent,
            };

            // The translation is private: what the hooks never reach is left out of the build.
            #[allow(dead_code)]
            mod java;
            #[allow(dead_code)]
            mod bridge;
            mod screens;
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
                        let transmitter = blocks.iter().any(|b| types::TRANSMITTERS.iter().any(|t| t.0 == *b));
                        if let Err(e) = registrar.block_entity_part(&key, Machine { block: ticker, transmitter }) {
                            eprintln!("[{MOD}] {id}: its part couldn't be attached: {e:?}");
                        }
                    }
                    for &(block, slots, menu) in types::CONTAINERS {
                        let key = registrar.block_key(block);
                        let container = ModContainer { slots, menu: Some(menu.to_string()), ..Default::default() };
                        registrar.block_container(&key, container);
                    }
                    for &(block, slots) in types::SLOTS {
                        let key = registrar.block_key(block);
                        registrar.block_container(&key, ModContainer { slots, ..Default::default() });
                    }
                    for &menu in types::MENU_TYPES {
                        registrar.menu_part(menu, Slots);
                    }
                    let mut dropped = DROPPED.lock().unwrap_or_else(|e| e.into_inner());
                    dropped.clear();
                    for &(_, _, item, _) in types::DROPS {
                        dropped.push((registrar.item_key(item), item));
                    }
                    drop(dropped);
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

                /// The pieces of the transmitters' models (types.rs, TRANSMITTERS), which no blockstate names: baked for their
                /// block entities to draw.
                fn standalone_models(&self, _: &RegistrationContext, event: &mut StandaloneModelsEvent<'_>) {
                    for model in transmitter_models() {
                        if !event.models.contains(&model) {
                            event.models.push(model);
                        }
                    }
                }

                /// A resource load's models are baked: the transmitters' pieces are looked up once, and the entity model layers
                /// some blocks are drawn as (types.rs, LAYERED) baked once, each kept until the next.
                fn model_baking_completed(&self, host: &mut dyn ClientHost, _: &mut ModelBakingCompletedEvent) {
                    let mut layers = LAYERS.lock().unwrap_or_else(|e| e.into_inner());
                    layers.clear();
                    for &(_, layer, _, _) in types::LAYERED {
                        if layers.contains_key(layer) {
                            continue;
                        }
                        match host.bake_layer(layer) {
                            Some(root) => {
                                layers.insert(layer.to_string(), root);
                            }
                            None => bridge::said(format!("{layer}: no such entity model layer, its blocks aren't drawn")),
                        }
                    }
                    drop(layers);
                    let mut models = PIECES.lock().unwrap_or_else(|e| e.into_inner());
                    models.clear();
                    for name in transmitter_models() {
                        match Identifier::try_from(name.clone()).map(|id| host.render_assets().model(&id)) {
                            Ok(Ok(model)) => {
                                models.insert(name, model);
                            }
                            Ok(Err(e)) => bridge::said(format!("{name}: a transmitter's piece can't be drawn: {e:?}")),
                            Err(e) => bridge::said(format!("{name}: a transmitter's piece can't be drawn: {e:?}")),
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

                /// Before a level of the server's ticks (NeoForge's LevelTickEvent.Pre): level_tick. A client's level: nothing,
                /// the mod's client side doesn't run here.
                fn level_tick_pre(&self, side: HostSide<'_>, event: &mut LevelTickPreEvent) {
                    if let HostSide::Server(host) = side {
                        level_tick(host, event.level, false);
                    }
                }

                /// After it (.Post).
                fn level_tick_post(&self, side: HostSide<'_>, event: &mut LevelTickPostEvent) {
                    if let HostSide::Server(host) = side {
                        level_tick(host, event.level, true);
                    }
                }

                /// The server's data packs were read, as the world opens (before its chunks and players) or on /reload: the
                /// mod's Java takes its recipes, its tags and what else it asks of them from here (bridge.rs, data_loaded;
                /// `data`), and its listeners run. No level answers yet. What a client gets of them later, in single player
                /// the same data, changes nothing here.
                fn tags_updated(&self, side: HostSide<'_>, event: &mut TagsUpdatedEvent) {
                    if let (HostSide::Server(host), TagsUpdateCause::ServerDataLoad { reload }) = (side, event.cause) {
                        let mut world = |question: &[u16]| answer(&mut *host, None, None, question, false);
                        bridge::data_loaded(reload, &mut world);
                    }
                }

                /// A block is about to tell its neighbours that it changed: where it is, kept for those of the mod's beside it
                /// (Machine's neighbor_changed).
                fn neighbor_notify(&self, _: &dyn LevelHost, event: &mut NeighborNotifyEvent) -> Flow {
                    let mut notified = NOTIFIED.lock().unwrap_or_else(|e| e.into_inner());
                    if notified.len() == 64 {
                        notified.pop_front();
                    }
                    notified.push_back((event.dimension, [event.pos.x, event.pos.y, event.pos.z]));
                    Flow::Continue
                }

                /// A tick of the client's, and a frame begun: what the mod's own screens move by (screens.rs).
                fn client_tick_post(&self, host: &mut dyn ClientHost, _: &mut ClientTickPostEvent) {
                    screens::ticked(host);
                }

                fn render_frame_pre(&self, _: &mut dyn ClientHost, event: &mut RenderFramePreEvent) {
                    screens::frame(event.partial_tick);
                }

                /// The slots of a machine's menu are drawn: what the mod's own screen has over them.
                fn screen_render_foreground(&self, host: &dyn ClientHost, event: &mut ScreenRenderForegroundEvent<'_>) {
                    screens::over(host, event.screen, &mut *event.draw);
                }

                /// The mouse and the keys over the mod's own screen: taken by it, or Horizon's.
                fn screen_mouse_button_pressed_pre(&self, host: &dyn ClientHost, event: &mut ScreenMouseButtonPressedPreEvent<'_>) -> Flow {
                    taken(screens::pressed(host, event.screen, event.button, event.modifiers))
                }

                fn screen_mouse_button_released_pre(&self, host: &dyn ClientHost, event: &mut ScreenMouseButtonReleasedPreEvent<'_>) -> Flow {
                    taken(screens::released(host, event.screen, event.button, event.modifiers))
                }

                fn screen_mouse_dragged_pre(&self, host: &dyn ClientHost, event: &mut ScreenMouseDraggedPreEvent<'_>) -> Flow {
                    taken(screens::dragged(host, event.screen, event.button, event.delta, event.modifiers))
                }

                fn screen_mouse_scrolled_pre(&self, host: &dyn ClientHost, event: &mut ScreenMouseScrolledPreEvent<'_>) -> Flow {
                    taken(screens::scrolled(host, event.screen, event.scroll, event.modifiers))
                }

                fn screen_key_pressed_pre(&self, host: &dyn ClientHost, event: &mut ScreenKeyPressedPreEvent<'_>) -> Flow {
                    taken(screens::key(host, event.screen, event.key, event.modifiers))
                }

                fn screen_char_typed_pre(&self, host: &dyn ClientHost, event: &mut ScreenCharTypedPreEvent<'_>) -> Flow {
                    taken(screens::typed(host, event.screen, event.c, event.modifiers))
                }

                /// The screen closes: the mod's own is told.
                fn screen_closing(&self, host: &dyn ClientHost, event: &mut ScreenClosingEvent<'_>) {
                    screens::closing(host, event.screen);
                }

                /// A player closed a machine's menu: the mod's is closed too, unless this one took its place (`OPENING`).
                fn menu_closed(&self, host: &mut dyn ServerHost, event: &mut MenuClosedEvent) {
                    if !OPENING.load(std::sync::atomic::Ordering::Relaxed) {
                        let dimension = ticked_in();
                        let level = dimension.and_then(|d| host.level(d));
                        bridge::menu_closed(event.uuid, &mut |question: &[u16]| answer(&mut *host, level, dimension, question, false));
                    }
                }

                /// A block's drops, before they are in the world: the item its loot table gives takes what the table copies of
                /// its block entity (types.rs, DROPS), as its Java gave it when a player or an explosion broke the block
                /// (`broken`), or gives it now for a break of the level's own (water, `/setblock ... destroy`), whose slots
                /// spill by themselves: none of them is in the item then.
                fn block_drops(&self, host: &dyn LevelHost, event: &mut BlockDropsEvent<'_>) -> Flow {
                    let Some(&(block, kind, item, copies)) = host.state_block(event.state).and_then(|b| types::DROPS.iter().find(|d| d.0 == b)) else {
                        return Flow::Continue;
                    };
                    let pos = [event.pos.x, event.pos.y, event.pos.z];
                    let mut taken = bridge::packed(pos);
                    if let (None, Some(entity)) = (&taken, event.block_entity) {
                        let nbt = own_data(host.block_entity_data(entity));
                        bridge::broken(block, kind, pos, &nbt, None, item, copies, &mut |question| read(host, question));
                        taken = bridge::packed(pos);
                    }
                    let Some(taken) = taken else {
                        return Flow::Continue;
                    };
                    let dropped = DROPPED.lock().unwrap_or_else(|e| e.into_inner());
                    for drop in event.drops.iter_mut() {
                        let key = drop.stack.item();
                        if dropped.iter().any(|d| d.0 == key && d.1 == item) {
                            if let Err(e) = drop.stack.apply_components(&taken) {
                                bridge::said(format!("{block} at {pos:?}: its item can't take what its block entity gives it: {e:?}"));
                            }
                        }
                    }
                    Flow::Continue
                }
            }

            /// The items that take something of their broken block's block entity (types.rs, DROPS), as Horizon knows them.
            static DROPPED: std::sync::Mutex<Vec<(ItemKey, &'static str)>> = std::sync::Mutex::new(Vec::new());

            /// The places of the last blocks that told their neighbours they changed, the latest at the end: a neighbour hears
            /// which block changed, not where it is.
            static NOTIFIED: std::sync::Mutex<std::collections::VecDeque<(LevelDimension, [i32; 3])>> = std::sync::Mutex::new(std::collections::VecDeque::new());

            /// A block entity's saved data without Horizon's own copy of its slots, which isn't the mod's.
            fn own_data(data: Option<Compound>) -> Compound {
                data.unwrap_or_default().into_iter().filter(|(key, _)| String::from_utf16_lossy(&key.0) != "items").collect()
            }

            /// What the mod's Java asks of the world while the level is written (a block's drops), when it can only be read:
            /// "block x y z", "isloaded x y z" and "height", as `answer` gives them, and "outputsignal x y z", which tells
            /// nothing ("false"): the block is gone, and its removal tells its neighbours. None for the rest.
            fn read(host: &dyn LevelHost, question: &[u16]) -> Option<Vec<u16>> {
                let question = String::from_utf16_lossy(question);
                let words: Vec<&str> = question.split(' ').collect();
                let answer = match words.as_slice() {
                    ["block", x, y, z] => host.state_string(host.block_state([x.parse().ok()?, y.parse().ok()?, z.parse().ok()?])?)?,
                    ["isloaded", x, y, z] => host.is_loaded([x.parse().ok()?, y.parse().ok()?, z.parse().ok()?]).to_string(),
                    ["height"] => format!("{} {}", host.min_y(), host.height()),
                    ["outputsignal", ..] => "false".to_string(),
                    _ => return None,
                };
                Some(answer.encode_utf16().collect())
            }

            /// A block of the mod's is about to be broken by a player or an explosion, its block entity still there: when its
            /// loot table copies something of it, its Java gives that for the drop (bridge.rs, broken; Hooks::block_drops),
            /// and the slots whose items the drop holds are emptied, or Horizon would spill them besides. The others (what
            /// its Java can't read, or the table doesn't copy) stay and spill. `drops` false: nothing drops (a player in
            /// creative, a tool the block refuses), and what the block holds goes with it, as in NeoForge.
            fn broken(host: &mut dyn ServerHost, pos: [i32; 3], state: BlockState, drops: bool) {
                let Some(text) = host.block_state_string(state) else {
                    return;
                };
                let name = text.split('[').next().unwrap_or(&text);
                let Some(&(block, kind, item, copies)) = types::DROPS.iter().find(|d| d.0 == name) else {
                    return;
                };
                let dimension = host.dimension();
                let level = host.level(dimension);
                let Some(entity) = level.and_then(|level| host.block_entity(level, pos)) else {
                    return;
                };
                let bare = || types::SLOTS.iter().find(|s| s.0 == block).map(|s| s.1);
                let slots = types::CONTAINERS.iter().find(|c| c.0 == block).map(|c| c.1).or_else(bare).unwrap_or(0) as u32;
                let items: Vec<Option<Compound>> = (0..slots).map(|i| entity.item_slot(&*host, i).ok().flatten().and_then(|s| s.to_nbt(&*host))).collect();
                let nbt = own_data(entity.data(&*host));
                let held = {
                    let mut world = |question: &[u16]| answer(&mut *host, level, Some(dimension), question, false);
                    bridge::broken(block, kind, pos, &nbt, Some(items), item, copies, &mut world)
                };
                let Some(held) = held else {
                    return;
                };
                let emptied: Vec<u32> = if drops { held.into_iter().map(|i| i as u32).collect() } else { (0..slots).collect() };
                let done = host.transaction(|host, tx| {
                    for &i in &emptied {
                        entity.set_item_slot(host, tx, i, None)?;
                    }
                    Ok::<(), BlockEntityItemError>(())
                });
                if let Err(e) = done {
                    bridge::said(format!("{block} at {pos:?} was broken: its slots couldn't be emptied into its item: {e:?}"));
                }
            }

            /// A level of the server's ticks: the mod's listeners on the game's bus run (bridge.rs, level_tick), what they ask
            /// answered from it; a block's property isn't set (the host's own level, which `set` writes, may be another).
            fn level_tick(host: &mut dyn ServerHost, level: LevelRef, post: bool) {
                let dimension = level.dimension().id(&*host);
                let mut world = |question: &[u16]| answer(&mut *host, Some(level), dimension.as_deref(), question, false);
                bridge::level_tick(post, &mut world);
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
            /// while a block entity of the level ticks (`ticking`: the host's own level is its level then); "setblock x y z
            /// state flags", that state set there (Level.setBlock, LevelRef::set_block), "removeblock x y z moving", the
            /// block there gone, its fluid left (Level.removeBlock), and "destroyblock x y z drop", it broken, with its drops
            /// or without (Level.destroyBlock), each "true" when the world changed; "neighbours x y z block", the blocks
            /// around told that this block changed there (Level.updateNeighborsAt), but for the one beside a face when one
            /// is named after it (updateNeighborsAtExceptFromFacing); "powered x y z", whether a block around powers the one
            /// there (SignalGetter.hasNeighborSignal), and "signal x y z", the strongest power that reaches it
            /// (getBestNeighborSignal); "gameevent id x y z", what sculk hears, of no entity's,
            /// with the state it is about when one is named after it (Level.gameEvent; "false" for one the game hasn't, a
            /// mod's); "gamerule name", a rule's value; "loaded x z",
            /// whether the chunk at those chunk coordinates is loaded; "isloaded x y z", whether a block's position is
            /// (Level.isLoaded); "bounds x y z", whether it is within the world's bounds (Level.isInWorldBounds);
            /// "height", this level's lowest y and height; "dimension", this level's key; "time", its game time;
            /// "outputsignal x y z", the comparators beside it told its output changed (Level.updateNeighbourForOutputSignal,
            /// as Horizon's own update_neighbors does it); "checklight x y z", the block light there checked again at the
            /// level's next light update (LevelLightEngine.checkBlock: LevelRef::check_light, which asks a dynamic-light block
            /// its emission again; "false" off the level being ticked or where it isn't loaded); "blockentity id", whether that block has a block entity
            /// (BlockState.hasBlockEntity for a block of the game's: Horizon's has_block_entity, for the block's first
            /// state); "biome x y z", the biome there (LevelRef::biome_at: the id LevelReader.getBiome selects with the
            /// level's biome zoom, or where that column isn't loaded the one its generator gives there; "-" for none); "climate id", that biome's climate
            /// (LevelRef::biome_properties: its base temperature's and downfall's float bits, as ints, whether it has
            /// precipitation, whether its temperature modifier is frozen; "-" for a biome the level doesn't know);
            /// "dimensiontype", the level's dimension type (LevelRef::dimension_type: its id, whether its time is fixed,
            /// whether it has a sky light and a ceiling, its coordinate scale's bits, whether respawn anchors work, its lowest
            /// y, height and logical height, its ambient light's bits); "skydarken", how much its sky light is lowered
            /// (get_sky_darken); "daytime", its day time (day_time); "weather", its rain's and thunder's bits (weather), then
            /// whether it rains and thunders (is_raining, is_thundering); "cansee x y z", whether the sky light there is
            /// full (can_see_sky; "-" where there is none to read). And of the server, wherever it is asked: "hastime",
            /// whether its tick still has time (ConfigHost::server_has_time, which Horizon gives as
            /// ServerTickEvent.hasTime's); "viewdistance", its view distance in chunks
            /// (ConfigServerHost::server_view_distance: PlayerList.getViewDistance's); a line for one player ("tell"); and of its
            /// data (`data`).
            fn answer(host: &mut dyn ServerHost, level: Option<LevelRef>, dimension: Option<&str>, question: &[u16], ticking: bool) -> Option<Vec<u16>> {
                let question = String::from_utf16_lossy(question);
                if let Some(about) = question.strip_prefix("tell ") {
                    return Some(tell(host, about)?.to_string().encode_utf16().collect());
                }
                let words: Vec<&str> = question.split(' ').collect();
                let answer = match words.as_slice() {
                    ["hastime"] => host.server_has_time().to_string(),
                    ["viewdistance"] => host.server_view_distance()?.to_string(),
                    ["stat", uuid, kind, id, amount] => {
                        let kind = match *kind {
                            "mined" => StatType::Mined,
                            "crafted" => StatType::Crafted,
                            "used" => StatType::Used,
                            "broken" => StatType::Broken,
                            "picked_up" => StatType::PickedUp,
                            "dropped" => StatType::Dropped,
                            "custom" => StatType::Custom,
                            _ => return None,
                        };
                        let player = host.player(u128::from_str_radix(&uuid.replace('-', ""), 16).ok()?)?;
                        player.award_stat(&mut *host, kind, id, amount.parse().ok()?).to_string()
                    }
                    ["tag" | "registered" | "recipes" | "items" | "item" | "states" | "stateinfo" | "food", ..] => data(&*host, &words)?,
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
                            ["setblock", x, y, z, state, flags] => {
                                let state = host.block_state_id(state)?;
                                let flags = update_flags(flags.parse().ok()?)?;
                                level.set_block(&mut *host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?], state, flags).ok()?.to_string()
                            }
                            ["removeblock", x, y, z, moving] => {
                                level.remove_block(&mut *host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?], *moving == "true").to_string()
                            }
                            ["destroyblock", x, y, z, drop] => level
                                .destroy_block(&mut *host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?], *drop == "true", None, false)
                                .ok()?
                                .is_some()
                                .to_string(),
                            ["neighbours", x, y, z, block, except @ ..] => {
                                let source = host.block_state_default(host.block_key(block)?)?;
                                let told = match except {
                                    [] => NeighbourUpdate::Neighbours,
                                    [face] => NeighbourUpdate::NeighboursExcept(direction(face)?),
                                    _ => return None,
                                };
                                level.update_neighbors(&mut *host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?], source, told).ok()?.to_string()
                            }
                            ["powered", x, y, z] => level.has_neighbor_signal(&*host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?]).to_string(),
                            ["conductor", x, y, z] => level.is_redstone_conductor(&*host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?])?.to_string(),
                            ["signal", x, y, z] => level.best_neighbor_signal(&*host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?])?.to_string(),
                            ["gameevent", id, x, y, z, about @ ..] => {
                                let (about, by) = match about {
                                    [about @ .., "by", uuid] => (about, Some(uuid)),
                                    about => (about, None),
                                };
                                let affected_state = match about {
                                    [] => None,
                                    [state] => Some(host.block_state_id(state)?),
                                    _ => return None,
                                };
                                let source_entity = by.and_then(|uuid| host.entity_by_uuid(EntityUuid(u128::from_str_radix(&uuid.replace('-', ""), 16).ok()?)));
                                let context = GameEventContext { source_entity, affected_state };
                                level.game_event(&mut *host, id, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?], context).to_string()
                            }
                            ["sound", id, source, x, y, z, volume, pitch] => {
                                let source = match *source {
                                    "master" => SoundSource::Master,
                                    "music" => SoundSource::Music,
                                    "record" => SoundSource::Records,
                                    "weather" => SoundSource::Weather,
                                    "block" => SoundSource::Blocks,
                                    "hostile" => SoundSource::Hostile,
                                    "neutral" => SoundSource::Neutral,
                                    "player" => SoundSource::Players,
                                    "ambient" => SoundSource::Ambient,
                                    "voice" => SoundSource::Voice,
                                    _ => return None,
                                };
                                let at = [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?];
                                level.play_sound(&mut *host, id, at, source, volume.parse().ok()?, pitch.parse().ok()?).to_string()
                            }
                            ["gamerule", name] => match level.game_rule(&*host, name).ok()?? {
                                GameRuleValue::Bool(on) => on.to_string(),
                                GameRuleValue::Int(n) => n.to_string(),
                                _ => return None,
                            },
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
                            ["checklight", x, y, z] => level.check_light(&mut *host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?]).to_string(),
                            ["blockentity", id] => {
                                let states = host.block_states();
                                let state = states.states_of(host.block_key(id)?)?.first();
                                states.has_block_entity(state)?.to_string()
                            }
                            ["dimension"] => dimension?.to_string(),
                            ["time"] => level.game_time(&*host)?.to_string(),
                            ["biome", x, y, z] => {
                                let pos = [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?];
                                level.biome_at(&*host, pos).or_else(|| generated_biome(&*host, level, pos)).unwrap_or_else(|| "-".to_string())
                            }
                            ["climate", id] => match level.biome_properties(&*host, id) {
                                Some(climate) => format!(
                                    "{} {} {} {}",
                                    climate.temperature.to_bits() as i32,
                                    climate.downfall.to_bits() as i32,
                                    climate.has_precipitation,
                                    climate.frozen
                                ),
                                None => "-".to_string(),
                            },
                            ["dimensiontype"] => {
                                let kind = level.dimension_type(&*host)?;
                                format!(
                                    "{} {} {} {} {} {} {} {} {} {}",
                                    kind.id,
                                    kind.has_fixed_time,
                                    kind.has_skylight,
                                    kind.has_ceiling,
                                    kind.coordinate_scale.to_bits() as i64,
                                    kind.respawn_anchor_works,
                                    kind.min_y,
                                    kind.height,
                                    kind.logical_height,
                                    kind.ambient_light.to_bits() as i32
                                )
                            }
                            ["skydarken"] => level.get_sky_darken(&*host)?.to_string(),
                            ["daytime"] => level.day_time(&*host)?.to_string(),
                            ["weather"] => {
                                let (rain, thunder) = level.weather(&*host)?;
                                format!("{} {} {} {}", rain.to_bits() as i32, thunder.to_bits() as i32, level.is_raining(&*host)?, level.is_thundering(&*host)?)
                            }
                            ["cansee", x, y, z] => match level.can_see_sky(&*host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?]) {
                                Some(sees) => sees.to_string(),
                                None => "-".to_string(),
                            },
                            _ => return None,
                        }
                    }
                };
                Some(answer.encode_utf16().collect())
            }

            /// The biome of a place whose column isn't loaded: the level's generator's, as the game asks it there
            /// (LevelReader.getNoiseBiome; without the zoom's choice between two cells). Horizon gives it to a search of no
            /// radius (ServerLevel.findClosestBiome3d) among the biomes of the game's three dimensions.
            fn generated_biome(host: &dyn Host, level: LevelRef, pos: [i32; 3]) -> Option<String> {
                let here = BiomeSearch::new(pos, 0, 1, 4096);
                ["#minecraft:is_overworld", "#minecraft:is_nether", "#minecraft:is_end"].iter().find_map(|tag| level.find_closest_biome(host, tag, here)).map(|found| found.biome)
            }

            /// Level.setBlock's flags (Block.UPDATE_*, their values in 1.21.1's API) as Horizon names them. 8, to draw at once,
            /// is a client's and changes nothing on a server. None for one it doesn't name.
            fn update_flags(bits: i32) -> Option<BlockUpdateFlags> {
                let named = [
                    (1, BlockUpdateFlags::NEIGHBORS),
                    (2, BlockUpdateFlags::CLIENTS),
                    (4, BlockUpdateFlags::INVISIBLE),
                    (8, BlockUpdateFlags::NONE),
                    (16, BlockUpdateFlags::KNOWN_SHAPE),
                    (32, BlockUpdateFlags::SUPPRESS_DROPS),
                    (64, BlockUpdateFlags::MOVE_BY_PISTON),
                ];
                if bits & !127 != 0 {
                    return None;
                }
                Some(named.iter().filter(|(bit, _)| bits & bit != 0).fold(BlockUpdateFlags::NONE, |all, &(_, flag)| all | flag))
            }

            /// A direction by its name in the game.
            fn direction(name: &str) -> Option<Direction> {
                Some(match name {
                    "down" => Direction::Down,
                    "up" => Direction::Up,
                    "north" => Direction::North,
                    "south" => Direction::South,
                    "west" => Direction::West,
                    "east" => Direction::East,
                    _ => return None,
                })
            }

            /// What the mod's Java asks of the game's data (HorizonWorld), on either side and wherever it runs: "tag registry id",
            /// the ids that tag of the items, blocks or fluids holds, in its order; "registered registry id", whether that
            /// registry of the game's holds an entry of that id; "recipes type", the recipes in force of that type
            /// (RecipesHost::recipes_of_type, which data packs change), each its id then its file's JSON, a line each; "items",
            /// the ids of every item; "item id types", an item (`item`); "states id", a block's properties, each its name and
            /// its values ("name=value|value,..."), then its default state; "stateinfo state", whether a state can be
            /// replaced, how hard it is to break (its bits) and the light it gives (BlockStates); "food id", what an item is as
            /// food (`food`). Ids with commas between.
            /// None for what it can't tell: a tag before there are any, an item there isn't.
            fn data(host: &dyn Host, words: &[&str]) -> Option<String> {
                let ids = match words {
                    ["tag", registry, id] => {
                        let tags = host.tags();
                        let key = tags.key(&Identifier::try_from(id.to_string()).ok()?)?;
                        match *registry {
                            "item" => tags.items(key)?.into_iter().map(|k| k.id(host)).collect(),
                            "block" => tags.blocks(key)?.into_iter().map(|k| k.id(host)).collect(),
                            "fluid" => tags.fluids(key)?.into_iter().map(|k| k.id(host)).collect(),
                            _ => return None,
                        }
                    }
                    ["registered", registry, id] => return Some(host.registry_entry(&format!("minecraft:{registry}"), id).is_some().to_string()),
                    ["recipes", kind] => {
                        let mut text = String::new();
                        for recipe in host.recipes_of_type(kind).iter() {
                            text.push_str(&format!("{}\\n{}\\n", recipe.id, recipe.json));
                        }
                        return Some(text);
                    }
                    ["items"] => host.item_keys().into_iter().map(|k| k.id(host)).collect(),
                    ["item", id, types] => return item(host, id, types),
                    ["states", id] => {
                        let key = host.block_key(id)?;
                        let properties: Vec<String> = host.block_states().definition(key)?.iter().map(|p| format!("{}={}", p.name, p.values.join("|"))).collect();
                        return Some(format!("{};{}", properties.join(","), host.block_state_string(host.block_state_default(key)?)?));
                    }
                    ["food", id] => return food(host, id),
                    ["stateinfo", state] => {
                        let (states, state) = (host.block_states(), host.block_state_id(state)?);
                        return Some(format!("{} {} {}", states.replaceable(state)?, states.destroy_speed(state)?.to_bits() as i32, states.light_emission(state)?));
                    }
                    _ => return None,
                };
                let ids: Vec<String> = ids;
                Some(ids.join(","))
            }

            /// An item of the game's, for the mod's Java to know it as `dump` read the ones it was given (horizon-ids.txt's
            /// form, HorizonRegistries.given): the id of the block it places ("-" for none), how many ticks it burns in a
            /// furnace (0 for no fuel), and its default components among `types` (the component types the Java knows, commas
            /// between): the plain ones with their value, a name that isn't the item's own ("name:" and its key), "other" when
            /// it has any the Java doesn't model. Two are read from Minecraft 26.3's form of them: what resists fire was
            /// fire_resistant, and an item's name wasn't a component. All 1332 of 1.21.1's items that 26.3 still has give the
            /// components 1.21.1 gives them so, but for those the game changed since (2026-12-22).
            fn item(host: &dyn Host, id: &str, types: &str) -> Option<String> {
                let key = host.item_key(&Identifier::try_from(id.to_string()).ok()?)?;
                let block = host.item_block(key).map_or_else(|| "-".to_string(), |b| b.id(host));
                let burns = host.item_burn_time(key).unwrap_or(0);
                let mut parts: Vec<String> = Vec::new();
                let mut other = false;
                for name in types.split(',').filter(|t| !t.is_empty()) {
                    let Some(value) = host.item_default_component(key, name) else {
                        continue;
                    };
                    let short = name.strip_prefix("minecraft:").unwrap_or(name);
                    match (short, &value) {
                        ("max_stack_size" | "max_damage" | "damage" | "repair_cost", Tag::Int(n)) => parts.push(format!("{short}:{n}")),
                        ("rarity", Tag::String(rarity)) => parts.push(format!("rarity:{}", String::from_utf16_lossy(&rarity.0))),
                        ("lore" | "attribute_modifiers", Tag::List(none)) if none.is_empty() => parts.push(format!("{short}:empty")),
                        ("enchantments", Tag::Compound(none)) if none.is_empty() => parts.push(format!("{short}:empty")),
                        ("item_name", Tag::Compound(text)) if text.len() == 1 => match value.get("translate") {
                            Some(Tag::String(translate)) => {
                                let translate = String::from_utf16_lossy(&translate.0);
                                if translate != format!("item.{}", id.replace([':', '/'], ".")) {
                                    parts.push(format!("name:{translate}"));
                                }
                            }
                            _ => other = true,
                        },
                        _ => other = true,
                    }
                }
                if let Some(resists) = host.item_default_component(key, "minecraft:damage_resistant") {
                    match resists.get("types") {
                        Some(Tag::String(types)) if String::from_utf16_lossy(&types.0) == "#minecraft:is_fire" => parts.push("fire_resistant".to_string()),
                        _ => other = true,
                    }
                }
                if other {
                    parts.push("other".to_string());
                }
                Some(format!("{block} {burns} {}", parts.join(",")))
            }

            /// What an item of the game's is as food, "-" when it is none: its nutrition, its saturation, whether it can always
            /// be eaten, how many seconds it takes, what is left of it ("count*id", "-" for nothing) and how many effects it
            /// has; numbers that aren't whole as their bits. Minecraft 26.3 keeps in three components (food, consumable,
            /// use_remainder) what 1.21.1 kept in one.
            fn food(host: &dyn Host, id: &str) -> Option<String> {
                let key = host.item_key(&Identifier::try_from(id.to_string()).ok()?)?;
                let Some(food) = host.item_default_component(key, "minecraft:food") else {
                    return Some("-".to_string());
                };
                let number = |tag: Option<&Tag>, without: f64| match tag {
                    None => Some(without),
                    Some(Tag::Int(n)) => Some(f64::from(*n)),
                    Some(Tag::Double(bits)) => Some(f64::from_bits(*bits)),
                    Some(_) => None,
                };
                let (nutrition, saturation) = (number(food.get("nutrition"), 0.0)? as i32, number(food.get("saturation"), 0.0)? as f32);
                let always = matches!(food.get("can_always_eat"), Some(Tag::Byte(1)));
                let consumed = host.item_default_component(key, "minecraft:consumable");
                let seconds = number(consumed.as_ref().and_then(|c| c.get("consume_seconds")), 1.6)? as f32;
                let mut effects = 0;
                if let Some(Tag::List(then)) = consumed.as_ref().and_then(|c| c.get("on_consume_effects")) {
                    for one in then {
                        if let Some(Tag::List(given)) = one.get("effects") {
                            effects += given.len();
                        }
                    }
                }
                let left = match host.item_default_component(key, "minecraft:use_remainder") {
                    None => "-".to_string(),
                    Some(left) if left.get("components").is_none() => match left.get("id") {
                        Some(Tag::String(id)) => format!("{}*{}", number(left.get("count"), 1.0)? as i32, String::from_utf16_lossy(&id.0)),
                        _ => return None,
                    },
                    Some(_) => return None,
                };
                Some(format!("{nutrition} {} {always} {} {left} {effects}", saturation.to_bits() as i32, seconds.to_bits() as i32))
            }

            """, """
            /// What the mod's Java asks where no level answers, of the game's data (`data`).
            fn asked(host: &dyn Host, question: &[u16]) -> Option<Vec<u16>> {
                let question = String::from_utf16_lossy(question);
                let words: Vec<&str> = question.split(' ').collect();
                Some(data(host, &words)?.encode_utf16().collect())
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
                /// cube's energy) before its first tick, then its block is told who placed it, as the game's BlockItem.place
                /// does once the block is set (applyComponentsFromItemStack, setChanged, Block.setPlacedBy; the bridge, at its
                /// next tick).
                fn on_block_placed_by(&self, host: &mut dyn ServerHost, event: &mut OnBlockPlacedByEvent<'_>) {
                    if !self.placed {
                        return;
                    }
                    match event.stack.to_nbt(&*host) {
                        Some(stack) => {
                            let player = event.placer.map(|p| (p.uuid(), p.name(&*host).unwrap_or_default()));
                            bridge::placed(event.pos, stack, player);
                        }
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
                    if let Some(bar) = BARS.get(format!("{stack:?}"), || bridge::item_bar(&stack, &mut texts(host))) {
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
            /// language ("=" and the text, or "-" when that language has none); and the game's data (`data`).
            fn texts(host: &dyn ClientHost) -> impl FnMut(&[u16]) -> Option<Vec<u16>> + '_ {
                move |question: &[u16]| {
                    let text = String::from_utf16_lossy(question);
                    let Some(key) = text.strip_prefix("text ") else {
                        return asked(host, question);
                    };
                    let answer = match host.translate(key) {
                        Some(text) => format!("={text}"),
                        None => "-".to_string(),
                    };
                    Some(answer.encode_utf16().collect())
                }
            }

            /// A hook's answer: taken from Horizon, or not.
            fn taken(taken: bool) -> Flow {
                if taken { Flow::Cancel } else { Flow::Continue }
            }

            /// Whether a menu of the mod's is being opened: the one it takes the place of closes then.
            static OPENING: std::sync::atomic::AtomicBool = std::sync::atomic::AtomicBool::new(false);

            /// A player uses a machine's block: what the mod's Java does with it (bridge.rs, used): whether it took the use, whether
            /// it opened a menu, whether it has a screen of its own for it.
            fn used(host: &mut dyn ServerHost, level: LevelRef, player: PlayerRef, click: &BlockClick<'_>) -> Option<(bool, bool, Option<[i32; 2]>)> {
                let name = player.name(&*host)?;
                let crouches = player.is_secondary_use_active(&*host) == Some(true);
                let creative = player.is_creative(&*host) == Some(true);
                let spectator = player.is_spectator(&*host) == Some(true);
                let flags = i32::from(crouches) | i32::from(creative) << 1 | i32::from(spectator) << 2;
                let selected = player.selected_slot(&*host).unwrap_or(0) as u32;
                let held = player.inventory_slots(&*host).unwrap_or_default();
                let hand = |slot: u32| held.iter().find(|s| s.0 == slot).and_then(|s| s.1.to_nbt(&*host)).unwrap_or_default();
                let (main, off) = (hand(selected), hand(40));
                let face = [[0, -1, 0], [0, 1, 0], [0, 0, -1], [0, 0, 1], [-1, 0, 0], [1, 0, 0]].iter().position(|f| *f == click.hit.face).unwrap_or(1);
                let dimension = host.dimension();
                let mut world = |question: &[u16]| answer(&mut *host, Some(level), Some(dimension), question, true);
                bridge::used(click.pos, (player.uuid(), name), flags, main, off, click.hit.point, face as i32, &mut world)
            }

            /// A line the mod's Java says to one player ("tell uuid bar|chat json"): over their hotbar, or in their chat.
            fn tell(host: &mut dyn ServerHost, about: &str) -> Option<bool> {
                let (uuid, rest) = about.split_once(' ')?;
                let (place, json) = rest.split_once(' ')?;
                let text = host.text_from_json(json).ok()??;
                let player = host.player(u128::from_str_radix(&uuid.replace('-', ""), 16).ok()?)?;
                if place == "bar" { player.action_bar(host, text).ok() } else { player.tell(host, text).ok() }
            }

            /// A block entity type's Part: the block the mod's Java makes it with, when it ticks on the server, and whether its
            /// blocks are transmitters (types.rs, TRANSMITTERS), drawn by it.
            struct Machine {
                block: Option<&'static str>,
                transmitter: bool,
            }

            #[mod_api::horizon_part]
            impl BlockPart for Machine {
                /// Using the block does what the mod's own code does (bridge.rs, used: Mekanism's BlockTile.useWithoutItem and
                /// TileEntityMekanism.openGui: whether the player crouches, whether its security lets them in), and Horizon opens
                /// its menu when that opened the mod's. When the mod's Java can't say, the menu opens unless the player crouches
                /// (PASS). The blocks whose container names a menu type (types.rs) alone: Horizon's world opens a menu itself
                /// only for the game's container blocks.
                fn use_without_item(&self, host: &mut dyn ServerHost, event: &mut UseWithoutItemEvent<'_>) -> Option<InteractionResult> {
                    let state = host.block_state_string(event.state)?;
                    let block = state.split('[').next()?.to_string();
                    if !types::CONTAINERS.iter().any(|c| c.0 == block) {
                        return None;
                    }
                    let (pos, uuid) = (event.click.pos, event.click.player);
                    let player = host.player(uuid)?;
                    let level = host.level(host.dimension())?;
                    let answered = used(&mut *host, level, player, event.click);
                    match answered {
                        Some((true, false, _)) => return Some(InteractionResult::Consume),
                        Some((false, false, _)) => return Some(InteractionResult::Pass),
                        None if player.is_secondary_use_active(&*host) == Some(true) => return Some(InteractionResult::Pass),
                        _ => {}
                    }
                    screens::opens(&block, answered.and_then(|a| a.2));
                    let entity = host.block_entity(level, pos)?;
                    OPENING.store(true, std::sync::atomic::Ordering::Relaxed);
                    let opened = player.open_menu(&mut *host, entity);
                    OPENING.store(false, std::sync::atomic::Ordering::Relaxed);
                    match opened {
                        Ok(true) => Some(InteractionResult::Consume),
                        other => {
                            bridge::said(format!("{} at {:?}: its menu couldn't be opened: {:?}", block, pos, other));
                            let dimension = host.dimension();
                            bridge::menu_closed(uuid, &mut |question: &[u16]| answer(&mut *host, Some(level), Some(dimension), question, true));
                            None
                        }
                    }
                }

                /// A player breaks the block: what its item takes of its block entity is asked while that is there (`broken`);
                /// Horizon removes the block.
                fn on_destroyed_by_player(&self, host: &mut dyn ServerHost, event: &mut OnDestroyedByPlayerEvent<'_>) -> Option<bool> {
                    broken(host, event.pos, event.state, event.will_harvest);
                    None
                }

                /// An explosion does.
                fn on_block_exploded(&self, host: &mut dyn ServerHost, event: &mut OnBlockExplodedEvent<'_>) {
                    broken(host, [event.pos.x, event.pos.y, event.pos.z], event.state, true);
                }

                /// The block was removed from the world (broken, replaced, pushed): the bridge tells its block and the mod's
                /// block entity there at the Java's next turn, as the game tells them (bridge.rs, removed).
                fn affect_neighbors_after_removal(&self, _: &dyn LevelHost, event: &mut AffectNeighborsAfterRemovalEvent<'_>) {
                    bridge::removed([event.pos.x, event.pos.y, event.pos.z], event.moved);
                }

                /// A block beside it changed, and says so to its neighbours (Block.neighborChanged: its redstone, a cable's
                /// connections, a multiblock's shape): its Java is told at its next turn (bridge.rs, beside). Horizon names the
                /// block that changed, not where it is: it is the last one beside this one that told its neighbours (NOTIFIED).
                fn neighbor_changed(&self, host: &mut dyn LevelTicksHost, event: &mut NeighborChangedEvent) {
                    let pos = [event.pos.x, event.pos.y, event.pos.z];
                    let Some(block) = host.block_state_default(event.changed).and_then(|s| host.state_block(s).map(str::to_string)) else {
                        return;
                    };
                    let from = {
                        let notified = NOTIFIED.lock().unwrap_or_else(|e| e.into_inner());
                        let near = |p: &[i32; 3]| p.iter().zip(pos).map(|(a, b)| (a - b).abs()).sum::<i32>() == 1;
                        notified.iter().rev().find(|(dimension, p)| *dimension == event.dimension && near(p)).map(|n| n.1)
                    };
                    match from {
                        Some(from) => bridge::beside(pos, block, from, event.moved),
                        None => bridge::said(format!("a {block} changed beside a block of the mod's, which isn't told: where it is isn't known")),
                    }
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

                /// The mod's own screen clicked a slot of its menu that Horizon's has none of (a window's: an upgrade's): the mod's menu
                /// does it (bridge.rs, menu_clicked): what is on the cursor then, and what goes to the player's inventory.
                fn menu_button(&self, host: &mut dyn ServerHost, event: &mut MenuButtonEvent<'_>) {
                    let (uuid, number) = (event.context.player, event.context.id);
                    let carried = event.carried.as_ref().and_then(|stack| stack.to_nbt(&*host)).unwrap_or_default();
                    let Some(player) = host.player(uuid) else {
                        return;
                    };
                    let (level, dimension) = (player.level(&*host), host.dimension());
                    let done = bridge::menu_clicked(uuid, number, carried, &mut |question: &[u16]| answer(&mut *host, level, Some(dimension), question, true));
                    let Some((on_cursor, given)) = done else {
                        return;
                    };
                    *event.carried = if on_cursor.is_empty() { None } else { ItemStack::from_nbt(&*host, &on_cursor) };
                    for stack in given {
                        let given = ItemStack::from_nbt(&*host, &stack).map(|stack| player.give_stack(&mut *host, stack));
                        if !matches!(given, Some(Ok(()))) {
                            bridge::said(format!("a stack moved out of a slot couldn't be given to its player: {given:?}"));
                        }
                    }
                }

                /// Its chunk unloads on the server: the bridge tells the mod's block entity at the Java's next turn (bridge.rs,
                /// unloaded), and it is made again from its saved compound once the chunk is back.
                fn on_chunk_unloaded(&self, side: HostSide<'_>, event: &mut OnChunkUnloadedEvent<'_>) {
                    if let HostSide::Server(_) = side {
                        bridge::unloaded(event.pos);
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
                    let look = self.transmitter.then(|| transmitter_look(&event.entity.nbt));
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
                    // A transmitter whose connections changed is sent to the clients again, as Mekanism sends its update
                    // packet then: they draw it from them.
                    if look.is_some_and(|look| look != transmitter_look(&event.entity.nbt)) {
                        host.block_entity_sync(event.pos);
                    }
                    if !changed {
                        *event.reply = BlockEntityTickReply::Unchanged;
                    }
                }

                /// What clients get of a transmitter's block entity: what its look depends on (transmitter_look). Nothing of
                /// the others: the package draws nothing else from their data.
                fn block_entity_update_tag(&self, event: &mut BlockEntityUpdateTagEvent<'_>) -> Option<Compound> {
                    if !self.transmitter {
                        return None;
                    }
                    let look = transmitter_look(&event.entity.nbt);
                    if look.is_empty() { None } else { Some(look) }
                }

                /// A transmitter is drawn as its block entity's connections give it (draw_transmitter), from what the server
                /// sent; a block drawn as an entity model layer as its renderer draws it (draw_layered), turned by its
                /// `facing`; the other blocks draw nothing here, once.
                fn block_entity_submit(&self, host: &dyn ClientHost, event: &mut BlockEntitySubmitEvent<'_>) {
                    if let Some(&(_, parts, diversion)) = types::TRANSMITTERS.iter().find(|t| t.0 == event.block) {
                        draw_transmitter(&mut *event.draw, &event.entity.nbt, parts, diversion);
                    } else if let Some(&(block, layer, sprite, parts)) = types::LAYERED.iter().find(|l| l.0 == event.block) {
                        let states = host.block_states();
                        let facing = event.state.property(&states, "facing").ok().flatten();
                        draw_layered(&mut *event.draw, facing, block, layer, sprite, parts);
                    } else {
                        event.draw.keep();
                    }
                }

                /// A transmitter is drawn as far as its chunk is, as NeoForge draws it with the chunk's blocks: 512 blocks, the
                /// game's longest render distance (32 chunks).
                fn block_entity_view_distance(&self, _: &dyn ClientHost, event: &mut BlockEntityViewDistanceEvent<'_>) {
                    if types::TRANSMITTERS.iter().any(|t| t.0 == event.block) {
                        event.distance = 512.0;
                    }
                }

                /// Its screen over its menu, laid out as NeoForge's menu lays it out (types.rs).
                fn screen(&self, _: &dyn Host, event: &mut ScreenEvent<'_>) -> Option<Screen> {
                    let &(_, size, slots, inventory) = types::SCREENS.iter().find(|s| s.0 == event.block)?;
                    let own = screens::own(event.block);
                    let size = own.filter(|size| size[0] > 0).map_or(size, |size| size.map(|n| n as f32));
                    Some(Screen {
                        width: size[0],
                        height: size[1],
                        slots: slots.to_vec(),
                        inventory_x: inventory[0],
                        inventory_y: inventory[1],
                        // The mod's own screen draws its panel, its slots' frames and its labels (screens.rs).
                        own_background: own.is_some(),
                        own_labels: own.is_some(),
                        ..Default::default()
                    })
                }

                /// The mod's own screen (screens.rs); without it, what the mod's GUI draws that the tool knows: an energy gauge, from
                /// the menu's data slots.
                fn screen_draw(&self, host: &dyn ClientHost, event: &mut ScreenDrawEvent<'_>) {
                    if screens::draw(host, event) {
                        return;
                    }
                    if let Some(&(_, at)) = types::GAUGES.iter().find(|g| g.0 == event.block) {
                        energy_gauge(&mut *event.draw, event.origin, at, event.data);
                    }
                }

                /// The text over the mod's energy gauge while the cursor is on the 66 by 50 pixels it is drawn on (left and
                /// top edges in): the energy and the most, as the mod's GUI writes them (gauge_text).
                fn screen_tooltip(&self, host: &dyn ClientHost, event: &mut ScreenTooltipEvent<'_>) {
                    if screens::own(event.block).is_some() {
                        return;
                    }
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

            /// A compound's key: horizon-core's JavaString, which the API names as Compound's key type alone (bridge.rs).
            fn key(name: &str) -> <Compound as bridge::Keyed>::Key {
                name.into()
            }

            /// The sides, in Direction's order (a transmitter's connection bits), by their serialized names.
            const SIDES: [&str; 6] = ["down", "up", "north", "south", "west", "east"];

            /// Mekanism's ConnectionType, in its order (what a transmitter saves in `connection`), by name in lower case.
            const CONNECTIONS: [&str; 4] = ["normal", "push", "pull", "none"];

            /// The transmitters' pieces, each a model (Models.TRANSMITTER): `<parts>/<side>_<type>` for each object of their
            /// OBJ, and `<parts>/<side>_none_side` with the texture `#side`.
            fn transmitter_models() -> Vec<String> {
                let mut all = Vec::new();
                for &(_, parts, _) in types::TRANSMITTERS {
                    for side in SIDES {
                        for connection in CONNECTIONS {
                            all.push(format!("{parts}/{side}_{connection}"));
                        }
                        all.push(format!("{parts}/{side}_none_side"));
                    }
                }
                all.sort();
                all.dedup();
                all
            }

            /// The entity model layers of the blocks drawn as one (types.rs, LAYERED), as this resource load baked them
            /// (model_baking_completed), by name.
            static LAYERS: std::sync::Mutex<std::collections::BTreeMap<String, ModelPart>> = std::sync::Mutex::new(std::collections::BTreeMap::new());

            /// `Direction.toYRot` of a horizontal facing (south 0, west 90, north 180, east 270), as Horizon's own block-entity
            /// renderers take it (horizon-client-render's block_entity_render.rs, y_rot); None for another.
            fn y_rot(facing: &str) -> Option<f32> {
                match facing {
                    "south" => Some(0.0),
                    "west" => Some(90.0),
                    "north" => Some(180.0),
                    "east" => Some(270.0),
                    _ => None,
                }
            }

            /// Draws a block entity as a renderer of the mod's draws an entity model layer (types.rs, LAYERED): turned about
            /// the block's centre by minus its facing's y rotation, then each part in the renderer's order as the layer was
            /// baked (a lid closed), its faces from `sprite`, untinted, in the block's light. Kept until the block entity or its
            /// state changes, once every part was drawn.
            fn draw_layered(draw: &mut dyn BlockEntityDrawContext, facing: Option<&str>, block: &str, layer: &str, sprite: &str, parts: &[&str]) {
                let layers = LAYERS.lock().unwrap_or_else(|e| e.into_inner());
                let Some(root) = layers.get(layer) else {
                    return;
                };
                let Some(degrees) = facing.and_then(y_rot) else {
                    bridge::said(format!("{block}: no horizontal facing to turn it by, not drawn"));
                    return;
                };
                draw.push();
                draw.rotate_about([0.0, 1.0, 0.0], -degrees, [0.5; 3]);
                let mut whole = true;
                for &name in parts {
                    match root.get_child(name) {
                        Some(part) => whole &= draw.model_part(part, sprite, 0xFFFFFF),
                        None => {
                            bridge::said(format!("{layer}: no part {name}, {block} drawn without it"));
                            whole = false;
                        }
                    }
                }
                draw.pop();
                if whole {
                    draw.keep();
                }
            }

            /// The transmitters' pieces as this resource load baked them (model_baking_completed), by name.
            static PIECES: std::sync::Mutex<std::collections::BTreeMap<String, ModelRef>> = std::sync::Mutex::new(std::collections::BTreeMap::new());

            /// What a transmitter's look depends on, as its Java saved it (Mekanism's Transmitter.write): which sides connect
            /// to another transmitter (`connections`, a bit for each side in Direction's order) and to an acceptor
            /// (`acceptors`), and each side's connection type as set (`connection`, ConnectionType's ordinals).
            fn transmitter_look(nbt: &Compound) -> Compound {
                let mut look = Compound::new();
                for name in ["connections", "acceptors", "connection"] {
                    if let Some(tag) = nbt.get(&key(name)) {
                        look.insert(key(name), tag.clone());
                    }
                }
                look
            }

            /// Each side's connection (CONNECTIONS' index), as Mekanism's Transmitter.getConnectionType gives it: none where
            /// neither a transmitter nor an acceptor connects, normal where a transmitter does, else the side's type as set:
            /// normal unless `connection` says otherwise (readRawConnections reads as many as it holds, up to six, each by
            /// ConnectionType.BY_ID, which wraps).
            fn transmitter_connections(look: &Compound) -> [usize; 6] {
                let bits = |name: &str| match look.get(&key(name)) {
                    Some(Tag::Byte(b)) => *b as u8,
                    _ => 0,
                };
                let (transmitters, acceptors) = (bits("connections"), bits("acceptors"));
                let mut set = [0usize; 6];
                if let Some(Tag::IntArray(raw)) = look.get(&key("connection")) {
                    for (i, &v) in raw.iter().take(6).enumerate() {
                        set[i] = v.rem_euclid(4) as usize;
                    }
                }
                let mut sides = [3usize; 6];
                for (i, side) in sides.iter_mut().enumerate() {
                    let bit = 1u8 << i;
                    if (transmitters | acceptors) & bit == 0 {
                        continue;
                    }
                    *side = if transmitters & bit != 0 { 0 } else { set[i] };
                }
                sides
            }

            /// Whether a side with no connection shows the texture `#side` on its centre face, and turned (Mekanism's
            /// TransmitterModelConfiguration.getIconStatus): when the four sides around it connect along one axis alone, the
            /// first pair unturned (NO_ROTATION), the second turned 270 degrees (ROTATE_270); None otherwise (NO_SHOW).
            fn straight_face(side: usize, sides: &[usize; 6]) -> Option<bool> {
                // The pairs getIconStatus asks: down and up, north-south then east-west; north and south, up-down then
                // east-west; west and east, up-down then north-south.
                let [a, b, c, d] = match side {
                    0 | 1 => [2, 3, 5, 4],
                    2 | 3 => [1, 0, 5, 4],
                    _ => [1, 0, 2, 3],
                };
                let on = |s: usize| sides[s] != 3;
                if (on(a) || on(b)) == (on(c) || on(d)) {
                    None
                } else if on(a) && on(b) {
                    Some(false)
                } else if on(c) && on(d) {
                    Some(true)
                } else {
                    None
                }
            }

            /// Draws a transmitter as Mekanism's TransmitterBakedModel draws it with its block entity's model data, from what
            /// the server sent (`look`): each side's connection's piece, cut out; a side with no connection on a straight run
            /// shows the texture `#side` on its centre face (straight_face, unless the model data is the diversion
            /// transporter's), turned 270 degrees about the side's opposite direction through the block's centre for the second
            /// pair, as the baked model turns that piece's model state (Quaternionf.setAngleAxis of 270 degrees about the
            /// side's normal times -1). Kept until the block entity changes; drawn again once every piece is there.
            fn draw_transmitter(draw: &mut dyn BlockEntityDrawContext, look: &Compound, parts: &str, diversion: bool) {
                const NORMALS: [[f32; 3]; 6] = [[0.0, -1.0, 0.0], [0.0, 1.0, 0.0], [0.0, 0.0, -1.0], [0.0, 0.0, 1.0], [-1.0, 0.0, 0.0], [1.0, 0.0, 0.0]];
                let sides = transmitter_connections(look);
                let pieces = PIECES.lock().unwrap_or_else(|e| e.into_inner());
                let mut whole = true;
                for (i, &connection) in sides.iter().enumerate() {
                    let straight = if connection == 3 && !diversion { straight_face(i, &sides) } else { None };
                    let name = match straight {
                        Some(_) => format!("{parts}/{}_none_side", SIDES[i]),
                        None => format!("{parts}/{}_{}", SIDES[i], CONNECTIONS[connection]),
                    };
                    let Some(&piece) = pieces.get(&name) else {
                        whole = false;
                        continue;
                    };
                    draw.push();
                    if straight == Some(true) {
                        let n = NORMALS[i];
                        draw.rotate_about([-n[0], -n[1], -n[2]], 270.0, [0.5; 3]);
                    }
                    let mut options = TerrainModelOptions::default();
                    options.material = TerrainMaterial::Cutout;
                    options.shade = TerrainShade::Model;
                    if let Err(e) = draw.terrain_model(piece, options) {
                        bridge::said(format!("{name}: a transmitter's piece couldn't be drawn: {e:?}"));
                        whole = false;
                    }
                    draw.pop();
                }
                if whole {
                    draw.keep();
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
                    match bridge::takes(pos, event.slot, &stack, &mut |question: &[u16]| asked(host, question)) {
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
            """);
}
