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
    static final String LIB = "src/lib.rs", BRIDGE = "src/bridge.rs", TYPES = "src/types.rs", JAVA = "src/java.rs", LEVEL_DAT = "src/leveldat.rs";

    /** `leveldat.rs`, which build.sh puts beside this class. */
    static String levelDat() {
        try (java.io.InputStream in = SdkRust.class.getResourceAsStream("leveldat.rs")) {
            if (in == null) throw new IllegalStateException("the tool was built without its level.dat's reader (build.sh copies leveldat.rs)");
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /** One block entity type: its id, the blocks that make it, those of them it ticks for on the server, by the mod's Java. */
    record Type(String id, List<String> blocks, List<String> ticking) {}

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
        b.append("// blocks whose newBlockEntity makes it, and those whose block entity ticks on the server, by the mod's Java (none: it\n");
        b.append("// doesn't tick). Written by horizon-port-neoforge.\n");
        if (!leftOut.isEmpty()) {
            b.append("//\n// Left out, each with why (the game refuses a declaration it can't take, and then doesn't start):\n");
            for (LeftOut l : leftOut) b.append("//   ").append(l.id()).append(": ").append(l.why()).append('\n');
        }
        b.append("pub const TYPES: &[(&str, &[&str], &[&str])] = &[\n");
        for (Type t : types) {
            b.append("    (").append(Machines.rust(t.id())).append(", &[");
            for (int i = 0; i < t.blocks().size(); i++) b.append(i == 0 ? "" : ", ").append(Machines.rust(t.blocks().get(i)));
            b.append("], &[");
            for (int i = 0; i < t.ticking().size(); i++) b.append(i == 0 ? "" : ", ").append(Machines.rust(t.ticking().get(i)));
            b.append("]),\n");
        }
        b.append("];\n\n");
        b.append("/// Each recipe serializer of the mod's whose recipes the package carries, with its recipe type, as NeoForge had them\n");
        b.append("/// (`dump`'s facts): registered raw, the game keeps their recipes as JSON for the mod to read; one whose type is the\n");
        b.append("/// game's crafting, registered as a crafting kind (lib.rs, Crafting).\n");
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
        b.append("/// The mod's items whose own code says what using them does, by what their class overrides: 1, on a block (Item.useOn); 2, in the\n");
        b.append("/// air (use); 4, on a block before it (NeoForge's onItemUseFirst); 8, that a block is used by one who crouches with it\n");
        b.append("/// (doesSneakBypassUse); 16 and 32, for how long and how (getUseDuration, getUseAnimation); 64, each tick of it (onUseTick); 128, let go (releaseUsing);\n");
        b.append("/// 256, at its end (finishUsingItem); 512, each tick one has it (inventoryTick); 1024 and 16384, hitting with it (hurtEnemy, postHurtEnemy); 2048, breaking a\n");
        b.append("/// block (mineBlock); 4096, on a living thing (interactLivingEntity); 8192, what a tool can do (canPerformAction);\n");
        b.append("/// 32768, its enchantments (getAllEnchantments); 65536, how fast it digs (getDestroySpeed); 131072 and 262144, whether the hand shows it anew and what it digs begins\n");
        b.append("/// again when it changes (shouldCauseReequipAnimation, shouldCauseBlockBreakReset); 1 << 19, that a pick doesn't take its place (isNotReplaceableByPickAction);\n");
        b.append("/// 1 << 20 and 21, what piglins make of it (isPiglinCurrency, makesPiglinsNeutral); 1 << 22, endermen (isEnderMask); 1 << 23, its wear (damageItem); 1 << 24, what it\n");
        b.append("/// harvests (isCorrectToolForDrops, or a rule of its tool component Horizon doesn't read); 1 << 25, whether one flies with it (canElytraFly);\n");
        b.append("/// 1 << 26 and 27, which enchantments it takes (supportsEnchantment, isPrimaryItemFor).\n");
        b.append("pub const USED_ITEMS: &[(&str, u32)] = &[\n");
        for (Map.Entry<String, Integer> e : looks.uses().entrySet()) b.append("    (").append(Machines.rust(e.getKey())).append(", ").append(e.getValue()).append("),\n");
        b.append("];\n\n");
        b.append("/// NeoForge's attributes the mod's code names and Horizon hasn't (SdkPack.ATTRIBUTES), the package's own there: each with its name, the package's without its namespace, its\n");
        b.append("/// default, its bounds, and how its lines read: 0 as numbers, 1 as shares, 2 on or off.\n");
        b.append("pub const ATTRIBUTES: &[(&str, &str, f64, f64, f64, u8)] = &[\n");
        for (SdkPack.Attribute a : looks.attributes()) {
            b.append("    (").append(Machines.rust("neoforge:" + a.name())).append(", ").append(Machines.rust(a.own())).append(", ").append(a.base()).append(", ").append(a.least()).append(", ").append(a.most()).append(", ")
                    .append(a.reads()).append("),\n");
        }
        b.append("];\n\n");
        b.append("/// The mod's blocks whose own code says what the game asks of them, by what their class overrides: 1, what one who begins to break it does (attack);\n");
        b.append("/// 2, what comparators read (hasAnalogOutputSignal, getAnalogOutputSignal); 4, whether redstone turns to it (canConnectRedstone); 8, the signal it gives\n");
        b.append("/// (isSignalSource, getSignal); 16, which faces aren't drawn (skipRendering); 32, the stack one picks of it (getCloneItemStack); 64, how it resists explosions\n");
        b.append("/// (getExplosionResistance); 128, its light where it is (getLightEmission); 256 and 512, who passes through it (isPathfindable, getBlockPathType); 1024, the\n");
        b.append("/// experience it gives (getExpDrop); 2048, how it is turned (rotate); 4096, whether it stays where it is (canSurvive).\n");
        b.append("pub const USED_BLOCKS: &[(&str, u32)] = &[\n");
        for (Map.Entry<String, Integer> e : looks.blocks().entrySet()) b.append("    (").append(Machines.rust(e.getKey())).append(", ").append(e.getValue()).append("),\n");
        b.append("];\n\n");
        b.append("/// The mod's blocks that do something of their own when the game has them, by what their class overrides (blocks.rs).\n");
        b.append("pub const DOES: &[(&str, u32)] = &[\n");
        for (Map.Entry<String, Integer> e : looks.does().entrySet()) b.append("    (").append(Machines.rust(e.getKey())).append(", ").append(e.getValue()).append("),\n");
        b.append("];\n\n");
        b.append("/// The blocks drawn through Mekanism's transmitter model loader, by their block entity (Models.TRANSMITTER): each\n");
        b.append("/// with the folder of its pieces' models, whether its model data is the diversion transporter's (no straight\n");
        b.append("/// run's face), and the folder of its glass' pieces, drawn over a painted one (empty: it has none).\n");
        b.append("pub const TRANSMITTERS: &[(&str, &str, bool, &str)] = &[\n");
        for (Models.Transmitter t : transmitters) {
            b.append("    (").append(Machines.rust(t.block())).append(", ").append(Machines.rust(t.parts())).append(", ").append(t.diversion()).append(", ")
                    .append(Machines.rust(t.glass() == null ? "" : t.glass())).append("),\n");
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
        b.append("/// name; \"*\", every component; else component types), then the mod's own loot functions, each on a line, which its Java does.\n");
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
        return b.append("];\n").append(Moved.rust()).toString();
    }

    /** Two whole numbers as a Rust [f32; 2]. */
    private static String pair(int[] p) {
        return "[" + p[0] + ".0, " + p[1] + ".0]";
    }

    /**
     * `lib.rs`, for the mod `id` (`name` and `version` as its manifest gives them). game: the Minecraft of the build of Horizon it is
     * written for (sdk.json), whose API isn't 26.3's in one place since 26.4.
     */
    static String lib(String id, String name, String version, String game) {
        boolean first = game.equals("26.3");
        return LIB_TEMPLATE.replace("{BREATHES}", first ? "_: &dyn LoopContext, event: &mut LivingBreatheEvent<'_>" : "_: &mut dyn ServerHost, event: &mut LivingBreatheEvent")
                .replace("{BREATHER}", first ? "event.entity" : "event.entity.id()").replace("{VERSION}", version).replace("{NAME}", name + " " + version).replace("{MOD}", id).replace("{ARMS}", Arms.PROPERTY).replace("{CELL}", Cells.PROPERTY);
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

            use mod_api::command::{CommandArgumentValue, CommandSource};
            use mod_api::{
                AffectNeighborsAfterRemovalEvent, AnvilUpdateEvent, BlockPos, PlacementContext, AttachmentCodec, AttachmentType, BiomeSearch, BlockDropsEvent, BlockEntityDrawContext, BlockEntityItemError,
                BlockEntityPart, BlockEntityRef, BlockEntityRenderBoundingBoxEvent, BlockSide, ResourceHandler, Transaction, BlockEntitySubmitEvent, BakeModelLoaderEvent, CameraPoseEvent, Command, EntityInteractEvent, EntityInteractSpecificEvent, ItemTooltipEvent, LivingDropsEvent, MenuClickedEvent, ItemModelUpdateEvent, RegisterCommandsEvent, RegisterItemModelsEvent, RegisterModelLoadersEvent, RegisterSpecialModelRendererEvent, RunModCommandEvent, DispenseItemEvent, Dispensed, PlayerBreakSpeedEvent, ServerTickRateChangedEvent, InputKeyEvent, KeyAction, ClientInformationUpdatedEvent, MainHand, AttributeModifier, AttributeOperation, BreakBlockEvent, CanPerformActionEvent, EquipmentSlotGroup, HurtEnemyEvent, InventoryTickEvent, ItemAttributeModifierEvent,
                ItemInteractMobEvent, LivingEntityUseItemFinishEvent, LivingEntityUseItemStartEvent, OnUseTickEvent, ReleaseUsingEvent, UseAnimation, UseAnimationEvent, UseDurationEvent, ChunkLoadEvent, ChunkSentEvent, ChunkUnloadEvent, ComputeFogColorEvent, RenderFogEvent, ClientResourcesReloadedEvent, RegisterEntityRenderersEvent,
                RegisterRenderPipelinesEvent, RenderLevelStageEvent, BlockEntityTickEvent, BlockEntityTickReply, BlockEntityTicksEvent,
                BlockEntityUpdateTagEvent, BlockHighlightEvent, EntityInvulnerabilityCheckEvent, EntityLeaveLevelEvent, EntityPlaceEvent, EntityRef, EntitySizeEvent, EntityTickListenedEvent,
                EntityTickPreEvent, EntityUuid, BlockEntityViewDistanceEvent, BlockPart, BlockState, BlockUpdateFlags,
                BlockClick, BlockHit, BuildCreativeModeTabContentsEvent, ChunkTicketLevelUpdatedEvent, ClientHost, ClientPlayerCloneEvent, ClientPlayerLoggingInEvent, ClientPlayerLoggingOutEvent, ClientTickPostEvent,
                ClientTickPreEvent, ItemCraftedEvent, LevelRandomHost, LivingDeathEvent, LivingFallEvent, LivingIncomingDamageEvent, LivingJumpPowerEvent, LivingSpeedEvent, LoopContext, LoopSide, MouseScrollingEvent, PlayerChangedDimensionEvent,
                PlayerLoggedOutEvent, PlayerRespawnedEvent, PlayerTickPostEvent, PlayerTickPreEvent, ComponentTypesEvent, Compound,
                CraftingGrid, CraftingRecipeCodec, CraftingRecipeKind,
                Direction, DrawContext, Flow, GameEventContext, GameRuleValue, Hand, Heightmap, Holder, Hooks, Host, HostBlockStates, HostSide,
                HostTransaction, Identifier, InteractionResult, ItemBarEvent, ItemKey, ItemPart, ItemResource, ItemStack, LevelDimension,
                BlockAnimateTickEvent, BlockStepOnEvent, HearsProjectileImpactsEvent, ProjectileImpactEvent, LevelHost, LevelRef, LevelSide, LevelTickPostEvent, LevelTickPreEvent, LevelTicksHost, MenuButtonEvent, MenuClosedEvent, MenuContainer,
                MenuPart, MenuSlotRulesEvent, ModContainer, ModelBakingCompletedEvent, ModelPart, ModelRef, NeighborChangedEvent,
                NeighborNotifyEvent, NeighbourUpdate, OnBlockExplodedEvent, OnBlockPlacedByEvent, OnChunkUnloadedEvent,
                OnDestroyedByPlayerEvent, OnItemUseFirstEvent, PlayLevelSoundAtPositionEvent, PlayerCloneEvent, PlayerContainerCloseEvent, PlayerLoggedInEvent, PlayerStartTrackingEvent, PlayerStopTrackingEvent, PlayerRef, HandlerThread, IPayloadContext, IPayloadHandler, PayloadBytes, PayloadDirection, PayloadHandleError, PayloadId, RecipeInput, Registrar, RegistrationContext, RenderFramePreEvent, RightClickBlockEvent, RightClickItemEvent, Screen,
                ScreenCharTypedPreEvent, ScreenClosingEvent, ScreenDrawEvent, ScreenEvent, ScreenKeyPressedPreEvent,
                GuiLayerDrawEvent, GuiLayerPreEvent, GetEnchantmentLevelEvent, RegisterEntityLayersEvent, RenderArmEvent, RenderLivingPreEvent, FluidModel, RegisterFluidModelsEvent, RegisterGuiLayersEvent, ScreenRenderPreEvent, ScreenMouseButtonPressedPreEvent, ScreenMouseButtonReleasedPreEvent, ScreenMouseDraggedPreEvent,
                ScreenMouseScrolledPreEvent, ScreenRenderForegroundEvent, ScreenTooltipEvent, ServerHost, ServerStartedEvent,
                ServerStoppedEvent, ServerStoppingEvent, ServerTickEvent, ServerTickPhase, SoundSource, StandaloneModelsEvent, StatType, Tag, TagsUpdateCause, TagsUpdatedEvent, TerrainMaterial,
                TerrainModelOptions, TerrainShade, TooltipEvent, TriState, UseItemEvent, UseItemOnEvent, UseOnEvent, UseWithoutItemEvent, DamageItemEvent, Despawn, EndermanAngerEvent,
                IsNotReplaceableByPickActionEvent, IsPiglinCurrencyEvent, IsPrimaryItemForEvent, ItemDecorationsEvent, LeftClickBlockEvent, LivingBreatheEvent, LivingDamagePostEvent, MakesPiglinsNeutralEvent, MobDespawnEvent, PlayerHarvestCheckEvent, PlayerPickItemEvent, ShouldCauseBlockBreakResetEvent,
                ComputeFovModifierEvent, ItemPickedUpEvent, MovementInputEvent, ShouldCauseReequipAnimationEvent, BlockFace, SupportType, AddServerReloadListenersEvent, FileToIdConverter, ReloadApply, ReloadResourceError, ServerReloadContext, ServerReloadListener,
                Config, ConfigKind, ConfigLoadingEvent, ConfigReloadingEvent, DatapackSyncEvent, RecipesReceivedEvent, RegisterConfigsEvent,
            };

            // The translation is private: what the hooks never reach is left out of the build.
            #[allow(dead_code)]
            mod java;
            #[allow(dead_code)]
            mod bridge;
            mod draws;
            mod entities;
            mod events;
            mod here;
            mod told;
            mod shares;
            mod leveldat;
            mod looks;
            mod blocks;
            mod says;
            mod screens;
            mod types;

            #[derive(Default)]
            struct Mod;

            #[mod_api::horizon_mod]
            impl Hooks for Mod {
                /// Each block entity type, declared for its blocks, with its Part; each recipe type of the mod's, and its
                /// serializers registered raw: the game refuses a recipe whose serializer no one registered. Each machine's
                /// container and menu type, and the menu types' Part.
                fn register(&self, registrar: &mut dyn Registrar, context: &RegistrationContext) {
                    bridge::ON_CLIENT.store(context.dist() == mod_api::runtime_environment::Dist::Client, std::sync::atomic::Ordering::Relaxed);
                    // Where the mod's config files are: asked now, for a host has no word of it as it reads them.
                    match context.instance_dir() {
                        #[cfg(unix)]
                        Ok(mod_api::InstanceDirectory::Unix(path)) => bridge::configs_in(std::path::Path::new(<std::ffi::OsStr as std::os::unix::ffi::OsStrExt>::from_bytes(path)).to_path_buf(), "{MOD}"),
                        #[cfg(windows)]
                        Ok(mod_api::InstanceDirectory::Windows(path)) => bridge::configs_in(<std::ffi::OsString as std::os::windows::ffi::OsStringExt>::from_wide(path).into(), "{MOD}"),
                        other => bridge::said(format!("where the game's files are isn't known, and what the mod's own code changes of its configs isn't kept: {other:?}")),
                    }
                    // The mod's own messages, for those whose game is another than this one.
                    registrar.payload_handlers().registrar("{VERSION}").optional().executes_on(HandlerThread::Network)
                        .play_bidirectional(mail(), std::sync::Arc::new(Mail), Some(std::sync::Arc::new(Mail)))
                        .play_to_client(told::channel(), Some(std::sync::Arc::new(told::Told)));
                    draws::register(registrar);
                    screens::register_keys(registrar);
                    entities::register_tickets(registrar);
                    for n in 0..JAVA_ARGUMENTS {
                        registrar.register_command_argument(&format!("java_{n}"), JavaArgument(n));
                    }
                    entities::register_attributes(registrar);
                    for item in bridge::dispensed() {
                        let key = registrar.item_key(&item);
                        registrar.item_part(key, Dispenses);
                    }
                    let mut kinds = std::collections::BTreeSet::new();
                    for &(serializer, kind) in types::RECIPE_SERIALIZERS {
                        if kind == "minecraft:crafting" {
                            registrar.register_crafting_recipe_serializer(serializer, Crafting(serializer));
                            continue;
                        }
                        if kinds.insert(kind) {
                            registrar.register_recipe_type(kind);
                        }
                        registrar.register_raw_recipe_serializer(serializer, kind);
                    }
                    for &(id, blocks, ticks) in types::TYPES {
                        let key = registrar.block_entity_type(id).blocks(blocks).build();
                        let transmitter = blocks.iter().any(|b| types::TRANSMITTERS.iter().any(|t| t.0 == *b));
                        let sided = blocks.iter().any(|b| types::SIDED.iter().any(|s| s.0 == *b) || types::TINTED.iter().any(|t| t.0 == *b));
                        if let Err(e) = registrar.block_entity_part(&key, Machine { id, ticks, transmitter, sided }) {
                            eprintln!("[{MOD}] {id}: its part couldn't be attached: {e:?}");
                        }
                        if !ticks.is_empty() {
                            registrar.block_entity_capability_before_game(&mod_api::ITEMS, &key, side_items);
                        }
                        shares::offered(registrar, &key);
                    }
                    for &(block, slots, menu) in types::CONTAINERS {
                        let key = registrar.block_key(block);
                        let container = ModContainer { slots, menu: Some(menu.to_string()), ..Default::default() };
                        registrar.block_container(&key, container);
                    }
                    for &(block, uses) in types::USED_BLOCKS {
                        let key = registrar.block_key(block);
                        says::declared(key, uses);
                        registrar.block_part(key, says::Says(uses));
                    }
                    for &(block, uses) in types::DOES {
                        let key = registrar.block_key(block);
                        registrar.block_part(key, blocks::Does::of(block, uses));
                    }
                    for &(block, slots) in types::SLOTS {
                        let key = registrar.block_key(block);
                        registrar.block_container(&key, ModContainer { slots, ..Default::default() });
                    }
                    for &menu in types::MENU_TYPES {
                        registrar.menu_part(menu, Slots);
                    }
                    *ENCHANTING.lock().unwrap_or_else(|e| e.into_inner()) = types::USED_ITEMS.iter().filter(|u| u.1 & 32768 != 0).map(|u| registrar.item_key(u.0)).collect();
                    *BYPASSING.lock().unwrap_or_else(|e| e.into_inner()) = types::USED_ITEMS.iter().filter(|u| u.1 & 8 != 0).map(|u| registrar.item_key(u.0)).collect();
                    let mut dropped = DROPPED.lock().unwrap_or_else(|e| e.into_inner());
                    dropped.clear();
                    for &(_, _, item, _) in types::DROPS {
                        dropped.push((registrar.item_key(item), item));
                    }
                    drop(dropped);
                    let mut items: Vec<&str> = types::PLACED_ITEMS.iter().chain(types::BAR_ITEMS).chain(types::TOOLTIP_ITEMS).copied().chain(types::USED_ITEMS.iter().map(|u| u.0)).collect();
                    items.sort_unstable();
                    items.dedup();
                    for item in items {
                        let key = registrar.item_key(item);
                        let part = Stacks {
                            placed: types::PLACED_ITEMS.contains(&item),
                            bar: types::BAR_ITEMS.contains(&item),
                            tooltip: types::TOOLTIP_ITEMS.contains(&item),
                            uses: types::USED_ITEMS.iter().find(|u| u.0 == item).map_or(0, |u| u.1),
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
                /// Its file lists no item, so that these come in that order. One of the game's: what the mod's listeners add to it
                /// (NeoForge's BuildCreativeModeTabContentsEvent, HorizonBridge.tabContents).
                fn build_creative_mode_tab_contents(&self, host: &mut dyn ClientHost, event: &mut BuildCreativeModeTabContentsEvent<'_>) {
                    if let Some(&(_, stacks)) = types::TAB_STACKS.iter().find(|t| t.0 == event.tab) {
                        for &snbt in stacks {
                            match host.item_from_snbt(snbt) {
                                Some(stack) => event.items.push(stack),
                                None => eprintln!("[{MOD}] {}: a stack of its tab can't be read: {snbt}", event.tab),
                            }
                        }
                        return;
                    }
                    let about = Compound::from([("tab".into(), Tag::String(event.tab.into())), ("permissions".into(), Tag::Byte(event.has_permissions as i8))]);
                    let added = bridge::client_event("creative_tab", about, &mut draws::client(&*host));
                    let Some(Tag::List(stacks)) = added.as_ref().and_then(|a| a.get(&"stacks".into())) else {
                        return;
                    };
                    for stack in stacks.iter() {
                        match stack {
                            Tag::Compound(saved) => match ItemStack::from_nbt(&*host, saved) {
                                Some(stack) => event.items.push(stack),
                                None => eprintln!("[{MOD}] {}: a stack the mod adds can't be read: {saved:?}", event.tab),
                            },
                            _ => {}
                        }
                    }
                }

                /// How the mod's own renderers draw what lets what is behind show through (draws.rs).
                fn register_render_pipelines(&self, _: &RegistrationContext, event: &mut RegisterRenderPipelinesEvent<'_>) {
                    draws::pipelines(event);
                }

                /// The mod's own entities, drawn by its own renderers (draws.rs).
                fn register_entity_renderers(&self, _: &RegistrationContext, event: &mut RegisterEntityRenderersEvent<'_>) {
                    draws::entities(event);
                }

                /// The client's resources were read again: what was found in them is looked for again.
                fn client_resources_reloaded(&self, _: &mut dyn ClientHost, _: &mut ClientResourcesReloadedEvent) {
                    draws::resources();
                }

                /// A frame of the world begins: the mod's own renderers draw what was in view in the last (draws.rs).
                fn camera_pose(&self, host: &dyn ClientHost, event: &mut CameraPoseEvent<'_>) {
                    draws::frame(host, event);
                }

                /// What the mod's own renderers drew that lets what is behind show through, once the world's own is drawn.
                fn render_level_stage(&self, host: &dyn ClientHost, event: &mut RenderLevelStageEvent<'_>) {
                    draws::late(host, event);
                }

                /// The fog, when the eye is in a fluid of the mod's: as the mod has it (draws.rs); then as its listeners leave it.
                fn chunk_load(&self, host: &mut dyn ServerHost, event: &mut ChunkLoadEvent<'_>) {
                    events::chunk(host, "chunk_load", event.dimension, event.chunk, event.new);
                    if !types::CELLS.is_empty() && !event.new {
                        CAME.lock().unwrap_or_else(|e| e.into_inner()).push((event.dimension.to_string(), event.chunk));
                    }
                }

                fn chunk_unload(&self, host: &mut dyn ServerHost, event: &mut ChunkUnloadEvent<'_>) {
                    events::chunk(host, "chunk_unload", event.dimension, event.chunk, false);
                }

                fn compute_fog_color(&self, host: &dyn ClientHost, event: &mut ComputeFogColorEvent<'_>) {
                    draws::fog_color(event.rgb);
                    events::fog_color(host, event.partial, event.rgb);
                }

                fn render_fog(&self, host: &dyn ClientHost, event: &mut RenderFogEvent<'_>) {
                    draws::fog(event.fog);
                    events::fog(host, event.partial, &event.fog_type, event.fog);
                }

                /// The block looked at is about to be outlined: not when the mod has outlined it itself in this frame (draws.rs).
                fn block_highlight(&self, _: &dyn ClientHost, _: &mut BlockHighlightEvent) -> Flow {
                    if draws::outlined() { Flow::Cancel } else { Flow::Continue }
                }

                /// The pieces of the transmitters' models (types.rs, TRANSMITTERS), which no blockstate names: baked for their
                /// block entities to draw.
                fn standalone_models(&self, _: &RegistrationContext, event: &mut StandaloneModelsEvent<'_>) {
                    for model in transmitter_models().into_iter().chain(looks::sided_models()).chain(looks::tinted_models()) {
                        if !event.models.contains(&model) {
                            event.models.push(model);
                        }
                    }
                }

                /// The items the mod's own code draws (looks.rs): its pieces' loader, its special models, the models that change by its numbers.
                fn register_model_loaders(&self, _: &RegistrationContext, event: &mut RegisterModelLoadersEvent<'_>) {
                    event.loaders.push(looks::DRAWN.to_string());
                }

                fn bake_model_loader(&self, _: &RegistrationContext, event: &mut BakeModelLoaderEvent<'_>) {
                    looks::bake(event);
                }

                fn register_special_model_renderer(&self, _: &RegistrationContext, event: &mut RegisterSpecialModelRendererEvent<'_>) {
                    event.renderers.register(looks::DRAWN.to_string(), std::sync::Arc::new(looks::Drawn));
                    event.renderers.register(looks::MADE.to_string(), std::sync::Arc::new(looks::Made));
                    event.renderers.register_with_context(looks::USED.to_string(), mod_api::SpecialModelContext::FRAME, std::sync::Arc::new(looks::Made));
                }

                fn register_item_models(&self, _: &RegistrationContext, event: &mut RegisterItemModelsEvent<'_>) {
                    event.models.push(looks::OVERRIDES.to_string());
                    event.models.push(looks::MADE.to_string());
                }

                fn item_model_update(&self, host: &dyn ClientHost, event: &mut ItemModelUpdateEvent<'_>) {
                    looks::choose(host, event);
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
                    for name in transmitter_models().into_iter().chain(looks::sided_models()).chain(looks::tinted_models()) {
                        match Identifier::try_from(name.clone()).map(|id| host.render_assets().model(&id)) {
                            Ok(Ok(model)) => {
                                models.insert(name, model);
                            }
                            Ok(Err(e)) => bridge::said(format!("{name}: a piece of a block's can't be drawn: {e:?}")),
                            Err(e) => bridge::said(format!("{name}: a piece of a block's can't be drawn: {e:?}")),
                        }
                    }
                }

                /// The server's tick, its start (NeoForge's ServerTickEvent.Pre, before any level ticks) and its end (.Post,
                /// after the last), with whether the world runs this tick: the mod's listeners on the game's bus run
                /// (bridge.rs, server_tick), Mekanism's cable networks among them. Which level the host holds here isn't
                /// defined: what they ask of the world is answered from the overworld, but what names another level (`answer`),
                /// a block's property not set (the host's own level, which `set` writes, isn't one here).
                fn server_tick(&self, host: &mut dyn ServerHost, event: &mut ServerTickEvent<'_>) {
                    let (post, running) = match event.phase {
                        ServerTickPhase::ServerTickStart { world_running } => (false, world_running),
                        ServerTickPhase::ServerTickEnd { world_running } => (true, world_running),
                        _ => return,
                    };
                    read_burning(&*host);
                    if let Some(time) = host.level(OVERWORLD).and_then(|level| level.game_time(&*host)) {
                        TIME.store(time, std::sync::atomic::Ordering::Relaxed);
                    }
                    if post {
                        says::placed_none(host);
                        says::healed(host);
                    } else {
                        from_players(host);
                    }
                    let dimension = Some(OVERWORLD);
                    let level = host.level(OVERWORLD);
                    let ended = {
                        let mut world = |question: &[u16]| answer(&mut *host, level, dimension, question, false);
                        let ended = bridge::server_tick(post, running, &mut world);
                        if post {
                            bridge::asides(&mut world);
                        }
                        ended
                    };
                    written(host, ended);
                    shares::moved(host);
                    if post {
                        entities::ticked();
                        here::ticked(host);
                        told::ticked(host);
                        says::under(&mut *host);
                        chunks_came(host);
                    }
                }

                /// Whether the mod has entities that live (types.rs): then the ticks of all are told of (entity_tick_pre).
                fn entity_tick_listened(&self, _: &mut dyn ServerHost, event: &mut EntityTickListenedEvent) {
                    event.listened |= types::ENTITIES.iter().any(|e| e.1);
                }

                /// One that lives is about to tick: its Java says what it means to do, which its body in Horizon then does.
                fn entity_tick_pre(&self, host: &mut dyn ServerHost, event: &mut EntityTickPreEvent<'_>) -> Flow {
                    if types::ENTITIES.iter().any(|e| e.1 && e.0 == event.kind) {
                        if let Some(entity) = host.entity(event.entity) {
                            own_tick(host, entity);
                        }
                    }
                    Flow::Continue
                }

                /// One of the mod's own types is in the level no more: its Java hears of it at its next turn.
                fn entity_leave_level(&self, _: &mut dyn ServerHost, event: &mut EntityLeaveLevelEvent<'_>) {
                    if types::ENTITIES.iter().any(|e| e.1 && e.0 == event.kind) {
                        entities::sized(event.entity, None);
                        bridge::entity_left(event.entity);
                    }
                }

                /// The size of one that lives: the mod's, not the mob's its type copies.
                fn entity_size(&self, host: &dyn Host, event: &mut EntitySizeEvent<'_>) {
                    if let Some(own) = living_type(host, event.entity) {
                        *event.size = entities::size(event.entity.id()).unwrap_or(own.2);
                    }
                }

                /// One that never burns takes no harm of fire (EntityType.fireImmune); then what the mod's listeners say of it.
                fn entity_invulnerability_check(&self, side: LevelSide<'_>, event: &mut EntityInvulnerabilityCheckEvent<'_>) {
                    if types::ENTITIES.iter().any(|e| e.1 && e.5 && e.0 == event.kind) {
                        event.invulnerable |= BURNING.lock().unwrap_or_else(|e| e.into_inner()).iter().flatten().any(|kind| kind == event.source.damage_type);
                    }
                    if let LevelSide::Server(_) = side {
                        events::invulnerable(event);
                    }
                }

                /// The sounds of the mob that a type of the mod's copies, where one of the mod's stands: its own instead, or none.
                fn play_level_sound_at_position(&self, side: HostSide<'_>, event: &mut PlayLevelSoundAtPositionEvent<'_>) -> Flow {
                    let heard = event.sound.to_string();
                    let Some(what) = heard.strip_prefix("minecraft:entity.wandering_trader.") else {
                        return Flow::Continue;
                    };
                    let HostSide::Server(host) = side else {
                        return Flow::Continue;
                    };
                    let there = event.level.entities_in(&*host, event.position.map(|v| v - 0.01), event.position.map(|v| v + 0.01)).unwrap_or_default();
                    let own = there.into_iter().filter(|e| e.position(&*host) == Some(event.position)).find_map(|e| living_type(&*host, e));
                    let Some((_, sounds)) = own.and_then(|own| types::ENTITY_SOUNDS.iter().find(|s| s.0 == own.0)) else {
                        return Flow::Continue;
                    };
                    let instead = match what {
                        "ambient" => sounds[0],
                        "hurt" => sounds[1],
                        "death" => sounds[2],
                        _ => "",
                    };
                    match Identifier::parse(instead) {
                        Ok(id) if !instead.is_empty() => {
                            *event.sound = id;
                            Flow::Continue
                        }
                        _ => Flow::Cancel,
                    }
                }

                /// A player's use of an item of the mod's begins when its own code begins it (Item.use's startUsingItem, entities.rs), not by itself.
                fn living_entity_use_item_start(&self, side: HostSide<'_>, event: &mut LivingEntityUseItemStartEvent<'_>) -> Flow {
                    let HostSide::Server(host) = side else {
                        return Flow::Continue;
                    };
                    let id = event.stack.item().id(&*host);
                    let own = types::USED_ITEMS.iter().any(|u| u.1 & 18 == 18 && u.0 == id);
                    if own && event.entity.is_none() && !entities::USING.load(std::sync::atomic::Ordering::Relaxed) { Flow::Cancel } else { Flow::Continue }
                }

                /// And at its end, what its own code leaves of it (finishUsingItem).
                fn living_entity_use_item_finish(&self, side: HostSide<'_>, event: &mut LivingEntityUseItemFinishEvent<'_>) {
                    let HostSide::Server(host) = side else {
                        return;
                    };
                    let id = event.stack.item().id(&*host);
                    if event.entity.is_some() || !types::USED_ITEMS.iter().any(|u| u.1 & 256 != 0 && u.0 == id) {
                        return;
                    }
                    let slot = if event.hand == Hand::Off { 40 } else { held_slot(&*host) };
                    if let Some((_, Some(left))) = does(host, bridge::Does { what: 2, slot, number: 0, entity: 0, state: String::new(), at: [0; 3] }, true) {
                        *event.result = ItemStack::from_nbt(&*host, &left);
                    }
                }

                /// The enchantments the game sees on a stack of the mod's (IItemExtension.getAllEnchantments): a tool's modules give it theirs.
                fn get_enchantment_level(&self, event: &mut GetEnchantmentLevelEvent<'_>) {
                    enchantments(event);
                }

                /// An anvil with a thing of the mod's on its left and something on its right: what its Java makes of the two, for its items say themselves what mends them and which
                /// enchantments they take, and Horizon goes by its data alone. On either side: a client makes it by itself, and shows that.
                fn anvil_update(&self, side: HostSide<'_>, event: &mut AnvilUpdateEvent<'_>) -> Flow {
                    let host: &dyn Host = match &side {
                        HostSide::Server(host) => &**host,
                        HostSide::Client(host) => &**host,
                    };
                    if !event.update.left.item().id(host).starts_with("{MOD}:") {
                        return Flow::Continue;
                    }
                    let (left, right) = (event.update.left.to_nbt(host), event.update.right.as_ref().and_then(|right| right.to_nbt(host)));
                    let (Some(left), Some(right)) = (left, right) else {
                        return Flow::Continue;
                    };
                    let creative = host.player(event.player).and_then(|p| p.is_creative(host)) == Some(true);
                    let Some((made, cost, material)) = bridge::anvil(&left, &right, event.update.name.as_deref(), creative, &mut |question: &[u16]| asked(host, question)) else {
                        return Flow::Continue;
                    };
                    if let Some(made) = &made {
                        event.update.output = ItemStack::from_nbt(host, made);
                        if event.update.output.is_none() {
                            bridge::said(format!("what an anvil makes of the mod's isn't a stack Horizon reads: {made:?}"));
                        }
                    } else {
                        event.update.output = None;
                    }
                    event.update.xp_cost = cost;
                    event.update.material_cost = material;
                    Flow::Continue
                }

                /// What a stack changes of whoever has it (NeoForge's ItemAttributeModifierEvent).
                fn item_attribute_modifier(&self, event: &mut ItemAttributeModifierEvent<'_>) {
                    attributes(event);
                }

                /// A player is about to break a block with an item of the mod's (Item.mineBlock), as the game tells the item before the block goes; not one in creative.
                fn break_block(&self, host: &mut dyn ServerHost, event: &mut BreakBlockEvent<'_>) -> Flow {
                    let slot = held_slot(&*host);
                    let player = host.players().acting_player().filter(|p| p.is_creative(&*host) != Some(true));
                    let held = player.and_then(|p| host.living(p.entity())).and_then(|l| l.hand_item(&*host, Hand::Main)).map(|s| s.item().id(&*host));
                    if !event.cancelled && held.is_some_and(|id| types::USED_ITEMS.iter().any(|u| u.1 & 2048 != 0 && u.0 == id)) {
                        let state = host.block_state_string(event.state).map(without_arms).unwrap_or_default();
                        does(host, bridge::Does { what: 5, slot, number: 0, entity: 0, state, at: event.pos }, false);
                    }
                    Flow::Continue
                }

                /// An enderman is about to put its block down: none on those of the mod's that NeoForge's tag for it holds (types.rs, BARE).
                fn entity_place(&self, host: &mut dyn ServerHost, event: &mut EntityPlaceEvent) -> Flow {
                    let on = host.block_state_string(event.placed_against).is_some_and(|state| types::BARE.contains(&state.split('[').next().unwrap_or("")));
                    let enderman = on && event.placer.and_then(|placer| placer.kind(&*host)).is_some_and(|kind| kind.id(&*host) == "minecraft:enderman");
                    if enderman { Flow::Cancel } else { Flow::Continue }
                }

                /// Whether a player's tool gets a block's drops: as one of the mod's has it (says.rs).
                fn player_harvest_check(&self, side: HostSide<'_>, event: &mut PlayerHarvestCheckEvent) {
                    says::harvests(side, event);
                }

                /// A player begins to break a block: one of the mod's may do something of it (says.rs).
                fn left_click_block(&self, host: &mut dyn ServerHost, event: &mut LeftClickBlockEvent) -> Flow {
                    if let Flow::Cancel = events::hits(host, event) {
                        return Flow::Cancel;
                    }
                    says::attacked(host, event);
                    Flow::Continue
                }

                /// An enderman is looked at: it minds unless what the player wears hides their eyes (says.rs).
                fn enderman_anger(&self, host: &dyn Host, event: &mut EndermanAngerEvent) -> Flow {
                    if says::hidden(host, event) { Flow::Cancel } else { Flow::Continue }
                }

                /// Those of the mod's that stay when no player is near (says.rs).
                fn mob_despawn(&self, host: &dyn Host, event: &mut MobDespawnEvent<'_>) {
                    if says::stays(host, event.kind, event.mob.entity().id()) {
                        *event.result = Despawn::Deny;
                    }
                }

                /// How fast a player breaks a block: with a tool of the mod's, as its class has it (says.rs); one of the mod's, as its own code has it (Block.getDestroyProgress): not at all one
                /// its security keeps, slower one that radiates.
                fn player_break_speed(&self, mut side: HostSide<'_>, event: &mut PlayerBreakSpeedEvent) -> Flow {
                    says::tool_speed(
                        match &mut side {
                            HostSide::Server(host) => HostSide::Server(&mut **host),
                            HostSide::Client(host) => HostSide::Client(*host),
                        },
                        event,
                    );
                    let share = match side {
                        HostSide::Server(host) => {
                            let own = host.dimension();
                            let level = host.level(own);
                            let state = level.and_then(|l| l.block_state(&*host, event.pos)).and_then(|s| host.block_state_string(s)).map(without_arms);
                            if !state.is_some_and(|s| s.starts_with("{MOD}:")) {
                                return Flow::Continue;
                            }
                            let who = host.players().server_players().into_iter().find(|p| p.entity().id() == event.player);
                            let name = who.and_then(|p| Some((p.uuid(), p.name(&*host)?)));
                            name.and_then(|who| bridge::breaking(who, event.pos, 1, &mut |question: &[u16]| answer(&mut *host, level, Some(own), question, false)))
                        }
                        HostSide::Client(host) => {
                            let who = host.local_player().filter(|p| p.entity().id() == event.player);
                            let state = who.and_then(|p| p.level(&*host)).and_then(|l| l.block_state(&*host, event.pos)).and_then(|s| host.block_state_string(s)).map(without_arms);
                            if !state.is_some_and(|s| s.starts_with("{MOD}:")) {
                                return Flow::Continue;
                            }
                            let name = who.and_then(|p| Some((p.uuid(), p.name(&*host)?)));
                            name.and_then(|who| bridge::breaking(who, event.pos, 2, &mut draws::client(&*host)))
                        }
                    };
                    match share {
                        Some(share) if share <= 0.0 => return Flow::Cancel,
                        Some(share) => event.new_speed *= share,
                        None => {}
                    }
                    Flow::Continue
                }

                /// The mod's own commands, in the server's (bridge.rs, commands).
                fn register_commands(&self, host: &mut dyn ServerHost, event: &mut RegisterCommandsEvent<'_>) {
                    let dimension = host.dimension();
                    let level = host.level(dimension);
                    for (allowed, usage) in bridge::commands(&mut |question: &[u16]| answer(&mut *host, level, Some(dimension), question, false)) {
                        // A kind of the package's own (JavaArgument) goes by its whole name.
                        event.commands.push(Command::op(&usage.replace(":java_", ":{MOD}:java_"), allowed));
                    }
                }

                /// One of them: what Horizon found in what was typed, given the mod's code for it.
                fn run_mod_command(&self, host: &mut dyn ServerHost, event: &mut RunModCommandEvent<'_>) -> Flow {
                    let words = event.command.literals.join(" ");
                    let (mut given, dimension) = (String::new(), event.command.dimension.id(&*host).unwrap_or_default());
                    for argument in &event.command.arguments {
                        let value = match &argument.value {
                            CommandArgumentValue::String(text) => text.clone(),
                            // One of the package's own kinds (JavaArgument), as it was typed.
                            CommandArgumentValue::Custom { value, .. } => value.clone(),
                            CommandArgumentValue::Long(n) => n.to_string(),
                            CommandArgumentValue::Integer(n) => n.to_string(),
                            CommandArgumentValue::Number(n) => n.to_string(),
                            CommandArgumentValue::Boolean(yes) => yes.to_string(),
                            CommandArgumentValue::Player(p) => p.entity().id().to_string(),
                            CommandArgumentValue::Players(all) => all.iter().map(|p| p.entity().id().to_string()).collect::<Vec<_>>().join(" "),
                            CommandArgumentValue::Entity(e) => e.id().to_string(),
                            CommandArgumentValue::Entities(all) => all.iter().map(|e| e.id().to_string()).collect::<Vec<_>>().join(" "),
                            CommandArgumentValue::BlockPos(at) => format!("{} {} {}", at[0], at[1], at[2]),
                            CommandArgumentValue::Vec3(at) => format!("{} {} {}", at[0], at[1], at[2]),
                            CommandArgumentValue::Id(id) => id.to_string(),
                            CommandArgumentValue::ColumnPos(at) => format!("{} {}", at[0], at[1]),
                            CommandArgumentValue::Dimension(level) => level.dimension().id(&*host).unwrap_or_default(),
                            _ => continue,
                        };
                        given.push_str(&format!("{}\\t{}\\n", argument.name, value.replace('\\n', " ")));
                    }
                    let player = if let CommandSource::Player { .. } = event.source { host.players().acting_player() } else { None };
                    let who = player.and_then(|p| Some((p.uuid(), p.name(&*host)?))).unwrap_or((0, String::new()));
                    let allowed = event.source.permission() as i32;
                    let level = host.level(&dimension);
                    let why = bridge::command(who, allowed, event.command.position, words, given, &mut |question: &[u16]| answer(&mut *host, level, Some(&dimension), question, true));
                    if !why.is_empty() {
                        entities::command_fails(host, &why);
                    }
                    Flow::Cancel
                }

                fn server_tick_rate_changed(&self, host: &mut dyn ServerHost, _: &mut ServerTickRateChangedEvent) {
                    entities::TICK_RATE.store(host.tick_stats().0.to_bits(), std::sync::atomic::Ordering::Relaxed);
                }

                /// Which hand a player's main one is, as their client says, at each change and before they are in.
                fn client_information_updated(&self, _: &mut dyn ServerHost, event: &mut ClientInformationUpdatedEvent<'_>) {
                    entities::main_hand(event.player, event.new.main_hand == MainHand::Left);
                }

                /// A player joined: the mod's Java knows their name from now on.
                fn player_logged_in(&self, host: &mut dyn ServerHost, event: &mut PlayerLoggedInEvent<'_>) {
                    bridge::joined(event.player, event.name);
                    count_guests(host, None);
                    if !plays_here(&*host, event.player) {
                        told::joined(host, event.player);
                    }
                    events::of_player(host, "logged_in", event.player, event.name, &[]);
                }

                /// Whether one breathes: not in the mod's own fluids (says.rs, breathes).
                fn living_breathe(&self, {BREATHES}) {
                    if !says::breathes({BREATHER}) {
                        event.can_breathe = false;
                    }
                }

                fn player_logged_out(&self, host: &mut dyn ServerHost, event: &mut PlayerLoggedOutEvent<'_>) {
                    events::of_player(host, "logged_out", event.player, event.name, &[]);
                    count_guests(host, Some(event.player));
                    told::left(Some(event.player));
                }

                /// An entity is shown to a player, or no more: those whose game is another than this one are told what one of the mod's own shows its clients (HorizonAfar.entity), and what of the
                /// mod's another wears (told.rs).
                fn player_start_tracking(&self, host: &mut dyn ServerHost, event: &mut PlayerStartTrackingEvent<'_>) {
                    entity_shown(host, event.kind, event.player, event.name, event.entity, true);
                }

                fn player_stop_tracking(&self, host: &mut dyn ServerHost, event: &mut PlayerStopTrackingEvent<'_>) {
                    entity_shown(host, event.kind, event.player, event.name, event.entity, false);
                }

                /// A chunk went to a player: those whose game is another than this one are told of the mod's block entities in it (HorizonAfar.chunk).
                fn chunk_sent(&self, host: &mut dyn ServerHost, event: &mut ChunkSentEvent) {
                    if plays_here(&*host, event.player.uuid()) {
                        return;
                    }
                    let (level, [x, z]) = (event.chunk.level(), event.chunk.pos());
                    let Some((min, height)) = level.height(&*host) else {
                        return;
                    };
                    let there = level.block_entities(&*host, [x << 4, min, z << 4], [(x << 4) + 16, min + height, (z << 4) + 16]).unwrap_or_default();
                    let places: Vec<String> = there.iter().filter(|b| b.id.starts_with("{MOD}:")).map(|b| b.pos.map(|n| n.to_string()).join(" ")).collect();
                    if places.is_empty() {
                        return;
                    }
                    let who = (event.player.uuid(), event.player.name(&*host).unwrap_or_default());
                    let dimension = level.dimension().id(&*host);
                    bridge::chunk_sent(who, places.join(" "), &mut |question: &[u16]| answer(&mut *host, Some(level), dimension.as_deref(), question, false));
                }

                fn player_respawned(&self, host: &mut dyn ServerHost, event: &mut PlayerRespawnedEvent<'_>) {
                    events::of_player(host, "respawned", event.player, event.name, &[]);
                }

                fn player_changed_dimension(&self, host: &mut dyn ServerHost, event: &mut PlayerChangedDimensionEvent<'_>) {
                    events::of_player(host, "changed_dimension", event.player, event.name, &[("from", event.from), ("to", event.to)]);
                }

                /// A player's tick, on the server, before it and after (events.rs): the mod's listeners hear of it.
                fn player_tick_pre(&self, side: HostSide<'_>, event: &mut PlayerTickPreEvent) {
                    if let HostSide::Server(host) = side {
                        events::player_ticked(host, event.player, false);
                    }
                }

                fn player_tick_post(&self, side: HostSide<'_>, event: &mut PlayerTickPostEvent) {
                    if let HostSide::Server(host) = side {
                        events::player_ticked(host, event.player, true);
                        says::glides(host, event.player);
                        entities::flies(host, event.player);
                        entities::swims(&*host, event.player, false);
                    }
                }

                /// What befalls a player, as the mod's listeners leave it (events.rs).
                fn living_fall(&self, context: &dyn LoopContext, event: &mut LivingFallEvent<'_>) -> Flow {
                    if context.side() == LoopSide::Server { events::fall(event) } else { Flow::Continue }
                }

                fn living_jump_power(&self, context: &dyn LoopContext, event: &mut LivingJumpPowerEvent<'_>) {
                    if context.side() == LoopSide::Client {
                        events::jump(event);
                    }
                }

                fn living_incoming_damage(&self, _: &mut dyn LevelRandomHost, event: &mut LivingIncomingDamageEvent<'_>) -> Flow {
                    if says::hurt(event) { Flow::Cancel } else { events::incoming_damage(event) }
                }

                fn living_death(&self, host: &mut dyn ServerHost, event: &mut LivingDeathEvent<'_>) -> Flow {
                    if says::survives(host, event) {
                        return Flow::Cancel;
                    }
                    match says::dies(host, event) {
                        Some(true) => Flow::Continue,
                        Some(false) => Flow::Cancel,
                        None => events::death(host, event),
                    }
                }

                /// One of the mod's own was harmed: what its class does of it (says.rs).
                fn living_damage_post(&self, _: &mut dyn LevelRandomHost, event: &mut LivingDamagePostEvent<'_>) {
                    events::hurt(event);
                    if let Some(entity) = u32::try_from(event.entity).ok().filter(|_| event.source.causing >= 0) {
                        entities::struck(entity);
                    }
                    says::harmed(event);
                }

                /// What one picks of one of the mod's own (says.rs).
                fn player_pick_item(&self, host: &mut dyn ServerHost, event: &mut PlayerPickItemEvent<'_>) -> Flow {
                    if event.from_entity && says::picked(host, event.player, event.entity_id) { Flow::Cancel } else { Flow::Continue }
                }

                fn item_crafted(&self, host: &mut dyn ServerHost, event: &mut ItemCraftedEvent<'_>) {
                    events::crafted(host, event);
                }

                fn chunk_ticket_level_updated(&self, host: &mut dyn ServerHost, event: &mut ChunkTicketLevelUpdatedEvent) {
                    events::chunk_ticket(host, event);
                }

                fn client_tick_pre(&self, host: &mut dyn ClientHost, _: &mut ClientTickPreEvent) {
                    from_server(&*host);
                    if away() && told::data_came() {
                        let keys = host.item_keys();
                        name_items(&*host, keys);
                        bridge::data_received(&mut draws::client(&*host));
                    }
                    if let Some(player) = host.local_player() {
                        entities::swims(&*host, player, true);
                    }
                    events::of_client(host, "client_tick_pre");
                }

                /// What drives one who swims, by NeoForge's attribute (entities.rs, swims).
                fn living_speed(&self, context: &dyn LoopContext, event: &mut LivingSpeedEvent<'_>) {
                    event.speed = entities::swum(event.entity, context.side() == LoopSide::Client, event.speed);
                }

                fn client_player_logging_in(&self, host: &mut dyn ClientHost, _: &mut ClientPlayerLoggingInEvent) {
                    // A server that runs in this very program is the one its client is on.
                    let away = !SERVES.load(std::sync::atomic::Ordering::Relaxed);
                    AWAY.store(away, std::sync::atomic::Ordering::Relaxed);
                    another_level(&*host);
                    client_of(host, away);
                    events::of_client(host, "client_logged_in");
                }

                fn client_player_logging_out(&self, host: &mut dyn ClientHost, _: &mut ClientPlayerLoggingOutEvent) {
                    events::of_client(host, "client_logged_out");
                    if AWAY.swap(false, std::sync::atomic::Ordering::Relaxed) {
                        screens::afar(None);
                        told::gone();
                        DOWN.lock().unwrap_or_else(|e| e.into_inner()).clear();
                        bridge::client_of(None, false, &mut draws::client(&*host));
                    }
                }

                fn client_player_clone(&self, host: &mut dyn ClientHost, _: &mut ClientPlayerCloneEvent) {
                    if another_level(&*host) && away() {
                        client_of(host, true);
                    }
                    events::of_client(host, "client_clone");
                }

                fn mouse_scrolling(&self, host: &mut dyn ClientHost, event: &mut MouseScrollingEvent) -> Flow {
                    events::scrolled(host, event)
                }

                /// A player died, or left the End, and is another entity since.
                fn player_clone(&self, _: &mut dyn ServerHost, event: &mut PlayerCloneEvent<'_>) {
                    bridge::cloned(event.player, event.was_death);
                }

            """, """
                /// The mod's config files (NeoForge's registerConfig), each written in `config/` as NeoForge writes a new one where there is none; asked by the window for its own kinds and by a server
                /// for each world. One read before the mod itself loads ("startup") isn't offered: what it says of the items is in the content already, as `dump` found it.
                fn register_configs(&self, _: HostSide<'_>, event: &mut RegisterConfigsEvent<'_>) {
                    for (kind, file, text) in bridge::configs() {
                        let kind = match kind.as_str() {
                            "client" => ConfigKind::Client,
                            "common" => ConfigKind::Common,
                            "server" => ConfigKind::Server,
                            _ => continue,
                        };
                        event.configs.push(Config::new("{MOD}", kind, &text).file(&file));
                    }
                }

                /// One of them was read: its values in place of the defaults the mod loaded with, then ModConfigEvent.Loading.
                fn config_loading(&self, _: HostSide<'_>, event: &mut ConfigLoadingEvent<'_>) {
                    if event.config.mod_id == "{MOD}" {
                        told::setting(event.config);
                        bridge::config(&event.config.file, &event.config.text, false);
                    }
                }

                /// The player changed one as the game runs, or the mod's own code did.
                fn config_reloading(&self, _: HostSide<'_>, event: &mut ConfigReloadingEvent<'_>) {
                    if event.config.mod_id == "{MOD}" {
                        told::setting(event.config);
                        bridge::config(&event.config.file, &event.config.text, true);
                    }
                }

                /// The server has opened its world, nothing ticking yet: the mod's Java is given back what the world keeps of it
                /// (WORLD_KEEPS), and told what NeoForge tells of a server that starts (bridge.rs, server_started).
                fn server_started(&self, host: &mut dyn ServerHost, _: &mut ServerStartedEvent) {
                    entities::forget_bars(host);
                    SERVES.store(true, std::sync::atomic::Ordering::Relaxed);
                    let kept = match WORLD_KEEPS.get_existing(host.attachments(), Holder::Level) {
                        Ok(kept) => kept,
                        Err(e) => {
                            bridge::said(format!("what the world keeps of the mod's can't be read: {e:?}"));
                            None
                        }
                    };
                    let dimension = host.dimension();
                    let level = host.level(dimension);
                    let mut world = |question: &[u16]| answer(&mut *host, level, Some(dimension), question, false);
                    bridge::server_started(kept, &mut world);
                    says::turns(&*host);
                }

                /// The server is about to stop, its worlds about to be saved a last time: the mod's Java told, and each of its
                /// block entities' compounds as it is now, with what the world keeps of it.
                fn server_stopping(&self, host: &mut dyn ServerHost, _: &mut ServerStoppingEvent) {
                    let dimension = Some(OVERWORLD);
                    let level = host.level(OVERWORLD);
                    let ended = {
                        let mut world = |question: &[u16]| answer(&mut *host, level, dimension, question, false);
                        bridge::server_stopping(&mut world)
                    };
                    written(host, ended);
                }

                /// It has stopped: nothing of its world stays for the next one, opened in the same game.
                fn server_stopped(&self, host: &mut dyn ServerHost, _: &mut ServerStoppedEvent) {
                    SERVES.store(false, std::sync::atomic::Ordering::Relaxed);
                    bridge::server_stopped(&mut |question: &[u16]| answer(&mut *host, None, None, question, false));
                    entities::tickets_gone();
                    here::gone();
                    told::left(None);
                    events::gone();
                }

                /// Before a level of the server's ticks (NeoForge's LevelTickEvent.Pre): level_tick. A client's level: nothing,
                /// the mod's client side doesn't run here.
                fn level_tick_pre(&self, side: HostSide<'_>, event: &mut LevelTickPreEvent) {
                    if let HostSide::Server(host) = side {
                        level_tick(host, event.level, false);
                    }
                }

                /// What is stepped on, what is hit by something thrown, what smokes and sparks now and then: the mod's blocks do something of it (blocks.rs).
                fn block_step_on(&self, event: &mut BlockStepOnEvent<'_>) {
                    blocks::stepped(event);
                }

                /// A player over something on the ground (ItemEntityPickupEvent.Pre).
                fn item_picked_up(&self, host: &mut dyn ServerHost, event: &mut ItemPickedUpEvent<'_>) {
                    events::picks_up(host, event);
                }

                /// How wide one sees for what they do (ComputeFovModifierEvent), the keys they go by (MovementInputUpdateEvent).
                fn compute_fov_modifier(&self, host: &dyn ClientHost, event: &mut ComputeFovModifierEvent<'_>) {
                    events::fov(host, event);
                }

                fn movement_input(&self, host: &dyn ClientHost, event: &mut MovementInputEvent) {
                    events::movement(host, event);
                }

                fn hears_projectile_impacts(&self, _: &dyn Host, event: &mut HearsProjectileImpactsEvent) {
                    event.hears |= blocks::is_shot_at() || events::heard("impact");
                }

                /// The mod's listeners first (ProjectileImpactEvent), then its block that is hit.
                fn projectile_impact(&self, host: &mut dyn ServerHost, event: &mut ProjectileImpactEvent<'_>) -> Flow {
                    let flow = events::impact(host, event);
                    blocks::shot(&*host, event);
                    flow
                }

                fn block_animate_tick(&self, host: &mut dyn ClientHost, event: &mut BlockAnimateTickEvent<'_>) {
                    blocks::animated(&*host, event);
                }

                /// After it (.Post).
                fn level_tick_post(&self, side: HostSide<'_>, event: &mut LevelTickPostEvent) {
                    if let HostSide::Server(host) = side {
                        blocks::turn_ends(host, event.level);
                        if let Some(dimension) = event.level.dimension().id(&*host).map(|d| d.to_string()) {
                            events::hurts_told(host, event.level, &dimension);
                        }
                        level_tick(host, event.level, true);
                    }
                }

                /// The server's data packs were read, as the world opens (before its chunks and players) or on /reload: the
                /// mod's Java takes its recipes, its tags and what else it asks of them from here (bridge.rs, data_loaded;
                /// `data`), and its listeners run. No level answers yet. What a client gets of them later, in single player
                /// the same data, changes nothing here.
                fn tags_updated(&self, side: HostSide<'_>, event: &mut TagsUpdatedEvent) {
                    if let (HostSide::Server(host), TagsUpdateCause::ServerDataLoad { reload }) = (side, event.cause) {
                        let keys = host.item_keys();
                        name_items(&*host, keys);
                        *BURNING.lock().unwrap_or_else(|e| e.into_inner()) = None;
                        let mut world = |question: &[u16]| if of_other_registry(question) { None } else { answer(&mut *host, None, None, question, false) };
                        bridge::data_loaded(reload, &mut world);
                        events::reloaded();
                        if reload {
                            told::reloaded(host);
                        }
                    }
                }

                /// One who plays from another game is to have this server's recipes of the types the mod's Java reads: its own, the furnace's and the crafting table's (HorizonRecipes.types).
                fn datapack_sync(&self, host: &mut dyn ServerHost, event: &mut DatapackSyncEvent<'_>) {
                    if plays_here(&*host, event.player.uuid()) {
                        return;
                    }
                    for kind in types::RECIPE_SERIALIZERS.iter().map(|s| s.1).chain(["minecraft:smelting", "minecraft:crafting"]) {
                        if !event.recipe_types.iter().any(|known| known == kind) {
                            event.recipe_types.push(kind.to_string());
                        }
                    }
                }

                fn recipes_received(&self, _: &mut dyn ClientHost, _: &mut RecipesReceivedEvent<'_>) {
                    told::recipes_came();
                }

                /// The advancements that a trigger of the mod's own has a part in: Horizon passes over a content file that names one, and takes them here.
                fn data_pack_files(&self, _: &mut dyn ServerHost, event: &mut mod_api::DataPackFilesEvent<'_>) {
                    event.files.extend(types::ADVANCEMENTS.iter().map(|&(file, text)| (file.to_owned(), text.as_bytes().to_vec())));
                }

                /// The names of the item, block and fluid tags of the data, as a server reads it: Horizon says what a tag holds, not which tags
                /// there are, and the mod's Java looks for all those one of the game's items is in (HorizonTags.tags).
                fn add_server_reload_listeners(&self, _: &dyn Host, event: &mut AddServerReloadListenersEvent<'_>) {
                    for (n, registry) in TAGGED.iter().enumerate() {
                        let (Ok(name), Ok(files)) = (Identifier::try_from(format!("{MOD}:horizon_port/tag_names/{registry}")), FileToIdConverter::json(&format!("tags/{registry}"))) else {
                            continue;
                        };
                        if let Err(e) = event.listeners.add_listener(name, files, std::sync::Arc::new(TagNames(n))) {
                            bridge::said(format!("the names of the data's {registry} tags won't be known: {e}"));
                        }
                    }
                }

                /// A player's click on a block begins: one who crouches uses it all the same when what they hold says so (doesSneakBypassUse,
                /// types.rs), as the game has it; and on the server, the other hand of a click the mod's Java took does nothing more (`took`).
                fn right_click_block(&self, side: HostSide<'_>, event: &mut RightClickBlockEvent<'_>) -> Flow {
                    match side {
                        HostSide::Server(host) => {
                            if event.click.hand == Hand::Off && took(&*host, event.click.player) {
                                *event.cancellation_result = InteractionResult::Consume;
                                return Flow::Cancel;
                            }
                            if bypasses(&*host, event.click.player, event.click.pos) {
                                *event.use_block = TriState::True;
                            }
                            if events::heard("right_click_block") {
                                let player = host.player(event.click.player);
                                let (level, name) = (player.and_then(|p| p.level(&*host)), player.and_then(|p| p.name(&*host)).unwrap_or_default());
                                let dimension = level.and_then(|l| l.dimension().id(&*host)).map(|d| d.to_string());
                                let Some(about) = events::clicked(&*host, &name, event.click) else {
                                    return Flow::Continue;
                                };
                                let done = bridge::event("right_click_block", about, &mut |question: &[u16]| answer(&mut *host, level, dimension.as_deref(), question, false));
                                return clicked(event, done);
                            }
                        }
                        HostSide::Client(host) => {
                            if bypasses(&*host, event.click.player, event.click.pos) {
                                *event.use_block = TriState::True;
                            }
                            if events::heard("right_click_block") {
                                let Some(about) = events::clicked(&*host, "", event.click) else {
                                    return Flow::Continue;
                                };
                                let done = bridge::client_event("right_click_block", about, &mut draws::client(&*host));
                                return clicked(event, done);
                            }
                        }
                    }
                    Flow::Continue
                }

                /// A player's client goes on with a click the mod's Java took, using the item in the air: it is over (`took`).
                fn right_click_item(&self, side: HostSide<'_>, event: &mut RightClickItemEvent<'_>) -> Flow {
                    if let HostSide::Server(host) = side {
                        if took(&*host, event.click.player) {
                            *event.cancellation_result = InteractionResult::Consume;
                            return Flow::Cancel;
                        }
                        if let Some(result) = events::uses(host, event.click.hand) {
                            *event.cancellation_result = result;
                            return Flow::Cancel;
                        }
                    }
                    Flow::Continue
                }

                /// A player uses a being: the mod's listeners first.
                fn entity_interact(&self, side: HostSide<'_>, event: &mut EntityInteractEvent<'_>) -> Option<InteractionResult> {
                    let HostSide::Server(host) = side else {
                        return None;
                    };
                    events::interacts(host, event.entity, event.hand, None)
                }

                /// What one leaves as they die (events.rs).
                fn living_drops(&self, host: &mut dyn ServerHost, event: &mut LivingDropsEvent<'_>) -> Flow {
                    events::drops(host, event)
                }

                /// A stack's whole tooltip (events.rs).
                fn item_tooltip(&self, host: &dyn ClientHost, event: &mut ItemTooltipEvent<'_>) {
                    events::tooltip(host, event);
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

                /// A key held repeats (screens.rs, key_repeats).
                fn input_key(&self, host: &mut dyn ClientHost, event: &mut InputKeyEvent<'_>) {
                    if event.action == KeyAction::Repeat {
                        screens::key_repeats(host, event.key);
                    }
                }

                /// A tick of the client's, and a frame begun: what the mod's own screens move by (screens.rs).
                fn client_tick_post(&self, host: &mut dyn ClientHost, _: &mut ClientTickPostEvent) {
                    screens::ticked(host);
                    screens::keys_ticked(host);
                    draws::ticked(host);
                    events::of_client(host, "client_tick_post");
                    send_mail(host);
                }

                fn render_frame_pre(&self, host: &mut dyn ClientHost, event: &mut RenderFramePreEvent) {
                    from_server(&*host);
                    screens::frame(event.partial_tick);
                }

                /// The slots of a machine's menu are drawn: what the mod's own screen has over them.
                fn screen_render_foreground(&self, host: &dyn ClientHost, event: &mut ScreenRenderForegroundEvent<'_>) {
                    screens::over(host, event.screen, &mut *event.draw);
                }

                /// The mouse and the keys over the mod's own screen: taken by it, or Horizon's.
                /// What players wear of the mod's, drawn over them by its own code (draws.rs, Over), and what of their body that hides.
                fn register_entity_layers(&self, _: &RegistrationContext, event: &mut RegisterEntityLayersEvent<'_>) {
                    draws::layers(event.layers);
                }

                fn render_arm(&self, _: &dyn ClientHost, event: &mut RenderArmEvent<'_>) -> Flow {
                    taken(draws::arm(event))
                }

                fn render_living_pre(&self, _: &dyn ClientHost, event: &mut RenderLivingPreEvent<'_>) -> Flow {
                    draws::hides(event);
                    Flow::Continue
                }

                /// How the mod's own fluids look in the world (types.rs, FLUIDS).
                fn register_fluid_models(&self, _: &RegistrationContext, event: &mut RegisterFluidModelsEvent<'_>) {
                    for &(fluid, still, flowing, overlay) in types::FLUIDS {
                        let mut model = FluidModel::default();
                        model.fluid = fluid.to_string();
                        model.still = Some(still.to_string());
                        model.flowing = Some(flowing.to_string());
                        model.overlay = overlay.map(str::to_string);
                        event.models.push(model);
                    }
                }

                /// What the mod draws over the world (screens.rs, layer): its place as the game starts, and each frame.
                fn register_gui_layers(&self, _: &RegistrationContext, event: &mut RegisterGuiLayersEvent<'_>) {
                    screens::layers(event.layers);
                }

                fn gui_layer_pre(&self, host: &dyn ClientHost, event: &mut GuiLayerPreEvent<'_>) -> Flow {
                    if events::layer(host, event.layer) { Flow::Cancel } else { Flow::Continue }
                }

                fn gui_layer_draw(&self, host: &dyn ClientHost, event: &mut GuiLayerDrawEvent<'_>) {
                    screens::layer(host, event.layer, &mut *event.draw);
                }

                /// The mod's own screen in the place of Horizon's chest, over a menu with no block (here.rs).
                fn screen_render_pre(&self, host: &dyn ClientHost, event: &mut ScreenRenderPreEvent<'_>) -> Flow {
                    taken(screens::whole(host, event.screen, &mut *event.draw))
                }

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

                /// A click in a menu of the mod's with no block (here.rs).
                fn menu_clicked(&self, host: &mut dyn ServerHost, event: &mut MenuClickedEvent) {
                    here::clicked(host, event);
                }

                /// A player right-clicks one of the mod's own entities: its Java answers (bridge.rs, entity_interacts).
                fn entity_interact_specific(&self, host: &mut dyn ServerHost, event: &mut EntityInteractSpecificEvent<'_>) -> Flow {
                    if events::interacts(host, event.entity, Hand::Main, Some(event.location)).is_some() {
                        return Flow::Cancel;
                    }
                    if !types::ENTITIES.iter().any(|e| e.0 == event.kind) {
                        return Flow::Continue;
                    }
                    let Some(player) = host.players().acting_player() else {
                        return Flow::Continue;
                    };
                    let (level, dimension) = (player.level(&*host), host.dimension());
                    let Some(who) = them(&*host, player, Hand::Main) else {
                        return Flow::Continue;
                    };
                    let done = bridge::entity_interacts(event.entity, who, event.location, &mut |question: &[u16]| answer(&mut *host, level, Some(dimension), question, true));
                    let Some((result, opened)) = done else {
                        return Flow::Continue;
                    };
                    if opened && !here::open(host, level, player) {
                        bridge::menu_closed(player.uuid(), &mut |question: &[u16]| answer(&mut *host, level, Some(dimension), question, true));
                    }
                    if (1..=2).contains(&result) { Flow::Cancel } else { Flow::Continue }
                }

                /// A player closed the menu of a block of the mod's, Horizon's own over its block entity (`open`): the mod's is closed too (Mekanism's
                /// personal chests shut their lid by it), unless another of the mod's takes its place (`OPENING`).
                fn player_container_close(&self, host: &mut dyn ServerHost, event: &mut PlayerContainerCloseEvent<'_>) {
                    if event.pos.is_some() && !here::is_open(event.player) && !OPENING.load(std::sync::atomic::Ordering::Relaxed) {
                        let level = host.level(event.dimension);
                        bridge::menu_closed(event.player, &mut |question: &[u16]| answer(&mut *host, level, Some(event.dimension), question, false));
                    }
                }

                /// A player closed a menu opened over none (here.rs), which Horizon tells of by this alone: the mod's is closed too, unless this one took its place (`OPENING`).
                fn menu_closed(&self, host: &mut dyn ServerHost, event: &mut MenuClosedEvent) {
                    if here::closed(event.uuid, event.window) && !OPENING.load(std::sync::atomic::Ordering::Relaxed) {
                        let dimension = Some(host.dimension());
                        let level = dimension.and_then(|d| host.level(d));
                        bridge::menu_closed(event.uuid, &mut |question: &[u16]| answer(&mut *host, level, dimension, question, false));
                    }
                }

                /// A block's drops, before they are in the world: the item its loot table gives takes what the table copies of
                /// its block entity (types.rs, DROPS), as its Java gave it when a player or an explosion broke the block
                /// (`broken`), or gives it now for a break of the level's own (water, `/setblock ... destroy`), whose slots
                /// spill by themselves: none of them is in the item then.
                fn block_drops(&self, host: &dyn LevelHost, event: &mut BlockDropsEvent<'_>) -> Flow {
                    // The experience one of the mod's gives who breaks it.
                    if let Some(experience) = event.breaker.and_then(|_| says::gives(host, event.dimension, event.state, [event.pos.x, event.pos.y, event.pos.z], event.tool.and_then(saved_unhosted))) {
                        event.experience = experience;
                    }
                    let Some(&(block, kind, item, copies)) = host.state_block(event.state).and_then(|b| types::DROPS.iter().find(|d| d.0 == b)) else {
                        return Flow::Continue;
                    };
                    let pos = [event.pos.x, event.pos.y, event.pos.z];
                    let at = bridge::at(event.dimension.key().id(), pos);
                    let mut taken = bridge::packed(at);
                    if let (None, Some(entity)) = (&taken, event.block_entity) {
                        let nbt = own_data(host.block_entity_data(entity));
                        bridge::broken(block, kind, at, &nbt, None, item, copies, &mut |question| read(host, question));
                        taken = bridge::packed(at);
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

            /// The kinds of harm that are fire's, as the data packs have them (`#minecraft:is_fire`): read as the first tick after they were loaded starts.
            static BURNING: std::sync::Mutex<Option<Vec<String>>> = std::sync::Mutex::new(None);

            /// The registries whose tags the mod's Java looks for a value's in, and the names of all the tags the data last read has files for, of each (`data`, "tagnames").
            /// The kinds of harm's too: one is asked of as somebody is hurt, where Horizon says nothing of them.
            const TAGGED: [&str; 10] = ["item", "block", "fluid", "damage_type", "entity_type", "enchantment", "potion", "attribute", "mob_effect", "block_entity_type"];
            static TAG_NAMES: std::sync::Mutex<[Option<Vec<String>>; 10]> = std::sync::Mutex::new([const { None }; 10]);

            /// The mod's own messages between this game and another with this package (HorizonPayloads): its Java's, whole, two bytes for each of its units.
            struct Mail;

            /// Whether a server runs in this program; whether its client is on the server of another.
            static SERVES: std::sync::atomic::AtomicBool = std::sync::atomic::AtomicBool::new(false);
            static AWAY: std::sync::atomic::AtomicBool = std::sync::atomic::AtomicBool::new(false);

            pub fn away() -> bool {
                AWAY.load(std::sync::atomic::Ordering::Relaxed)
            }

            /// Whether the client of that player is this very program's: its world's owner, who joins it first (Players::server_players' documentation). A dedicated server has none.
            fn plays_here(host: &dyn ServerHost, uuid: u128) -> bool {
                bridge::ON_CLIENT.load(std::sync::atomic::Ordering::Relaxed) && host.players().server_players().first().is_some_and(|p| p.uuid() == uuid)
            }

            fn entity_shown(host: &mut dyn ServerHost, kind: &str, player: u128, name: &str, entity: u32, shown: bool) {
                if plays_here(&*host, player) {
                    return;
                }
                told::shown(host, kind, player, entity, shown);
                if !kind.starts_with("{MOD}:") {
                    return;
                }
                let level = host.player(player).and_then(|p| p.level(&*host));
                let dimension = level.and_then(|l| l.dimension().id(&*host));
                bridge::entity_shown((player, name.to_string()), entity, shown, &mut |question: &[u16]| answer(&mut *host, level, dimension.as_deref(), question, false));
            }

            /// How many play from other games is told, `gone` being about to go.
            fn count_guests(host: &mut dyn ServerHost, gone: Option<u128>) {
                let all: Vec<u128> = host.players().server_players().iter().map(|p| p.uuid()).filter(|uuid| Some(*uuid) != gone).collect();
                let n = all.into_iter().filter(|uuid| !plays_here(&*host, *uuid)).count();
                bridge::guests(n as i32, &mut |question: &[u16]| answer(&mut *host, None, None, question, false));
            }

            /// This program's client is in a world, of its own server's or of another game's (bridge.rs, client_of): nothing of the one before stays.
            fn client_of(host: &dyn ClientHost, away: bool) {
                let player = host.local_player().map(|p| (p.uuid(), p.entity().name(host).unwrap_or_default()));
                bridge::client_of(player, away, &mut draws::client(host));
            }

            /// Whether the client's player is in another dimension than when it was last asked.
            fn another_level(host: &dyn ClientHost) -> bool {
                static LAST: std::sync::Mutex<Option<String>> = std::sync::Mutex::new(None);
                let now = host.local_player().and_then(|p| p.level(host)).and_then(|l| l.dimension().id(host)).map(|d| d.to_string());
                std::mem::replace(&mut *LAST.lock().unwrap_or_else(|e| e.into_inner()), now.clone()) != now
            }

            /// The channel they go by.
            fn mail() -> PayloadId {
                PayloadId("{MOD}:java".to_string())
            }

            /// One of them asked to be sent, `what` before it: none of its units is a text's to be mended.
            fn posted<'a>(question: &'a [u16], what: &str) -> Option<&'a [u16]> {
                let what: Vec<u16> = what.encode_utf16().collect();
                question.strip_prefix(what.as_slice())
            }

            fn bytes(units: &[u16]) -> PayloadBytes {
                PayloadBytes(units.iter().flat_map(|u| u.to_le_bytes()).collect())
            }

            fn units(bytes: &[u8]) -> Vec<u16> {
                bytes.chunks_exact(2).map(|b| u16::from_le_bytes([b[0], b[1]])).collect()
            }

            /// What came from another game, on this one's server and on its client, in its order: the thread that reads a connection leaves it here and reads on. Handled on the
            /// game's own thread it would wait for a frame or a tick at each, and all that comes after with it: before a hall of machines a guest saw nothing move for ten seconds.
            static UP: std::sync::Mutex<Vec<(u128, Vec<u8>)>> = std::sync::Mutex::new(Vec::new());
            static DOWN: std::sync::Mutex<std::collections::VecDeque<(bool, Vec<u8>)>> = std::sync::Mutex::new(std::collections::VecDeque::new());

            /// For the client: whether it is told.rs' own, and its bytes.
            fn came(told: bool, bytes: Vec<u8>) {
                DOWN.lock().unwrap_or_else(|e| e.into_inner()).push_back((told, bytes));
            }

            impl IPayloadHandler for Mail {
                fn handle(&self, payload: PayloadBytes, context: &mut dyn IPayloadContext) -> Result<(), PayloadHandleError> {
                    if context.flow() != PayloadDirection::ToServer {
                        came(false, payload.0);
                    } else if let Ok(player) = context.player() {
                        UP.lock().unwrap_or_else(|e| e.into_inner()).push((player.uuid(), payload.0));
                    }
                    Ok(())
                }
            }

            /// What those who play from other games sent, as a tick of the server's begins.
            fn from_players(host: &mut dyn ServerHost) {
                let all = std::mem::take(&mut *UP.lock().unwrap_or_else(|e| e.into_inner()));
                for (uuid, bytes) in all {
                    let Some(player) = host.player(uuid) else {
                        continue;
                    };
                    let units = units(&bytes);
                    // A click of theirs on a slot Horizon's chest has none of (HorizonScreens.click).
                    if let Some(number) = String::from_utf16_lossy(&units).strip_prefix("!press\\n") {
                        if let Some(number) = number.parse().ok().filter(|_| here::is_open(uuid)) {
                            here::press(uuid, number);
                        }
                        continue;
                    }
                    let who = (uuid, player.name(&*host).unwrap_or_default());
                    let level = player.level(&*host);
                    let dimension = level.and_then(|l| l.dimension().id(&*host)).map(|d| d.to_string());
                    bridge::payload(Some(who), units, &mut |question: &[u16]| answer(&mut *host, level, dimension.as_deref(), question, false));
                }
            }

            /// What the server another game runs sent this one, as a frame or a tick of the client's begins: once its player is in that world, and for a hundredth of a second at most,
            /// the rest at the next.
            fn from_server(host: &dyn ClientHost) {
                let began = std::time::Instant::now();
                while away() && began.elapsed().as_millis() < 10 {
                    let next = DOWN.lock().unwrap_or_else(|e| e.into_inner()).pop_front();
                    match next {
                        Some((true, bytes)) => told::read(&bytes),
                        Some((false, bytes)) => bridge::payload(None, units(&bytes), &mut draws::client(host)),
                        None => return,
                    }
                }
            }

            /// What this game's client has to send the server it is on, sent as its tick ends: where it is asked nothing may be sent.
            static MAIL: std::sync::Mutex<Vec<PayloadBytes>> = std::sync::Mutex::new(Vec::new());

            pub fn to_server(units: &[u16]) {
                MAIL.lock().unwrap_or_else(|e| e.into_inner()).push(bytes(units));
            }

            fn send_mail(host: &mut dyn ClientHost) {
                for one in std::mem::take(&mut *MAIL.lock().unwrap_or_else(|e| e.into_inner())) {
                    if let Err(e) = host.send_payload_to_server(&mail(), one) {
                        bridge::said(format!("what the mod's client sends its server can't be: {e:?}"));
                    }
                }
            }

            /// Those names, each registry's by commas.
            fn tag_names() -> Vec<String> {
                TAG_NAMES.lock().unwrap_or_else(|e| e.into_inner()).iter().map(|names| names.as_ref().map(|all| all.join(",")).unwrap_or_default()).collect()
            }

            /// Those another game's server has (told.rs).
            fn tags_named(all: &str) {
                let mut kept = TAG_NAMES.lock().unwrap_or_else(|e| e.into_inner());
                for (names, line) in kept.iter_mut().zip(all.split('\\n')) {
                    *names = Some(line.split(',').filter(|name| !name.is_empty()).map(str::to_string).collect());
                }
            }

            /// Reads the names of one of those's, as the server's data is.
            struct TagNames(usize);

            impl ServerReloadListener for TagNames {
                fn prepare(&self, files: &ServerReloadContext) -> Result<Box<dyn ReloadApply>, ReloadResourceError> {
                    let (n, names) = (self.0, files.list().map(|id| id.to_string()).collect::<Vec<_>>());
                    Ok(<dyn ReloadApply>::new(move || TAG_NAMES.lock().unwrap_or_else(|e| e.into_inner())[n] = Some(names)))
                }
            }

            fn read_burning(host: &dyn Host) {
                let mut kept = BURNING.lock().unwrap_or_else(|e| e.into_inner());
                if kept.is_none() {
                    let burns = |kind: &String| host.registry_entry("minecraft:damage_type", kind).and_then(|e| host.registry_entry_in_tag(&e, "minecraft:is_fire")) == Some(true);
                    *kept = Some(host.registry_entries("minecraft:damage_type").unwrap_or_default().into_iter().map(|e| e.to_string()).filter(burns).collect());
                }
            }

            /// Whether a question is for the tags of a registry Horizon answers nothing of while its data loads (`registry_entries` stops the game in
            /// `tags_updated`, seen 2026-12-23): of none but the items', the blocks' and the fluids' then.
            fn of_other_registry(question: &[u16]) -> bool {
                let text = String::from_utf16_lossy(question);
                text.strip_prefix("tag ").is_some_and(|of| !["item ", "block ", "fluid "].iter().any(|known| of.starts_with(known)))
            }

            /// The type of one of the mod's own entities that live (types.rs), none for any other.
            fn living_type(host: &dyn Host, entity: EntityRef) -> Option<&'static (&'static str, bool, [f32; 3], bool, bool, bool, i32, i32)> {
                if !types::ENTITIES.iter().any(|e| e.1) {
                    return None;
                }
                let kind = entity.kind(host)?.id(host);
                types::ENTITIES.iter().find(|e| e.1 && e.0 == kind)
            }

            /// A tick of one of the mod's own entities that live in its Java (bridge.rs, entity_tick); what that saves of itself is kept with it.
            fn own_tick(host: &mut dyn ServerHost, entity: EntityRef) {
                let Some(level) = entity.level(&*host) else {
                    return;
                };
                let dimension = level.dimension().id(&*host);
                let saved = {
                    let mut world = |question: &[u16]| answer(&mut *host, Some(level), dimension.as_deref(), question, false);
                    bridge::entity_tick(entity.id(), &mut world)
                };
                if let Some(saved) = saved {
                    keep_own(host, entity.id(), saved);
                }
            }

            fn keep_own(host: &mut dyn ServerHost, entity: u32, saved: Compound) {
                if let Err(e) = entities::OWN_SAVED.set(host.attachments(), Holder::Entity(entity), saved) {
                    bridge::said(format!("what the mod's Java saves of its entities can't be kept with them: {e:?}"));
                }
            }

            /// The items that take something of their broken block's block entity (types.rs, DROPS), as Horizon knows them.
            static DROPPED: std::sync::Mutex<Vec<(ItemKey, &'static str)>> = std::sync::Mutex::new(Vec::new());

            /// The places of the last blocks that told their neighbours they changed, the latest at the end: a neighbour hears
            /// which block changed, not where it is.
            static NOTIFIED: std::sync::Mutex<std::collections::VecDeque<(LevelDimension, [i32; 3])>> = std::sync::Mutex::new(std::collections::VecDeque::new());

            /// Where the block beside that place is that last told its neighbours it changed.
            fn told_by(dimension: LevelDimension, pos: [i32; 3]) -> Option<[i32; 3]> {
                let notified = NOTIFIED.lock().unwrap_or_else(|e| e.into_inner());
                let near = |p: &[i32; 3]| p.iter().zip(pos).map(|(a, b)| (a - b).abs()).sum::<i32>() == 1;
                notified.iter().rev().find(|(there, p)| *there == dimension && near(p)).map(|n| n.1)
            }

            /// A block entity's saved data without Horizon's own copy of its slots (`Items`), which its compound in a tick hasn't.
            fn own_data(data: Option<Compound>) -> Compound {
                data.unwrap_or_default().into_iter().filter(|(key, _)| String::from_utf16_lossy(&key.0) != "Items").collect()
            }

            /// What the mod's Java asks of the world while the level is written (a block's drops), when it can only be read:
            /// "block x y z", "isloaded x y z", "loaded x z", "bounds x y z" and "height", as `answer` gives them, and "outputsignal x y z", which tells
            /// nothing ("false"): the block is gone, and its removal tells its neighbours. None for the rest.
            fn read(host: &dyn LevelHost, question: &[u16]) -> Option<Vec<u16>> {
                let question = String::from_utf16_lossy(question);
                let words: Vec<&str> = question.split(' ').collect();
                let answer = match words.as_slice() {
                    ["block", x, y, z] => without_arms(host.state_string(host.block_state([x.parse().ok()?, y.parse().ok()?, z.parse().ok()?])?)?),
                    ["isloaded", x, y, z] => host.is_loaded([x.parse().ok()?, y.parse().ok()?, z.parse().ok()?]).to_string(),
                    ["height"] => format!("{} {}", host.min_y(), host.height()),
                    // Level.isInWorldBounds: 30,000,000 blocks on x and z, the build height.
                    ["bounds", x, y, z] => {
                        let [x, y, z]: [i32; 3] = [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?];
                        let wide = |n: i32| (-30_000_000..30_000_000).contains(&n);
                        (wide(x) && wide(z) && (host.min_y()..host.min_y() + host.height()).contains(&y)).to_string()
                    }
                    ["loaded", x, z] => host.is_loaded([x.parse::<i32>().ok()? << 4, host.min_y(), z.parse::<i32>().ok()? << 4]).to_string(),
                    ["outputsignal", ..] => "false".to_string(),
                    // The server's, as its tick began: who only looks at a level isn't told its time.
                    ["time"] => TIME.load(std::sync::atomic::Ordering::Relaxed).to_string(),
                    [what, x, y, z, more @ ..] => around(host, what, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?], more)?,
                    about => of_states(host, about)?,
                };
                Some(answer.encode_utf16().collect())
            }

            static TIME: std::sync::atomic::AtomicI64 = std::sync::atomic::AtomicI64::new(0);

            /// What such a hook may be asked of a place besides its block: its light, whether it sees the sky, what its block holds up, its power.
            fn around(host: &dyn LevelHost, what: &str, at: [i32; 3], more: &[&str]) -> Option<String> {
                Some(match (what, more) {
                    ("lights", []) => format!("{} {}", host.brightness(mod_api::LightLayer::Sky, at), host.brightness(mod_api::LightLayer::Block, at)),
                    ("cansee", []) => host.can_see_sky(at)?.to_string(),
                    ("rainingat", []) => host.is_raining_at(at).to_string(),
                    ("support", []) => {
                        let mut kinds = String::new();
                        for face in [BlockFace::Down, BlockFace::Up, BlockFace::North, BlockFace::South, BlockFace::West, BlockFace::East] {
                            kinds.push(match (host.face_sturdy(at, face, SupportType::Full)?, host.face_sturdy(at, face, SupportType::Center)?) {
                                (true, _) => 'f',
                                (false, true) => 'c',
                                _ => '-',
                            });
                        }
                        kinds
                    }
                    ("sturdy", [face]) => {
                        let faces = [("down", BlockFace::Down), ("up", BlockFace::Up), ("north", BlockFace::North), ("south", BlockFace::South), ("west", BlockFace::West), ("east", BlockFace::East)];
                        host.face_sturdy(at, faces.into_iter().find(|f| f.0 == *face)?.1, SupportType::Full)?.to_string()
                    }
                    ("conductor", []) => host.block_states().is_redstone_conductor(host.block_state(at)?)?.to_string(),
                    ("powered", []) => host.try_has_neighbor_signal(at)?.to_string(),
                    ("signal", []) => host.try_best_neighbor_signal(at)?.to_string(),
                    ("signalto", [face]) => host.try_signal(at, direction(face)?)?.to_string(),
                    ("directsignal", [face]) => host.try_direct_signal(at, direction(face)?)?.to_string(),
                    // The shape one runs into, of the block that is there.
                    ("shape", ["collision", state]) if host.block_state_id(&ours(state))? == host.block_state(at)? => {
                        host.collision_shape(at)?.iter().map(|b| b.map(|v| v.to_string()).join(" ")).collect::<Vec<_>>().join(";")
                    }
                    _ => return None,
                })
            }

            /// And of the game's blocks: which a tag holds, a state's facts.
            fn of_states(host: &dyn LevelHost, about: &[&str]) -> Option<String> {
                Some(match about {
                    ["tag", "block", id] => {
                        let tags = host.tags();
                        let held = tags.blocks(tags.key(&Identifier::try_from(id.to_string()).ok()?)?)?;
                        held.into_iter().filter_map(|k| host.state_block(host.block_state_default(k)?)).collect::<Vec<_>>().join(",")
                    }
                    ["solidrender", state] => host.block_states().is_solid_render(host.block_state_id(&ours(state))?)?.to_string(),
                    ["states", id] => {
                        let key = host.block_state_id(id)?.block();
                        let properties: Vec<String> = host.block_states().definition(key)?.iter().filter(|p| p.name != ARMS && p.name != CELL).map(|p| format!("{}={}", p.name, p.values.join("|"))).collect();
                        format!("{};{}", properties.join(","), without_arms(host.state_string(host.block_state_default(key)?)?))
                    }
                    ["stateinfo", state] => {
                        let (states, state) = (host.block_states(), host.block_state_id(&ours(state))?);
                        let resists = states.explosion_resistance(state)?.to_bits() as i32;
                        format!("{} {} {} {resists}", states.replaceable(state)?, states.destroy_speed(state)?.to_bits() as i32, states.light_emission(state)?)
                    }
                    _ => return None,
                })
            }

            /// A block of the mod's is about to be broken by a player or an explosion, its block entity still there: when its
            /// loot table copies something of it, its Java gives that for the drop (bridge.rs, broken; Hooks::block_drops),
            /// and the slots whose items the drop holds are emptied, or Horizon would spill them besides. The others (what
            /// its Java can't read, or the table doesn't copy) stay and spill. `drops` false: nothing drops (a player in
            /// creative, a tool the block refuses), and what the block holds goes with it, as in NeoForge.
            fn broken(host: &mut dyn ServerHost, pos: [i32; 3], state: BlockState, drops: bool) {
                let Some(text) = host.block_state_string(state).map(without_arms) else {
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
                // A loot function of the mod's own may keep what it finds outside the item: none is done where nothing drops.
                let copies = if drops { copies } else { copies.split('\\n').next().unwrap_or_default() };
                let held = {
                    let mut world = |question: &[u16]| answer(&mut *host, level, Some(dimension), question, false);
                    bridge::broken(block, kind, bridge::at(dimension, pos), &nbt, Some(items), item, copies, &mut world)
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
                if !post {
                    for (controller, tickets) in entities::unseen_tickets(host, level, dimension.as_deref().unwrap_or_default()) {
                        bridge::validate_tickets(controller, tickets, &mut |question: &[u16]| answer(&mut *host, Some(level), dimension.as_deref(), question, false));
                    }
                }
                if level.in_place(&*host) {
                    shares::moved(host);
                }
                let mut world = |question: &[u16]| answer(&mut *host, Some(level), dimension.as_deref(), question, false);
                bridge::level_tick(post, &mut world);
            }

            /// What the world keeps of the mod's beside its blocks (bridge.rs, Ended.world): the data its Java saves for the whole world, by name,
            /// and its block entities whose chunk was unloaded while they ticked. Kept with the level the host has in place as the
            /// server starts and at its ticks' ends, the Overworld.
            static WORLD_KEEPS: AttachmentType<Compound> = AttachmentType {
                namespace: "{MOD}",
                name: "java_world",
                default: Compound::new,
                codec: Some(AttachmentCodec { encode: |kept| Ok(kept.clone()), decode: |kept| Ok(kept.clone()) }),
                copy_on_death: false,
                sync: false,
            };

            /// What the bridge left to write as a server's tick ended (Ended): each block entity's compound, the keys the Java
            /// wrote last taken out and those it saves now put in, so that Horizon's own (its item slots) stay; one whose chunk has gone
            /// meanwhile, or is going (Horizon still reads it then, and writes it no more), kept for when it comes back.
            fn written(host: &mut dyn ServerHost, ended: bridge::Ended) {
                let mut world = ended.world;
                for write in ended.writes {
                    let [x, y, z, level] = write.pos;
                    let entity = host.level(&bridge::dimension(level)).and_then(|l| host.block_entity(l, [x, y, z]));
                    let put = entity.and_then(|entity| {
                        let mut data = entity.data(&*host)?;
                        for key in write.before.keys() {
                            data.remove(key);
                        }
                        data.extend(write.after.clone());
                        entity.replace_data(&mut *host, data).ok()
                    });
                    if put.is_none() && bridge::late(write) {
                        world = Some(bridge::world_kept());
                    }
                }
                for (entity, saved) in ended.entities {
                    keep_own(host, entity, saved);
                }
                if let Some(kept) = world {
                    if let Err(e) = WORLD_KEEPS.set(host.attachments(), Holder::Level, kept) {
                        bridge::said(format!("what the world keeps of the mod's can't be written: {e:?}"));
                    }
                }
            }

            /// The slots of the mod's block entities as the last tick of each left them, by position as the bridge keeps them: most ticks find
            /// them so, which costs less to see than their saved forms cost to make.
            static SLOTS: std::sync::LazyLock<std::sync::Mutex<std::collections::HashMap<bridge::At, Vec<Option<ItemStack>>>>> = std::sync::LazyLock::new(Default::default);

            fn slots_kept() -> std::sync::MutexGuard<'static, std::collections::HashMap<bridge::At, Vec<Option<ItemStack>>>> {
                SLOTS.lock().unwrap_or_else(|e| e.into_inner())
            }

            fn same_slots(a: &[Option<ItemStack>], b: &[Option<ItemStack>]) -> bool {
                a.len() == b.len()
                    && a.iter().zip(b).all(|slots| match slots {
                        (None, None) => true,
                        (Some(a), Some(b)) => a.count() == b.count() && a.same_item(b) && a.same_components(b),
                        _ => false,
                    })
            }

            """, """
            /// The server's first level.
            const OVERWORLD: &str = "minecraft:overworld";

            /// What the mod's Java asks of the world (HorizonWorld), answered from `level`, of the dimension `dimension`:
            /// "block x y z", the state there as `BlockStateParser.serialize` writes it ("id[key=value,...]"); "set x y z
            /// key value flags", a property of the block there set as Level.setBlock does ("true" when it changed), only
            /// while a block entity of the level ticks (`ticking`: the host's own level is its level then); "setblock x y z
            /// state flags", that state set there (Level.setBlock, LevelRef::set_block), "removeblock x y z moving", the
            /// block there gone, its fluid left (Level.removeBlock), and "destroyblock x y z drop", it broken, with its drops
            /// or without (Level.destroyBlock), each "true" when the world changed; "neighbours x y z block", the blocks
            /// around told that this block changed there (Level.updateNeighborsAt), but for the one beside a face when one
            /// is named after it (updateNeighborsAtExceptFromFacing); "neighbour x y z block", the one there told that this
            /// block beside it changed (Level.neighborChanged); "powered x y z", whether a block around powers the one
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
                // A message for a player whose game is another: "payloadto UUID units".
                if let Some(units) = posted(question, "payloadto ") {
                    let uuid = u128::from_str_radix(&String::from_utf16_lossy(units.get(..36)?).replace('-', ""), 16).ok()?;
                    let sent = host.player(uuid)?.send_payload(&mut *host, &mail(), bytes(units.get(37..)?));
                    if let Err(e) = &sent {
                        bridge::said(format!("what the mod's server sends a player's game can't be: {e:?}"));
                    }
                    return Some(sent.is_ok().to_string().encode_utf16().collect());
                }
                let question = String::from_utf16_lossy(question);
                // Of another level than this one, which it names.
                if let Some((there, asked)) = question.strip_prefix("in ").and_then(|rest| rest.split_once(' ')) {
                    let asked: Vec<u16> = asked.encode_utf16().collect();
                    let level = host.level(there);
                    return answer(host, level, Some(there), &asked, false);
                }
                if question == "levels" {
                    let all: Vec<String> = host.levels().list_levels().into_iter().filter_map(|l| l.dimension().id(&*host)).map(|id| id.to_string()).collect();
                    return Some(all.join(",").encode_utf16().collect());
                }
                // Of its entities, its players, rays and drops (entities.rs).
                if let Ok(told) = entities::answer(&mut *host, level, &question) {
                    return Some(told?.encode_utf16().collect());
                }
                // What the block entity of one of the game's blocks holds ("blockdata x y z": its text as the game's commands give it, "-" for none or for more than they do), or is given to
                // ("setblockdata x y z {text}").
                if let Some(at) = question.strip_prefix("blockdata ") {
                    let told = host.commands().run_command_with_output(&format!("execute in {} run data get block {at}", dimension?));
                    let text = told.feedback.first().filter(|_| told.success).and_then(|line| line.find('{').map(|from| line[from..].to_string())).filter(|text| text.ends_with('}'));
                    return Some(text.unwrap_or_else(|| "-".to_string()).encode_utf16().collect());
                }
                if let Some(about) = question.strip_prefix("setblockdata ") {
                    return Some(host.commands().run_command(&format!("execute in {} run data merge block {about}", dimension?)).to_string().encode_utf16().collect());
                }
                if let Some(about) = question.strip_prefix("tell ") {
                    return Some(tell(host, about)?.to_string().encode_utf16().collect());
                }
                if let Some(about) = question.strip_prefix("drop ") {
                    return Some(drop_stack(host, about)?.to_string().encode_utf16().collect());
                }
                if let Some(about) = question.strip_prefix("store ") {
                    return Some(stored(host, level?, about)?.encode_utf16().collect());
                }
                if let Some(about) = question.strip_prefix("survives ") {
                    let words: Vec<&str> = about.splitn(4, ' ').collect();
                    let [x, y, z, state] = words[..] else {
                        return None;
                    };
                    let state = host.block_state_id(&ours(state))?;
                    return Some(level?.can_survive(&*host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?], state).ok()?.to_string().encode_utf16().collect());
                }
                if let Some(about) = question.strip_prefix("stands ") {
                    return Some(stands(host, level?, about)?.encode_utf16().collect());
                }
                if let Some(about) = question.strip_prefix("power ") {
                    return Some(shares::powered(host, level?, about)?.encode_utf16().collect());
                }
                if let Some(about) = question.strip_prefix("tank ") {
                    return Some(shares::poured(host, level?, about)?.encode_utf16().collect());
                }
                if let Some(about) = question.strip_prefix("craftgrid ") {
                    return Some(craft_grid(host, level, about)?.encode_utf16().collect());
                }
                if let Some(about) = question.strip_prefix("usedon ") {
                    return Some(used_on(host, about)?.to_string().encode_utf16().collect());
                }
                let words: Vec<&str> = question.split(' ').collect();
                let answer = match words.as_slice() {
                    ["hastime"] => host.server_has_time().to_string(),
                    ["plays", uuid] => if plays_here(&*host, u128::from_str_radix(&uuid.replace('-', ""), 16).ok()?) { "here" } else { "elsewhere" }.to_string(),
                    ["hardcore"] => leveldat::hardcore(&host.world_dir()?)?.to_string(),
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
                    ["tag" | "tagnames" | "entries" | "registered" | "recipes" | "items" | "blocks" | "item" | "repairs" | "solidrender" | "states" | "stateinfo" | "blocksound" | "food" | "ownlang", ..] => data(&*host, &words)?,
                    // The item a block of the mod's drops, and what its loot table copies into it.
                    ["copied", block] => types::DROPS.iter().find(|d| d.0 == *block).map_or("-".to_string(), |d| format!("{} {}", d.2, d.3)),
                    _ => {
                        let level = level?;
                        match words.as_slice() {
                            // Who, of those that play from another game, has that chunk.
                            ["watchers", x, z] => {
                                let all = level.chunk_ref(&*host, [x.parse().ok()?, z.parse().ok()?])?.watchers(&*host)?;
                                let uuid = |u: u128| format!("{:08x}-{:04x}-{:04x}-{:04x}-{:012x}", u >> 96, u >> 80 & 0xFFFF, u >> 64 & 0xFFFF, u >> 48 & 0xFFFF, u & 0xFFFF_FFFF_FFFF);
                                all.iter().map(|p| p.uuid()).filter(|u| !plays_here(&*host, *u)).map(uuid).collect::<Vec<_>>().join(" ")
                            }
                            ["found", x, y, z] => {
                                let pos = [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?];
                                let state = level.block_state(&*host, pos).and_then(|s| host.block_state_string(s)).map(without_arms)?;
                                let entity = host.block_entity(level, pos)?;
                                let id = entity.kind(&*host)?.id(&*host);
                                bridge::found(state.split('[').next()?.to_string(), id, own_data(entity.data(&*host)));
                                "true".to_string()
                            }
                            ["set", x, y, z, key, value, flags] if ticking => {
                                let pos = [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?];
                                let set = host.set_block_property_with(pos, key, value, flags.parse().ok()?);
                                // A larger block turned: its other cells with it.
                                if set && types::CELLS.iter().any(|c| c.1.contains(key)) {
                                    cells_around(&mut *host, level, pos);
                                }
                                set.to_string()
                            }
                            ["setblock", x, y, z, state, flags] => {
                                let pos = [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?];
                                let mut state = ours(state);
                                if types::FILLERS.contains(&block_of(&state)) {
                                    state = in_cell(&state, cell_at(&*host, level, pos));
                                }
                                let id = host.block_state_id(&state)?;
                                let flags = update_flags(flags.parse().ok()?)?;
                                let set = level.set_block(&mut *host, pos, id, flags).ok()?;
                                if set && types::CELLS.iter().any(|c| c.0 == block_of(&state)) {
                                    cells_around(&mut *host, level, pos);
                                }
                                set.to_string()
                            }
                            // The slots of the block entity there that are in the item its block drops, as the mod's own code breaks it (HorizonBridge.takes): not Horizon's to spill.
                            ["emptied", x, y, z, slots] => {
                                let entity = host.block_entity(level, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?])?;
                                let slots: Vec<u32> = slots.split(',').filter_map(|s| s.parse().ok()).collect();
                                let done = host.transaction(|host, tx| {
                                    for &i in &slots {
                                        entity.set_item_slot(host, tx, i, None)?;
                                    }
                                    Ok::<(), BlockEntityItemError>(())
                                });
                                done.is_ok().to_string()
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
                            ["neighbour", x, y, z, block] => {
                                let source = host.block_state_default(host.block_key(block)?)?;
                                level.neighbor_changed(&mut *host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?], source).ok()?.to_string()
                            }
                            ["gameevent", id, x, y, z, about @ ..] => {
                                let (about, by) = match about {
                                    [about @ .., "by", uuid] => (about, Some(uuid)),
                                    about => (about, None),
                                };
                                let affected_state = match about {
                                    [] => None,
                                    [state] => Some(host.block_state_id(&ours(state))?),
                                    _ => return None,
                                };
                                let source_entity = by.and_then(|uuid| host.entity_by_uuid(EntityUuid(u128::from_str_radix(&uuid.replace('-', ""), 16).ok()?)));
                                let context = GameEventContext { source_entity, affected_state };
                                let id = types::EVENTS.iter().find(|e| e.0 == *id).map_or(*id, |e| e.1);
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
                            ["setgamerule", name, on] => level.set_game_rule(&mut *host, name, on.parse().map_or(GameRuleValue::Bool(*on == "true"), GameRuleValue::Int)).to_string(),
                            ["settime", time] => host.commands().run_command(&format!("time set {}", time.parse::<i64>().ok()?)).to_string(),
                            ["loadedchunks"] => level.loaded_chunks(&*host)?.len().to_string(),
                            ["surface", map, x, z] => {
                                let dimension = level.dimension().id(&*host)?.to_string();
                                let heights = host.surface_heights(&dimension, &[(x.parse().ok()?, z.parse().ok()?)], heightmap(map)?).ok()?;
                                heights.first()?.map_or_else(|| "-".to_string(), |y| y.to_string())
                            }
                            ["outputsignal", x, y, z] => {
                                let pos = [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?];
                                let state = level.block_state(&*host, pos)?;
                                level.update_neighbors(&mut *host, pos, state, NeighbourUpdate::OutputSignal).ok()?.to_string()
                            }
                            // So much experience at a point, in orbs of the game's sizes (ExperienceOrb.award).
                            ["award", x, y, z, amount] => level.award_experience(&mut *host, x.parse().ok()?, y.parse().ok()?, z.parse().ok()?, amount.parse().ok()?).to_string(),
                            ["checklight", x, y, z] => level.check_light(&mut *host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?]).to_string(),
                            ["dimension"] => dimension?.to_string(),
                            _ => there(&*host, level, &words)?,
                        }
                    }
                };
                Some(answer.encode_utf16().collect())
            }

            /// What the mod's Java asks of a world that changes nothing there (`answer`, which says each), on either side.
            pub fn there(host: &dyn Host, level: LevelRef, words: &[&str]) -> Option<String> {
                Some(match words {
                ["block", x, y, z] => {
                    let state = level.block_state(host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?])?;
                    without_arms(host.block_state_string(state)?)
                }
                ["powered", x, y, z] => level.has_neighbor_signal(host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?]).to_string(),
                // What the block there holds up on each of its faces, in Direction's order: all of it, its middle, nothing.
                ["support", x, y, z] => {
                    let at = [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?];
                    let mut kinds = String::new();
                    for face in [BlockFace::Down, BlockFace::Up, BlockFace::North, BlockFace::South, BlockFace::West, BlockFace::East] {
                        kinds.push(if level.block_face_sturdy(host, at, face, SupportType::Full)? {
                            'f'
                        } else if level.block_face_sturdy(host, at, face, SupportType::Center)? {
                            'c'
                        } else {
                            '-'
                        });
                    }
                    kinds
                }
                ["conductor", x, y, z] => level.is_redstone_conductor(host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?])?.to_string(),
                ["signalto", x, y, z, face] => level.signal(host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?], direction(face)?)?.to_string(),
                ["directsignal", x, y, z, face] => level.direct_signal(host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?], direction(face)?)?.to_string(),
                ["signal", x, y, z] => level.best_neighbor_signal(host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?])?.to_string(),
                ["gamerule", name] => match level.game_rule(host, name).ok()?? {
                    GameRuleValue::Bool(on) => on.to_string(),
                    GameRuleValue::Int(n) => n.to_string(),
                    _ => return None,
                },
                ["loaded", x, z] => level
                    .chunk_ref(host, [x.parse().ok()?, z.parse().ok()?])
                    .is_some_and(|chunk| chunk.loaded(host))
                    .to_string(),
                ["blockentities", x, z] => {
                    let (x, z) = (x.parse::<i32>().ok()? << 4, z.parse::<i32>().ok()? << 4);
                    let (low, height) = level.height(host)?;
                    let all = level.block_entities(host, [x, low, z], [x + 16, low + height, z + 16])?;
                    all.iter().map(|b| format!("{} {} {}", b.pos[0], b.pos[1], b.pos[2])).collect::<Vec<_>>().join(";")
                }
                ["isloaded", x, y, z] => level.is_loaded(host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?]).to_string(),
                ["bounds", x, y, z] => level.in_world_bounds(host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?])?.to_string(),
                ["height"] => {
                    let (min, height) = level.height(host)?;
                    format!("{} {}", min, height)
                }
                ["blockentity", id] => {
                    let states = host.block_states();
                    let state = states.states_of(host.block_key(id)?)?.first();
                    states.has_block_entity(state)?.to_string()
                }
                ["time"] => level.game_time(host)?.to_string(),
                ["biome", x, y, z] => {
                    let pos = [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?];
                    level.biome_at(host, pos).or_else(|| level.client_biome(host, pos)).or_else(|| generated_biome(host, level, pos)).unwrap_or_else(|| "-".to_string())
                }
                ["climate", id] => match level.biome_properties(host, id) {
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
                    let kind = level.dimension_type(host)?;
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
                ["skydarken"] => level.get_sky_darken(host)?.to_string(),
                ["daytime"] => level.day_time(host)?.to_string(),
                ["rainingat", x, y, z] => level.is_raining_at(host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?])?.to_string(),
                ["weather"] => {
                    let (rain, thunder) = level.weather(host)?;
                    format!("{} {} {} {}", rain.to_bits() as i32, thunder.to_bits() as i32, level.is_raining(host)?, level.is_thundering(host)?)
                }
                ["cansee", x, y, z] => match level.can_see_sky(host, [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?]) {
                    Some(sees) => sees.to_string(),
                    None => "-".to_string(),
                },
                    _ => return None,
                })
            }

            /// A column's map of heights by its name in the game: of a world being made or not, Horizon has one of each.
            pub fn heightmap(name: &str) -> Option<Heightmap> {
                Some(match name {
                    "WORLD_SURFACE" | "WORLD_SURFACE_WG" => Heightmap::WorldSurface,
                    "OCEAN_FLOOR" | "OCEAN_FLOOR_WG" => Heightmap::OceanFloor,
                    "MOTION_BLOCKING" => Heightmap::MotionBlocking,
                    "MOTION_BLOCKING_NO_LEAVES" => Heightmap::MotionBlockingNoLeaves,
                    _ => return None,
                })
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
            /// the ids that tag of the items, blocks or fluids holds, in its order (of another registry of the game's, damage types', in
            /// that registry's order: Horizon says of each entry whether it is in it); "registered registry id", whether that
            /// registry of the game's holds an entry of that id; "tagnames item", "block" or "fluid", every tag the data has files for (`TagNames`); "recipes type", the recipes in force of that type
            /// (RecipesHost::recipes_of_type, which data packs change), each its id then its file's JSON, a line each; "items",
            /// the ids of every item; "item id types", an item (`item`); "repairs id with", whether an anvil mends that item with the other; "solidrender state", whether that state hides all that is behind it; "states id", a block's properties, each its name and
            /// its values ("name=value|value,..."), then its default state; "stateinfo state", whether a state can be
            /// replaced, how hard it is to break (its bits) and the light it gives (BlockStates); "food id", what an item is as
            /// food (`food`). Ids with commas between.
            /// None for what it can't tell: a tag before there are any, an item there isn't.
            fn data(host: &dyn Host, words: &[&str]) -> Option<String> {
                let ids = match words {
                    ["tagnames", registry] => {
                        let n = TAGGED.iter().position(|t| t == registry)?;
                        TAG_NAMES.lock().unwrap_or_else(|e| e.into_inner())[n].clone()?
                    }
                    ["tag", registry @ ("item" | "block" | "fluid"), id] => {
                        let tags = host.tags();
                        let key = tags.key(&Identifier::try_from(id.to_string()).ok()?)?;
                        match *registry {
                            "item" => tags.items(key)?.into_iter().map(|k| k.id(host)).collect(),
                            "block" => tags.blocks(key)?.into_iter().map(|k| k.id(host)).collect(),
                            _ => tags.fluids(key)?.into_iter().map(|k| k.id(host)).collect(),
                        }
                    }
                    // Those of a registry of the game's data (enchantments), by their ids.
                    ["entries", registry] => host.registry_entries(&format!("minecraft:{registry}"))?.into_iter().map(|e| e.to_string()).collect(),
                    ["tag", registry, id] => {
                        let registry = format!("minecraft:{registry}");
                        let holds = |entry: &String| host.registry_entry(&registry, entry).and_then(|e| host.registry_entry_in_tag(&e, id)) == Some(true);
                        host.registry_entries(&registry)?.into_iter().map(|e| e.to_string()).filter(holds).collect()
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
                    ["blocks"] => host.block_keys().into_iter().map(|k| k.id(host)).collect(),
                    ["item", id, types] => return item(host, id, types),
                    ["solidrender", state] => return Some(host.block_states().is_solid_render(host.block_state_id(&ours(state))?)?.to_string()),
                    ["repairs", id, with] => {
                        let of = |id: &str| Some(ItemResource::of(&ItemStack::of(host.item_key(&Identifier::try_from(id.to_string()).ok()?)?)));
                        return Some(of(id)?.repairable(host, &of(with)?).to_string());
                    }
                    ["states", id] => {
                        let key = host.block_key(id)?;
                        let properties: Vec<String> = host.block_states().definition(key)?.iter().filter(|p| p.name != ARMS && p.name != CELL).map(|p| format!("{}={}", p.name, p.values.join("|"))).collect();
                        return Some(format!("{};{}", properties.join(","), without_arms(host.block_state_string(host.block_state_default(key)?)?)));
                    }
                    ["food", id] => return food(host, id),
                    // The mod's own texts, in English.
                    ["ownlang"] => return Some(types::LANG.to_string()),
                    ["blocksound", state] => {
                        let sounds = host.block_states().sound(host.block_state_id(&ours(state))?)?;
                        return Some(format!("{} {} {} {} {} {} {}", sounds.volume.to_bits() as i32, sounds.pitch.to_bits() as i32, sounds.break_sound, sounds.step, sounds.place, sounds.hit, sounds.fall));
                    }
                    ["mapcolor", state] => return Some(host.block_states().map_color(host.block_state_id(&ours(state))?)?.to_string()),
                    ["stateinfo", state] => {
                        let (states, state) = (host.block_states(), host.block_state_id(&ours(state))?);
                        let resists = states.explosion_resistance(state)?.to_bits() as i32;
                        return Some(format!("{} {} {} {resists}", states.replaceable(state)?, states.destroy_speed(state)?.to_bits() as i32, states.light_emission(state)?));
                    }
                    _ => return None,
                };
                let ids: Vec<String> = ids;
                Some(ids.join(","))
            }

            /// An item of the game's, for the mod's Java to know it as `dump` read the ones it was given (horizon-ids.txt's
            /// form, HorizonRegistries.given): the id of the block it places ("-" for none), how many ticks it burns in a
            /// furnace (0 for no fuel), the item it leaves in a crafting grid ("-" for none), and its default components among `types` (the component types the Java knows, commas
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
                // Asked of one type alone ("has:TYPE"): whether the item has one by itself.
                if let Some(name) = types.strip_prefix("has:") {
                    return Some(host.item_default_component(key, name).is_some().to_string());
                }
                // What it changes by itself of who has it, a line each, as HorizonBridge.attributes takes them.
                if types == "attributes" {
                    let Some(Tag::List(all)) = host.item_default_component(key, "minecraft:attribute_modifiers") else {
                        return Some("-".to_string());
                    };
                    let text = |tag: Option<&Tag>| match tag {
                        Some(Tag::String(s)) => Some(String::from_utf16_lossy(&s.0)),
                        _ => None,
                    };
                    let mut lines = String::new();
                    for one in &all {
                        let amount = match one.get("amount") {
                            Some(Tag::Double(bits)) => *bits as i64,
                            Some(Tag::Int(n)) => f64::from(*n).to_bits() as i64,
                            _ => return None,
                        };
                        let how = ["add_value", "add_multiplied_base", "add_multiplied_total"].iter().position(|o| text(one.get("operation")).as_deref() == Some(*o))?;
                        lines.push_str(&format!("{} {} {amount} {how} {}\n", entities::attribute(&text(one.get("type"))?, false), text(one.get("id"))?, text(one.get("slot")).unwrap_or_else(|| "any".to_string())));
                    }
                    return Some(if lines.is_empty() { "-".to_string() } else { lines });
                }
                for name in types.split(',').filter(|t| !t.is_empty()) {
                    let Some(value) = host.item_default_component(key, name) else {
                        continue;
                    };
                    let short = name.strip_prefix("minecraft:").unwrap_or(name);
                    match (short, &value) {
                        ("max_stack_size" | "max_damage" | "damage" | "repair_cost", Tag::Int(n)) => parts.push(format!("{short}:{n}")),
                        ("rarity", Tag::String(rarity)) => parts.push(format!("rarity:{}", String::from_utf16_lossy(&rarity.0))),
                        ("lore" | "attribute_modifiers", Tag::List(none)) if none.is_empty() => parts.push(format!("{short}:empty")),
                        ("enchantments" | "stored_enchantments" | "potion_contents", Tag::Compound(none)) if none.is_empty() => parts.push(format!("{short}:empty")),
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
                let left = host.item_crafting_remainder(&ItemStack::of(key)).map_or_else(|| "-".to_string(), |s| s.item().id(host));
                Some(format!("{block} {burns} {left} {}", parts.join(",")))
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
                /// What of its use its own code says (types.rs, USED_ITEMS' bits).
                uses: u32,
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
                            bridge::placed(bridge::at(host.dimension(), event.pos), stack, player);
                        }
                        None => bridge::said(format!("the stack placed at {:?} has no saved form", event.pos)),
                    }
                }

                /// Used on a block, before it: the item's onItemUseFirst (item_used).
                fn on_item_use_first(&self, host: &mut dyn ServerHost, event: &mut OnItemUseFirstEvent<'_>) -> Option<InteractionResult> {
                    // On a cauldron of the game's the mod has something for.
                    if says::cauldron(&*host, event.stack, event.click.pos) {
                        let done = item_used(host, 0, event.click.player, event.click.hand, event.click.pos, Some(&event.click.hit));
                        if matches!(done, Some(InteractionResult::SuccessServer | InteractionResult::Consume | InteractionResult::Fail)) {
                            return done;
                        }
                    }
                    if self.uses & 4 == 0 {
                        return None;
                    }
                    item_used(host, 1, event.click.player, event.click.hand, event.click.pos, Some(&event.click.hit))
                }

                /// On a block that let the click through: its useOn. Its client says nothing of it: it doesn't run the mod's code.
                fn use_on(&self, side: HostSide<'_>, event: &mut UseOnEvent<'_>) -> Option<InteractionResult> {
                    match side {
                        HostSide::Server(host) if self.uses & 1 != 0 => {
                            let done = item_used(host, 2, event.player, event.hand, event.pos, Some(&event.hit));
                            // The item of a block, whose code lets the click through (a tank that is a bucket now): Horizon would put the block down. Its use in the air comes next, as in the game.
                            if self.placed && matches!(done, Some(InteractionResult::Pass)) {
                                let used = if self.uses & 2 != 0 { item_used(host, 3, event.player, event.hand, [0; 3], None) } else { None };
                                return Some(used.filter(|done| !matches!(done, InteractionResult::Pass)).unwrap_or(InteractionResult::Fail));
                            }
                            done
                        }
                        HostSide::Client(host) if self.placed && self.uses & 3 == 3 => stack_says(&*host, event.stack, 3, "").filter(|through| *through == 1).map(|_| InteractionResult::Consume),
                        _ => None,
                    }
                }

                /// In the air: its use.
                fn use_item(&self, side: HostSide<'_>, event: &mut UseItemEvent<'_>) -> Option<InteractionResult> {
                    match side {
                        HostSide::Server(host) if self.uses & 2 != 0 => item_used(host, 3, event.player, event.hand, [0; 3], None),
                        _ => None,
                    }
                }

                /// For how many ticks it is used, when its class says (Item.getUseDuration): kept by the stack, for it is asked each tick and each frame.
                fn use_duration(&self, host: &dyn Host, event: &mut UseDurationEvent<'_>) {
                    if self.uses & 16 != 0 {
                        if let Some(ticks) = stack_says(host, event.stack, 0, "") {
                            event.duration = ticks;
                        }
                    }
                }

                /// How it is held meanwhile (getUseAnimation).
                fn use_animation(&self, host: &dyn ClientHost, event: &mut UseAnimationEvent<'_>) {
                    if self.uses & 32 == 0 {
                        return;
                    }
                    let Some(how) = stack_says(host, event.stack, 1, "") else {
                        return;
                    };
                    *event.animation = match how {
                        1 => UseAnimation::Eat,
                        2 => UseAnimation::Drink,
                        3 => UseAnimation::Block,
                        4 => UseAnimation::Bow,
                        5 => UseAnimation::Trident,
                        6 => UseAnimation::Crossbow,
                        7 => UseAnimation::Spyglass,
                        8 => UseAnimation::TootHorn,
                        9 => UseAnimation::Brush,
                        _ => UseAnimation::None,
                    };
                }

                /// Whether an enchanting table may offer it an enchantment (isPrimaryItemFor), when its class says: Horizon goes by the enchantment's own tags.
                fn is_primary_item_for(&self, host: &dyn Host, event: &mut IsPrimaryItemForEvent<'_>) {
                    if self.uses & (3 << 26) != 0 {
                        if let Some(primary) = stack_says(host, event.stack, 4, event.enchantment).filter(|says| *says >= 0) {
                            event.primary = primary != 0;
                        }
                    }
                }

                /// What a tool can do (canPerformAction), when its class says.
                fn can_perform_action(&self, host: &dyn Host, event: &mut CanPerformActionEvent<'_>) {
                    if self.uses & 8192 != 0 {
                        if let Some(can) = stack_says(host, event.stack, 2, event.ability) {
                            event.can_perform = can != 0;
                        }
                    }
                }

                /// A tick of a player's use of it (onUseTick).
                fn on_use_tick(&self, side: HostSide<'_>, event: &mut OnUseTickEvent<'_>) {
                    if let (HostSide::Server(host), true, None) = (side, self.uses & 64 != 0, event.entity) {
                        let slot = used_slot(&*host, event.stack);
                        item_does(host, 0, slot, event.remaining, 0);
                    }
                }

                /// What the game asks of it besides (says.rs).
                fn should_cause_reequip_animation(&self, host: &dyn ClientHost, event: &mut ShouldCauseReequipAnimationEvent<'_>) {
                    says::reequips(self.uses, host, event);
                }

                /// What the mod draws over its icon.
                fn item_decorations(&self, host: &dyn ClientHost, event: &mut ItemDecorationsEvent<'_>) {
                    says::decorated(host, event);
                }

                fn should_cause_block_break_reset(&self, host: &dyn ClientHost, event: &mut ShouldCauseBlockBreakResetEvent<'_>) {
                    says::breaks_anew(self.uses, host, event);
                }

                fn is_not_replaceable_by_pick_action(&self, host: &dyn Host, event: &mut IsNotReplaceableByPickActionEvent<'_>) {
                    says::kept(self.uses, host, event);
                }

                fn is_piglin_currency(&self, host: &dyn Host, event: &mut IsPiglinCurrencyEvent<'_>) {
                    says::currency(self.uses, host, event);
                }

                fn makes_piglins_neutral(&self, host: &dyn Host, event: &mut MakesPiglinsNeutralEvent<'_>) {
                    says::neutral(self.uses, host, event);
                }

                fn damage_item(&self, host: &mut dyn ServerHost, event: &mut DamageItemEvent<'_>) -> Flow {
                    says::wears(self.uses, host, event);
                    Flow::Continue
                }

                /// Let go before its end (releaseUsing).
                fn release_using(&self, side: HostSide<'_>, event: &mut ReleaseUsingEvent<'_>) {
                    if let (HostSide::Server(host), true, None) = (side, self.uses & 128 != 0, event.entity) {
                        let slot = used_slot(&*host, event.stack);
                        item_does(host, 1, slot, event.time_left, 0);
                        event.used = true;
                    }
                }

                /// A tick of a player who has it (inventoryTick): its slot by the inventory's own number, 36 to 39 worn, from the feet, 40 the off hand (observed: essais'
                /// explore Slots).
                fn inventory_tick(&self, host: &mut dyn ServerHost, event: &mut InventoryTickEvent<'_>) {
                    if self.uses & 512 == 0 {
                        return;
                    }
                    let slot = match event.slot {
                        -106 => 40,
                        worn @ 100..=103 => worn - 64,
                        slot => slot,
                    };
                    item_does(host, 3, slot, i32::from(event.selected), 0);
                }

                /// A player's hit landed (hurtEnemy, then postHurtEnemy).
                fn hurt_enemy(&self, host: &mut dyn ServerHost, event: &mut HurtEnemyEvent<'_>) {
                    if self.uses & (1024 | 16384) != 0 {
                        let slot = held_slot(&*host);
                        item_does(host, 4, slot, 0, event.entity as i32);
                    }
                }

                /// Used on a living thing (interactLivingEntity). Its client says nothing of it: it doesn't run the mod's code.
                fn item_interact_mob(&self, side: HostSide<'_>, event: &mut ItemInteractMobEvent<'_>) -> Option<InteractionResult> {
                    let HostSide::Server(host) = side else {
                        return None;
                    };
                    if self.uses & 4096 == 0 {
                        return None;
                    }
                    let slot = if event.hand == Hand::Off { 40 } else { held_slot(&*host) };
                    match item_does(host, 6, slot, 0, event.entity)? {
                        1 => Some(InteractionResult::SuccessServer),
                        2 => Some(InteractionResult::Consume),
                        3 => Some(InteractionResult::Fail),
                        _ => None,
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
                    let advanced = host.gui_options().advanced_item_tooltips;
                    let lines = TOOLTIPS.get(format!("{language} {} {stack:?}", screens::held(host)), || bridge::item_tooltip(&stack, advanced, &mut screens::client(host)));
                    for line in lines.unwrap_or_default() {
                        if let Ok(Some(text)) = host.text_from_json(&line) {
                            event.lines.push((text, u32::MAX));
                        }
                    }
                }
            }

            /// The mod's items a dispenser does something of the mod's with (bridge.rs, dispensed): the part of each.
            struct Dispenses;

            #[mod_api::horizon_part]
            impl ItemPart for Dispenses {
                fn dispense_item(&self, host: &mut dyn ServerHost, event: &mut DispenseItemEvent<'_>) -> Option<Dispensed> {
                    let dimension = host.dimension();
                    let level = host.level(dimension);
                    let stack = event.stack.to_nbt(&*host)?;
                    let (left, sound) = bridge::dispense(&stack, event.pos, &mut |question: &[u16]| answer(&mut *host, level, Some(dimension), question, true))?;
                    Some((left.and_then(|l| ItemStack::from_nbt(&*host, &l)), sound))
                }
            }

            /// The slot of what the player who acts holds, and of what they use: the off hand's when that is what they use.
            fn held_slot(host: &dyn ServerHost) -> i32 {
                host.players().acting_player().and_then(|p| p.selected_slot(host)).unwrap_or(0) as i32
            }

            fn used_slot(host: &dyn ServerHost, stack: &ItemStack) -> i32 {
                let living = host.players().acting_player().and_then(|p| host.living(p.entity()));
                let hand = living.and_then(|l| l.used_item_hand(host)).unwrap_or_else(|| {
                    // Let go: no hand uses it any more.
                    let held = living.and_then(|l| l.hand_item(host, Hand::Main));
                    if held.is_some_and(|h| h.same_item(stack)) { Hand::Main } else { Hand::Off }
                });
                if hand == Hand::Off { 40 } else { held_slot(host) }
            }

            /// What the player who acts does with a stack of the mod's in one of their slots, its own code then (bridge.rs, item_does).
            fn item_does(host: &mut dyn ServerHost, what: i32, slot: i32, number: i32, entity: i32) -> Option<i32> {
                does(host, bridge::Does { what, slot, number, entity, state: String::new(), at: [0; 3] }, false).map(|d| d.0)
            }

            fn does(host: &mut dyn ServerHost, does: bridge::Does, after: bool) -> Option<(i32, Option<Compound>)> {
                let player = host.players().acting_player()?;
                let name = player.name(&*host)?;
                let dimension = host.dimension();
                let level = host.level(dimension)?;
                bridge::item_does((player.uuid(), name), does, after, &mut |question: &[u16]| answer(&mut *host, Some(level), Some(dimension), question, true))
            }

            /// What is asked of a stack of the mod's alone (bridge.rs, stack_says), kept by the stack.
            fn stack_says(host: &dyn Host, stack: &ItemStack, what: i32, about: &str) -> Option<i32> {
                static SAID: Looked<Option<i32>> = Looked::new();
                let saved = stack.to_nbt(host)?;
                SAID.get(format!("{what} {about} {saved:?}"), || bridge::stack_says(what, &saved, about, &mut |question: &[u16]| asked(host, question)))
            }

            /// A stack's saved form where no host is at hand (name_items).
            fn saved_unhosted(stack: &ItemStack) -> Option<Compound> {
                let items = ITEMS.lock().unwrap_or_else(|e| e.into_inner());
                let mut saved = Compound::new();
                saved.insert("id".into(), Tag::String(items.as_ref()?.0.get(&stack.item())?.as_str().into()));
                saved.insert("count".into(), Tag::Int(stack.count() as i32));
                if let Some(patch) = stack.components().filter(|c| !c.as_nbt().is_empty()) {
                    saved.insert("components".into(), Tag::Compound(patch.as_nbt().clone()));
                }
                Some(saved)
            }

            /// The slots a modifier counts in, by their name in the game.
            const SLOT_GROUPS: [(&str, EquipmentSlotGroup); 10] = [
                ("any", EquipmentSlotGroup::Any),
                ("mainhand", EquipmentSlotGroup::MainHand),
                ("offhand", EquipmentSlotGroup::OffHand),
                ("hand", EquipmentSlotGroup::Hand),
                ("feet", EquipmentSlotGroup::Feet),
                ("legs", EquipmentSlotGroup::Legs),
                ("chest", EquipmentSlotGroup::Chest),
                ("head", EquipmentSlotGroup::Head),
                ("armor", EquipmentSlotGroup::Armor),
                ("body", EquipmentSlotGroup::Body),
            ];
            const OPERATIONS: [AttributeOperation; 3] = [AttributeOperation::AddValue, AttributeOperation::AddMultipliedBase, AttributeOperation::AddMultipliedTotal];

            /// What a stack of the mod's changes of whoever has it, as the mod's listeners leave it (bridge.rs, attributes), kept by the stack.
            fn attributes(event: &mut ItemAttributeModifierEvent<'_>) {
                let Some(saved) = saved_unhosted(event.stack) else {
                    return;
                };
                if !matches!(saved.get(&"id".into()), Some(Tag::String(id)) if String::from_utf16_lossy(&id.0).starts_with("{MOD}:")) {
                    return;
                }
                let mut given = String::new();
                for m in event.modifiers.iter() {
                    let slots = SLOT_GROUPS.iter().find(|g| g.1 == m.slot).map_or("any", |g| g.0);
                    let how = OPERATIONS.iter().position(|o| *o == m.modifier.operation).unwrap_or(0);
                    given.push_str(&format!("{} {} {} {how} {slots}\n", entities::attribute(&m.attribute.to_string(), false), m.modifier.id, m.modifier.amount.to_bits() as i64));
                }
                static LEFT: Looked<Option<String>> = Looked::new();
                let Some(left) = LEFT.get(format!("{given}{saved:?}"), || bridge::attributes(&saved, &given)) else {
                    return;
                };
                event.modifiers.clear();
                for line in left.lines() {
                    let words: Vec<&str> = line.split(' ').collect();
                    let [attribute, id, amount, how, slots] = words.as_slice() else {
                        continue;
                    };
                    if let (Ok(attribute), Ok(id), Ok(amount), Some(how), Some(slots)) = (Identifier::parse(&entities::attribute(attribute, true)), Identifier::parse(id), amount.parse::<i64>(),
                        how.parse::<usize>().ok().and_then(|n| OPERATIONS.get(n)), SLOT_GROUPS.iter().find(|g| g.0 == *slots)) {
                        event.modifiers.add(attribute, AttributeModifier::new(id, f64::from_bits(amount as u64), *how), slots.1);
                    }
                }
            }

            /// The enchantments of a stack of the mod's, its item's own too (bridge.rs, enchantments). Asked many times each tick of what one wears: those of the last stacks are kept, by what they are.
            fn enchantments(event: &mut GetEnchantmentLevelEvent<'_>) {
                type Seen = (ItemKey, Option<Compound>, Vec<(String, u32)>);
                static SEEN: std::sync::Mutex<Vec<Seen>> = std::sync::Mutex::new(Vec::new());
                let item = event.stack.item();
                if !ENCHANTING.lock().unwrap_or_else(|e| e.into_inner()).contains(&item) {
                    return;
                }
                let own = event.stack.components().map(|c| c.as_nbt());
                let known = SEEN.lock().unwrap_or_else(|e| e.into_inner()).iter().rev().find(|seen| seen.0 == item && seen.1.as_ref() == own).map(|seen| seen.2.clone());
                let all = match known {
                    Some(all) => all,
                    None => {
                        let Some(all) = saved_unhosted(event.stack).and_then(|saved| bridge::enchantments(&saved)) else {
                            return;
                        };
                        let mut seen = SEEN.lock().unwrap_or_else(|e| e.into_inner());
                        if seen.len() >= 32 {
                            seen.remove(0);
                        }
                        seen.push((item, own.cloned(), all.clone()));
                        all
                    }
                };
                event.enchantments.retain(|id, _| all.iter().any(|one| Identifier::parse(&one.0).is_ok_and(|one| one == *id)));
                for (id, level) in all {
                    if let Ok(id) = Identifier::parse(&id) {
                        event.enchantments.set(id, level);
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

            /// What the mod's listeners made of a right click on a block (events.rs, clicked).
            fn clicked(event: &mut RightClickBlockEvent<'_>, done: Option<Compound>) -> Flow {
                let Some((block, item, cancelled)) = done.map(|done| events::click_said(&done)) else {
                    return Flow::Continue;
                };
                if block != TriState::Default {
                    *event.use_block = block;
                }
                if item != TriState::Default {
                    *event.use_item = item;
                }
                match cancelled {
                    Some(result) => {
                        *event.cancellation_result = result;
                        Flow::Cancel
                    }
                    None => Flow::Continue,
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
                bridge::used(bridge::at(dimension, click.pos), (player.uuid(), name), flags, main, off, click.hit.point, face as i32, &mut world)
            }

            """, """
            /// One side of a block entity of the mod's, for Horizon's hoppers and other mods: its Java's own item handler there. Horizon's slots stay the truth: what the Java changes of them is written there
            /// in the transaction, and taken back with it.
            struct SideItems {
                at: bridge::At,
                level: LevelRef,
                entity: BlockEntityRef,
                dimension: String,
                /// How many slots Horizon keeps of it; none for one whose Java alone knows what it holds (a transporter).
                slots: u32,
                side: i32,
                /// What the handler's hold, as it was last asked; none once something moved.
                holds: std::sync::Mutex<Option<Vec<Option<(ItemStack, u32)>>>>,
            }

            /// What was put in one that has no slots of Horizon's, or taken out of it, for its Java to do at its next tick: with the transaction, unlike its Java. By position, those that may have some.
            static HANDED: AttachmentType<Compound> = AttachmentType {
                namespace: "{MOD}",
                name: "java_handed",
                default: Compound::new,
                codec: Some(AttachmentCodec { encode: |kept| Ok(kept.clone()), decode: |kept| Ok(kept.clone()) }),
                copy_on_death: false,
                sync: false,
            };
            static HANDED_AT: std::sync::Mutex<std::collections::BTreeSet<bridge::At>> = std::sync::Mutex::new(std::collections::BTreeSet::new());

            fn side_items(host: &mut dyn ServerHost, asked: BlockSide) -> Option<Box<dyn ResourceHandler<ItemResource>>> {
                let dimension = asked.level.dimension().id(&*host)?.to_string();
                let state = asked.level.block_state(&*host, asked.pos).and_then(|s| host.block_state_string(s))?;
                let block = state.split('[').next().unwrap_or_default();
                let slots = types::CONTAINERS.iter().find(|c| c.0 == block).map(|c| c.1).or_else(|| types::SLOTS.iter().find(|s| s.0 == block).map(|s| s.1)).unwrap_or(0) as u32;
                let side = asked.side.map_or(-1, |side| FACES.iter().position(|f| *f == side).unwrap_or(0) as i32);
                let items = SideItems { at: bridge::at(&dimension, asked.pos), level: asked.level, entity: host.block_entity(asked.level, asked.pos)?, dimension, slots, side, holds: std::sync::Mutex::new(None) };
                items.look(host).then(|| Box::new(items) as Box<dyn ResourceHandler<ItemResource>>)
            }

            /// So many of a stack; none of nothing.
            fn many(stack: &ItemStack, count: u32) -> Option<ItemStack> {
                let mut many = stack.clone();
                (count > 0 && many.set_count(count).is_ok()).then_some(many)
            }

            /// Direction's, in its order.
            const FACES: [Direction; 6] = [Direction::Down, Direction::Up, Direction::North, Direction::South, Direction::West, Direction::East];

            impl SideItems {
                fn ask(&self, host: &mut dyn ServerHost, what: bridge::Reach) -> Option<bridge::Reached> {
                    let items = (0..self.slots).map(|i| self.entity.item_slot(&*host, i).ok().flatten().and_then(|stack| stack.to_nbt(&*host))).collect();
                    bridge::reach(self.at, self.side, items, what, &mut |question: &[u16]| answer(&mut *host, Some(self.level), Some(&self.dimension), question, false))
                }

                /// Whether there is one there; what it holds, looked at again when something moved.
                fn look(&self, host: &mut dyn ServerHost) -> bool {
                    if self.holds.lock().unwrap_or_else(|e| e.into_inner()).is_some() {
                        return true;
                    }
                    let Some(all) = self.ask(host, bridge::Reach::All) else {
                        return false;
                    };
                    let holds = all.holds.into_iter().map(|one| one.and_then(|(saved, n)| Some((ItemStack::from_nbt(&*host, &saved)?, n)))).collect();
                    *self.holds.lock().unwrap_or_else(|e| e.into_inner()) = Some(holds);
                    true
                }

                fn held(&self, host: &mut dyn ServerHost, index: usize) -> Option<(ItemStack, u32)> {
                    self.look(host);
                    let held = self.holds.lock().unwrap_or_else(|e| e.into_inner()).as_ref()?.get(index)?.clone();
                    if self.slots > 0 {
                        return held;
                    }
                    // What waits for its Java, as if it were done.
                    let handed = self.handed(&mut *host);
                    match (handed.get(&key("slot")), handed.get(&key("take")), handed.get(&key("stack"))) {
                        (Some(Tag::Int(slot)), Some(Tag::Int(n)), _) if *slot == index as i32 => held.and_then(|(one, had)| Some((one, had.checked_sub(*n as u32).filter(|left| *left > 0)?))),
                        (Some(Tag::Int(slot)), _, Some(Tag::Compound(saved))) if *slot == index as i32 => {
                            let stack = ItemStack::from_nbt(&*host, saved)?;
                            let more = stack.count();
                            Some(held.map_or((stack, more), |(one, had)| (one, had + more)))
                        }
                        _ => held,
                    }
                }

                /// What waits for its Java: "stack" put there, or so many to "take".
                fn handed(&self, host: &mut dyn ServerHost) -> Compound {
                    HANDED.get_existing(host.attachments(), Holder::BlockEntity(self.at_pos())).ok().flatten().unwrap_or_default()
                }

                /// That waits for its Java's next tick, one thing at a time: what the Java says of the next supposes that the last was done.
                fn wait(&self, host: &mut dyn ServerHost, index: usize, what: &str, thing: Tag) -> bool {
                    let mut handed = Compound::new();
                    handed.insert(key(what), thing);
                    handed.insert(key("side"), Tag::Int(self.side));
                    handed.insert(key("slot"), Tag::Int(index as i32));
                    let kept = HANDED.set(host.attachments(), Holder::BlockEntity(self.at_pos()), handed).is_ok();
                    if kept {
                        HANDED_AT.lock().unwrap_or_else(|e| e.into_inner()).insert(self.at);
                    }
                    kept
                }

                /// What its Java says would move of one of its slots, done to Horizon's: as many as that one, which shows a stack of more, has room for or holds. How many moved.
                fn moved(&self, host: &mut dyn ServerHost, tx: &Transaction, what: bridge::Reach) -> u32 {
                    let Some((slot, by, one)) = self.ask(host, what).and_then(|done| done.moves) else {
                        return 0;
                    };
                    let Ok(there) = self.entity.item_slot(&*host, slot as u32) else {
                        return 0;
                    };
                    let Some(kind) = there.clone().or_else(|| ItemStack::from_nbt(&*host, &one)) else {
                        return 0;
                    };
                    let had = there.as_ref().map_or(0, ItemStack::count);
                    let most = host.max_stack_size(kind.item()).unwrap_or(64);
                    let moved = if by > 0 { (by as u32).min(most.saturating_sub(had)) } else { by.unsigned_abs().min(had) };
                    let now = if by > 0 { had + moved } else { had - moved };
                    if moved == 0 || self.entity.set_item_slot(&mut *host, tx, slot as u32, many(&kind, now)).is_err() {
                        return 0;
                    }
                    *self.holds.lock().unwrap_or_else(|e| e.into_inner()) = None;
                    // Its next tick looks at every slot again: this may be taken back.
                    slots_kept().remove(&self.at);
                    moved
                }

                /// Into one that has no slots of Horizon's: as many as its Java would take, handed to it at its next tick.
                fn hand(&self, host: &mut dyn ServerHost, index: usize, stack: &ItemStack) -> u32 {
                    let Some(saved) = stack.to_nbt(&*host) else {
                        return 0;
                    };
                    if !self.handed(host).is_empty() {
                        return 0;
                    }
                    let went = self.ask(host, bridge::Reach::Try(index, saved)).map_or(0, |done| done.number);
                    let Some(saved) = many(stack, went).and_then(|stack| stack.to_nbt(&*host)) else {
                        return 0;
                    };
                    if self.wait(host, index, "stack", Tag::Compound(saved)) { went } else { 0 }
                }

                /// Out of one that has none: as many as its Java would give.
                fn draw(&self, host: &mut dyn ServerHost, index: usize, amount: u32) -> u32 {
                    if !self.handed(host).is_empty() {
                        return 0;
                    }
                    let went = self.ask(host, bridge::Reach::Show(index, amount)).map_or(0, |done| done.number);
                    if went > 0 && self.wait(host, index, "take", Tag::Int(went as i32)) { went } else { 0 }
                }

                fn at_pos(&self) -> [i32; 3] {
                    [self.at[0], self.at[1], self.at[2]]
                }
            }

            impl ResourceHandler<ItemResource> for SideItems {
                fn size(&self, host: &mut dyn ServerHost) -> usize {
                    self.look(host);
                    self.holds.lock().unwrap_or_else(|e| e.into_inner()).as_ref().map_or(0, Vec::len)
                }

                fn resource(&self, host: &mut dyn ServerHost, index: usize) -> Option<ItemResource> {
                    self.held(host, index).map(|held| ItemResource::of(&held.0))
                }

                fn amount(&self, host: &mut dyn ServerHost, index: usize) -> u32 {
                    self.held(host, index).map_or(0, |held| held.1)
                }

                fn capacity(&self, host: &mut dyn ServerHost, index: usize, resource: &ItemResource) -> u32 {
                    let one = resource.to_stack(1).and_then(|stack| stack.to_nbt(&*host));
                    one.and_then(|one| self.ask(host, bridge::Reach::Room(index, one))).map_or(0, |done| done.number)
                }

                fn is_valid(&self, host: &mut dyn ServerHost, index: usize, resource: &ItemResource) -> bool {
                    let one = resource.to_stack(1).and_then(|stack| stack.to_nbt(&*host));
                    one.and_then(|one| self.ask(host, bridge::Reach::Fits(index, one))).is_some_and(|done| done.number != 0)
                }

                fn insert(&self, host: &mut dyn ServerHost, tx: &Transaction, index: usize, resource: &ItemResource, amount: u32) -> u32 {
                    let Some(stack) = resource.to_stack(amount.min(99)).filter(|_| amount > 0) else {
                        return 0;
                    };
                    if self.slots == 0 {
                        return self.hand(host, index, &stack);
                    }
                    match stack.to_nbt(&*host) {
                        Some(saved) => self.moved(host, tx, bridge::Reach::Put(index, saved)),
                        None => 0,
                    }
                }

                fn extract(&self, host: &mut dyn ServerHost, tx: &Transaction, index: usize, resource: &ItemResource, amount: u32) -> u32 {
                    if amount == 0 || self.resource(host, index).as_ref() != Some(resource) {
                        return 0;
                    }
                    if self.slots == 0 { self.draw(host, index, amount) } else { self.moved(host, tx, bridge::Reach::Take(index, amount)) }
                }
            }

            /// What was handed to one of them since its last tick, or taken of it (SideItems::wait): its Java does it, and what it doesn't take any more waits for it.
            fn take_handed(host: &mut dyn ServerHost, at: bridge::At, level: Option<LevelRef>, dimension: &str) {
                if !HANDED_AT.lock().unwrap_or_else(|e| e.into_inner()).remove(&at) {
                    return;
                }
                let pos = [at[0], at[1], at[2]];
                let Some(mut handed) = HANDED.remove(host.attachments(), Holder::BlockEntity(pos)).ok().flatten() else {
                    return;
                };
                let number = |name: &str| if let Some(Tag::Int(n)) = handed.get(&key(name)) { *n } else { 0 };
                let (side, slot) = (number("side"), number("slot") as usize);
                let Some(Tag::Compound(saved)) = handed.get(&key("stack")).cloned() else {
                    let take = bridge::Reach::Draw(slot, number("take").max(0) as u32);
                    bridge::reach(at, side, Vec::new(), take, &mut |question: &[u16]| answer(&mut *host, level, Some(dimension), question, true));
                    return;
                };
                let Some(stack) = ItemStack::from_nbt(&*host, &saved) else {
                    return;
                };
                let went = bridge::reach(at, side, Vec::new(), bridge::Reach::Give(slot, saved), &mut |question: &[u16]| answer(&mut *host, level, Some(dimension), question, true)).map_or(0, |done| done.number);
                let left = stack.count().saturating_sub(went);
                if let Some(left) = many(&stack, left).and_then(|stack| stack.to_nbt(&*host)) {
                    handed.insert(key("stack"), Tag::Compound(left));
                    if HANDED.set(host.attachments(), Holder::BlockEntity(pos), handed).is_ok() {
                        HANDED_AT.lock().unwrap_or_else(|e| e.into_inner()).insert(at);
                    }
                }
            }

            """, """
            /// What a block that isn't the mod's holds, as one of its sides reaches it (HorizonBlockItems: "store WHAT X Y Z SIDE" and what about, the side in Direction's order, "-" for none in
            /// particular): Horizon's own handler of items there, by its container's sides, both halves of a chest as one; "-" where there is none. "size", its slots; "all", what they hold; "limit",
            /// what one takes of anything; "fits", whether a stack may be there; "put" and "take", how much of it went in or came out, taken back when it was only tried.
            fn stored(host: &mut dyn ServerHost, level: LevelRef, about: &str) -> Option<String> {
                let mut words = about.splitn(8, ' ');
                let what = words.next()?;
                let mut pos = [0; 3];
                for at in &mut pos {
                    *at = words.next()?.parse().ok()?;
                }
                let side = match words.next()? {
                    "-" => None,
                    n => Some(*FACES.get(n.parse::<usize>().ok()?)?),
                };
                let Some(store) = level.capability(host, &mod_api::ITEMS, pos, side) else {
                    return Some("-".to_string());
                };
                let size = store.size(host);
                if what == "size" {
                    return Some(size.to_string());
                }
                if what == "all" {
                    let mut all = Compound::new();
                    for i in 0..size {
                        let held = store.resource(host, i).and_then(|kind| kind.to_stack(store.amount(host, i))).and_then(|stack| stack.to_nbt(&*host));
                        if let Some(saved) = held {
                            all.insert(i.to_string().as_str().into(), Tag::Compound(saved));
                        }
                    }
                    bridge::hand(Tag::Compound(all));
                    return Some("tag".to_string());
                }
                let slot: usize = words.next()?.parse().ok()?;
                if slot >= size {
                    return Some("0".to_string());
                }
                if what == "limit" {
                    // Its container's own, which for what goes by 64 Horizon cuts to that: the game's is 99 then.
                    let stone = ItemResource::of(&ItemStack::of(host.item_key(&Identifier::parse("minecraft:stone").ok()?)?));
                    let most = store.capacity(host, slot, &stone);
                    return Some(if most == 64 { 99 } else { most }.to_string());
                }
                // What follows is one text: a stack's may have spaces.
                let rest = words.collect::<Vec<_>>().join(" ");
                if what == "fits" {
                    let kind = ItemResource::of(&host.item_from_snbt(&rest)?);
                    return Some(store.is_valid(host, slot, &kind).to_string());
                }
                let (now, rest) = rest.split_once(' ')?;
                let (kind, amount) = if what == "put" {
                    let stack = host.item_from_snbt(rest)?;
                    (ItemResource::of(&stack), stack.count() as u32)
                } else {
                    match store.resource(host, slot) {
                        Some(kind) => (kind, rest.parse().ok()?),
                        None => return Some("0".to_string()),
                    }
                };
                let moved = host.transaction(|host, tx| {
                    let moved = if what == "put" { store.insert(host, tx, slot, &kind, amount) } else { store.extract(host, tx, slot, &kind, amount) };
                    if now == "true" { Ok(moved) } else { Err(moved) }
                });
                Some(moved.unwrap_or_else(|tried| tried).to_string())
            }

            /// How Horizon's own would put a block of the mod's there, by the game's block it is declared like (HorizonGameBlocks.stands: "stands BLOCK X Y Z FACE", where it was clicked, whether from
            /// inside, how the player is turned, whether they crouch, whether what was clicked gives way, what they hold): its state, "-" when it wouldn't go there.
            fn stands(host: &mut dyn ServerHost, level: LevelRef, about: &str) -> Option<String> {
                let words: Vec<&str> = about.split(' ').collect();
                let [block, x, y, z, face, hx, hy, hz, inside, yaw, pitch, crouching, replaces, item] = words[..] else {
                    return None;
                };
                let key = host.block_state_id(block)?.block();
                let pos: [i32; 3] = [x.parse().ok()?, y.parse().ok()?, z.parse().ok()?];
                let face = face.parse::<usize>().ok()?;
                let to = *[[0, -1, 0], [0, 1, 0], [0, 0, -1], [0, 0, 1], [-1, 0, 0], [1, 0, 0]].get(face)?;
                let face = *FACES.get(face)?;
                let item = Identifier::try_from(item.to_string()).ok().and_then(|id| host.item_key(&id));
                let mut context = PlacementContext::new(BlockPos { x: pos[0], y: pos[1], z: pos[2] }, face, item);
                let clicked = if replaces == "true" { pos } else { [pos[0] - to[0], pos[1] - to[1], pos[2] - to[2]] };
                context.hit_pos = BlockPos { x: clicked[0], y: clicked[1], z: clicked[2] };
                context.hit = [hx.parse().ok()?, hy.parse().ok()?, hz.parse().ok()?];
                context.inside = inside == "true";
                context.yaw = yaw.parse().ok()?;
                context.pitch = pitch.parse().ok()?;
                context.sneaking = crouching == "true";
                context.replace_clicked = replaces == "true";
                let state = level.state_for_placement(host, key, &context).ok()?;
                Some(state.and_then(|state| host.block_state_string(state)).map_or("-".to_string(), without_arms))
            }

            /// A stack a player throws before them ("drop uuid thrown snbt", `thrown` whether it is known to be theirs): whether it was.
            fn drop_stack(host: &mut dyn ServerHost, about: &str) -> Option<bool> {
                let (uuid, rest) = about.split_once(' ')?;
                let (thrown, snbt) = rest.split_once(' ')?;
                let player = host.player(u128::from_str_radix(&uuid.replace('-', ""), 16).ok()?)?;
                let stack = host.item_from_snbt(snbt)?;
                Some(player.drop_stack(&mut *host, stack, thrown == "true").is_ok())
            }

            /// What Horizon's own recipes make of a crafting grid ("craftgrid width height", then each cell's stack, "-" for none, U+0001 before each): the recipe's
            /// id, what it makes and what it leaves in which cells, handed; "-" when it makes nothing. The mod's own recipes aren't asked (`crafted`): its Java knows them.
            fn craft_grid(host: &mut dyn ServerHost, level: Option<LevelRef>, about: &str) -> Option<String> {
                let mut parts = about.split('\\u{1}');
                let (width, height) = parts.next()?.split_once(' ')?;
                let cells = parts.map(|cell| if cell == "-" { Some(None) } else { host.item_from_snbt(cell).map(Some) }).collect::<Option<Vec<_>>>()?;
                let input = RecipeInput::Crafting { width: width.parse().ok()?, height: height.parse().ok()?, slots: cells };
                let Ok(Some(made)) = level?.recipe_for(&*host, &Identifier::try_from("minecraft:crafting".to_string()).ok()?, &input) else {
                    return Some("-".to_string());
                };
                let mut all = Compound::new();
                all.insert("id".into(), Tag::String(made.recipe.to_string().as_str().into()));
                all.insert("result".into(), Tag::Compound(made.output.to_nbt(&*host)?));
                let mut left = Compound::new();
                for (i, stack) in made.remainders.iter().enumerate() {
                    if let Some(saved) = stack.as_ref().and_then(|s| s.to_nbt(&*host)) {
                        left.insert(i.to_string().as_str().into(), Tag::Compound(saved));
                    }
                }
                all.insert("left".into(), Tag::Compound(left));
                bridge::hand(Tag::Compound(all));
                Some("tag".to_string())
            }

            /// The game's trigger for an item used on a block, fired by the mod's Java ("usedon uuid x y z snbt"): whether it was.
            fn used_on(host: &mut dyn ServerHost, about: &str) -> Option<bool> {
                let mut words = about.splitn(5, ' ');
                let player = host.player(u128::from_str_radix(&words.next()?.replace('-', ""), 16).ok()?)?;
                let at = [words.next()?.parse().ok()?, words.next()?.parse().ok()?, words.next()?.parse().ok()?];
                let stack = host.item_from_snbt(words.next()?)?;
                Some(player.trigger_item_used_on_block(&mut *host, at, &stack).is_ok())
            }

            /// A crafting recipe kind of the mod's own (its serializer): Horizon keeps each recipe's file as it is, and the mod's Java says
            /// whether a grid is it, what it gives (a machine's energy and items kept in the better one, say) and what it leaves.
            struct Crafting(&'static str);

            impl CraftingRecipeKind for Crafting {
                type Value = String;

                fn codec(&self) -> Option<CraftingRecipeCodec<String>> {
                    Some(CraftingRecipeCodec::wire())
                }

                fn decode(&self, json: &str) -> Result<String, String> {
                    bridge::crafting(self.0, json);
                    Ok(json.to_string())
                }

                fn write(&self, value: &String) -> Result<String, String> {
                    Ok(value.clone())
                }

                fn matches(&self, value: &String, grid: CraftingGrid) -> bool {
                    crafted(self.0, value, &grid).is_some()
                }

                fn assemble(&self, value: &String, grid: CraftingGrid) -> Option<ItemStack> {
                    unnamed(&crafted(self.0, value, &grid)?.result)
                }

                fn remaining_items(&self, value: &String, grid: CraftingGrid) -> Option<Vec<Option<ItemStack>>> {
                    let done = crafted(self.0, value, &grid)?;
                    let mut left = vec![None; grid.cells.len()];
                    for (i, stack) in done.remains {
                        if let Some(cell) = left.get_mut(i) {
                            *cell = unnamed(&stack);
                        }
                    }
                    Some(left)
                }
            }

            /// Every item's key and id, as the world's data was read: a crafting grid is asked about where no host is at hand to say them.
            static ITEMS: std::sync::Mutex<Option<(std::collections::HashMap<ItemKey, String>, std::collections::HashMap<String, ItemKey>)>> = std::sync::Mutex::new(None);

            fn name_items(host: &dyn Host, keys: Vec<ItemKey>) {
                let names: std::collections::HashMap<ItemKey, String> = keys.into_iter().map(|k| (k, k.id(host))).collect();
                let back = names.iter().map(|(k, id)| (id.clone(), *k)).collect();
                *ITEMS.lock().unwrap_or_else(|e| e.into_inner()) = Some((names, back));
            }

            /// What a grid gives by a recipe of the mod's (bridge.rs, craft): asked of its Java only when as many cells hold something as its pattern has symbols.
            fn crafted(kind: &str, recipe: &str, grid: &CraftingGrid) -> Option<bridge::Crafted> {
                let held = grid.cells.iter().flatten().count();
                // Asked in the middle of a question of its own (craft_grid): its Java has looked at its own recipes already.
                if held == 0 || bridge::waiting() || symbols(recipe).is_some_and(|n| n != held) {
                    return None;
                }
                let cells = {
                    let items = ITEMS.lock().unwrap_or_else(|e| e.into_inner());
                    let names = &items.as_ref()?.0;
                    let mut cells = Compound::new();
                    for (i, stack) in grid.cells.iter().enumerate() {
                        let Some(stack) = stack else {
                            continue;
                        };
                        let mut saved = Compound::new();
                        saved.insert("id".into(), Tag::String(names.get(&stack.item())?.as_str().into()));
                        saved.insert("count".into(), Tag::Int(stack.count() as i32));
                        if let Some(patch) = stack.components().filter(|c| !c.as_nbt().is_empty()) {
                            saved.insert("components".into(), Tag::Compound(patch.as_nbt().clone()));
                        }
                        cells.insert(i.to_string().as_str().into(), Tag::Compound(saved));
                    }
                    cells
                };
                bridge::craft(kind, recipe, grid.width as i32, grid.height as i32, cells)
            }

            /// How many cells a shaped recipe's file fills, its pattern's symbols; None for a recipe without a pattern.
            fn symbols(recipe: &str) -> Option<usize> {
                let rows = recipe.split_once("\\"pattern\\"")?.1.split_once('[')?.1;
                let (mut n, mut inside, mut escaped) = (0, false, false);
                for c in rows.chars() {
                    match (inside, c) {
                        (false, ']') => return Some(n),
                        (false, c) => inside = c == '"',
                        (true, '\\\\') if !escaped => {
                            escaped = true;
                            continue;
                        }
                        (true, '"') if !escaped => inside = false,
                        (true, ' ') => {}
                        (true, _) => n += 1,
                    }
                    escaped = false;
                }
                None
            }

            /// A stack as the mod's Java saves it, where no host is at hand (name_items).
            fn unnamed(saved: &Compound) -> Option<ItemStack> {
                let get = |key: &str| saved.iter().find(|(k, _)| String::from_utf16_lossy(&k.0) == key).map(|(_, v)| v);
                let Some(Tag::String(id)) = get("id") else {
                    return None;
                };
                let count = if let Some(Tag::Int(n)) = get("count") { *n } else { 1 };
                let key = *ITEMS.lock().unwrap_or_else(|e| e.into_inner()).as_ref()?.1.get(&String::from_utf16_lossy(&id.0))?;
                let mut stack = ItemStack::new(key, count.try_into().ok()?)?;
                if let Some(Tag::Compound(patch)) = get("components") {
                    if let Err(e) = stack.apply_components(patch) {
                        bridge::said(format!("what a crafting recipe gives can't take its components: {e:?}"));
                        return None;
                    }
                }
                Some(stack)
            }

            /// The mod's items that let a block be used by one who crouches with them (types.rs, USED_ITEMS' 8).
            static BYPASSING: std::sync::Mutex<Vec<ItemKey>> = std::sync::Mutex::new(Vec::new());
            /// Those that have enchantments of their own besides a stack's (types.rs, USED_ITEMS' 32768).
            static ENCHANTING: std::sync::Mutex<Vec<ItemKey>> = std::sync::Mutex::new(Vec::new());

            /// Whether a player who crouches uses the block all the same: each hand holds nothing, or such an item, and one does.
            fn bypasses(host: &dyn Host, player: u128, pos: [i32; 3]) -> bool {
                let bypassing = BYPASSING.lock().unwrap_or_else(|e| e.into_inner());
                if bypassing.is_empty() {
                    return false;
                }
                let Some(player) = host.player(player) else {
                    return false;
                };
                let held = player.inventory_slots(host).unwrap_or_default();
                let selected = player.selected_slot(host).unwrap_or(0) as u32;
                let hands: Vec<&ItemStack> = held.iter().filter(|s| s.0 == selected || s.0 == 40).map(|s| &s.1).collect();
                // Each says so of itself, of that block and who clicks it.
                let about = format!("{} {} {} {:032x}", pos[0], pos[1], pos[2], player.uuid());
                !hands.is_empty() && hands.iter().all(|stack| bypassing.contains(&stack.item()) && stack_says(host, stack, 5, &about) == Some(1))
            }

            /// How many arguments of the mod's commands may have a kind of the package's own (HorizonCommands.MOST).
            const JAVA_ARGUMENTS: i32 = 64;

            /// An argument that Horizon has no kind for, or of which the mod says what it may be: one word or a phrase between quotes, by its number among those of its commands
            /// (HorizonCommands.suggests).
            struct JavaArgument(i32);

            impl mod_api::CommandArgumentType for JavaArgument {
                fn kind(&self) -> mod_api::CommandArgumentKind {
                    mod_api::CommandArgumentKind::Quotable
                }

                /// As it is written: the mod's code reads it as the command is run.
                fn parse(&self, input: &str) -> Result<String, mod_api::CommandArgumentError> {
                    Ok(input.to_string())
                }

                fn suggest(&self, sender: Option<&mod_api::CommandSender>, prefix: &str) -> Vec<mod_api::CommandSuggestion> {
                    let mut asked = sender.map_or_else(Compound::new, |s| events::about(s.uuid(), s.name()));
                    asked.insert("number".into(), Tag::Int(self.0));
                    asked.insert("allowed".into(), Tag::Int(sender.map_or(4, |s| s.permission() as i32)));
                    asked.insert("typed".into(), Tag::String(prefix.into()));
                    let told = bridge::event("suggests", asked, &mut |_| None);
                    let Some(Tag::String(all)) = told.as_ref().and_then(|t| t.get(&"all".into())) else {
                        return Vec::new();
                    };
                    let all = String::from_utf16_lossy(&all.0);
                    all.lines()
                        .filter_map(|line| line.split_once('\\t'))
                        .map(|(text, why)| if why.is_empty() { mod_api::CommandSuggestion::new(text) } else { mod_api::CommandSuggestion::with_tooltip(text, why) })
                        .collect()
                }
            }

            /// The player whose click the mod's Java took last, and the game time then. Their client doesn't run the mod's code, so it doesn't
            /// know: it goes on with the item in the air and the other hand, where NeoForge's stops there.
            static TOOK: std::sync::Mutex<Option<(u128, i64)>> = std::sync::Mutex::new(None);

            /// That player's click was taken now.
            fn takes(host: &dyn ServerHost, player: u128) {
                if let Some(now) = host.level(host.dimension()).and_then(|l| l.game_time(host)) {
                    *TOOK.lock().unwrap_or_else(|e| e.into_inner()) = Some((player, now));
                }
            }

            fn took(host: &dyn ServerHost, player: u128) -> bool {
                let now = host.level(host.dimension()).and_then(|l| l.game_time(host));
                let last = *TOOK.lock().unwrap_or_else(|e| e.into_inner());
                matches!((last, now), (Some((who, then)), Some(now)) if who == player && (0..=1).contains(&(now - then)))
            }

            /// Who uses something, as the mod's Java is told (HorizonBridge.usedItem): who they are, where, how they look, what they have.
            fn them(host: &dyn ServerHost, who: PlayerRef, hand: Hand) -> Option<Compound> {
                let player = who.uuid();
                let entity = who.entity();
                let (position, rotation, eyes) = (entity.position(host)?, entity.rotation(host)?, entity.eye_height(host)?);
                let flags = i32::from(who.is_secondary_use_active(host) == Some(true)) | i32::from(who.is_creative(host) == Some(true)) << 1 | i32::from(who.is_spectator(host) == Some(true)) << 2;
                let mut inventory = Compound::new();
                for (slot, stack) in who.inventory_slots(host)? {
                    if let (0..=40, Some(saved)) = (slot, stack.to_nbt(host)) {
                        inventory.insert(slot.to_string().as_str().into(), Tag::Compound(saved));
                    }
                }
                let text = |s: String| Tag::String(s.as_str().into());
                Some([
                    ("most", Tag::Long((player >> 64) as i64)),
                    ("least", Tag::Long(player as i64)),
                    ("name", text(who.name(host)?)),
                    ("flags", Tag::Int(flags)),
                    ("x", Tag::Double(position[0].to_bits())),
                    ("y", Tag::Double(position[1].to_bits())),
                    ("z", Tag::Double(position[2].to_bits())),
                    ("yaw", Tag::Float(rotation[0].to_bits())),
                    ("pitch", Tag::Float(rotation[1].to_bits())),
                    ("eyes", Tag::Float((eyes as f32).to_bits())),
                    ("hand", Tag::Int(i32::from(hand == Hand::Off))),
                    ("selected", Tag::Int(who.selected_slot(host).unwrap_or(0) as i32)),
                    ("inventory", Tag::Compound(inventory)),
                ]
                .into_iter()
                .map(|(k, v)| (k.into(), v))
                .collect())
            }

            """, """
            /// A player uses what `hand` holds, as `how` says (HorizonBridge.usedItem: 0 the block's answer to it, 1 the item before the block,
            /// 2 the item on it, 3 in the air): the mod's Java does it, given them as they are and all they have, and what it changed
            /// of that is written back. None where it can't say: Horizon's own goes on.
            fn item_used(host: &mut dyn ServerHost, how: i32, player: u128, hand: Hand, at: [i32; 3], hit: Option<&BlockHit>) -> Option<InteractionResult> {
                says::placed_none(host);
                let who = host.player(player)?;
                let dimension = host.dimension();
                let level = host.level(dimension)?;
                let them = them(host, who, hand)?;
                let (point, face, inside) = hit.map_or(([0.0; 3], [0, 1, 0], false), |h| (h.point, h.face, h.inside));
                let face = [[0, -1, 0], [0, 1, 0], [0, 0, -1], [0, 0, 1], [-1, 0, 0], [1, 0, 0]].iter().position(|f| *f == face).unwrap_or(1) as i32;
                let used = {
                    let mut world = |question: &[u16]| answer(&mut *host, Some(level), Some(dimension), question, true);
                    bridge::used_item(how, them, player, at, point, face, inside, &mut world)?
                };
                for (slot, stack) in used.changed {
                    let stack = stack.and_then(|saved| ItemStack::from_nbt(&*host, &saved));
                    if let Err(e) = who.set_inventory_slot(&mut *host, slot, stack) {
                        bridge::said(format!("what the mod's Java changed in a player's slot {slot} couldn't be written: {e:?}"));
                    }
                }
                if let Some(screen) = used.opened {
                    if !(if how == 0 { open(host, level, who, at, screen) } else { here::open(host, Some(level), who) }) {
                        bridge::menu_closed(player, &mut |question: &[u16]| answer(&mut *host, Some(level), Some(dimension), question, true));
                    }
                }
                if let 1..=3 = used.result {
                    takes(&*host, player);
                }
                Some(match used.result {
                    // Its block is put there, which is Horizon's own to do, in the state the mod's own says (says.rs, state_for_placement).
                    5 => {
                        if let Some((at, state)) = used.places {
                            says::places(host, level, at, &state);
                        }
                        return None;
                    }
                    1 => InteractionResult::SuccessServer,
                    2 => InteractionResult::Consume,
                    3 => InteractionResult::Fail,
                    4 => InteractionResult::TryWithEmptyHand,
                    _ => InteractionResult::Pass,
                })
            }

            /// Horizon's menu over the block entity at `pos`, once the mod's Java opened its own, with a screen of the mod's of that size
            /// or without one; false when Horizon doesn't open it, said.
            fn open(host: &mut dyn ServerHost, level: LevelRef, player: PlayerRef, pos: [i32; 3], screen: Option<[i32; 2]>) -> bool {
                let state = level.block_state(&*host, pos).and_then(|s| host.block_state_string(s)).map(without_arms).unwrap_or_default();
                let block = state.split('[').next().unwrap_or_default().to_string();
                // One the package declares no container for (a structure's, whose menu is there once it is whole): as one with no block.
                let Some(entity) = host.block_entity(level, pos).filter(|_| types::CONTAINERS.iter().any(|c| c.0 == block)) else {
                    return here::open(host, Some(level), player);
                };
                screens::opens(&block, screen);
                OPENING.store(true, std::sync::atomic::Ordering::Relaxed);
                let opened = player.open_menu(&mut *host, entity);
                OPENING.store(false, std::sync::atomic::Ordering::Relaxed);
                if !matches!(opened, Ok(true)) {
                    bridge::said(format!("{block} at {pos:?}: its menu couldn't be opened: {opened:?}"));
                    return false;
                }
                true
            }

            /// A line the mod's Java says to one player ("tell uuid bar|chat json"): over their hotbar, or in their chat.
            fn tell(host: &mut dyn ServerHost, about: &str) -> Option<bool> {
                let (uuid, rest) = about.split_once(' ')?;
                let (place, json) = rest.split_once(' ')?;
                let text = host.text_from_json(json).ok()??;
                let player = host.player(u128::from_str_radix(&uuid.replace('-', ""), 16).ok()?)?;
                if place == "bar" { player.action_bar(host, text).ok() } else { player.tell(host, text).ok() }
            }

            /// A block entity type's Part: the blocks it ticks for on the server, and whether its blocks are transmitters (types.rs,
            /// TRANSMITTERS), drawn by it.
            struct Machine {
                id: &'static str,
                ticks: &'static [&'static str],
                transmitter: bool,
                /// Whether its blocks' sides, or their coloured faces, are drawn by its data (types.rs, SIDED and TINTED).
                sided: bool,
            }

            #[mod_api::horizon_part]
            impl BlockPart for Machine {
                /// Using the block does what the mod's own code does (bridge.rs, used: Mekanism's BlockTile.useWithoutItem and
                /// TileEntityMekanism.openGui: whether the player crouches, whether its security lets them in), and Horizon opens
                /// its menu when that opened the mod's. When the mod's Java can't say, the menu opens unless the player crouches
                /// (PASS). Horizon's world opens a menu itself only for the game's container blocks.
                fn use_without_item(&self, host: &mut dyn ServerHost, event: &mut UseWithoutItemEvent<'_>) -> Option<InteractionResult> {
                    let state = without_arms(host.block_state_string(event.state)?);
                    let block = state.split('[').next()?.to_string();
                    let has = types::CONTAINERS.iter().any(|c| c.0 == block);
                    let fills = types::FILLERS.contains(&block.as_str());
                    if !has && self.ticks.is_empty() && !fills {
                        return None;
                    }
                    let (pos, uuid) = (event.click.pos, event.click.player);
                    let player = host.player(uuid)?;
                    let level = host.level(host.dimension())?;
                    // The menu that opens is the larger block's, when it is one of its other cells that is used.
                    let menus = if fills { larger_at(&*host, level, pos).map_or(pos, |l| l.1) } else { pos };
                    let answered = used(&mut *host, level, player, event.click);
                    match answered {
                        Some((true, false, _)) => {
                            takes(&*host, uuid);
                            return Some(InteractionResult::Consume);
                        }
                        Some((false, false, _)) => return Some(InteractionResult::Pass),
                        None if !has => return None,
                        None if player.is_secondary_use_active(&*host) == Some(true) => return Some(InteractionResult::Pass),
                        _ => {}
                    }
                    if open(host, level, player, menus, answered.and_then(|a| a.2)) {
                        takes(&*host, uuid);
                        return Some(InteractionResult::Consume);
                    }
                    let dimension = host.dimension();
                    bridge::menu_closed(uuid, &mut |question: &[u16]| answer(&mut *host, Some(level), Some(dimension), question, true));
                    None
                }

                /// A player uses the block with what a hand holds: the mod's own code says what comes of it (BlockState.useItemOn: a bucket
                /// filled from a tank, a wrench), before the block is used without an item or the item on it (item_used).
                fn use_item_on(&self, host: &mut dyn ServerHost, event: &mut UseItemOnEvent<'_>) -> Option<InteractionResult> {
                    if self.ticks.is_empty() && !host.block_state_string(event.state).is_some_and(|s| types::FILLERS.contains(&block_of(&s))) {
                        return None;
                    }
                    item_used(host, 0, event.click.player, event.click.hand, event.click.pos, Some(&event.click.hit))
                }

                /// A player breaks the block: what its item takes of its block entity is asked while that is there (`broken`);
                /// Horizon removes the block.
                fn on_destroyed_by_player(&self, host: &mut dyn ServerHost, event: &mut OnDestroyedByPlayerEvent<'_>) -> Option<bool> {
                    broken(host, event.pos, event.state, event.will_harvest);
                    if let Some(level) = host.level(host.dimension()) {
                        larger_broken(host, level, event.pos, event.state, event.tool, event.will_harvest);
                    }
                    None
                }

                /// An explosion does.
                fn on_block_exploded(&self, host: &mut dyn ServerHost, event: &mut OnBlockExplodedEvent<'_>) {
                    let pos = [event.pos.x, event.pos.y, event.pos.z];
                    broken(host, pos, event.state, true);
                    if let Some(level) = host.level(host.dimension()) {
                        larger_broken(host, level, pos, event.state, None, true);
                    }
                }

                /// The block was removed from the world (broken, replaced, pushed): the bridge tells its block and the mod's
                /// block entity there at the Java's next turn, as the game tells them (bridge.rs, removed).
                fn affect_neighbors_after_removal(&self, _: &dyn LevelHost, event: &mut AffectNeighborsAfterRemovalEvent<'_>) {
                    let pos = bridge::at(event.dimension.key().id(), [event.pos.x, event.pos.y, event.pos.z]);
                    slots_kept().remove(&pos);
                    bridge::removed(pos, event.moved);
                }

                /// A block beside it changed, and says so to its neighbours (Block.neighborChanged: its redstone, a cable's
                /// connections, a multiblock's shape): its Java is told at its next turn (bridge.rs, beside). Horizon names the
                /// block that changed, not where it is: it is the last one beside this one that told its neighbours (NOTIFIED).
                fn neighbor_changed(&self, host: &mut dyn LevelTicksHost, event: &mut NeighborChangedEvent) {
                    let pos = [event.pos.x, event.pos.y, event.pos.z];
                    let Some(block) = host.block_state_default(event.changed).and_then(|s| host.state_block(s).map(str::to_string)) else {
                        return;
                    };
                    match told_by(event.dimension, pos) {
                        Some(from) => bridge::beside(bridge::at(event.dimension.key().id(), pos), block, from, event.moved),
                        None => bridge::said(format!("a {block} changed beside a block of the mod's, which isn't told: where it is isn't known")),
                    }
                }
            }

            #[mod_api::horizon_part]
            impl BlockEntityPart for Machine {
                /// It ticks on the server when its block gives a ticker there (`EntityBlock.getTicker`, as `dump` found it).
                fn block_entity_ticks(&self, _: &dyn Host, event: &mut BlockEntityTicksEvent<'_>) {
                    if self.ticks.contains(&event.block.split('[').next().unwrap_or_default()) {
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
                    if let HostSide::Server(host) = side {
                        let at = bridge::at(host.dimension(), event.pos);
                        slots_kept().remove(&at);
                        bridge::unloaded(at);
                    }
                }

                /// A server tick: the mod's Java ticks the block entity, made from its saved compound, and what it saves is
                /// written back (bridge.rs). Its item slots in Horizon go to the Java first where they changed there, and
                /// those the Java changed come back; a screen with a gauge gets its energy in the menu's data slots. What
                /// the Java asks of the world is answered from this level (`answer`), whose dimension is kept for the
                /// server's tick.
                fn block_entity_tick(&self, host: &mut dyn ServerHost, event: &mut BlockEntityTickEvent<'_>) {
                    // Of a type several blocks make, the one that stands there.
                    let there = match self.ticks {
                        [one] => Some(*one),
                        ticks => {
                            let state = host.level(host.dimension()).and_then(|level| level.block_state(&*host, event.pos)).and_then(|state| host.block_state_string(state));
                            state.and_then(|state| ticks.iter().copied().find(|block| Some(*block) == state.split('[').next()))
                        }
                    };
                    let Some(block) = there else {
                        *event.reply = BlockEntityTickReply::Unchanged;
                        return;
                    };
                    let id = event.entity.id().to_string();
                    let energy = types::GAUGES.iter().any(|g| g.0 == block);
                    let dimension = host.dimension();
                    let at = bridge::at(dimension, event.pos);
                    let level = host.level(dimension);
                    shares::moved(host);
                    take_handed(host, at, level, dimension);
                    let slots = event.entity.items.len();
                    let as_left = slots == 0 || slots_kept().get(&at).is_some_and(|kept| same_slots(kept, &event.entity.items));
                    let mut world = |question: &[u16]| answer(&mut *host, level, Some(dimension), question, true);
                    let again = if as_left { bridge::tick_again(&id, at, &event.entity.nbt, slots, energy, self.transmitter || self.sided, &mut world) } else { None };
                    let whole = again.is_none();
                    let ticked = again.unwrap_or_else(|| {
                        let items: Vec<Option<Compound>> = event.entity.items.iter().map(|s| s.as_ref().and_then(|s| s.to_nbt(&*host))).collect();
                        let mut world = |question: &[u16]| answer(&mut *host, level, Some(dimension), question, true);
                        bridge::tick_slots(block, &id, at, &event.entity.nbt, items, energy, self.transmitter || self.sided, &mut world)
                    });
                    let mut changed = false;
                    // A transmitter whose connections changed is sent to the clients again, as Mekanism sends its update
                    // packet then: they draw it from them. So is a block whose sides or coloured faces its data draws, once it says otherwise.
                    let mut look = false;
                    let made = whole && self.transmitter;
                    if let Some(saved) = ticked.nbt {
                        look = self.transmitter && transmitter_look(&event.entity.nbt) != transmitter_look(&saved) || self.sided && looks::look(&event.entity.nbt) != looks::look(&saved);
                        event.entity.nbt = saved;
                        changed = true;
                    }
                    if slots > 0 && (whole || !ticked.items.is_empty()) {
                        slots_kept().remove(&at);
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
                        bridge::wrote(at, &now);
                        changed = true;
                    }
                    if slots > 0 {
                        slots_kept().entry(at).or_insert_with(|| event.entity.items.to_vec());
                    }
                    if let Some((stored, max)) = ticked.energy {
                        let data = gauge_data(stored, max);
                        if event.entity.data != data {
                            event.entity.data = data;
                            changed = true;
                        }
                    }
                    if look {
                        host.block_entity_sync(event.pos);
                    }
                    if self.transmitter && (look || made) {
                        let arms: String = transmitter_connections(&transmitter_look(&event.entity.nbt)).iter().zip("dunswe".chars()).filter(|(kind, _)| **kind != 3).map(|(_, side)| side).collect();
                        host.set_block_property_with(event.pos, ARMS, if arms.is_empty() { "none" } else { &arms }, 18);
                    }
                    if !changed {
                        *event.reply = BlockEntityTickReply::Unchanged;
                    }
                }

                /// What clients get of a transmitter's block entity: what its look depends on (transmitter_look). Nothing of
                /// the others: the package draws nothing else from their data.
                fn block_entity_update_tag(&self, event: &mut BlockEntityUpdateTagEvent<'_>) -> Option<Compound> {
                    if self.sided {
                        return looks::look(&event.entity.nbt);
                    }
                    if !self.transmitter {
                        return None;
                    }
                    let look = transmitter_look(&event.entity.nbt);
                    if look.is_empty() { None } else { Some(look) }
                }

                /// A transmitter is drawn as its block entity's connections give it (draw_transmitter), from what the server
                /// sent; a block drawn as an entity model layer as its renderer draws it (draw_layered), turned by its
                /// `facing`; then what the mod's own renderer drew of it (draws.rs). A block no one draws draws nothing here, once.
                fn block_entity_submit(&self, host: &dyn ClientHost, event: &mut BlockEntitySubmitEvent<'_>) {
                    let own = draws::draws(self.id);
                    if let Some(&(_, parts, diversion, glass)) = types::TRANSMITTERS.iter().find(|t| t.0 == event.block) {
                        // What the mod's own renderer draws of it, what it carries, changes at each frame.
                        if draw_transmitter(&mut *event.draw, &event.entity.nbt, parts, diversion, glass) && own != Some(true) {
                            event.draw.keep();
                        }
                    } else if let Some(sided) = types::SIDED.iter().find(|s| s.0 == event.block) {
                        let states = host.block_states();
                        let facing = event.state.property(&states, "facing").ok().flatten();
                        if looks::draw_sides(&mut *event.draw, sided, facing, &looks::look_text(&event.entity.nbt)) && own != Some(true) {
                            event.draw.keep();
                        }
                    } else if let Some(tinted) = types::TINTED.iter().find(|t| t.0 == event.block) {
                        let states = host.block_states();
                        let of = |name: &str| event.state.property(&states, name).ok().flatten().map(str::to_string);
                        // Its server said no colour: this client's own Java may, by the biome or by what the game colours.
                        let (here, known) = if event.entity.nbt.get(&key("horizon:tint")).is_some() { (None, true) } else { let (here, known) = draws::tints(event); (Some(here), known) };
                        if looks::draw_tinted(&mut *event.draw, tinted.1, &of, &event.entity.nbt, here) && known && own != Some(true) {
                            event.draw.keep();
                        }
                    } else if let Some(&(block, layer, sprite, parts)) = types::LAYERED.iter().find(|l| l.0 == event.block).filter(|_| own != Some(true)) {
                        let states = host.block_states();
                        let facing = event.state.property(&states, "facing").ok().flatten();
                        draw_layered(&mut *event.draw, facing, block, layer, sprite, parts);
                        return;
                    } else if own == Some(false) {
                        event.draw.keep();
                        return;
                    }
                    if own == Some(true) {
                        draws::submit(event);
                    }
                }

                /// Where the mod's own renderer draws it, as it last did.
                fn block_entity_render_bounding_box(&self, _: &dyn ClientHost, event: &mut BlockEntityRenderBoundingBoxEvent<'_>) {
                    if draws::draws(self.id) == Some(true) {
                        draws::bounds(event);
                    }
                }

                /// A transmitter is drawn as far as its chunk is, as NeoForge draws it with the chunk's blocks: 512 blocks, the
                /// game's longest render distance (32 chunks).
                fn block_entity_view_distance(&self, _: &dyn ClientHost, event: &mut BlockEntityViewDistanceEvent<'_>) {
                    if types::TRANSMITTERS.iter().any(|t| t.0 == event.block) || types::SIDED.iter().any(|s| s.0 == event.block) || types::TINTED.iter().any(|t| t.0 == event.block) {
                        event.distance = 512.0;
                    } else if let Some(far) = draws::distance(self.id) {
                        event.distance = f64::from(far);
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

            /// Whether the player has them drawn with textures nothing shows through (Mekanism's client setting opaqueTransmitters), as the mod's Java said last (draws.rs, "opaque"): the same
            /// pieces, in a folder of their own. None until it has.
            static OPAQUE: std::sync::Mutex<Option<bool>> = std::sync::Mutex::new(None);

            /// The transmitters' pieces, each a model (Models.TRANSMITTER): `<parts>/<side>_<type>` for each object of their
            /// OBJ, and `<parts>/<side>_none_side` with the texture `#side`; their glass' the same way.
            fn transmitter_models() -> Vec<String> {
                let mut all = Vec::new();
                for parts in types::TRANSMITTERS.iter().flat_map(|t| [t.1, t.3]).filter(|parts| !parts.is_empty()).flat_map(|parts| [parts.to_string(), format!("{parts}/opaque")]) {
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

            /// The property by which a transmitter's state has the shape of its arms here (Arms.java).
            pub const ARMS: &str = "{ARMS}";

            /// The property by which a block that fills another cell of a larger one of the mod's has the shape of that cell (Cells.java).
            pub const CELL: &str = "{CELL}";

            /// A state's text as the mod's Java knows it: without those properties.
            pub fn without_arms(text: String) -> String {
                if let Some(held) = [("=true", "=water"), ("=false", "=empty")].iter().find(|v| text.contains(&format!("{WATER}{}", v.0))).filter(|_| logs(&text)) {
                    return without_arms(sorted(&text.replace(&format!("{WATER}{}", held.0), &format!("{LOGGED}{}", held.1))));
                }
                let Some(at) = [ARMS, CELL].iter().find_map(|name| text.find(name).filter(|at| text[at + name.len()..].starts_with('='))) else {
                    return text;
                };
                let (before, rest) = text.split_at(at);
                let after = &rest[rest.find([',', ']']).unwrap_or(rest.len())..];
                match after.strip_prefix(',') {
                    Some(others) => format!("{before}{others}"),
                    None => match before.strip_suffix(',') {
                        Some(others) => format!("{others}{after}"),
                        None => before.trim_end_matches('[').to_string(),
                    },
                }
            }

            fn block_of(state: &str) -> &str {
                state.split('[').next().unwrap_or(state)
            }

            fn says(state: &str, property: &str) -> bool {
                state.split_once('[').is_some_and(|(_, rest)| rest.trim_end_matches(']').split(',').any(|p| p == property))
            }

            /// Which cell of a larger block of the mod's `pos` is, by those that are around: what CELL says there (types.rs, CELLS), "none" when it is of none.
            fn cell_at(host: &dyn Host, level: LevelRef, pos: [i32; 3]) -> &'static str {
                larger_at(host, level, pos).map_or("none", |(value, _)| value)
            }

            /// And where that larger block is.
            fn larger_at(host: &dyn Host, level: LevelRef, pos: [i32; 3]) -> Option<(&'static str, [i32; 3])> {
                let mut seen: std::collections::BTreeMap<[i32; 3], String> = std::collections::BTreeMap::new();
                for &(block, when, from, value) in types::CELLS {
                    let at = [pos[0] - from[0], pos[1] - from[1], pos[2] - from[2]];
                    let state = seen.entry(at).or_insert_with(|| state_at(host, level, at));
                    if block_of(state) == block && when.split(',').all(|w| w.is_empty() || says(state, w)) {
                        return Some((value, at));
                    }
                }
                None
            }

            /// One of the blocks that fill a larger one is broken: that one is, as the mod's own code has it (Mekanism's BlockBounding: playerDestroy, onExplosionHit), and drops what it does; `drops` false: nothing
            /// drops, and what it holds goes with it. The mod's Java then takes the others away.
            fn larger_broken(host: &mut dyn ServerHost, level: LevelRef, pos: [i32; 3], state: BlockState, tool: Option<&ItemStack>, drops: bool) {
                if types::FILLERS.is_empty() || !host.block_state_string(state).is_some_and(|s| types::FILLERS.contains(&block_of(&s))) {
                    return;
                }
                let Some((_, larger)) = larger_at(&*host, level, pos) else {
                    return;
                };
                let Some(whole) = level.block_state(&*host, larger) else {
                    return;
                };
                broken(host, larger, whole, drops);
                if drops {
                    if let Err(e) = level.destroy_block(host, larger, true, tool, false) {
                        bridge::said(format!("the block at {larger:?}, broken by another of its cells, couldn't be: {e:?}"));
                    }
                }
            }

            fn state_at(host: &dyn Host, level: LevelRef, at: [i32; 3]) -> String {
                level.block_state(host, at).and_then(|state| host.block_state_string(state)).unwrap_or_default()
            }

            /// A filler's state with its cell.
            fn in_cell(state: &str, cell: &str) -> String {
                let state = without_cell(state);
                sorted(&match state.split_once('[') {
                    Some((block, rest)) => format!("{block}[{CELL}={cell},{rest}"),
                    None => format!("{state}[{CELL}={cell}]"),
                })
            }

            fn without_cell(state: &str) -> String {
                let Some((block, rest)) = state.split_once('[') else {
                    return state.to_string();
                };
                let others: Vec<&str> = rest.trim_end_matches(']').split(',').filter(|p| p.split('=').next() != Some(CELL)).collect();
                if others.is_empty() { block.to_string() } else { format!("{block}[{}]", others.join(",")) }
            }

            /// A filler there has the shape of its cell, when it has another.
            fn cell_kept(host: &mut dyn ServerHost, level: LevelRef, at: [i32; 3]) {
                let state = state_at(&*host, level, at);
                if !types::FILLERS.contains(&block_of(&state)) {
                    return;
                }
                let cell = cell_at(&*host, level, at);
                if says(&state, &format!("{CELL}={cell}")) {
                    return;
                }
                if let Some(id) = host.block_state_id(&in_cell(&state, cell)) {
                    // Clients are told; nothing around it is, nor asked its shape.
                    if let Err(e) = level.set_block(host, at, id, BlockUpdateFlags::CLIENTS | BlockUpdateFlags::KNOWN_SHAPE) {
                        bridge::said(format!("{state} at {at:?} couldn't be given the shape of its cell: {e:?}"));
                    }
                }
            }

            /// Those that fill the other cells of the larger block at `pos`.
            fn cells_around(host: &mut dyn ServerHost, level: LevelRef, pos: [i32; 3]) {
                let state = state_at(&*host, level, pos);
                let all: std::collections::BTreeSet<[i32; 3]> = types::CELLS.iter().filter(|c| c.0 == block_of(&state)).map(|c| [pos[0] + c.2[0], pos[1] + c.2[1], pos[2] + c.2[2]]).collect();
                for at in all {
                    cell_kept(host, level, at);
                }
            }

            /// The chunks that came into the world since the last tick's end.
            static CAME: std::sync::Mutex<Vec<(String, [i32; 2])>> = std::sync::Mutex::new(Vec::new());

            /// What was put there by an older package than this has no cell yet: looked at as its chunk comes, those of a larger block beside it too.
            fn chunks_came(host: &mut dyn ServerHost) {
                let came = std::mem::take(&mut *CAME.lock().unwrap_or_else(|e| e.into_inner()));
                for (dimension, [x, z]) in came {
                    let Some((level, (min, height))) = host.level(&dimension).and_then(|l| Some((l, l.height(&*host)?))) else {
                        continue;
                    };
                    for there in level.block_entities(&*host, [x << 4, min, z << 4], [(x << 4) + 16, min + height, (z << 4) + 16]).unwrap_or_default() {
                        if !there.id.starts_with("{MOD}:") {
                            continue;
                        }
                        let state = state_at(&*host, level, there.pos);
                        if types::FILLERS.contains(&block_of(&state)) {
                            cell_kept(host, level, there.pos);
                        } else if types::CELLS.iter().any(|c| c.0 == block_of(&state)) {
                            cells_around(host, level, there.pos);
                        }
                    }
                }
            }

            /// The game's property for a block that holds water, by which Horizon has those of the mod's that hold a fluid by its own (types.rs, LOGS; Adjusted.java).
            const WATER: &str = "waterlogged";
            const LOGGED: &str = "fluid_logged";

            fn logs(state: &str) -> bool {
                types::LOGS.contains(&state.split('[').next().unwrap_or(state))
            }

            /// A state's text with its properties in the order of their names, as Horizon's texts have them.
            fn sorted(state: &str) -> String {
                let Some((block, rest)) = state.split_once('[') else {
                    return state.to_string();
                };
                let mut all: Vec<&str> = rest.trim_end_matches(']').split(',').collect();
                all.sort_unstable_by_key(|p| p.split('=').next().unwrap_or(p).to_string());
                format!("{block}[{}]", all.join(","))
            }

            /// A state as the mod's Java writes it, for Horizon: a block that holds a fluid by the mod's property holds water, or nothing, by the game's.
            pub fn ours(state: &str) -> String {
                if !state.contains(LOGGED) || !logs(state) {
                    return state.to_string();
                }
                let held = [("=water", "=true"), ("=empty", "=false"), ("=lava", "=false")].iter().find(|v| state.contains(&format!("{LOGGED}{}", v.0)));
                held.map_or_else(|| state.to_string(), |v| sorted(&state.replace(&format!("{LOGGED}{}", v.0), &format!("{WATER}{}", v.1))))
            }

            /// What a transmitter's look depends on, as its Java saved it (Mekanism's Transmitter.write): which sides connect
            /// to another transmitter (`connections`, a bit for each side in Direction's order) and to an acceptor
            /// (`acceptors`), and each side's connection type as set (`connection`, ConnectionType's ordinals); and the
            /// colour of one that is painted (`horizon:tint`, HorizonBridge.save).
            fn transmitter_look(nbt: &Compound) -> Compound {
                let mut look = Compound::new();
                for name in ["connections", "acceptors", "connection", "horizon:tint"] {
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
            /// side's normal times -1). Over a painted one, the same pieces of its `glass`, translucent, their faces of tint
            /// index 1 in the colour the mod's Java gives. Kept until the block entity changes; drawn again once every piece is there.
            fn draw_transmitter(draw: &mut dyn BlockEntityDrawContext, look: &Compound, parts: &str, diversion: bool, glass: &str) -> bool {
                const NORMALS: [[f32; 3]; 6] = [[0.0, -1.0, 0.0], [0.0, 1.0, 0.0], [0.0, 0.0, -1.0], [0.0, 0.0, 1.0], [-1.0, 0.0, 0.0], [1.0, 0.0, 0.0]];
                let sides = transmitter_connections(look);
                let pieces = PIECES.lock().unwrap_or_else(|e| e.into_inner());
                let opaque = *OPAQUE.lock().unwrap_or_else(|e| e.into_inner());
                // Not known yet, or changed since: drawn again.
                let mut whole = opaque.is_some();
                let folder = if opaque == Some(true) { "/opaque" } else { "" };
                let painted = match look.get(&key("horizon:tint")) {
                    Some(Tag::IntArray(tints)) if !glass.is_empty() => tints.get(1).map(|&colour| (glass, Some(colour as u32 | 0xFF00_0000))),
                    _ => None,
                };
                for ((i, &connection), (parts, colour)) in std::iter::once((parts, None)).chain(painted).flat_map(|over| sides.iter().enumerate().map(move |side| (side, over))) {
                    let straight = if connection == 3 && !diversion { straight_face(i, &sides) } else { None };
                    let name = match straight {
                        Some(_) => format!("{parts}{folder}/{}_none_side", SIDES[i]),
                        None => format!("{parts}{folder}/{}_{}", SIDES[i], CONNECTIONS[connection]),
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
                    let drawn = match colour {
                        Some(colour) => draw.model(piece, colour).map_err(|e| format!("{e:?}")),
                        None => draw.terrain_model(piece, options).map_err(|e| format!("{e:?}")),
                    };
                    if let Err(e) = drawn {
                        bridge::said(format!("{name}: a transmitter's piece couldn't be drawn: {e}"));
                        whole = false;
                    }
                    draw.pop();
                }
                whole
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
                    // A client on another game's server hasn't what the mod goes by (its recipes): that server says what a slot takes.
                    if !matches!(event.container, MenuContainer::Main) || away() {
                        return;
                    }
                    let Some(pos) = event.context.pos else {
                        return;
                    };
                    let Some(stack) = event.stack.to_nbt(host) else {
                        return;
                    };
                    match bridge::somewhere(pos).and_then(|at| bridge::takes(at, event.slot, &stack, &mut |question: &[u16]| asked(host, question))) {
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
