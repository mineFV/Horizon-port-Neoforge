package horizonneo.machines;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * horizon-port-neoforge's companion to Horizon's NeoForge oracle: what the oracle's facts don't hold of a mod's
 * machines. Horizon's oracle (tools/neoforge_oracle.py) loads it beside the mod with `--deps`, unchanged.
 *
 * Once the server has started, before the oracle's exporter writes its facts and stops the server, it places
 * each block of the namespaces (`horizon.oracle.namespaces`) that is an EntityBlock, alone in the overworld,
 * and reads what NeoForge gives of it there: the block entity's type, whether it ticks on the server, its saved
 * keys, and the item, energy and fluid capabilities with no side and through each face; and the menu its block
 * entity or its block provides, or the one it hands a player who uses it (Mekanism's), with each slot where the
 * menu puts it and which of the item handler's slots it shows. Then it takes the block away. The file is
 * `<oracle out without .json>.machines.json`.
 *
 * Every value is read in its own try: one that throws is named under "unread" with why, so that a value that
 * couldn't be read is never taken for one that isn't there. Energy is filled to read the most one extract moves:
 * the block is thrown away afterwards.
 */
@Mod("horizon_port_machines")
public final class MachinesExporter {
    /** Where each block is placed: away from the oracle's own floor, at 0 99 0. */
    static final BlockPos AT = new BlockPos(5, 120, 5);

    public MachinesExporter(IEventBus modBus) {
        // Before the oracle's exporter, which stops the server once it has written its facts.
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, ServerStartedEvent.class, MachinesExporter::started);
    }

    private static void started(ServerStartedEvent event) {
        String facts = System.getProperty("horizon.oracle.out", "horizon-oracle.json");
        Path out = Path.of(facts.replaceAll("\\.json$", "") + ".machines.json");
        Set<String> namespaces = new TreeSet<>(Arrays.asList(System.getProperty("horizon.oracle.namespaces", "").split(",")));
        namespaces.remove("");
        JsonObject o;
        try {
            o = export(event.getServer(), namespaces);
        } catch (Throwable e) {
            o = new JsonObject();
            o.addProperty("schema", 1);
            o.addProperty("failed", String.valueOf(e));
        }
        try {
            Files.writeString(out, new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(o), StandardCharsets.UTF_8);
            System.out.println("horizon-port-machines: wrote " + out);
        } catch (Throwable e) {
            System.err.println("horizon-port-machines: " + out + " couldn't be written: " + e);
        }
    }

    static JsonObject export(MinecraftServer server, Set<String> namespaces) {
        ServerLevel level = server.overworld();
        JsonObject o = new JsonObject();
        o.addProperty("schema", 1);
        JsonArray ns = new JsonArray();
        namespaces.forEach(ns::add);
        o.add("namespaces", ns);

        JsonObject types = new JsonObject();
        for (ResourceLocation id : BuiltInRegistries.BLOCK_ENTITY_TYPE.keySet()) {
            if (!namespaces.contains(id.getNamespace())) continue;
            BlockEntityType<?> type = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(id);
            JsonArray blocks = new JsonArray();
            for (ResourceLocation b : new TreeSet<>(BuiltInRegistries.BLOCK.keySet())) {
                if (type.isValid(BuiltInRegistries.BLOCK.get(b).defaultBlockState())) blocks.add(b.toString());
            }
            JsonObject t = new JsonObject();
            t.add("blocks", blocks);
            types.add(id.toString(), t);
        }
        o.add("block_entity_types", types);
        o.add("entity_types", entities(level, namespaces));
        o.add("fluid_types", fluidTypes(server, namespaces));

        JsonArray menus = new JsonArray();
        for (ResourceLocation id : new TreeSet<>(BuiltInRegistries.MENU.keySet())) if (namespaces.contains(id.getNamespace())) menus.add(id.toString());
        o.add("menu_types", menus);

        List<net.minecraft.world.item.Item> items = new java.util.ArrayList<>();
        for (ResourceLocation id : new TreeSet<>(BuiltInRegistries.ITEM.keySet())) if (namespaces.contains(id.getNamespace())) items.add(BuiltInRegistries.ITEM.get(id));
        for (ResourceLocation id : new TreeSet<>(BuiltInRegistries.ITEM.keySet())) if (id.getNamespace().equals("minecraft")) items.add(BuiltInRegistries.ITEM.get(id));
        candidates = List.copyOf(items);

        JsonObject blocks = new JsonObject();
        level.getChunkAt(AT);
        FakePlayer player = FakePlayerFactory.getMinecraft(level);
        for (ResourceLocation id : new TreeSet<>(BuiltInRegistries.BLOCK.keySet())) {
            if (!namespaces.contains(id.getNamespace())) continue;
            Block block = BuiltInRegistries.BLOCK.get(id);
            if (!(block instanceof EntityBlock)) continue;
            JsonObject b = block(level, player, block);
            b.add("texts", texts(id, block));
            blocks.add(id.toString(), b);
        }
        o.add("blocks", blocks);
        // What the stand-ins' Object methods must answer for the game's objects (game/README.md): a level's text.
        o.addProperty("level_text", String.valueOf(level));
        o.add("game_ids", gameIds());
        o.add("creative_tabs", creativeTabs(server, namespaces));
        o.add("configs", configs(namespaces));
        return o;
    }

    /**
     * The config files the namespaces' mods registered (ModContainer.registerConfig), as NeoForge wrote them with their defaults or
     * reads them now: each file's path under config/, its kind and its text; a kind this side doesn't load is named under "unread".
     */
    static JsonObject configs(Set<String> namespaces) {
        JsonObject out = new JsonObject();
        for (var e : new java.util.TreeMap<>(net.neoforged.fml.config.ModConfigs.getFileMap()).entrySet()) {
            if (!namespaces.contains(e.getValue().getModId())) continue;
            JsonObject f = new JsonObject();
            f.addProperty("type", e.getValue().getType().extension());
            try {
                f.addProperty("text", Files.readString(e.getValue().getFullPath(), StandardCharsets.UTF_8));
            } catch (Throwable x) {
                f.addProperty("unread", String.valueOf(x));
            }
            out.add(e.getKey(), f);
        }
        return out;
    }

    /**
     * The creative tabs of the namespaces, as NeoForge builds them for a player who isn't an operator (buildContents
     * fires BuildCreativeModeTabContentsEvent, so what other mods add is there too): each one's title (its translation
     * key, and its text as the server has it), its icon's item, and its items in order, each with whether it carries
     * components beyond its item's own (a filled energy cube), its count, and the stack as the game saves it (SNBT,
     * ItemStack.save with the server's registries: what Horizon's item_from_snbt reads back). In registry order.
     */
    static JsonObject creativeTabs(MinecraftServer server, Set<String> namespaces) {
        JsonObject out = new JsonObject();
        CreativeModeTab.ItemDisplayParameters parameters = new CreativeModeTab.ItemDisplayParameters(server.getWorldData().enabledFeatures(), false, server.registryAccess());
        for (var entry : BuiltInRegistries.CREATIVE_MODE_TAB.entrySet()) {
            ResourceLocation id = entry.getKey().location();
            if (!namespaces.contains(id.getNamespace())) continue;
            CreativeModeTab tab = entry.getValue();
            JsonObject t = new JsonObject();
            try {
                Component title = tab.getDisplayName();
                if (title.getContents() instanceof TranslatableContents translatable) t.addProperty("title_key", translatable.getKey());
                t.addProperty("title", title.getString());
            } catch (Throwable e) {
                t.addProperty("unread_title", String.valueOf(e));
            }
            try {
                tab.buildContents(parameters);
                t.addProperty("icon", BuiltInRegistries.ITEM.getKey(tab.getIconItem().getItem()).toString());
                JsonArray items = new JsonArray();
                for (ItemStack stack : tab.getDisplayItems()) {
                    JsonObject i = new JsonObject();
                    i.addProperty("id", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
                    if (!stack.getComponentsPatch().isEmpty()) i.addProperty("patched", true);
                    if (stack.getCount() != 1) i.addProperty("count", stack.getCount());
                    try {
                        i.addProperty("snbt", stack.save(server.registryAccess()).toString());
                    } catch (Throwable e) {
                        i.addProperty("unsaved", String.valueOf(e));
                    }
                    items.add(i);
                }
                t.add("items", items);
            } catch (Throwable e) {
                t.addProperty("unread", String.valueOf(e));
            }
            out.add(id.toString(), t);
        }
        return out;
    }

    /**
     * The game's ids the stand-ins are given (HorizonRegistries.known): its fluids and component types, its items'
     * components, crafting remainders and blocks, its blocks' items, and the furnace fuels, written as horizon-port-neoforge's probe writes them (probe/server/InServer.java).
     */
    static JsonObject gameIds() {
        JsonObject o = new JsonObject();
        o.addProperty("fluid", String.join(",", new TreeSet<>(BuiltInRegistries.FLUID.keySet().stream().map(ResourceLocation::toString).toList())));
        o.addProperty("component", String.join(",", new TreeSet<>(BuiltInRegistries.DATA_COMPONENT_TYPE.keySet().stream().map(ResourceLocation::toString).toList())));
        List<String> items = new java.util.ArrayList<>();
        for (net.minecraft.world.item.Item item : BuiltInRegistries.ITEM) {
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            if (id.startsWith("minecraft:")) items.add(id + "=" + components(item.components()) + name(item, id));
        }
        o.addProperty("components", String.join(";", items));
        // The fluids' tags, whole: the facts list blocks' and items' only.
        List<String> fluidTags = new java.util.ArrayList<>();
        BuiltInRegistries.FLUID.getTags().forEach(pair -> {
            List<String> members = new java.util.ArrayList<>();
            for (var holder : pair.getSecond()) members.add(holder.unwrapKey().orElseThrow().location().toString());
            java.util.Collections.sort(members);
            fluidTags.add(pair.getFirst().location() + "=" + String.join(",", members));
        });
        java.util.Collections.sort(fluidTags);
        o.addProperty("tags_fluid", String.join(";", fluidTags));
        // The furnace fuels data map, whole: every item it holds and its burn time (IWithData in the stand-ins).
        List<String> fuels = new java.util.ArrayList<>();
        BuiltInRegistries.ITEM.getDataMap(net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps.FURNACE_FUELS)
                .forEach((key, fuel) -> fuels.add(key.location() + "=" + fuel.burnTime()));
        java.util.Collections.sort(fuels);
        o.addProperty("furnace_fuels", String.join(";", fuels));
        // What the game's items leave in a crafting grid, whole: those that leave one.
        List<String> remainders = new java.util.ArrayList<>();
        for (net.minecraft.world.item.Item item : BuiltInRegistries.ITEM) {
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            if (id.startsWith("minecraft:") && item.getCraftingRemainingItem() != null) remainders.add(id + "=" + BuiltInRegistries.ITEM.getKey(item.getCraftingRemainingItem()));
        }
        java.util.Collections.sort(remainders);
        o.addProperty("remainders", String.join(";", remainders));
        // The game's items that stand for a block, with it, and its blocks' items (Item.BY_BLOCK), whole.
        List<String> itemBlocks = new java.util.ArrayList<>(), blockItems = new java.util.ArrayList<>();
        for (net.minecraft.world.item.Item item : BuiltInRegistries.ITEM) {
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            if (id.startsWith("minecraft:") && item instanceof net.minecraft.world.item.BlockItem blockItem) itemBlocks.add(id + "=" + BuiltInRegistries.BLOCK.getKey(blockItem.getBlock()));
        }
        for (var e : net.minecraft.world.item.Item.BY_BLOCK.entrySet()) {
            String id = BuiltInRegistries.BLOCK.getKey(e.getKey()).toString();
            if (id.startsWith("minecraft:")) blockItems.add(id + "=" + BuiltInRegistries.ITEM.getKey(e.getValue()));
        }
        java.util.Collections.sort(itemBlocks);
        java.util.Collections.sort(blockItems);
        o.addProperty("item_blocks", String.join(";", itemBlocks));
        o.addProperty("block_items", String.join(";", blockItems));
        o.addProperty("entity_type", entityTypes());
        return o;
    }

    /**
     * The mods' own fluids, each source by its id: its flowing one, its bucket and its block, the numbers of its FluidType and of how it flows (what asks for an entity is asked for none: a type whose
     * answer needs one is left unread), and the values its own class of FluidType holds for all to see: a client's textures and colour of it are nowhere else on a server.
     */
    static JsonObject fluidTypes(MinecraftServer server, Set<String> namespaces) {
        JsonObject all = new JsonObject();
        ServerLevel level = server.overworld();
        for (net.minecraft.world.level.material.Fluid fluid : BuiltInRegistries.FLUID) {
            ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
            if (!namespaces.contains(id.getNamespace()) || !fluid.isSource(fluid.defaultFluidState())) continue;
            net.neoforged.neoforge.fluids.FluidType type = fluid.getFluidType();
            JsonObject f = new JsonObject(), unread = new JsonObject();
            read(f, unread, "light_level", () -> number(type.getLightLevel()));
            read(f, unread, "density", () -> number(type.getDensity()));
            read(f, unread, "viscosity", () -> number(type.getViscosity()));
            read(f, unread, "temperature", () -> number(type.getTemperature()));
            read(f, unread, "motion_scale", () -> number(type.motionScale(null)));
            read(f, unread, "fall_distance_modifier", () -> number(type.getFallDistanceModifier(null)));
            read(f, unread, "can_push_entity", () -> yes(type.canPushEntity(null)));
            read(f, unread, "can_swim", () -> yes(type.canSwim(null)));
            read(f, unread, "can_drown", () -> yes(type.canDrownIn(null)));
            read(f, unread, "can_extinguish", () -> yes(type.canExtinguish((net.minecraft.world.entity.Entity) null)));
            read(f, unread, "can_convert_to_source", () -> yes(type.canConvertToSource(fluid.defaultFluidState(), level, AT)));
            read(f, unread, "supports_boating", () -> yes(type.supportsBoating(null)));
            read(f, unread, "can_hydrate", () -> yes(type.canHydrate((net.minecraft.world.entity.Entity) null)));
            read(f, unread, "tick_rate", () -> number(fluid.getTickDelay(level)));
            read(f, unread, "slope_find_distance", () -> number((Number) kept(net.minecraft.world.level.material.FlowingFluid.class, "getSlopeFindDistance", fluid, level)));
            read(f, unread, "level_decrease_per_block", () -> number((Number) kept(net.minecraft.world.level.material.FlowingFluid.class, "getDropOff", fluid, level)));
            read(f, unread, "explosion_resistance", () -> number((Number) kept(net.minecraft.world.level.material.Fluid.class, "getExplosionResistance", fluid, null)));
            if (fluid instanceof net.minecraft.world.level.material.FlowingFluid flowing) f.addProperty("flowing", BuiltInRegistries.FLUID.getKey(flowing.getFlowing()).toString());
            if (fluid.getBucket() != net.minecraft.world.item.Items.AIR) f.addProperty("bucket", BuiltInRegistries.ITEM.getKey(fluid.getBucket()).toString());
            BlockState block = fluid.defaultFluidState().createLegacyBlock();
            if (!block.isAir()) f.addProperty("block", BuiltInRegistries.BLOCK.getKey(block.getBlock()).toString());
            JsonObject held = new JsonObject();
            for (java.lang.reflect.Field field : type.getClass().getFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                try {
                    Object value = field.get(type);
                    if (value instanceof ResourceLocation) held.addProperty(field.getName(), value.toString());
                    else if (value instanceof Number n) held.addProperty(field.getName(), n);
                } catch (IllegalAccessException e) {
                    unread.addProperty(field.getName(), String.valueOf(e));
                }
            }
            f.addProperty("class", type.getClass().getName());
            f.add("fields", held);
            if (unread.size() > 0) f.add("unread", unread);
            all.add(id.toString(), f);
        }
        return all;
    }

    /** What a method the game keeps to itself answers for a fluid (given the level, when it is asked by one). */
    private static Object kept(Class<?> of, String name, Object fluid, ServerLevel level) {
        try {
            java.lang.reflect.Method m = level == null ? of.getDeclaredMethod(name) : of.getDeclaredMethod(name, net.minecraft.world.level.LevelReader.class);
            m.setAccessible(true);
            return level == null ? m.invoke(fluid) : m.invoke(fluid, level);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static JsonElement number(Number n) {
        return new com.google.gson.JsonPrimitive(n);
    }

    private static JsonElement yes(boolean b) {
        return new com.google.gson.JsonPrimitive(b);
    }

    /** The mods' own entity types: how each is made, and whether what it makes lives (NeoForge asks such a type's attributes as the game loads). */
    static JsonObject entities(ServerLevel level, Set<String> namespaces) {
        JsonObject all = new JsonObject();
        for (net.minecraft.world.entity.EntityType<?> t : BuiltInRegistries.ENTITY_TYPE) {
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(t);
            if (!namespaces.contains(id.getNamespace())) continue;
            JsonObject e = new JsonObject();
            e.addProperty("living", net.minecraft.world.entity.ai.attributes.DefaultAttributes.hasSupplier(t));
            e.addProperty("width", t.getWidth());
            e.addProperty("height", t.getHeight());
            e.addProperty("eyes", t.getDimensions().eyeHeight());
            e.addProperty("saved", t.canSerialize());
            e.addProperty("summoned", t.canSummon());
            e.addProperty("fire_immune", t.fireImmune());
            // In chunks, as the game counts it.
            e.addProperty("tracking_range", t.clientTrackingRange());
            e.addProperty("update_interval", t.updateInterval());
            if (net.minecraft.world.entity.ai.attributes.DefaultAttributes.hasSupplier(t)) {
                @SuppressWarnings("unchecked")
                net.minecraft.world.entity.ai.attributes.AttributeSupplier made = net.minecraft.world.entity.ai.attributes.DefaultAttributes.getSupplier(
                        (net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LivingEntity>) t);
                JsonObject attributes = new JsonObject();
                BuiltInRegistries.ATTRIBUTE.holders().forEach(a -> {
                    if (made.hasAttribute(a)) attributes.addProperty(a.key().location().toString(), made.getBaseValue(a));
                });
                e.add("attributes", attributes);
                if (t.create(level) instanceof net.minecraft.world.entity.Mob mob) e.add("sounds", sounds(level, mob));
            }
            all.add(id.toString(), e);
        }
        return all;
    }

    /** The sounds a mob makes by itself, as its class gives them (none: it is silent there): what a mob tells no one outside (protected in the game). */
    private static JsonObject sounds(ServerLevel level, net.minecraft.world.entity.Mob mob) {
        JsonObject all = new JsonObject();
        try {
            java.lang.reflect.Method ambient = net.minecraft.world.entity.Mob.class.getDeclaredMethod("getAmbientSound");
            java.lang.reflect.Method hurt = net.minecraft.world.entity.LivingEntity.class.getDeclaredMethod("getHurtSound", net.minecraft.world.damagesource.DamageSource.class);
            java.lang.reflect.Method death = net.minecraft.world.entity.LivingEntity.class.getDeclaredMethod("getDeathSound");
            for (java.lang.reflect.Method m : List.of(ambient, hurt, death)) m.setAccessible(true);
            sound(all, "ambient", ambient.invoke(mob));
            sound(all, "hurt", hurt.invoke(mob, level.damageSources().generic()));
            sound(all, "death", death.invoke(mob));
        } catch (ReflectiveOperationException | RuntimeException e) {
            all.addProperty("unread", String.valueOf(e));
        }
        return all;
    }

    private static void sound(JsonObject all, String when, Object sound) {
        if (sound instanceof net.minecraft.sounds.SoundEvent s) all.addProperty(when, s.getLocation().toString());
    }

    /**
     * The entity types, whole and in the registry's own order (a mod iterating BuiltInRegistries.ENTITY_TYPE gets them
     * so: Mekanism registers its radiation for every one), each with what the stand-ins' EntityType holds of it:
     * id=category,saved,summoned,fire immune,spawns far from a player,width's and height's bits,tracking range,update
     * interval. The mod's own are listed too, for their place in the order.
     */
    static String entityTypes() {
        List<String> types = new java.util.ArrayList<>();
        for (net.minecraft.world.entity.EntityType<?> t : BuiltInRegistries.ENTITY_TYPE) {
            types.add(BuiltInRegistries.ENTITY_TYPE.getKey(t) + "=" + t.getCategory().name() + "," + (t.canSerialize() ? 1 : 0) + "," + (t.canSummon() ? 1 : 0) + ","
                    + (t.fireImmune() ? 1 : 0) + "," + (t.canSpawnFarFromPlayer() ? 1 : 0) + "," + Float.floatToRawIntBits(t.getWidth()) + ","
                    + Float.floatToRawIntBits(t.getHeight()) + "," + t.clientTrackingRange() + "," + t.updateInterval());
        }
        return String.join(";", types);
    }

    /** ",name:" and an item's description id, when it isn't "item." and its id (a block's item's is its block's). */
    static String name(net.minecraft.world.item.Item item, String id) {
        String own = "item." + id.replace(':', '.').replace('/', '.');
        return item.getDescriptionId().equals(own) ? "" : ",name:" + item.getDescriptionId();
    }

    /** An item's components: type:value in their order, a value the stand-ins model, else "other" once at the end. */
    static String components(net.minecraft.core.component.DataComponentMap map) {
        List<String> parts = new java.util.ArrayList<>();
        boolean other = false;
        for (net.minecraft.core.component.TypedDataComponent<?> typed : map) {
            String key = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(typed.type()).getPath();
            Object v = typed.value();
            if (v instanceof Integer n && Set.of("max_stack_size", "max_damage", "damage", "repair_cost").contains(key)) parts.add(key + ":" + n);
            else if (v instanceof net.minecraft.world.item.Rarity rarity) parts.add(key + ":" + rarity.getSerializedName());
            else if (v == net.minecraft.util.Unit.INSTANCE && key.equals("fire_resistant")) parts.add(key);
            else if (v == net.minecraft.world.item.component.ItemLore.EMPTY || v == net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY
                    || v == net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY) parts.add(key + ":empty");
            else other = true;
        }
        if (other) parts.add("other");
        return String.join(",", parts);
    }

    /**
     * What the game's Object methods answer for a block, its default state and a DeferredHolder of it, observed here
     * for the translator's stand-ins (game/), which a probe without the game's registries can't ask.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static JsonObject texts(ResourceLocation id, Block block) {
        JsonObject t = new JsonObject();
        t.addProperty("block", String.valueOf(block));
        t.addProperty("state", String.valueOf(block.defaultBlockState()));
        t.addProperty("definition", String.valueOf(block.getStateDefinition()));
        t.addProperty("facing", String.valueOf(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING));
        t.addProperty("horizontal_facing", String.valueOf(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING));
        t.addProperty("lit", String.valueOf(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT));
        try {
            block.defaultBlockState().getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING);
            t.addProperty("missing_property", "no error");
        } catch (Throwable e) {
            t.addProperty("missing_property", e.getClass().getName() + ": " + e.getMessage());
        }
        try {
            net.neoforged.neoforge.registries.DeferredHolder a = net.neoforged.neoforge.registries.DeferredHolder.create((net.minecraft.resources.ResourceKey) net.minecraft.core.registries.Registries.BLOCK, id);
            net.neoforged.neoforge.registries.DeferredHolder b = net.neoforged.neoforge.registries.DeferredHolder.create((net.minecraft.resources.ResourceKey) net.minecraft.core.registries.Registries.BLOCK, id);
            t.addProperty("holder", String.valueOf(a));
            t.addProperty("holder_equals_same_key", a.equals(b));
            t.addProperty("holder_equals_text", a.equals(String.valueOf(a)));
            t.addProperty("holder_hash_is_key_hash", a.hashCode() == a.getKey().hashCode());
            t.addProperty("holder_hash_same_key", a.hashCode() == b.hashCode());
            t.addProperty("holder_value_is_block", a.get() == block);
        } catch (Throwable e) {
            t.addProperty("holder_unread", String.valueOf(e));
        }
        return t;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static JsonObject block(ServerLevel level, FakePlayer player, Block block) {
        JsonObject o = new JsonObject(), unread = new JsonObject();
        BlockState state = block.defaultBlockState();
        try {
            level.setBlock(AT, state, 2 | 16);
            BlockEntity be = level.getBlockEntity(AT);
            if (be == null) {
                unread.addProperty("block_entity", "the block made none when it was placed alone");
            } else {
                // NeoForge calls onLoad at the level's next tick, which never comes before the oracle stops the
                // server: a block entity that sets up its sides there (Mekanism's) is called here, and taken off
                // the level's list so that it isn't called again once removed.
                read(o, unread, "loaded", () -> {
                    be.onLoad();
                    forget(level, be);
                    return NONE;
                });
                read(o, unread, "block_entity", () -> new JsonPrimitive(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType()).toString()));
                read(o, unread, "class", () -> new JsonPrimitive(be.getClass().getName()));
                read(o, unread, "ticks_on_server", () -> new JsonPrimitive(((EntityBlock) block).getTicker(level, state, (BlockEntityType) be.getType()) != null));
                // The ticker's class, as the JVM names it: a lambda's is "Owner$$Lambda/0x...". Its code, which the
                // JVM writes to DUMP_LAMBDA_PROXY_CLASS_FILES/ where the server runs (dump asks it to), names the
                // mod's method it runs: it goes along as it is, for the tool to read (Tickers).
                read(o, unread, "ticker", () -> {
                    Object ticker = ((EntityBlock) block).getTicker(level, state, (BlockEntityType) be.getType());
                    return ticker == null ? NONE : new JsonPrimitive(ticker.getClass().getName());
                });
                read(o, unread, "ticker_class", () -> {
                    Object ticker = ((EntityBlock) block).getTicker(level, state, (BlockEntityType) be.getType());
                    if (ticker == null || !ticker.getClass().isHidden()) return NONE;
                    // "a.b.Owner$$Lambda/0x12" is written as a/b/Owner$$Lambda.0x12.class.
                    String name = ticker.getClass().getName();
                    int slash = name.indexOf('/');
                    String file0 = slash < 0 ? name.replace('.', '/') : name.substring(0, slash).replace('.', '/') + "." + name.substring(slash + 1);
                    java.nio.file.Path file = java.nio.file.Path.of("DUMP_LAMBDA_PROXY_CLASS_FILES", file0 + ".class");
                    if (!java.nio.file.Files.isRegularFile(file)) throw new IllegalStateException("the JVM didn't write the ticker's class (" + file + ")");
                    return new JsonPrimitive(java.util.Base64.getEncoder().encodeToString(java.nio.file.Files.readAllBytes(file)));
                });
                read(o, unread, "saved", () -> {
                    CompoundTag tag = be.saveWithoutMetadata(level.registryAccess());
                    JsonArray keys = new JsonArray();
                    new TreeSet<>(tag.getAllKeys()).forEach(keys::add);
                    return keys;
                });
                read(o, unread, "items", () -> items(level));
                read(o, unread, "energy", () -> energy(level));
                read(o, unread, "fluids", () -> fluids(level));
                read(o, unread, "menu", () -> menu(be, state, level, player));
            }
        } catch (Throwable e) {
            unread.addProperty("placing", String.valueOf(e));
        } finally {
            try {
                level.removeBlockEntity(AT);
                level.setBlock(AT, Blocks.AIR.defaultBlockState(), 2 | 16);
            } catch (Throwable e) {
                unread.addProperty("removing", String.valueOf(e));
            }
        }
        o.add("unread", unread);
        return o;
    }

    /** Takes the block entity off NeoForge's lists of those whose onLoad is still to come. */
    private static void forget(ServerLevel level, BlockEntity be) throws ReflectiveOperationException {
        for (String name : List.of("freshBlockEntities", "pendingFreshBlockEntities")) {
            Field f = net.minecraft.world.level.Level.class.getDeclaredField(name);
            f.setAccessible(true);
            ((List<?>) f.get(level)).remove(be);
        }
    }

    // ---- capabilities ----

    /** The faces in Horizon's order, which is Direction's: down, up, north, south, west, east. */
    static final List<Direction> FACES = List.of(Direction.values());

    /** Items tried in slots, one at a time: the mod's own first, then the game's. Set by export. */
    static List<net.minecraft.world.item.Item> candidates = List.of();

    /**
     * The block's item slots: the handler NeoForge gives with no side, and the one through each face. A face's
     * slots are numbered by its own handler, which may be a proxy (Mekanism's), so where each one is in the
     * container is measured: an item is put through the face (or into the container) and looked for on the
     * other side. A face slot that takes one of the candidates is an input; one that gives back what is in it,
     * an output. A slot no candidate goes into stays unmapped, and is counted.
     */
    private static JsonElement items(ServerLevel level) {
        IItemHandler all = level.getCapability(Capabilities.ItemHandler.BLOCK, AT, (Direction) null);
        java.util.Map<Direction, IItemHandler> sides = new java.util.EnumMap<>(Direction.class);
        for (Direction d : FACES) {
            IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, AT, d);
            if (h != null && h.getSlots() > 0) sides.put(d, h);
        }
        // One of the game's containers whose mod gives no handler of it: the game's own hoppers reach it all the same, by its sides where it tells them apart.
        if (all == null && sides.isEmpty() && level.getBlockEntity(AT) instanceof net.minecraft.world.Container container && container.getContainerSize() > 0) {
            all = new net.neoforged.neoforge.items.wrapper.InvWrapper(container);
            for (Direction d : FACES) sides.put(d, container instanceof net.minecraft.world.WorldlyContainer sided ? new net.neoforged.neoforge.items.wrapper.SidedInvWrapper(sided, d) : all);
        }
        if ((all == null || all.getSlots() == 0) && sides.isEmpty()) return NONE;
        JsonObject o = new JsonObject();
        if (all != null) {
            o.addProperty("slots", all.getSlots());
            JsonArray limits = new JsonArray();
            for (int i = 0; i < all.getSlots(); i++) limits.add(all.getSlotLimit(i));
            o.add("limits", limits);
        }
        JsonObject faces = new JsonObject();
        for (Direction d : FACES) {
            IItemHandler h = sides.get(d);
            JsonObject f = new JsonObject();
            f.addProperty("slots", h == null ? 0 : h.getSlots());
            if (h != null) {
                f.addProperty("same", h == all);
                if (all != null) face(all, h, f);
            }
            faces.add(d.getSerializedName(), f);
        }
        o.add("faces", faces);
        return o;
    }

    /** Where each slot of the face's handler is in the container, and which take and give items. */
    private static void face(IItemHandler all, IItemHandler face, JsonObject f) {
        JsonArray reaches = new JsonArray(), inputs = new JsonArray(), outputs = new JsonArray();
        int unmapped = 0;
        for (int i = 0; i < face.getSlots(); i++) {
            Integer slot = null;
            boolean input = false, output = false;
            // Through the face first: what goes in is an input.
            net.minecraft.world.item.ItemStack in = accepted(face, i);
            if (in != null) {
                input = true;
                List<net.minecraft.world.item.ItemStack> before = snapshot(all);
                face.insertItem(i, in, false);
                slot = changed(all, before);
                output = !face.extractItem(i, 1, true).isEmpty();
                empty(all, face, i, slot);
            }
            // Else into the container, slot by slot, to see which one the face shows.
            for (int j = 0; slot == null && all.getSlots() > 0 && j < all.getSlots(); j++) {
                net.minecraft.world.item.ItemStack put = accepted(all, j);
                if (put == null) continue;
                all.insertItem(j, put, false);
                if (!face.getStackInSlot(i).isEmpty() && net.minecraft.world.item.ItemStack.isSameItem(face.getStackInSlot(i), put)) {
                    slot = j;
                    output = !face.extractItem(i, 1, true).isEmpty();
                }
                empty(all, face, i, j);
            }
            if (slot == null) {
                unmapped++;
                continue;
            }
            reaches.add(slot);
            if (input) inputs.add(slot);
            if (output) outputs.add(slot);
        }
        f.add("reaches", reaches);
        f.add("inputs", inputs);
        f.add("outputs", outputs);
        if (unmapped > 0) f.addProperty("unmapped", unmapped);
    }

    /** One of the candidates the slot takes, one item of it; null when none. */
    private static net.minecraft.world.item.ItemStack accepted(IItemHandler h, int slot) {
        if (!h.getStackInSlot(slot).isEmpty()) return null;
        for (net.minecraft.world.item.Item item : candidates) {
            net.minecraft.world.item.ItemStack one = new net.minecraft.world.item.ItemStack(item);
            if (one.isEmpty() || !h.isItemValid(slot, one)) continue;
            if (h.insertItem(slot, one.copy(), true).isEmpty()) return one;
        }
        return null;
    }

    private static List<net.minecraft.world.item.ItemStack> snapshot(IItemHandler h) {
        List<net.minecraft.world.item.ItemStack> out = new java.util.ArrayList<>();
        for (int j = 0; j < h.getSlots(); j++) out.add(h.getStackInSlot(j).copy());
        return out;
    }

    /** The one container slot whose stack is not what it was; null when none or several. */
    private static Integer changed(IItemHandler h, List<net.minecraft.world.item.ItemStack> before) {
        Integer found = null;
        for (int j = 0; j < h.getSlots() && j < before.size(); j++) {
            if (net.minecraft.world.item.ItemStack.matches(h.getStackInSlot(j), before.get(j))) continue;
            if (found != null) return null;
            found = j;
        }
        return found;
    }

    /** Takes back what was put in, through whichever handler gives it. */
    private static void empty(IItemHandler all, IItemHandler face, int i, Integer j) {
        face.extractItem(i, 64, false);
        if (j != null) {
            all.extractItem(j, 64, false);
            if (!all.getStackInSlot(j).isEmpty() && all instanceof net.neoforged.neoforge.items.IItemHandlerModifiable m) {
                m.setStackInSlot(j, net.minecraft.world.item.ItemStack.EMPTY);
            }
        }
    }

    private static JsonElement energy(ServerLevel level) {
        IEnergyStorage all = level.getCapability(Capabilities.EnergyStorage.BLOCK, AT, (Direction) null);
        java.util.Map<Direction, IEnergyStorage> sides = new java.util.EnumMap<>(Direction.class);
        for (Direction d : FACES) {
            IEnergyStorage h = level.getCapability(Capabilities.EnergyStorage.BLOCK, AT, d);
            if (h != null) sides.put(d, h);
        }
        if (all == null && sides.isEmpty()) return NONE;
        JsonObject o = new JsonObject();
        if (all != null) o.add("unsided", storage(all));
        JsonObject faces = new JsonObject();
        for (Direction d : FACES) faces.add(d.getSerializedName(), sides.containsKey(d) ? storage(sides.get(d)) : new JsonObject());
        o.add("faces", faces);
        // Filled through whatever takes energy, the most one extract moves through each: min(its limit, the
        // capacity). The block is thrown away afterwards.
        List<IEnergyStorage> fillers = new java.util.ArrayList<>();
        if (all != null) fillers.add(all);
        fillers.addAll(sides.values());
        IEnergyStorage any = all != null ? all : sides.values().iterator().next();
        for (IEnergyStorage f : fillers) {
            for (int i = 0; i < 10_000 && any.getEnergyStored() < any.getMaxEnergyStored(); i++) {
                if (f.receiveEnergy(Integer.MAX_VALUE, false) == 0) break;
            }
        }
        o.addProperty("filled", any.getEnergyStored());
        if (all != null) o.getAsJsonObject("unsided").addProperty("extract_at_most", all.extractEnergy(Integer.MAX_VALUE, true));
        for (Direction d : sides.keySet()) faces.getAsJsonObject(d.getSerializedName()).addProperty("extract_at_most", sides.get(d).extractEnergy(Integer.MAX_VALUE, true));
        return o;
    }

    /** What one view of the buffer says, empty: the most one insert moves is min(its limit, the capacity). */
    private static JsonObject storage(IEnergyStorage h) {
        JsonObject f = new JsonObject();
        f.addProperty("capacity", h.getMaxEnergyStored());
        f.addProperty("stored", h.getEnergyStored());
        f.addProperty("can_receive", h.canReceive());
        f.addProperty("can_extract", h.canExtract());
        f.addProperty("insert_at_most", h.receiveEnergy(Integer.MAX_VALUE, true));
        return f;
    }

    private static JsonElement fluids(ServerLevel level) {
        IFluidHandler all = level.getCapability(Capabilities.FluidHandler.BLOCK, AT, (Direction) null);
        JsonObject faces = new JsonObject();
        boolean any = all != null;
        for (Direction d : FACES) {
            IFluidHandler h = level.getCapability(Capabilities.FluidHandler.BLOCK, AT, d);
            JsonObject f = new JsonObject();
            f.addProperty("tanks", h == null ? 0 : h.getTanks());
            f.addProperty("same", h != null && h == all);
            if (h != null) any = true;
            faces.add(d.getSerializedName(), f);
        }
        if (!any) return NONE;
        JsonObject o = new JsonObject();
        if (all != null) {
            JsonArray tanks = new JsonArray();
            for (int i = 0; i < all.getTanks(); i++) tanks.add(all.getTankCapacity(i));
            o.add("tanks", tanks);
        }
        o.add("faces", faces);
        return o;
    }

    // ---- the menu ----

    private static JsonElement menu(BlockEntity be, BlockState state, ServerLevel level, FakePlayer player) throws Exception {
        MenuProvider provider = be instanceof MenuProvider p ? p : state.getMenuProvider(level, AT);
        String from = be instanceof MenuProvider ? "block_entity" : "block";
        Opener opener = new Opener(level);
        if (provider == null) {
            // A block that opens its menu when a player uses it (Mekanism's): used by a player who keeps the menu
            // it is handed, as ServerPlayer.openMenu gets it, and opens none (NeoForge's FakePlayer opens none either).
            opener.setPos(Vec3.atCenterOf(AT.above()));
            state.useWithoutItem(level, opener, new BlockHitResult(Vec3.atCenterOf(AT), Direction.UP, AT, false));
            provider = opener.provider;
            from = "use";
        }
        if (provider == null) return NONE;
        Player maker = from.equals("use") ? opener : player;
        JsonObject o = new JsonObject();
        o.addProperty("from", from);
        Component title = provider.getDisplayName();
        o.addProperty("title", title.getString());
        if (title.getContents() instanceof TranslatableContents t) o.addProperty("title_key", t.getKey());
        AbstractContainerMenu menu = provider.createMenu(1, maker.getInventory(), maker);
        if (menu == null) {
            o.addProperty("made", false);
            return o;
        }
        try {
            o.addProperty("type", BuiltInRegistries.MENU.getKey(menu.getType()).toString());
        } catch (UnsupportedOperationException e) {
            o.addProperty("type_unread", "the menu has no type");
        }
        o.addProperty("class", menu.getClass().getName());
        // The block entity's own slots, as the bridge asks them (HorizonBridge.own): where it is an item handler itself (Mekanism's are), some of which no side shows (its digital miner's); those of the
        // game's container it is; else those of the handler with no side.
        IItemHandler own = be instanceof IItemHandler handler ? handler : be instanceof net.minecraft.world.Container container ? new net.neoforged.neoforge.items.wrapper.InvWrapper(container) : null;
        IItemHandler all = own != null ? own : level.getCapability(Capabilities.ItemHandler.BLOCK, AT, (Direction) null);
        if (own != null) o.addProperty("own_slots", own.getSlots());
        JsonArray slots = new JsonArray(), players = new JsonArray();
        JsonArray inventory = null;
        for (Slot s : menu.slots) {
            if (s.container instanceof Inventory) {
                if (inventory == null) {
                    inventory = new JsonArray();
                    inventory.add(s.x);
                    inventory.add(s.y);
                }
                // Each of the player's slots: its index in the inventory (hotbar 0 to 8, main 9 to 35, armour 36 to
                // 39, off hand 40) and where the menu puts it.
                JsonArray p = new JsonArray();
                p.add(s.getContainerSlot());
                p.add(s.x);
                p.add(s.y);
                players.add(p);
                continue;
            }
            JsonObject slot = new JsonObject();
            slot.addProperty("index", s.getContainerSlot());
            slot.addProperty("x", s.x);
            slot.addProperty("y", s.y);
            slot.addProperty("container", s.container.getClass().getName());
            slot.addProperty("class", s.getClass().getName());
            slot.addProperty("max_stack", s.getMaxStackSize());
            if (all != null) {
                Integer shown = shown(s, all);
                if (shown != null) slot.addProperty("handler", shown);
            }
            slots.add(slot);
        }
        o.add("slots", slots);
        if (inventory != null) o.add("inventory", inventory);
        o.add("player", players);
        o.addProperty("player_slots", menu.slots.size() - slots.size());
        // AbstractContainerMenu keeps its data slots private; NeoForge runs on Mojang's names, so this is its field.
        try {
            Field data = AbstractContainerMenu.class.getDeclaredField("dataSlots");
            data.setAccessible(true);
            o.addProperty("data_slots", ((List<?>) data.get(menu)).size());
        } catch (ReflectiveOperationException | RuntimeException e) {
            o.addProperty("data_slots_unread", String.valueOf(e));
        }
        menu.removed(maker);
        return o;
    }

    /**
     * Which slot of the block's item handler (with no side) a menu slot shows: an item set in the menu slot, as a
     * click puts one there, and looked for in the handler; the slot is emptied first and again. None when the menu slot can't be
     * emptied, or the item shows in no handler slot or in more than one.
     */
    static Integer shown(Slot s, IItemHandler all) {
        // What reading its faces left there, in a slot that gives nothing back.
        if (s.hasItem()) s.set(ItemStack.EMPTY);
        if (s.hasItem()) return null;
        ItemStack marker = new ItemStack(net.minecraft.world.item.Items.BEDROCK);
        s.set(marker.copy());
        Integer found = null;
        int seen = 0;
        for (int k = 0; k < all.getSlots(); k++) {
            if (ItemStack.isSameItem(all.getStackInSlot(k), marker)) {
                found = k;
                seen++;
            }
        }
        s.set(ItemStack.EMPTY);
        return seen == 1 ? found : null;
    }

    /** A player who keeps the menu a block hands it, as ServerPlayer.openMenu is given it, and opens none. */
    static final class Opener extends FakePlayer {
        MenuProvider provider;

        Opener(ServerLevel level) {
            super(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("6c8a3b1e-4d2f-4a6b-9e1c-2f7d5a9b0c41"), "horizon_port_opener"));
        }

        @Override
        public java.util.OptionalInt openMenu(MenuProvider provider, java.util.function.Consumer<RegistryFriendlyByteBuf> extra) {
            this.provider = provider;
            return java.util.OptionalInt.empty();
        }

        @Override
        public java.util.OptionalInt openMenu(MenuProvider provider) {
            this.provider = provider;
            return java.util.OptionalInt.empty();
        }
    }

    // ---- reading ----

    interface Read {
        JsonElement get() throws Exception;
    }

    /** A value read in its own try: a throw is named under unread; none is left out. */
    private static void read(JsonObject o, JsonObject unread, String key, Read value) {
        try {
            JsonElement v = value.get();
            if (v != NONE) o.add(key, v);
        } catch (Throwable e) {
            unread.addProperty(key, String.valueOf(e));
        }
    }

    /** "The block has none": the key isn't written. Compared by identity. */
    static final JsonElement NONE = new JsonArray();
}
