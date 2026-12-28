package horizonneo.probe;

import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Data components: their types, an item's (from its properties: items of the probe's own, registered as a mod's), and a
 * stack's, changed, compared, written and read. In a server only (GameProbe's "server" argument), after ItemProbe,
 * which gives the stand-ins the game's ids.
 */
final class ComponentProbe {
    private ComponentProbe() {}

    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "horizonprobe");

    static final DeferredHolder<Item, Item> PLAIN = ITEMS.register("plain", () -> new Item(new Item.Properties()));
    static final DeferredHolder<Item, Item> STACK16 = ITEMS.register("stack16", () -> new Item(new Item.Properties().stacksTo(16)));
    static final DeferredHolder<Item, Item> DURABLE = ITEMS.register("durable", () -> new Item(new Item.Properties().durability(100)));
    static final DeferredHolder<Item, Item> EPIC = ITEMS.register("epic", () -> new Item(new Item.Properties().component(DataComponents.RARITY, Rarity.EPIC).stacksTo(1)));
    static final DeferredHolder<Item, Item> TOUGH = ITEMS.register("tough", () -> new Item(new Item.Properties().fireResistant().durability(30).setNoRepair().craftRemainder(Items.DIAMOND)));
    static final DeferredHolder<Item, Item> RARE = ITEMS.register("rare", () -> new Item(new Item.Properties().rarity(Rarity.RARE).stacksTo(5).rarity(Rarity.UNCOMMON)));
    /** A bow, and a plain item made with the same properties: what a bow's constructor adds to them. */
    static final DeferredHolder<Item, net.minecraft.world.item.BowItem> BOW = ITEMS.register("probe_bow",
            () -> new net.minecraft.world.item.BowItem(new Item.Properties().durability(384)));
    static final DeferredHolder<Item, Item> NOT_BOW = ITEMS.register("probe_not_bow", () -> new Item(new Item.Properties().durability(384)));
    /** A bucket, and a plain item made with the same properties: what a bucket's constructor adds to them. */
    static final DeferredHolder<Item, net.minecraft.world.item.BucketItem> BUCKET = ITEMS.register("probe_bucket",
            () -> new net.minecraft.world.item.BucketItem(net.minecraft.world.level.material.Fluids.WATER, new Item.Properties().stacksTo(1)));
    static final DeferredHolder<Item, Item> NOT_BUCKET = ITEMS.register("probe_not_bucket", () -> new Item(new Item.Properties().stacksTo(1)));
    /** What the bucket and the dispensible item below were asked to empty, in order (CubeProbe). */
    static final java.util.List<String> EMPTIED = new java.util.ArrayList<>();
    /** A bucket that says when it is emptied with the stack: where emptying it without one goes. */
    static final DeferredHolder<Item, net.minecraft.world.item.BucketItem> WATCHED_BUCKET = ITEMS.register("probe_watched_bucket",
            () -> new net.minecraft.world.item.BucketItem(net.minecraft.world.level.material.Fluids.WATER, new Item.Properties().stacksTo(1)) {
                @Override
                public boolean emptyContents(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos,
                        net.minecraft.world.phys.BlockHitResult result, ItemStack container) {
                    EMPTIED.add("bucket " + pos + " " + container);
                    return true;
                }
            });
    /** An item emptied as a bucket is, but no bucket: where NeoForge's emptying with the stack goes. */
    static final DeferredHolder<Item, Item> DISPENSIBLE = ITEMS.register("probe_dispensible", () -> new Dispensible(new Item.Properties()));
    /** An item that goes only on the head: a stack's canEquip asks it. */
    static final DeferredHolder<Item, Item> HAT = ITEMS.register("probe_hat", () -> new Item(new Item.Properties()) {
        @Override
        public boolean canEquip(ItemStack stack, net.minecraft.world.entity.EquipmentSlot armorType, net.minecraft.world.entity.LivingEntity entity) {
            return armorType == net.minecraft.world.entity.EquipmentSlot.HEAD;
        }
    });

    /** An item that takes any enchantment but no book: an anvil asks it both. */
    static final DeferredHolder<Item, Item> BOOKLESS = ITEMS.register("probe_bookless", () -> new Item(new Item.Properties().stacksTo(1)) {
        @Override
        public boolean supportsEnchantment(ItemStack stack, net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment) {
            return true;
        }

        @Override
        public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
            return false;
        }
    });

    static final class Dispensible extends Item implements net.minecraft.world.item.DispensibleContainerItem {
        Dispensible(Item.Properties properties) {
            super(properties);
        }

        @Override
        public boolean emptyContents(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos,
                net.minecraft.world.phys.BlockHitResult result) {
            EMPTIED.add("dispensible " + pos);
            return false;
        }
    }

    static final DeferredHolder<Item, Item> CUSTOM = ITEMS.register("custom", () -> new Item(new Item.Properties().durability(60)) {
        @Override
        public int getMaxStackSize(ItemStack stack) {
            return 3;
        }

        @Override
        public int getMaxDamage(ItemStack stack) {
            return 50;
        }

        @Override
        public int getDamage(ItemStack stack) {
            return 7;
        }
    });

    // Component types of the probe's own, as a mod registers them: their values written and read by their codecs.

    static final DeferredRegister<DataComponentType<?>> TYPES = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, "horizonprobe");

    /** As Mekanism's AttachedEnergy: its containers' energies, each positive. */
    record Energy(java.util.List<Long> containers) {}

    static final com.mojang.serialization.Codec<Long> POSITIVE = com.mojang.serialization.Codec.LONG.validate(
            l -> l >= 0 ? com.mojang.serialization.DataResult.success(l) : com.mojang.serialization.DataResult.error(() -> "Value must be positive: " + l));
    static final com.mojang.serialization.Codec<Energy> ENERGY_CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.create(i -> i.group(
            POSITIVE.listOf().fieldOf("energy_containers").forGetter(Energy::containers)).apply(i, Energy::new));
    static final DeferredHolder<DataComponentType<?>, DataComponentType<Energy>> ENERGY = TYPES.register("energy",
            () -> DataComponentType.<Energy>builder().persistent(ENERGY_CODEC).build());
    static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.core.Direction>> FACING = TYPES.register("facing",
            () -> DataComponentType.<net.minecraft.core.Direction>builder().persistent(net.minecraft.core.Direction.CODEC).build());
    static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> LEVEL = TYPES.register("level",
            () -> DataComponentType.<Integer>builder().persistent(com.mojang.serialization.Codec.intRange(0, 10)).build());
    static final DeferredHolder<DataComponentType<?>, DataComponentType<java.util.Map<String, Integer>>> COUNTS = TYPES.register("counts",
            () -> DataComponentType.<java.util.Map<String, Integer>>builder().persistent(com.mojang.serialization.Codec.unboundedMap(com.mojang.serialization.Codec.STRING,
                    com.mojang.serialization.Codec.INT)).build());
    static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> UNSAVED = TYPES.register("unsaved",
            () -> DataComponentType.<Integer>builder().networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.VAR_INT).build());

    /** The mod's own component types: values written by their codecs, read back, and what can't be. */
    static void own(net.minecraft.core.HolderLookup.Provider r) {
        p("component own types", () -> ENERGY.get() + " " + FACING.get() + " " + LEVEL.get() + " " + COUNTS.get() + " " + UNSAVED.get() + " " + UNSAVED.get().isTransient()
                + " " + ENERGY.get().isTransient());
        p("component own save", () -> {
            ItemStack s = new ItemStack(PLAIN.get());
            s.set(ENERGY.get(), new Energy(java.util.List.of(5L, 0L)));
            s.set(FACING.get(), net.minecraft.core.Direction.UP);
            s.set(LEVEL.get(), 4);
            java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
            counts.put("a", 1);
            counts.put("b", 2);
            s.set(COUNTS.get(), counts);
            s.set(UNSAVED.get(), 9);
            return s.save(r);
        });
        p("component own round", () -> {
            ItemStack s = new ItemStack(PLAIN.get(), 3);
            s.set(ENERGY.get(), new Energy(java.util.List.of(Long.MAX_VALUE)));
            s.set(FACING.get(), net.minecraft.core.Direction.WEST);
            ItemStack back = ItemStack.parseOptional(r, (CompoundTag) s.save(r));
            return back + " " + back.get(ENERGY.get()) + " " + back.get(FACING.get()) + " " + ItemStack.isSameItemSameComponents(s, back) + " " + back.getComponentsPatch().size();
        });
        p("component own save bad", () -> {
            ItemStack s = new ItemStack(PLAIN.get());
            s.set(ENERGY.get(), new Energy(java.util.List.of(5L, -3L)));
            return s.save(r);
        });
        p("component own save bad two", () -> {
            ItemStack s = new ItemStack(PLAIN.get());
            s.set(LEVEL.get(), 40);
            s.set(ENERGY.get(), new Energy(java.util.List.of(-1L)));
            s.set(DataComponents.MAX_STACK_SIZE, 100);
            return s.save(r);
        });
        Object[][] orders = {{"level", "energy"}, {"energy", "level"}, {"max", "level"}, {"level", "max"}, {"energy", "max", "level"}, {"max", "energy", "level"},
            {"level", "max", "energy"}};
        for (Object[] order : orders) {
            p("component own save order " + java.util.Arrays.toString(order), () -> {
                ItemStack s = new ItemStack(PLAIN.get());
                for (Object o : order) {
                    if (o.equals("level")) s.set(LEVEL.get(), 40);
                    else if (o.equals("energy")) s.set(ENERGY.get(), new Energy(java.util.List.of(-1L)));
                    else s.set(DataComponents.MAX_STACK_SIZE, 100);
                }
                try {
                    return s.save(r);
                } catch (IllegalStateException e) {
                    return "throws " + e.getMessage();
                }
            });
        }
        p("component own patch order", () -> {
            ItemStack s = new ItemStack(PLAIN.get());
            s.set(LEVEL.get(), 40);
            s.set(ENERGY.get(), new Energy(java.util.List.of(-1L)));
            s.set(DataComponents.MAX_STACK_SIZE, 100);
            return s.getComponentsPatch();
        });
        p("component own save removed", () -> {
            ItemStack s = new ItemStack(PLAIN.get());
            s.set(LEVEL.get(), 2);
            s.remove(LEVEL.get());
            ItemStack t = new ItemStack(PLAIN.get());
            t.remove(DataComponents.MAX_STACK_SIZE);
            t.set(LEVEL.get(), 3);
            return s.save(r) + " " + t.save(r);
        });
        Object[][] parses = {
            {"horizonprobe:energy", containers(new net.minecraft.nbt.LongArrayTag(new long[] {3, 4}))},
            {"horizonprobe:energy", containers(new net.minecraft.nbt.LongArrayTag(new long[] {3, -4, 5}))},
            {"horizonprobe:energy", new CompoundTag()},
            {"horizonprobe:energy", containers(list(net.minecraft.nbt.StringTag.valueOf("x")))},
            {"horizonprobe:energy", net.minecraft.nbt.IntTag.valueOf(3)},
            {"horizonprobe:facing", net.minecraft.nbt.StringTag.valueOf("down")},
            {"horizonprobe:facing", net.minecraft.nbt.StringTag.valueOf("nope")},
            {"horizonprobe:level", net.minecraft.nbt.IntTag.valueOf(7)},
            {"horizonprobe:level", net.minecraft.nbt.IntTag.valueOf(11)},
            {"horizonprobe:level", net.minecraft.nbt.ByteTag.valueOf((byte) 2)},
            {"horizonprobe:counts", counts()},
            {"horizonprobe:unsaved", net.minecraft.nbt.IntTag.valueOf(4)},
            {"!horizonprobe:level", new CompoundTag()},
            {"!horizonprobe:level", net.minecraft.nbt.IntTag.valueOf(1)},
            {"horizonprobe:nope", net.minecraft.nbt.IntTag.valueOf(1)},
            {"horizonprobe:level", net.minecraft.nbt.IntTag.valueOf(5), "minecraft:max_stack_size", net.minecraft.nbt.IntTag.valueOf(100), "horizonprobe:facing",
                net.minecraft.nbt.StringTag.valueOf("up")}};
        for (Object[] parse : parses) {
            p("component own parse " + java.util.Arrays.toString(parse), () -> {
                CompoundTag t = new CompoundTag();
                t.putString("id", "horizonprobe:plain");
                t.putInt("count", 1);
                CompoundTag c = new CompoundTag();
                for (int i = 0; i + 1 < parse.length; i += 2) c.put((String) parse[i], (net.minecraft.nbt.Tag) parse[i + 1]);
                t.put("components", c);
                return ItemStack.parse(r, t).map(st -> st + " " + st.getComponentsPatch()).orElse("none");
            });
        }
    }

    static CompoundTag containers(net.minecraft.nbt.Tag list) {
        CompoundTag c = new CompoundTag();
        c.put("energy_containers", list);
        return c;
    }

    static net.minecraft.nbt.ListTag list(net.minecraft.nbt.Tag... tags) {
        net.minecraft.nbt.ListTag l = new net.minecraft.nbt.ListTag();
        for (net.minecraft.nbt.Tag t : tags) l.add(t);
        return l;
    }

    static CompoundTag counts() {
        CompoundTag c = new CompoundTag();
        c.putInt("a", 1);
        c.putString("b", "x");
        c.putInt("c", 3);
        return c;
    }

    static void run() {
        net.minecraft.core.HolderLookup.Provider r = GameProbe.registries();
        own(r);
        DataComponentType<?>[] types = {DataComponents.MAX_STACK_SIZE, DataComponents.MAX_DAMAGE, DataComponents.DAMAGE, DataComponents.LORE, DataComponents.ENCHANTMENTS,
            DataComponents.REPAIR_COST, DataComponents.ATTRIBUTE_MODIFIERS, DataComponents.RARITY, DataComponents.CUSTOM_NAME};
        for (DataComponentType<?> t : types) p("component type " + t, () -> t + " " + t.isTransient() + " " + (t.codec() != null) + " " + (t.codecOrThrow() != null));
        p("component no codec", () -> DataComponentType.<Integer>builder().cacheEncoding().build());
        p("component values", () -> ItemLore.EMPTY + " " + ItemEnchantments.EMPTY + " " + ItemAttributeModifiers.EMPTY + " " + java.util.Arrays.toString(Rarity.values())
                + " " + Rarity.EPIC.getSerializedName() + " " + ItemEnchantments.EMPTY.size() + " " + ItemEnchantments.EMPTY.isEmpty() + " " + ItemLore.EMPTY.equals(ItemLore.EMPTY)
                + " " + ItemEnchantments.EMPTY.equals(ItemEnchantments.EMPTY) + " " + ItemLore.EMPTY.hashCode() + " " + ItemAttributeModifiers.EMPTY.hashCode() + " " + ItemEnchantments.EMPTY.hashCode());
        p("component common", () -> DataComponents.COMMON_ITEM_COMPONENTS + " " + DataComponents.COMMON_ITEM_COMPONENTS.size() + " " + DataComponents.COMMON_ITEM_COMPONENTS.keySet()
                + " " + DataComponents.COMMON_ITEM_COMPONENTS.has(DataComponents.DAMAGE) + " " + DataComponents.COMMON_ITEM_COMPONENTS.get(DataComponents.MAX_STACK_SIZE));
        p("component map empty", () -> DataComponentMap.EMPTY.getClass().getName() + " " + DataComponentMap.EMPTY.size() + " " + DataComponentMap.EMPTY.isEmpty() + " " + (DataComponentMap.builder().build() == DataComponentMap.EMPTY));
        p("component map built", () -> {
            DataComponentMap m = DataComponentMap.builder().set(DataComponents.DAMAGE, 1).set(DataComponents.MAX_DAMAGE, 4).set(DataComponents.DAMAGE, 2).build();
            StringBuilder b = new StringBuilder().append(m).append(' ').append(m.get(DataComponents.DAMAGE)).append(' ').append(m.keySet()).append(' ').append(m.size());
            for (Object typed : m) b.append(' ').append(typed);
            return b;
        });
        p("component map copied", () -> DataComponentMap.builder().addAll(DataComponents.COMMON_ITEM_COMPONENTS).set(DataComponents.REPAIR_COST, 4).build());

        p("component patch builder", () -> {
            net.minecraft.core.component.DataComponentPatch.Builder b = net.minecraft.core.component.DataComponentPatch.builder();
            String empty = (net.minecraft.core.component.DataComponentPatch.builder().build() == net.minecraft.core.component.DataComponentPatch.EMPTY) + " "
                    + (b.build() == net.minecraft.core.component.DataComponentPatch.EMPTY);
            net.minecraft.core.component.DataComponentPatch made = b.set(DataComponents.DAMAGE, 3).remove(DataComponents.MAX_DAMAGE).set(DataComponents.DAMAGE, 5)
                    .set(new net.minecraft.core.component.TypedDataComponent<>(DataComponents.RARITY, Rarity.EPIC)).build();
            String first = made + " " + made.size() + " " + made.isEmpty() + " " + made.get(DataComponents.DAMAGE) + " " + made.get(DataComponents.MAX_DAMAGE)
                    + " " + made.get(DataComponents.REPAIR_COST) + " " + made.entrySet();
            b.set(DataComponents.REPAIR_COST, 2).remove(DataComponents.DAMAGE);
            net.minecraft.core.component.DataComponentPatch again = b.build();
            return empty + " | " + first + " | " + made + " " + again + " " + (made == again) + " " + made.equals(again) + " " + (b.build() == again) + " " + b.build().equals(again);
        });
        p("component patch removed", () -> net.minecraft.core.component.DataComponentPatch.builder().remove(DataComponents.DAMAGE).build() + " "
                + net.minecraft.core.component.DataComponentPatch.builder().set(DataComponents.DAMAGE, 0).remove(DataComponents.DAMAGE).build().get(DataComponents.DAMAGE) + " "
                + net.minecraft.core.component.DataComponentPatch.builder().remove(DataComponents.DAMAGE).set(DataComponents.LORE, ItemLore.EMPTY).build());
        p("component patch entries", () -> {
            StringBuilder b = new StringBuilder();
            b.append(net.minecraft.core.component.DataComponentPatch.EMPTY.entrySet().getClass().getName()).append(' ').append(net.minecraft.core.component.DataComponentPatch.EMPTY.entrySet()).append(' ');
            net.minecraft.core.component.DataComponentPatch made = net.minecraft.core.component.DataComponentPatch.builder().set(DataComponents.DAMAGE, 3).remove(DataComponents.MAX_DAMAGE).build();
            java.util.Set<?> entries = made.entrySet();
            b.append(entries.getClass().getName()).append(' ').append(entries.iterator().next().getClass().getName()).append(' ').append(entries == made.entrySet()).append(' ');
            try {
                java.util.Iterator<?> it = entries.iterator();
                it.next();
                it.remove();
                b.append("removed ").append(made);
            } catch (UnsupportedOperationException e) {
                b.append("unmodifiable");
            }
            ItemStack s = new ItemStack(Items.DIAMOND);
            s.set(DataComponents.DAMAGE, 2);
            s.set(DataComponents.REPAIR_COST, 1);
            ItemStack copied = s.copy();
            net.minecraft.core.component.DataComponentPatch patch = s.getComponentsPatch();
            b.append(' ').append(patch.entrySet().getClass().getName()).append(' ').append(patch.entrySet());
            try {
                java.util.Iterator<?> it = patch.entrySet().iterator();
                it.next();
                it.remove();
                b.append(" removed ").append(patch).append(' ').append(s.getComponentsPatch()).append(' ').append(s.get(DataComponents.DAMAGE)).append(' ').append(copied.getComponentsPatch());
            } catch (UnsupportedOperationException e) {
                b.append(" unmodifiable");
            }
            s.set(DataComponents.REPAIR_COST, 5);
            b.append(' ').append(patch).append(' ').append(s.getComponentsPatch()).append(' ').append(s.getComponentsPatch() == s.getComponentsPatch()).append(' ').append(copied.getComponentsPatch());
            // A copy's patch, emptied through its entries: the stack it was copied from, and a copy of the copy.
            ItemStack u = new ItemStack(Items.DIAMOND);
            u.set(DataComponents.DAMAGE, 4);
            ItemStack v = u.copy();
            ItemStack w = v.copyWithCount(3);
            v.getComponentsPatch().entrySet().clear();
            b.append(" | ").append(u.getComponentsPatch()).append(' ').append(v.getComponentsPatch()).append(' ').append(w.getComponentsPatch()).append(' ').append(v.get(DataComponents.DAMAGE));
            v.set(DataComponents.REPAIR_COST, 7);
            u.set(DataComponents.DAMAGE, 6);
            b.append(' ').append(u.getComponentsPatch()).append(' ').append(v.getComponentsPatch()).append(' ').append(w.getComponentsPatch());
            return b;
        });
        p("component patch null", () -> net.minecraft.core.component.DataComponentPatch.builder().set(DataComponents.DAMAGE, null).build());
        p("component levels", () -> ItemEnchantments.EMPTY.getLevel(null) + " " + (Items.DIAMOND.asItem() == Items.DIAMOND) + " " + (PLAIN.get().asItem() == PLAIN.get()));
        p("component repair", () -> TOUGH.get().isRepairable(new ItemStack(TOUGH.get())) + " " + DURABLE.get().isRepairable(new ItemStack(DURABLE.get())) + " "
                + PLAIN.get().isRepairable(new ItemStack(PLAIN.get())) + " " + new ItemStack(TOUGH.get()).has(DataComponents.FIRE_RESISTANT) + " " + new ItemStack(TOUGH.get()).get(DataComponents.FIRE_RESISTANT)
                + " " + DataComponents.FIRE_RESISTANT);
        Item[] items = {Items.AIR, Items.DIAMOND, Items.STONE, PLAIN.get(), STACK16.get(), DURABLE.get(), EPIC.get(), CUSTOM.get(), RARE.get(), TOUGH.get(), BOW.get(), NOT_BOW.get(),
            BUCKET.get(), NOT_BUCKET.get()};
        p("component bucket", () -> (BUCKET.get() instanceof net.minecraft.world.item.DispensibleContainerItem) + " " + BUCKET.get().getClass().getName() + " "
                + (BUCKET.get().content == net.minecraft.world.level.material.Fluids.WATER) + " " + BUCKET.get().getDefaultMaxStackSize() + " " + BUCKET.get().getDescriptionId()
                + " " + new ItemStack(BUCKET.get()).getMaxStackSize());
        p("component bow", () -> (BOW.get() instanceof net.minecraft.world.item.ProjectileWeaponItem) + " " + BOW.get().getClass().getName() + " " + BOW.get().getDefaultMaxStackSize()
                + " " + BOW.get().isRepairable(new ItemStack(BOW.get())) + " " + BOW.get().getDescriptionId() + " " + new ItemStack(BOW.get()).getMaxDamage()
                + " " + new ItemStack(BOW.get()).getMaxStackSize());
        // A map of eight types or more iterates in its types' identity hashes' order, which changes from run to run: the
        // types are sorted.
        for (Item item : items) {
            p("component item " + item, () -> (item.components().size() < 8 ? item.components().toString() : sorted(item.components())) + " " + item.getDefaultMaxStackSize());
        }
        Item[] all = {Items.AIR, Items.DIAMOND, Items.STONE, Items.DIAMOND_SWORD, PLAIN.get(), STACK16.get(), DURABLE.get(), EPIC.get(), CUSTOM.get()};
        for (Item item : all) {
            p("component stack " + item, () -> {
                ItemStack s = new ItemStack(item, 2);
                return s.getMaxStackSize() + " " + s.isStackable() + " " + s.isDamageableItem() + " " + s.isDamaged() + " " + s.getDamageValue() + " " + s.getMaxDamage()
                        + " " + s.get(DataComponents.DAMAGE) + " " + s.has(DataComponents.MAX_DAMAGE) + " " + s.getOrDefault(DataComponents.DAMAGE, 7) + " " + s.getComponentsPatch()
                        + " " + s.getComponentsPatch().isEmpty() + " " + s.get(DataComponents.MAX_STACK_SIZE) + " " + s.get(DataComponents.REPAIR_COST);
            });
        }
        p("component empty stack", () -> (ItemStack.EMPTY.getComponents() == DataComponentMap.EMPTY) + " " + ItemStack.EMPTY.getMaxStackSize() + " " + ItemStack.EMPTY.get(DataComponents.MAX_STACK_SIZE)
                + " " + (ItemStack.EMPTY.getPrototype() == DataComponentMap.EMPTY) + " " + ItemStack.EMPTY.getComponentsPatch() + " " + (new ItemStack(Items.DIAMOND, 0).getComponents() == DataComponentMap.EMPTY)
                + " " + new ItemStack(Items.DIAMOND, 0).getMaxStackSize() + " " + new ItemStack(Items.DIAMOND, 0).getComponentsPatch());
        p("component change", () -> {
            ItemStack s = new ItemStack(Items.DIAMOND);
            StringBuilder b = new StringBuilder();
            b.append(s.set(DataComponents.MAX_STACK_SIZE, 16)).append(' ').append(s.getMaxStackSize()).append(' ').append(s.getComponentsPatch()).append(' ').append(s.getComponents());
            b.append(' ').append(s.set(DataComponents.MAX_STACK_SIZE, 64)).append(' ').append(s.getComponentsPatch().isEmpty());
            b.append(' ').append((Object) s.remove(DataComponents.MAX_STACK_SIZE)).append(' ').append(s.get(DataComponents.MAX_STACK_SIZE)).append(' ').append(s.getMaxStackSize()).append(' ').append(s.getComponentsPatch());
            b.append(' ').append(s.getComponents()).append(' ').append(s.getComponents().size()).append(' ').append(s.getComponents().keySet());
            b.append(' ').append((Object) s.remove(DataComponents.MAX_DAMAGE)).append(' ').append(s.getComponentsPatch());
            b.append(' ').append(s.set(DataComponents.DAMAGE, 3)).append(' ').append(s.isDamageableItem()).append(' ').append(s.getDamageValue()).append(' ').append(s.getComponentsPatch());
            b.append(' ').append(s.set(DataComponents.MAX_STACK_SIZE, 64)).append(' ').append(s.getComponentsPatch());
            b.append(' ').append((Object) s.remove(DataComponents.MAX_STACK_SIZE)).append(' ').append((Object) s.remove(DataComponents.MAX_STACK_SIZE)).append(' ').append(s.getComponentsPatch());
            b.append(' ').append(s.set(DataComponents.MAX_STACK_SIZE, 20)).append(' ').append((Object) s.remove(DataComponents.MAX_STACK_SIZE)).append(' ').append(s.getComponentsPatch());
            b.append(' ').append(s.set(DataComponents.MAX_DAMAGE, 20)).append(' ').append((Object) s.remove(DataComponents.MAX_DAMAGE)).append(' ').append((Object) s.remove(DataComponents.MAX_DAMAGE)).append(' ').append(s.getComponentsPatch());
            b.append(' ').append(s.set(DataComponents.REPAIR_COST, null)).append(' ').append(s.getComponentsPatch()).append(' ').append(s.get(DataComponents.REPAIR_COST));
            return b;
        });
        p("component suppliers", () -> {
            ItemStack s = new ItemStack(Items.DIAMOND);
            Supplier<DataComponentType<Integer>> cost = () -> DataComponents.REPAIR_COST;
            StringBuilder b = new StringBuilder();
            b.append(s.set(cost, 5)).append(' ').append(s.get(cost)).append(' ').append(s.has(cost)).append(' ').append(s.getOrDefault(cost, 9));
            b.append(' ').append(s.update(DataComponents.REPAIR_COST, 0, x -> x + 1)).append(' ').append(s.get(DataComponents.REPAIR_COST));
            b.append(' ').append(s.update(DataComponents.REPAIR_COST, 0, 10, Integer::sum)).append(' ').append(s.get(DataComponents.REPAIR_COST));
            b.append(' ').append((Object) s.remove(cost)).append(' ').append(s.get(cost)).append(' ').append(s.getComponentsPatch());
            return b;
        });
        int[] damages = {-3, 0, 5, 100, 500};
        for (int d : damages) {
            p("component damage " + d, () -> {
                ItemStack s = new ItemStack(DURABLE.get());
                s.setDamageValue(d);
                StringBuilder b = new StringBuilder().append(s.getDamageValue()).append(' ').append(s.get(DataComponents.DAMAGE)).append(' ').append(s.isDamaged()).append(' ').append(s.isStackable());
                s.set(DataComponents.DAMAGE, d * 3);
                b.append(' ').append(s.getDamageValue()).append(' ').append(s.get(DataComponents.DAMAGE)).append(' ').append(s.getComponentsPatch());
                ItemStack c = new ItemStack(CUSTOM.get());
                c.setDamageValue(d);
                return b.append(' ').append(c.get(DataComponents.DAMAGE)).append(' ').append(c.getDamageValue()).append(' ').append(c.isDamaged()).append(' ').append(c.getMaxDamage());
            });
        }
        p("component compare", () -> {
            ItemStack a = new ItemStack(Items.DIAMOND), b = a.copy(), c = new ItemStack(Items.DIAMOND);
            b.set(DataComponents.REPAIR_COST, 3);
            StringBuilder o = new StringBuilder().append(ItemStack.isSameItemSameComponents(a, b)).append(' ').append(ItemStack.matches(a, b)).append(' ').append(ItemStack.hashItemAndComponents(a) == ItemStack.hashItemAndComponents(b));
            c.set(DataComponents.REPAIR_COST, 3);
            o.append(' ').append(ItemStack.isSameItemSameComponents(b, c)).append(' ').append(ItemStack.matches(b, c)).append(' ').append(ItemStack.hashItemAndComponents(b) == ItemStack.hashItemAndComponents(c));
            c.set(DataComponents.REPAIR_COST, 0);
            o.append(' ').append(ItemStack.isSameItemSameComponents(a, c)).append(' ').append(b.copy().getComponentsPatch()).append(' ').append(b.copyWithCount(5).getComponentsPatch()).append(' ').append(a.getComponentsPatch());
            ItemStack d = new ItemStack(Items.DIAMOND);
            d.set(DataComponents.REPAIR_COST, 3);
            d.set(DataComponents.MAX_DAMAGE, 9);
            ItemStack e = new ItemStack(Items.DIAMOND);
            e.set(DataComponents.MAX_DAMAGE, 9);
            e.set(DataComponents.REPAIR_COST, 3);
            return o.append(' ').append(ItemStack.isSameItemSameComponents(d, e)).append(' ').append(d.getComponentsPatch()).append(' ').append(e.getComponentsPatch());
        });
        p("component save", () -> {
            ItemStack a = new ItemStack(Items.DIAMOND, 3);
            a.set(DataComponents.REPAIR_COST, 3);
            ItemStack b = new ItemStack(Items.DIAMOND);
            b.remove(DataComponents.MAX_STACK_SIZE);
            ItemStack c = new ItemStack(DURABLE.get());
            c.setDamageValue(5);
            ItemStack d = new ItemStack(Items.DIAMOND);
            d.set(DataComponents.MAX_STACK_SIZE, 16);
            d.set(DataComponents.MAX_DAMAGE, 7);
            return a.save(r) + " " + b.save(r) + " " + c.save(r) + " " + d.save(r);
        });
        int[] sizes = {0, 99, 100};
        for (int n : sizes) {
            p("component save size " + n, () -> {
                ItemStack s = new ItemStack(Items.DIAMOND);
                s.set(DataComponents.MAX_STACK_SIZE, n);
                return s.save(r);
            });
        }
        p("component save damage", () -> {
            ItemStack s = new ItemStack(Items.DIAMOND);
            s.set(DataComponents.MAX_DAMAGE, 0);
            return s.save(r);
        });
        Object[][] patches = {{"minecraft:repair_cost", 3}, {"!minecraft:max_stack_size", "{}"}, {"minecraft:max_stack_size", 16}, {"minecraft:max_stack_size", 100},
            {"minecraft:damage", 5}, {"minecraft:nope", 1}, {"minecraft:repair_cost", "x"}, {"minecraft:repair_cost", (byte) 2}, {"minecraft:repair_cost", -1},
            {"minecraft:max_damage", 0}, {"minecraft:max_damage", 10, "minecraft:max_stack_size", 1}, {"minecraft:max_damage", 10, "minecraft:damage", 2},
            {"!minecraft:max_damage", "{}"}, {"!minecraft:nope", "{}"}, {"Nope", 1}, {}};
        String[] ids = {"minecraft:diamond", "horizonprobe:durable"};
        for (String id : ids) {
            for (Object[] patch : patches) {
                p("component parse " + id + " " + java.util.Arrays.toString(patch), () -> {
                    CompoundTag t = new CompoundTag();
                    t.putString("id", id);
                    t.putInt("count", 1);
                    CompoundTag c = new CompoundTag();
                    for (int i = 0; i + 1 < patch.length; i += 2) {
                        String k = (String) patch[i];
                        Object v = patch[i + 1];
                        if ("{}".equals(v)) c.put(k, new CompoundTag());
                        else if (v instanceof String text) c.putString(k, text);
                        else if (v instanceof Byte bt) c.putByte(k, bt);
                        else c.putInt(k, (Integer) v);
                    }
                    t.put("components", c);
                    return ItemStack.parse(r, t).map(s -> s + " " + s.getComponentsPatch()).orElse("none");
                });
            }
        }
        p("component parse not a compound", () -> {
            CompoundTag t = new CompoundTag();
            t.putString("id", "minecraft:diamond");
            t.putInt("components", 3);
            return ItemStack.parse(r, t).map(Object::toString).orElse("none");
        });
        p("component holder of stack", () -> new ItemStack(Items.DIAMOND_SWORD).getMaxDamage() + " " + new ItemStack(Items.DIAMOND_SWORD).getMaxStackSize());
    }

    static String sorted(DataComponentMap m) {
        java.util.List<String> all = new java.util.ArrayList<>();
        for (DataComponentType<?> t : m.keySet()) all.add(t + "=>" + m.get(t));
        java.util.Collections.sort(all);
        return all.toString();
    }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
