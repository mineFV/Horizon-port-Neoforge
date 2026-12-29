package net.neoforged.neoforge.registries;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceKey;

/**
 * Not the game's: horizon-port-neoforge's registry of what a mod registers. NeoForge makes each value when its
 * registry fills, before the world; here it is made the first time it is asked for (DeferredHolder.get), then kept:
 * the same object each time, made at another moment (a supplier with effects of its own could tell).
 */
public final class HorizonRegistries {
    private static final Map<ResourceKey<?>, Supplier<?>> SUPPLIERS = new java.util.LinkedHashMap<>();
    /** The same keys by their registry, in the same order. */
    private static final Map<net.minecraft.resources.ResourceLocation, List<ResourceKey<?>>> NAMED = new java.util.HashMap<>();

    private static void put(ResourceKey<?> key, Supplier<?> supplier) {
        if (SUPPLIERS.put(key, supplier) == null) NAMED.computeIfAbsent(key.registry(), r -> new java.util.ArrayList<>()).add(key);
    }

    private static final Map<ResourceKey<?>, Object> VALUES = new HashMap<>();
    /** The key of each value made, by identity. */
    private static final Map<Object, ResourceKey<?>> KEYS = new java.util.IdentityHashMap<>();

    private HorizonRegistries() {}

    /** All a registry of the mod's holds once a world's data are read (HorizonDataRegistries): in place of what an earlier world's had. */
    static synchronized void horizonData(ResourceKey<?> registry, Map<net.minecraft.resources.ResourceLocation, Object> values) {
        List<ResourceKey<?>> before = NAMED.remove(registry.location());
        if (before != null) for (ResourceKey<?> key : before) {
            SUPPLIERS.remove(key);
            KEYS.remove(VALUES.remove(key));
        }
        values.forEach((id, value) -> {
            ResourceKey<?> key = ResourceKey.create((ResourceKey<? extends net.minecraft.core.Registry<Object>>) (ResourceKey<?>) registry, id);
            put(key, () -> value);
            VALUES.put(key, value);
            KEYS.put(value, key);
        });
    }

    private static final Map<String, net.minecraft.world.level.block.Block> OTHERS = new HashMap<>();

    /**
     * The block registered under an id: the mod's own, else one made for that id (a block of the game's or of another
     * mod's: HorizonGameBlocks), the same object each time.
     */
    public static net.minecraft.world.level.block.Block block(String id) {
        net.minecraft.resources.ResourceLocation location = net.minecraft.resources.ResourceLocation.parse(id);
        Object own = get(ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, location));
        if (own instanceof net.minecraft.world.level.block.Block block) return block;
        synchronized (HorizonRegistries.class) {
            net.minecraft.world.level.block.Block other = OTHERS.get(id);
            if (other == null) {
                other = net.minecraft.world.level.block.HorizonGameBlocks.make(id);
                // While the world was asked what its states are, another thread may have made it.
                net.minecraft.world.level.block.Block there = OTHERS.get(id);
                if (there != null) return there;
                other.horizonRegistered(location);
                other.horizonOther(true);
                OTHERS.put(id, other);
            }
            return other;
        }
    }

    private static final Map<String, net.minecraft.world.item.Item> ITEMS = new HashMap<>();
    /** Who makes one of the game's own now (an item or a block of one of its classes); null when no one does. */
    private static volatile Thread making;

    /** Whether what is being made here is one of the game's own: it registers nothing, and has the states Horizon says. */
    public static boolean horizonMaking() {
        return making == Thread.currentThread();
    }

    /** One of the game's blocks made of its class; null for a plain one. */
    public static net.minecraft.world.level.block.Block horizonMade(String id) {
        Thread before = making;
        making = Thread.currentThread();
        try {
            return net.minecraft.world.level.block.HorizonBlockKinds.make(id);
        } finally {
            making = before;
        }
    }

    private static final Map<String, net.minecraft.world.level.material.Fluid> FLUIDS = new HashMap<>();

    /** The item registered under an id: the mod's own, else one made for that id (the game's), the same each time. */
    public static net.minecraft.world.item.Item item(String id) {
        net.minecraft.resources.ResourceLocation location = net.minecraft.resources.ResourceLocation.parse(id);
        Object own = get(ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, location));
        if (own instanceof net.minecraft.world.item.Item item) return item;
        synchronized (HorizonRegistries.class) {
            net.minecraft.world.item.Item other = ITEMS.get(id);
            if (other == null) {
                if (itemBlocks == null) throw new IllegalStateException("whether " + id + " is a block's item wasn't given (HorizonRegistries.known: item_blocks)");
                String blockId = itemBlocks.get(id);
                // The block it puts down first: making that asks the world, and another thread may make this item meanwhile.
                net.minecraft.world.level.block.Block down = blockId == null ? null : block(blockId);
                net.minecraft.world.item.Item there = ITEMS.get(id);
                if (there != null) return there;
                net.minecraft.world.level.material.Fluid content = bucket(id);
                making = Thread.currentThread();
                try {
                    other = net.minecraft.world.item.HorizonItemKinds.make(id, down);
                } finally {
                    making = null;
                }
                if (other == null) other = content != null ? new net.minecraft.world.item.BucketItem(content, new net.minecraft.world.item.Item.Properties())
                        : FISHES.contains(id) ? new net.minecraft.world.item.HorizonFishBucket(fluid("minecraft:water"))
                        : net.minecraft.world.item.SpawnEggItem.horizonEgg(id) ? net.minecraft.world.item.SpawnEggItem.horizonOf(new net.minecraft.world.item.Item.Properties()) : blockId == null ? new net.minecraft.world.item.Item(new net.minecraft.world.item.Item.Properties())
                        : new net.minecraft.world.item.BlockItem(down, new net.minecraft.world.item.Item.Properties());
                other.horizonRegistered(location);
                other.horizonGiven(given(id));
                String name = givenName(id);
                if (name != null) other.horizonGivenName(name);
                ITEMS.put(id, other);
                remainder(id, other);
            }
            return other;
        }
    }

    /** What the game's buckets of its own class hold; null for another item. */
    private static net.minecraft.world.level.material.Fluid bucket(String id) {
        return switch (id) {
            case "minecraft:bucket" -> fluid("minecraft:empty");
            case "minecraft:water_bucket" -> fluid("minecraft:water");
            case "minecraft:lava_bucket" -> fluid("minecraft:lava");
            default -> null;
        };
    }

    /** The buckets of water with an animal in it: of a class of their own over the bucket's (observed, BucketProbe). */
    private static final java.util.Set<String> FISHES = java.util.Set.of("minecraft:cod_bucket", "minecraft:salmon_bucket", "minecraft:pufferfish_bucket", "minecraft:tropical_fish_bucket", "minecraft:axolotl_bucket",
            "minecraft:tadpole_bucket");

    /** The fluid of an id, made once (the game's: a mod's own fluids aren't modelled yet). */
    public static synchronized net.minecraft.world.level.material.Fluid fluid(String id) {
        net.minecraft.world.level.material.Fluid f = FLUIDS.get(id);
        if (f == null) {
            // Observed (FluidTypeProbe): the game's water and lava, still and flowing, are FlowingFluids.
            f = switch (id) {
                case "minecraft:water", "minecraft:flowing_water", "minecraft:lava", "minecraft:flowing_lava" -> new net.minecraft.world.level.material.FlowingFluid() {
                    // Observed (FluidProbe, FlowProbe): a source's states are sources of 8; a flowing one's have a level, its amount.
                    private final boolean flowing = id.contains("flowing_");
                    private final String kind = id.endsWith("water") ? "water" : "lava";

                    @Override
                    public net.neoforged.neoforge.fluids.FluidType getFluidType() {
                        return fluidType(horizonId());
                    }

                    @Override
                    protected void createFluidStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.material.Fluid, net.minecraft.world.level.material.FluidState> builder) {
                        super.createFluidStateDefinition(builder);
                        if (id.contains("flowing_")) builder.add(LEVEL);
                    }

                    /** Observed on each state of the game's water and lava: a source at 0, then as much as it lacks of 8, 8 more falling. */
                    @Override
                    protected net.minecraft.world.level.block.state.BlockState createLegacyBlock(net.minecraft.world.level.material.FluidState state) {
                        int down = !flowing ? 0 : 8 - state.getValue(LEVEL) + (state.getValue(FALLING) ? 8 : 0);
                        return net.minecraft.world.level.block.HorizonGameBlocks.state("minecraft:" + kind + "[level=" + down + "]");
                    }

                    @Override
                    public net.minecraft.world.level.material.Fluid getSource() {
                        return fluid("minecraft:" + kind);
                    }

                    @Override
                    public net.minecraft.world.item.Item getBucket() {
                        return item("minecraft:" + kind + "_bucket");
                    }

                    /** Observed: a bucket's fill sound, lava's its own, still and flowing alike. */
                    @Override
                    public java.util.Optional<net.minecraft.sounds.SoundEvent> getPickupSound() {
                        return java.util.Optional.of(kind.equals("water") ? net.minecraft.sounds.SoundEvents.BUCKET_FILL : net.minecraft.sounds.SoundEvents.BUCKET_FILL_LAVA);
                    }

                    @Override
                    public net.minecraft.world.level.material.Fluid getFlowing() {
                        return fluid("minecraft:flowing_" + kind);
                    }

                    /** Observed: water's 5; lava's 30, 10 where water boils away. */
                    @Override
                    public int getTickDelay(net.minecraft.world.level.LevelReader level) {
                        return kind.equals("water") ? 5 : level.dimensionType().ultraWarm() ? 10 : 30;
                    }

                    @Override
                    public boolean isSource(net.minecraft.world.level.material.FluidState state) {
                        return !flowing;
                    }

                    @Override
                    public int getAmount(net.minecraft.world.level.material.FluidState state) {
                        return flowing ? state.getValue(LEVEL) : 8;
                    }
                };
                case "minecraft:empty" -> new net.minecraft.world.level.material.Fluid() {
                    @Override
                    public int getTickDelay(net.minecraft.world.level.LevelReader level) {
                        return 0;
                    }

                    @Override
                    public float getHeight(net.minecraft.world.level.material.FluidState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
                        return 0.0F;
                    }

                    @Override
                    public float getOwnHeight(net.minecraft.world.level.material.FluidState state) {
                        return 0.0F;
                    }

                    @Override
                    public net.neoforged.neoforge.fluids.FluidType getFluidType() {
                        return fluidType(horizonId());
                    }

                    @Override
                    protected boolean isEmpty() {
                        return true;
                    }

                    @Override
                    public net.minecraft.world.item.Item getBucket() {
                        return item("minecraft:air");
                    }

                    @Override
                    public boolean isSource(net.minecraft.world.level.material.FluidState state) {
                        return false;
                    }

                    @Override
                    public int getAmount(net.minecraft.world.level.material.FluidState state) {
                        return 0;
                    }

                    @Override
                    protected net.minecraft.world.level.block.state.BlockState createLegacyBlock(net.minecraft.world.level.material.FluidState state) {
                        return block("minecraft:air").defaultBlockState();
                    }
                };
                default -> new net.minecraft.world.level.material.Fluid() {
                    @Override
                    public int getTickDelay(net.minecraft.world.level.LevelReader level) {
                        throw net.minecraft.HorizonRefused.of("the flow of the fluid " + id);
                    }

                    @Override
                    public float getHeight(net.minecraft.world.level.material.FluidState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
                        throw net.minecraft.HorizonRefused.of("the height of the fluid " + id);
                    }

                    @Override
                    public float getOwnHeight(net.minecraft.world.level.material.FluidState state) {
                        throw net.minecraft.HorizonRefused.of("the height of the fluid " + id);
                    }

                    @Override
                    public net.neoforged.neoforge.fluids.FluidType getFluidType() {
                        return fluidType(horizonId());
                    }

                    @Override
                    public java.util.Optional<net.minecraft.sounds.SoundEvent> getPickupSound() {
                        throw new UnsupportedOperationException("the pickup sound of " + this + " isn't modelled (horizon-port-neoforge)");
                    }

                    @Override
                    public net.minecraft.world.item.Item getBucket() {
                        throw new UnsupportedOperationException("the bucket of " + this + " isn't modelled (horizon-port-neoforge)");
                    }

                    @Override
                    protected net.minecraft.world.level.block.state.BlockState createLegacyBlock(net.minecraft.world.level.material.FluidState state) {
                        throw new UnsupportedOperationException("the block of " + this + " isn't modelled (horizon-port-neoforge)");
                    }

                    @Override
                    public boolean isSource(net.minecraft.world.level.material.FluidState state) {
                        throw new UnsupportedOperationException("the states of " + this + " aren't modelled (horizon-port-neoforge)");
                    }

                    @Override
                    public int getAmount(net.minecraft.world.level.material.FluidState state) {
                        throw new UnsupportedOperationException("the states of " + this + " aren't modelled (horizon-port-neoforge)");
                    }
                };
            };
            f.horizonRegistered(net.minecraft.resources.ResourceLocation.parse(id));
            FLUIDS.put(id, f);
        }
        return f;
    }

    /** What NeoForge registers of its own when a mod asks for it (milk as a fluid). Not the game's API. */
    public static synchronized void neoForges(ResourceKey<?> key, Supplier<?> supplier) {
        if (!SUPPLIERS.containsKey(key)) put(key, supplier);
    }

    /** Observed: the game's fluids' types, NeoForgeMod's; another library's fluid's type isn't modelled. */
    private static net.neoforged.neoforge.fluids.FluidType fluidType(net.minecraft.resources.ResourceLocation id) {
        return switch (String.valueOf(id)) {
            case "minecraft:empty" -> net.neoforged.neoforge.common.NeoForgeMod.EMPTY_TYPE.value();
            case "minecraft:water", "minecraft:flowing_water" -> net.neoforged.neoforge.common.NeoForgeMod.WATER_TYPE.value();
            case "minecraft:lava", "minecraft:flowing_lava" -> net.neoforged.neoforge.common.NeoForgeMod.LAVA_TYPE.value();
            default -> throw new UnsupportedOperationException("the fluid type of " + id + " isn't modelled");
        };
    }

    private static java.util.Set<String> knownItems;
    private static java.util.Set<String> knownFluids;

    /**
     * The game's ids of a registry ("item" or "fluid"), comma-separated, as `dump` read them in NeoForge: the bridge
     * gives them before the mod loads (the facts' vanilla_items), the stand-ins' probe gives its own. Not the game's API.
     */
    public static synchronized void known(String registry, String ids) {
        java.util.Set<String> set = new java.util.HashSet<>();
        for (String id : ids.split(",")) if (!id.isEmpty()) set.add(id);
        if (registry.startsWith("tags_")) {
            net.minecraft.tags.HorizonTags.given(registry.substring(5), ids, registry.equals("tags_fluid") || registry.indexOf(':') >= 0);
            return;
        }
        if (registry.equals("namespaces")) {
            net.minecraft.tags.HorizonTags.namespaces(ids);
            return;
        }
        if (registry.equals("waterlogged")) {
            net.minecraft.world.level.block.HorizonGameBlocks.waterlogged(set);
            return;
        }
        if (registry.equals("item_blocks") || registry.equals("block_items")) {
            Map<String, String> pairs = new HashMap<>();
            for (String entry : ids.split(";")) {
                int eq = entry.indexOf('=');
                if (eq > 0) pairs.put(entry.substring(0, eq), entry.substring(eq + 1));
            }
            if (registry.equals("item_blocks")) itemBlocks = pairs;
            else blockItems = pairs;
            return;
        }
        if (registry.equals("remainders")) {
            remainders = new HashMap<>();
            for (String entry : ids.split(";")) {
                int eq = entry.indexOf('=');
                if (eq > 0) remainders.put(entry.substring(0, eq), entry.substring(eq + 1));
            }
            for (Map.Entry<String, net.minecraft.world.item.Item> e : new java.util.ArrayList<>(ITEMS.entrySet())) remainder(e.getKey(), e.getValue());
            return;
        }
        if (registry.equals("entity_type")) {
            // The game's types are made here, once, not when the registry is iterated: its iterator is reached from
            // every Iterable.iterator, and what it made would be an object every virtual call on one may reach. The
            // mod's own keep their place, null until asked (its registrations, made then).
            Map<String, net.minecraft.world.entity.EntityType<?>> types = new java.util.LinkedHashMap<>();
            for (String entry : ids.split(";")) {
                int eq = entry.indexOf('=');
                if (eq <= 0) continue;
                net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.parse(entry.substring(0, eq));
                types.put(id.toString(), id.getNamespace().equals("minecraft") ? net.minecraft.world.entity.EntityType.horizonGame(id, entry.substring(eq + 1)) : null);
            }
            entityTypes = types;
            return;
        }
        if (registry.equals("recipe_files")) {
            net.minecraft.world.item.crafting.HorizonRecipes.files(Integer.parseInt(ids));
            return;
        }
        if (registry.equals("data_maps")) {
            net.neoforged.neoforge.registries.datamaps.HorizonDataMaps.files(ids);
            return;
        }
        if (registry.equals("furnace_fuels")) {
            furnaceFuels = new HashMap<>();
            for (String entry : ids.split(";")) {
                int eq = entry.indexOf('=');
                if (eq > 0) furnaceFuels.put(entry.substring(0, eq), Integer.parseInt(entry.substring(eq + 1)));
            }
            return;
        }
        if (registry.equals("components")) {
            given = new HashMap<>();
            for (String entry : ids.split(";")) {
                int eq = entry.indexOf('=');
                if (eq > 0) given.put(entry.substring(0, eq), entry.substring(eq + 1));
            }
            for (Map.Entry<String, net.minecraft.world.item.Item> e : ITEMS.entrySet()) {
                e.getValue().horizonGiven(given(e.getKey()));
                String name = givenName(e.getKey());
                if (name != null) e.getValue().horizonGivenName(name);
            }
            return;
        }
        if (registry.equals("component")) knownComponents = set;
        else if (registry.equals("block")) {
            knownBlocks = set;
            gameBlocks = java.util.Set.copyOf(set);
        }
        else if (registry.equals("item")) knownItems = set;
        else if (registry.equals("fluid")) knownFluids = set;
        else throw new IllegalArgumentException(registry);
    }

    /**
     * The items of Horizon's game (`ids`, commas between) that aren't among those given nor the mod's: a later version's
     * than the mod's, another content mod's. Not the game's API.
     */
    public static synchronized List<String> newItems(String ids) {
        List<String> found = new java.util.ArrayList<>();
        if (knownItems == null) return found;
        for (String id : ids.split(",")) {
            if (id.isEmpty() || knownItems.contains(id)) continue;
            if (!SUPPLIERS.containsKey(ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.parse(id)))) found.add(id);
        }
        return found;
    }

    /** The component types given ("component"), commas between: what newItem's components are asked by. Not the game's API. */
    public static synchronized String componentTypes() {
        return knownComponents == null ? "" : String.join(",", new java.util.TreeSet<>(knownComponents));
    }

    /**
     * An item of Horizon's game beyond those given (newItems), known from now on as they are: the block it places (null
     * for none), how long it burns (0 for no fuel), what it leaves in a crafting grid (null for nothing) and its components, in the form of "components". A stack of it goes
     * through the mod's machines as any other's; what it is besides (its food, its tool) isn't known, and refuses when
     * asked. Not the game's API.
     */
    public static synchronized void newItem(String id, String block, int burns, String remainder, String components) {
        if (given == null) given = new HashMap<>();
        given.put(id, components);
        NEW_REMAINDERS.put(id, remainder == null ? "" : remainder);
        if (burns > 0 && furnaceFuels != null) furnaceFuels.put(id, burns);
        if (block != null) {
            if (itemBlocks != null) itemBlocks.put(id, block);
            if (blockItems != null) blockItems.putIfAbsent(block, id);
            if (knownBlocks != null) knownBlocks.add(block);
        }
        knownItems.add(id);
        net.minecraft.world.item.Item made = ITEMS.get(id);
        if (made == null) return;
        made.horizonGiven(given(id));
        String name = givenName(id);
        if (name != null) made.horizonGivenName(name);
        remainder(id, made);
    }

    /** What the items of a later version leave (newItem): "" for nothing. */
    private static final Map<String, String> NEW_REMAINDERS = new HashMap<>();

    private static Map<String, String> given;
    private static java.util.Set<String> knownComponents;

    /** Whether the game has a component type of this id (given: "component"). */
    public static boolean knownComponent(String id) {
        java.util.Set<String> known;
        synchronized (HorizonRegistries.class) {
            known = knownComponents;
        }
        if (known == null) throw new IllegalStateException("the game's component ids weren't given (HorizonRegistries.known)");
        return known.contains(id);
    }

    /**
     * The components of the game's item of an id, as given ("components": "id=type:value,...;..." in their order, a
     * value an int, a rarity's name or "empty" for an empty lore, enchantments or modifiers, and "other" when it has
     * one more that isn't modelled).
     */
    private static net.minecraft.core.component.DataComponentMap given(String id) {
        String text = given == null ? null : given.get(id);
        if (text == null) return new net.minecraft.core.component.HorizonGivenComponents(id, null, false);
        Map<net.minecraft.core.component.DataComponentType<?>, Object> values = new java.util.LinkedHashMap<>();
        boolean complete = true;
        for (String part : text.split(",")) {
            if (part.isEmpty()) continue;
            int colon = part.indexOf(':');
            String key = colon < 0 ? part : part.substring(0, colon), value = colon < 0 ? "" : part.substring(colon + 1);
            switch (key) {
                case "max_stack_size" -> values.put(net.minecraft.core.component.DataComponents.MAX_STACK_SIZE, Integer.parseInt(value));
                case "max_damage" -> values.put(net.minecraft.core.component.DataComponents.MAX_DAMAGE, Integer.parseInt(value));
                case "damage" -> values.put(net.minecraft.core.component.DataComponents.DAMAGE, Integer.parseInt(value));
                case "repair_cost" -> values.put(net.minecraft.core.component.DataComponents.REPAIR_COST, Integer.parseInt(value));
                case "rarity" -> {
                    for (net.minecraft.world.item.Rarity r : net.minecraft.world.item.Rarity.values()) if (r.getSerializedName().equals(value)) values.put(net.minecraft.core.component.DataComponents.RARITY, r);
                }
                case "fire_resistant" -> values.put(net.minecraft.core.component.DataComponents.FIRE_RESISTANT, net.minecraft.util.Unit.INSTANCE);
                case "name" -> {
                    // Its description id: not a component (givenName).
                }
                case "lore" -> values.put(net.minecraft.core.component.DataComponents.LORE, net.minecraft.world.item.component.ItemLore.EMPTY);
                case "enchantments" -> values.put(net.minecraft.core.component.DataComponents.ENCHANTMENTS, net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY);
                case "stored_enchantments" -> values.put(net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS, net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY);
                case "potion_contents" -> values.put(net.minecraft.core.component.DataComponents.POTION_CONTENTS, net.minecraft.world.item.alchemy.PotionContents.EMPTY);
                case "attribute_modifiers" -> values.put(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS, net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY);
                default -> complete = false;
            }
        }
        if (!complete) net.minecraft.core.component.HorizonOwnComponents.put(id, values);
        return new net.minecraft.core.component.HorizonGivenComponents(id, values, complete);
    }

    /** The description id given for the game's item of an id ("name:..." among its components), when it isn't its own. */
    private static String givenName(String id) {
        String text = given == null ? null : given.get(id);
        if (text == null) return null;
        for (String part : text.split(",")) if (part.startsWith("name:")) return part.substring(5);
        return null;
    }

    private static java.util.Set<String> knownBlocks;
    private static final Map<ResourceKey<?>, net.minecraft.core.Holder.Reference<?>> HOLDERS = new HashMap<>();

    /** The one holder of a key's value, for values that don't keep theirs (all but items, blocks and fluids). */
    @SuppressWarnings("unchecked")
    public static synchronized <T> net.minecraft.core.Holder.Reference<T> holder(ResourceKey<?> key, T value) {
        net.minecraft.core.Holder.Reference<?> own = INTRUSIVE.get(value);
        if (own != null) return (net.minecraft.core.Holder.Reference<T>) own;
        return (net.minecraft.core.Holder.Reference<T>) HOLDERS.computeIfAbsent(key, k -> new net.minecraft.core.Holder.Reference<>((ResourceKey<T>) k, value));
    }

    /** The id a value was registered under: the mod's registrations', else an item's, a block's, a fluid's or a component type's own; null when none. */
    public static net.minecraft.resources.ResourceLocation idOf(Object value) {
        synchronized (HorizonRegistries.class) {
            ResourceKey<?> key = KEYS.get(value);
            if (key != null) return key.location();
        }
        if (value instanceof net.minecraft.world.item.Item item) return item.horizonId();
        if (value instanceof net.minecraft.world.level.block.Block block) return block.horizonId();
        if (value instanceof net.minecraft.world.level.material.Fluid fluid) return fluid.horizonId();
        if (value instanceof net.minecraft.core.component.DataComponentType<?> type) return net.minecraft.core.component.DataComponentType.horizonId(type);
        if (value instanceof net.minecraft.world.effect.MobEffect effect && net.minecraft.world.effect.HorizonEffects.id(effect) != null) return net.minecraft.world.effect.HorizonEffects.id(effect);
        if (value instanceof net.minecraft.world.item.alchemy.Potion potion && net.minecraft.world.item.alchemy.HorizonPotions.id(potion) != null) return net.minecraft.world.item.alchemy.HorizonPotions.id(potion);
        if (value instanceof net.minecraft.world.item.crafting.RecipeType<?>) return net.minecraft.world.item.crafting.HorizonRecipeTypes.idOf(value);
        if (value instanceof net.minecraft.world.level.block.entity.BlockEntityType<?> type) return type.horizonId();
        if (value instanceof net.minecraft.sounds.SoundEvent sound) return sound.getLocation();
        if (value instanceof net.minecraft.world.item.crafting.RecipeSerializer<?>) return net.minecraft.world.item.crafting.HorizonRecipeTypes.serializerId(value);
        return null;
    }

    /** A block of Horizon's game met in its world (HorizonGameBlocks): registered, were it one Minecraft has had since 1.21.1. */
    /** The blocks given ("block"), without those met since. */
    private static java.util.Set<String> gameBlocks = java.util.Set.of();

    /** Whether 1.21.1's game has that block. */
    public static synchronized boolean gameBlock(String id) {
        return gameBlocks.contains(id);
    }

    public static synchronized void metBlock(String id) {
        if (knownBlocks != null) knownBlocks.add(id);
    }

    /**
     * The block registered under an id: the mod's own, the game's as given ("block"), or one Horizon's game has since, as its
     * world says ("states"); null when there is none.
     */
    public static net.minecraft.world.level.block.Block knownBlock(String id) {
        Object own = get(ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.parse(id)));
        if (own instanceof net.minecraft.world.level.block.Block block) return block;
        java.util.Set<String> known;
        synchronized (HorizonRegistries.class) {
            known = knownBlocks;
        }
        if (known == null) throw new IllegalStateException("the game's block ids weren't given (HorizonRegistries.known)");
        synchronized (HorizonRegistries.class) {
            if (!known.contains(id) && net.minecraft.world.level.HorizonWorld.states(id) == null) return null;
            known.add(id);
        }
        return block(id);
    }

    /**
     * The entity types as given ("entity_type": id=what EntityType holds of it), whole and in the registry's order: the
     * game's made when given, the mod's null (its own registrations).
     */
    private static Map<String, net.minecraft.world.entity.EntityType<?>> entityTypes;

    /** Whether the game's entity types were given: the facts of an old dump don't list them. */
    public static boolean entityTypesGiven() {
        synchronized (HorizonRegistries.class) {
            return entityTypes != null;
        }
    }

    private static Map<String, net.minecraft.world.entity.EntityType<?>> entityTypes() {
        synchronized (HorizonRegistries.class) {
            if (entityTypes == null) {
                throw new UnsupportedOperationException("the game's entity types weren't given: the facts don't list them (a dump since 2026-12-08 does) (horizon-port-neoforge)");
            }
            return entityTypes;
        }
    }

    /**
     * The entity type registered under an id: the mod's own, else the game's as given (its own stand-in where
     * EntityType has one, ARMOR_STAND...); null when the registry has none.
     */
    public static net.minecraft.world.entity.EntityType<?> knownEntityType(String id) {
        net.minecraft.resources.ResourceLocation location = net.minecraft.resources.ResourceLocation.parse(id);
        Object own = get(ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, location));
        if (own instanceof net.minecraft.world.entity.EntityType<?> type) return type;
        return entityTypes().get(location.toString());
    }

    /**
     * The entity types in the registry's order (observed: the game's, then the mods' as they registered them), each
     * the mod's own or the game's: as `dump` read them in NeoForge, the mod's included for their place. One listed
     * there that the mod didn't register here is refused.
     */
    public static List<net.minecraft.world.entity.EntityType<?>> allEntityTypes() {
        List<net.minecraft.world.entity.EntityType<?>> all = new java.util.ArrayList<>();
        for (String id : entityTypes().keySet()) {
            net.minecraft.world.entity.EntityType<?> type = knownEntityType(id);
            if (type == null) throw new UnsupportedOperationException("the entity type " + id + " the facts list isn't registered here (horizon-port-neoforge)");
            all.add(type);
        }
        return all;
    }

    /** A new NewRegistryEvent, for the bridge to fire. Not the game's API. */
    public static NewRegistryEvent newRegistryEvent() {
        return new NewRegistryEvent();
    }

    /** The registries the mod gave NewRegistryEvent, in that order. */
    private static final List<net.minecraft.core.Registry<?>> NEW = new java.util.ArrayList<>();

    /**
     * The registry of a key, for a level's and a server's (HorizonAccess): one of the game's start or NeoForge's that is
     * modelled, one the mod gave NewRegistryEvent, or of the data packs' the damage types and the enchantments (HorizonDamageTypes, HorizonEnchantments); null for any other. Not the game's API.
     */
    public static synchronized net.minecraft.core.Registry<?> registry(ResourceKey<?> key) {
        for (net.minecraft.core.Registry<?> registry : modelled()) if (registry.key() == key) return registry;
        for (net.minecraft.core.Registry<?> registry : NEW) if (registry.key() == key) return registry;
        net.minecraft.core.Registry<?> ofData = HorizonDataRegistries.registry(key);
        if (ofData != null) return ofData;
        if (key == (Object) net.minecraft.core.registries.Registries.ENCHANTMENT) return net.minecraft.world.item.enchantment.HorizonEnchantments.REGISTRY;
        return key == (Object) net.minecraft.core.registries.Registries.DAMAGE_TYPE ? net.minecraft.world.damagesource.HorizonDamageTypes.REGISTRY : null;
    }

    private static List<net.minecraft.core.Registry<?>> modelled() {
        return List.of(net.minecraft.core.registries.BuiltInRegistries.FLUID, net.minecraft.core.registries.BuiltInRegistries.BLOCK,
                net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE, net.minecraft.core.registries.BuiltInRegistries.ITEM,
                net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE, net.minecraft.core.registries.BuiltInRegistries.MENU,
                net.minecraft.core.registries.BuiltInRegistries.RECIPE_TYPE, net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,
                net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_TYPE,
                NeoForgeRegistries.INGREDIENT_TYPES, NeoForgeRegistries.FLUID_INGREDIENT_TYPES);
    }

    /** BuiltInRegistries.REGISTRY gone through: those modelled, then the mod's own; past them, that the game's others aren't modelled is said. */
    public static synchronized java.util.Iterator<net.minecraft.core.Registry<?>> all() {
        List<net.minecraft.core.Registry<?>> known = new java.util.ArrayList<>(modelled());
        known.addAll(NEW);
        return new HorizonRegistryIterator(known.iterator());
    }

    /** NewRegistryEvent's: a registry of the mod's, whose RegisterEvent is fired after the game's. */
    static synchronized void newRegistry(net.minecraft.core.Registry<?> registry) {
        if (!NEW.contains(registry)) NEW.add(registry);
    }

    /**
     * One RegisterEvent for each registry of the model, in the order the bridge fires them: the game's that the model
     * has (BuiltInRegistries', in the order the game makes them), then the mod's, in the order NewRegistryEvent was
     * given them. NeoForge fires one for every registry, the game's and NeoForge's that the model hasn't too; between
     * the game's and the mods' its order isn't observed (Mekanism's listeners only compare the key). Not the game's API.
     */
    @SuppressWarnings("unchecked")
    public static synchronized List<RegisterEvent> registerEvents() {
        List<net.minecraft.core.Registry<?>> all = new java.util.ArrayList<>(List.of(
                net.minecraft.core.registries.BuiltInRegistries.FLUID, net.minecraft.core.registries.BuiltInRegistries.BLOCK,
                net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE, net.minecraft.core.registries.BuiltInRegistries.ITEM,
                net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE, net.minecraft.core.registries.BuiltInRegistries.MENU,
                net.minecraft.core.registries.BuiltInRegistries.RECIPE_TYPE, net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER,
                net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_TYPE));
        all.addAll(NEW);
        List<RegisterEvent> events = new java.util.ArrayList<>();
        for (net.minecraft.core.Registry<?> registry : all) {
            events.add(new RegisterEvent((ResourceKey<? extends net.minecraft.core.Registry<?>>) registry.key(), registry));
        }
        return events;
    }

    /** A value a mod registers itself in a registry, by that registry's key (Registry.register): as RegisterEvent's. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void registered(ResourceKey<?> registry, net.minecraft.resources.ResourceLocation name, Object value) {
        registerNow(ResourceKey.create((ResourceKey) registry, name), value);
    }

    /**
     * RegisterEvent's: a value a listener registers itself, made by then, registered at once as the mod's entries are
     * when they are first asked (its id, holder and the rest: get). Registering an id twice is refused, as NeoForge's
     * registry refuses a duplicate key.
     */
    static void registerNow(ResourceKey<?> key, Object value) {
        synchronized (HorizonRegistries.class) {
            if (SUPPLIERS.containsKey(key) || VALUES.containsKey(key)) throw new IllegalStateException("Adding duplicate key '" + key + "' to registry");
            put(key, () -> value);
        }
        get(key);
    }

    /** The item registered under an id (the mod's own or the game's); null when there is none. */
    public static net.minecraft.world.item.Item knownItem(String id) {
        net.minecraft.resources.ResourceLocation location = net.minecraft.resources.ResourceLocation.parse(id);
        Object own = get(ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, location));
        if (own instanceof net.minecraft.world.item.Item item) return item;
        java.util.Set<String> known;
        synchronized (HorizonRegistries.class) {
            known = knownItems;
        }
        if (known == null) throw new IllegalStateException("the game's item ids weren't given (HorizonRegistries.known)");
        return known.contains(id) ? item(id) : null;
    }

    /** The fluid registered under an id (the mod's own, else the game's); null when there is none. */
    public static net.minecraft.world.level.material.Fluid knownFluid(String id) {
        Object own = get(ResourceKey.create(net.minecraft.core.registries.Registries.FLUID, net.minecraft.resources.ResourceLocation.parse(id)));
        if (own instanceof net.minecraft.world.level.material.Fluid fluid) return fluid;
        java.util.Set<String> known;
        synchronized (HorizonRegistries.class) {
            known = knownFluids;
        }
        if (known == null) throw new IllegalStateException("the game's fluid ids weren't given (HorizonRegistries.known)");
        return known.contains(id) ? fluid(id) : null;
    }

    /** The game's own value at key, bound now: its holder, and its id for idOf. */
    public static synchronized <T> net.minecraft.core.Holder.Reference<T> bind(ResourceKey<T> key, T value) {
        VALUES.put(key, value);
        KEYS.put(value, key);
        return holder(key, value);
    }

    /** The mod's registers attached to its bus, in that order. */
    private static final List<DeferredRegister<?>> ATTACHED = new java.util.ArrayList<>();

    static synchronized void attached(DeferredRegister<?> register) {
        ATTACHED.add(register);
    }

    /**
     * What the mod registered in a registry, by their keys, in the order the registry holds them: each attached
     * register's in the order they were attached (observed), then the rest as they came (a register never attached, and
     * a value a RegisterEvent's listener registers, which NeoForge puts where that listener stands among the registers).
     * Not the game's API.
     */
    public static synchronized List<ResourceKey<?>> registeredKeys(ResourceKey<?> registry) {
        java.util.Set<ResourceKey<?>> keys = new java.util.LinkedHashSet<>();
        for (DeferredRegister<?> register : ATTACHED) {
            if (!register.getRegistryKey().location().equals(registry.location())) continue;
            for (DeferredHolder<?, ?> entry : register.getEntries()) keys.add(entry.getKey());
        }
        keys.addAll(NAMED.getOrDefault(registry.location(), List.of()));
        return List.copyOf(keys);
    }

    /** What the mod registered in a registry, each made if it wasn't, in the registry's order (registeredKeys). Not the game's API. */
    public static List<Object> registered(ResourceKey<?> registry) {
        List<Object> values = new java.util.ArrayList<>();
        for (ResourceKey<?> key : registeredKeys(registry)) values.add(get(key));
        return values;
    }

    static synchronized void add(ResourceKey<?> key, Supplier<?> supplier) {
        put(key, supplier);
    }

    /** The value registered at key, made the first time; null when nothing was registered there. */
    @SuppressWarnings("unchecked")
    public static Object get(ResourceKey<?> key) {
        Supplier<?> supplier;
        synchronized (HorizonRegistries.class) {
            Object value = VALUES.get(key);
            if (value != null) return value;
            supplier = SUPPLIERS.get(key);
        }
        if (supplier == null) return null;
        Object made = supplier.get();
        synchronized (HorizonRegistries.class) {
            Object value = VALUES.get(key);
            if (value != null) return value;
            VALUES.put(key, made);
            KEYS.put(made, key);
        }
        if (made instanceof net.minecraft.world.level.block.Block block) block.horizonRegistered(key.location());
        if (made instanceof net.minecraft.world.item.Item item) item.horizonRegistered(key.location());
        if (made instanceof net.minecraft.world.level.material.Fluid fluid) fluid.horizonRegistered(key.location());
        synchronized (HorizonRegistries.class) {
            net.minecraft.core.Holder.Reference<?> own = INTRUSIVE.get(made);
            if (own != null) ((net.minecraft.core.Holder.Reference<Object>) own).horizonBind((ResourceKey<Object>) key);
        }
        if (made instanceof net.minecraft.world.item.BlockItem blockItem) {
            synchronized (HorizonRegistries.class) {
                blockItem.registerBlocks(net.minecraft.world.item.Item.BY_BLOCK, blockItem);
            }
        }
        if (made instanceof net.minecraft.core.component.DataComponentType<?> type) net.minecraft.core.component.DataComponentType.horizonRegistered(type, key.location());
        return made;
    }

    private static Map<String, Integer> furnaceFuels;

    /**
     * The furnace fuels as given ("furnace_fuels": "id=ticks;...", every item the game's data map holds, as `dump` read
     * it) and those of a later version's items (newItem); null when they weren't given. Not the game's API.
     */
    public static synchronized Map<String, Integer> fuels() {
        return furnaceFuels == null ? null : new HashMap<>(furnaceFuels);
    }

    private static Map<String, String> remainders;

    /** What an item of the game's leaves in a crafting grid, from "remainders" (whole: the game's items that leave one), when given. */
    private static void remainder(String id, net.minecraft.world.item.Item item) {
        // An empty cell's.
        String later = id.equals("minecraft:air") ? "" : NEW_REMAINDERS.get(id);
        if (remainders == null && later == null) {
            item.horizonGivenRemainder(null, false);
            return;
        }
        String r = later == null ? remainders.get(id) : later;
        item.horizonGivenRemainder(r == null || r.isEmpty() ? null : item(r), true);
    }

    /** The game's items that stand for a block, with it ("item_blocks": "item=block;...", whole), as `dump` read them. */
    private static Map<String, String> itemBlocks;
    /** The game's blocks' items ("block_items": "block=item;...", whole: Item.BY_BLOCK's), as `dump` read them. */
    private static Map<String, String> blockItems;
    private static boolean makingItems;
    /** How many values were registered when the mod's items were last all made: none to make while it is the same. */
    private static int madeAt = -1;

    /**
     * Item.byBlock's: a block's item, else air. The mod's BlockItems fill Item.BY_BLOCK when they are made, and the
     * game makes all of them when it registers them: so the mod's items are all made first (once; not while they are
     * being made), but for one whose making throws (refusing: what the translation lacks), which is left unmade. The
     * game's blocks' items are given; another mod's block's isn't known: refused. Not the game's API.
     */
    public static net.minecraft.world.item.Item itemOf(net.minecraft.world.level.block.Block block) {
        synchronized (HorizonRegistries.class) {
            net.minecraft.world.item.Item item = net.minecraft.world.item.Item.BY_BLOCK.get(block);
            if (item != null) return item;
        }
        if (KEYS.get(block) == null) {
            String id = block.horizonId().toString();
            if (!block.horizonId().getNamespace().equals("minecraft"))
                throw new UnsupportedOperationException("the item of another mod's block " + id + " isn't known (horizon-port-neoforge)");
            String itemId;
            synchronized (HorizonRegistries.class) {
                if (blockItems == null) throw new IllegalStateException("the game's blocks' items weren't given (HorizonRegistries.known: block_items)");
                itemId = blockItems.get(id);
            }
            return item(itemId == null ? "minecraft:air" : itemId);
        }
        boolean makeAll;
        synchronized (HorizonRegistries.class) {
            makeAll = !makingItems && madeAt != SUPPLIERS.size();
            if (makeAll) {
                makingItems = true;
                madeAt = SUPPLIERS.size();
            }
        }
        if (makeAll) {
            try {
                java.util.List<ResourceKey<?>> keys;
                synchronized (HorizonRegistries.class) {
                    keys = new java.util.ArrayList<>(SUPPLIERS.keySet());
                }
                for (ResourceKey<?> key : keys) {
                    if (!key.registry().equals(net.minecraft.core.registries.Registries.ITEM.location())) continue;
                    try {
                        get(key);
                    } catch (RuntimeException | LinkageError e) {
                        // An item whose making refuses here (what the translation lacks refusing when it runs) isn't made
                        // with the others: asked for, it refuses again; the others are made, as the game made them all.
                    }
                }
            } finally {
                synchronized (HorizonRegistries.class) {
                    makingItems = false;
                }
            }
        }
        synchronized (HorizonRegistries.class) {
            net.minecraft.world.item.Item item = net.minecraft.world.item.Item.BY_BLOCK.get(block);
            if (item != null) return item;
        }
        return item("minecraft:air");
    }

    private static final Map<Object, net.minecraft.core.Holder.Reference<?>> INTRUSIVE = new java.util.IdentityHashMap<>();
    private static final Map<Object, Object> INTRUSIVE_OWNERS = new java.util.IdentityHashMap<>();

    /** A registry's intrusive holder of a value (HorizonRegistry.createIntrusiveHolder), unbound until it is registered. Not the game's API. */
    public static synchronized <T> net.minecraft.core.Holder.Reference<T> intrusive(T value, Object registry) {
        net.minecraft.core.Holder.Reference<T> h = new net.minecraft.core.Holder.Reference<>(null, value);
        INTRUSIVE.put(value, h);
        INTRUSIVE_OWNERS.put(value, registry);
        return h;
    }

    /** The registry that made a value's intrusive holder, for its text. Not the game's API. */
    public static synchronized Object intrusiveOwner(Object value) {
        return INTRUSIVE_OWNERS.get(value);
    }
}
