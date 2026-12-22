package horizonneo.probe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The codecs a mod builds a stack's own codec from, as Mekanism's SerializerHelper does for the items in a machine's
 * slots (an item's id that isn't air, a count of any size, the changed components): ResourceLocation.CODEC,
 * ItemStack.ITEM_NON_AIR_CODEC and DataComponentPatch.CODEC, written and read through the ops a stack is saved with
 * (RegistryOps over NbtOps) and through NbtOps alone, then such a record of them; and the stacks' own codecs, an item's
 * and a fluid's, with ExtraCodecs.optionalEmptyMap, which their optional ones are made with. As GameProbe observes the
 * rest (see there); in a server only (the probe's own items and component types, ComponentProbe's).
 */
final class StackCodecProbe {
    private StackCodecProbe() {}

    /** A stack of any count, as Mekanism's OVERSIZED_ITEM_CODEC is built. */
    static final Codec<ItemStack> OVERSIZED = Codec.lazyInitialized(() -> RecordCodecBuilder.create(i -> i.group(
            ItemStack.ITEM_NON_AIR_CODEC.fieldOf("id").forGetter(ItemStack::getItemHolder),
            ExtraCodecs.POSITIVE_INT.fieldOf("count").orElse(1).forGetter(ItemStack::getCount),
            DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(ItemStack::getComponentsPatch)
    ).apply(i, ItemStack::new)));

    static void run() {
        HolderLookup.Provider r = GameProbe.registries();
        DynamicOps<Tag> ops = r.createSerializationContext(NbtOps.INSTANCE);
        numbers(ops);
        ids(ops, "registry ops");
        ids(NbtOps.INSTANCE, "nbt ops");
        items(ops, "registry ops");
        items(NbtOps.INSTANCE, "nbt ops");
        patches(ops, "registry ops");
        patches(NbtOps.INSTANCE, "nbt ops");
        oversized(ops);
        ranges(ops);
        itemStacks(ops, "registry ops", ItemStack.CODEC, "codec");
        itemStacks(NbtOps.INSTANCE, "nbt ops", ItemStack.CODEC, "codec");
        itemStacks(ops, "registry ops", ItemStack.SINGLE_ITEM_CODEC, "single codec");
        itemStacks(ops, "registry ops", ItemStack.STRICT_CODEC, "strict codec");
        itemStacks(ops, "registry ops", ItemStack.STRICT_SINGLE_ITEM_CODEC, "strict single codec");
        itemStacks(ops, "registry ops", ItemStack.OPTIONAL_CODEC, "optional codec");
        itemStacks(ops, "registry ops", ItemStack.SIMPLE_ITEM_CODEC, "simple codec");
        fluidStacks(ops, "registry ops", FluidStack.CODEC, "codec");
        fluidStacks(NbtOps.INSTANCE, "nbt ops", FluidStack.CODEC, "codec");
        fluidStacks(ops, "registry ops", FluidStack.OPTIONAL_CODEC, "optional codec");
        fluidStacks(ops, "registry ops", FluidStack.fixedAmountCodec(250), "fixed codec");
        optionals(ops, "registry ops");
        optionals(NbtOps.INSTANCE, "nbt ops");
        saves(r);
    }

    static Object shown(DataResult<?> result) {
        return result + " " + result.lifecycle();
    }

    /** The count's codec, and the others of ExtraCodecs' Mekanism builds with. */
    static void numbers(DynamicOps<Tag> ops) {
        int[] values = {0, 1, -1, 5, Integer.MAX_VALUE, Integer.MIN_VALUE};
        for (int v : values) {
            p("positive int parse " + v, () -> shown(ExtraCodecs.POSITIVE_INT.parse(ops, IntTag.valueOf(v))));
            p("positive int encode " + v, () -> shown(ExtraCodecs.POSITIVE_INT.encodeStart(ops, v)));
            p("non-negative int parse " + v, () -> shown(ExtraCodecs.NON_NEGATIVE_INT.parse(ops, IntTag.valueOf(v))));
            p("non-negative int encode " + v, () -> shown(ExtraCodecs.NON_NEGATIVE_INT.encodeStart(ops, v)));
        }
        p("positive int parse string", () -> shown(ExtraCodecs.POSITIVE_INT.parse(ops, StringTag.valueOf("3"))));
        p("positive int parse long", () -> shown(ExtraCodecs.POSITIVE_INT.parse(ops, net.minecraft.nbt.LongTag.valueOf(0L))));
        p("positive int field", () -> shown(ExtraCodecs.POSITIVE_INT.fieldOf("count").orElse(1).codec().parse(ops, compound("count", IntTag.valueOf(0)))));
        p("non-empty string", () -> shown(ExtraCodecs.NON_EMPTY_STRING.parse(ops, StringTag.valueOf(""))) + " " + shown(ExtraCodecs.NON_EMPTY_STRING.encodeStart(ops, ""))
                + " " + shown(ExtraCodecs.NON_EMPTY_STRING.parse(ops, StringTag.valueOf("a"))));
    }

    static void ids(DynamicOps<Tag> ops, String how) {
        String[] ids = {"minecraft:stone", "stone", "horizonprobe:plain", "a:b/c.d-e_f", "Bad Id!", "a:B", "A:b", "", ":", "a:", ":b", "minecraft:air"};
        for (String id : ids) {
            p("location codec " + how + " parse '" + id + "'", () -> shown(ResourceLocation.CODEC.parse(ops, StringTag.valueOf(id))));
        }
        p("location codec " + how + " parse number", () -> shown(ResourceLocation.CODEC.parse(ops, IntTag.valueOf(3))));
        p("location codec " + how + " parse compound", () -> shown(ResourceLocation.CODEC.parse(ops, new CompoundTag())));
        p("location codec " + how + " encode", () -> shown(ResourceLocation.CODEC.encodeStart(ops, ResourceLocation.fromNamespaceAndPath("horizonprobe", "x/y"))));
        p("location codec " + how + " encode prefix", () -> shown(ResourceLocation.CODEC.encode(ResourceLocation.withDefaultNamespace("stone"), ops, IntTag.valueOf(1))));
        p("location codec " + how + " encode empty prefix", () -> shown(ResourceLocation.CODEC.encode(ResourceLocation.withDefaultNamespace("stone"), ops, ops.empty())));
    }

    static Object holder(Holder<Item> h) {
        return h.getRegisteredName() + " " + h.value() + " " + (h == h.value().builtInRegistryHolder());
    }

    static void items(DynamicOps<Tag> ops, String how) {
        Codec<Holder<Item>> codec = ItemStack.ITEM_NON_AIR_CODEC;
        String[] ids = {"minecraft:stone", "stone", "horizonprobe:plain", "minecraft:air", "air", "nope:nope", "minecraft:nope", "Bad Id!", "", "minecraft:diamond"};
        for (String id : ids) {
            p("item codec " + how + " parse '" + id + "'", () -> shown(codec.parse(ops, StringTag.valueOf(id)).map(StackCodecProbe::holder)));
        }
        p("item codec " + how + " parse number", () -> shown(codec.parse(ops, IntTag.valueOf(1)).map(StackCodecProbe::holder)));
        p("item codec " + how + " parse list", () -> shown(codec.parse(ops, new ListTag()).map(StackCodecProbe::holder)));
        p("item codec " + how + " decode", () -> {
            DataResult<com.mojang.datafixers.util.Pair<Holder<Item>, Tag>> d = codec.decode(ops, StringTag.valueOf("minecraft:stone"));
            return d.map(pair -> holder(pair.getFirst()) + " " + pair.getSecond()) + " " + d.lifecycle();
        });
        p("item codec " + how + " encode stone", () -> shown(codec.encodeStart(ops, Items.STONE.builtInRegistryHolder())));
        p("item codec " + how + " encode plain", () -> shown(codec.encodeStart(ops, ComponentProbe.PLAIN.get().builtInRegistryHolder())));
        p("item codec " + how + " encode deferred", () -> shown(codec.encodeStart(ops, ComponentProbe.PLAIN)));
        p("item codec " + how + " encode air", () -> shown(codec.encodeStart(ops, Items.AIR.builtInRegistryHolder())));
        p("item codec " + how + " encode prefix", () -> shown(codec.encode(Items.STONE.builtInRegistryHolder(), ops, IntTag.valueOf(1))));
        p("item codec " + how + " encode compound prefix", () -> shown(codec.encode(Items.STONE.builtInRegistryHolder(), ops, new CompoundTag())));
        p("item codec " + how + " round", () -> {
            Tag written = codec.encodeStart(ops, Items.DIAMOND.builtInRegistryHolder()).getOrThrow();
            Holder<Item> back = codec.parse(ops, written).getOrThrow();
            return written + " " + holder(back) + " " + (back == Items.DIAMOND.builtInRegistryHolder());
        });
        p("item codec " + how + " field", () -> {
            Codec<Holder<Item>> field = codec.fieldOf("id").codec();
            CompoundTag t = new CompoundTag();
            t.putString("id", "minecraft:air");
            return shown(field.encodeStart(ops, Items.STONE.builtInRegistryHolder())) + " " + shown(field.parse(ops, t).map(StackCodecProbe::holder))
                    + " " + shown(field.parse(ops, new CompoundTag()).map(StackCodecProbe::holder));
        });
    }

    static ItemStack stack(Object... changes) {
        ItemStack s = new ItemStack(ComponentProbe.PLAIN.get());
        for (Object o : changes) {
            if (o.equals("energy")) s.set(ComponentProbe.ENERGY.get(), new ComponentProbe.Energy(java.util.List.of(5L, 0L)));
            else if (o.equals("energy bad")) s.set(ComponentProbe.ENERGY.get(), new ComponentProbe.Energy(java.util.List.of(-1L)));
            else if (o.equals("facing")) s.set(ComponentProbe.FACING.get(), net.minecraft.core.Direction.UP);
            else if (o.equals("level")) s.set(ComponentProbe.LEVEL.get(), 4);
            else if (o.equals("level bad")) s.set(ComponentProbe.LEVEL.get(), 40);
            else if (o.equals("counts")) {
                java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
                counts.put("a", 1);
                counts.put("b", 2);
                s.set(ComponentProbe.COUNTS.get(), counts);
            } else if (o.equals("unsaved")) s.set(ComponentProbe.UNSAVED.get(), 9);
            else if (o.equals("no level")) s.remove(ComponentProbe.LEVEL.get());
            else if (o.equals("no max")) s.remove(DataComponents.MAX_STACK_SIZE);
            else if (o.equals("max")) s.set(DataComponents.MAX_STACK_SIZE, 16);
            else if (o.equals("max bad")) s.set(DataComponents.MAX_STACK_SIZE, 100);
            else throw new IllegalArgumentException(String.valueOf(o));
        }
        return s;
    }

    static CompoundTag compound(Object... entries) {
        CompoundTag c = new CompoundTag();
        for (int i = 0; i + 1 < entries.length; i += 2) c.put((String) entries[i], (Tag) entries[i + 1]);
        return c;
    }

    static CompoundTag energy(long... energies) {
        return compound("energy_containers", new LongArrayTag(energies));
    }

    static void patches(DynamicOps<Tag> ops, String how) {
        Codec<DataComponentPatch> codec = DataComponentPatch.CODEC;
        Object[][] writes = {{}, {"energy"}, {"energy", "facing", "level", "counts", "unsaved"}, {"level", "no level"}, {"no max", "level"}, {"max"},
            {"unsaved"}, {"energy bad"}, {"level bad", "energy bad", "max bad"}, {"max bad", "energy bad", "level bad"}, {"energy", "level bad"}, {"level bad", "facing"}};
        for (Object[] write : writes) {
            p("patch codec " + how + " encode " + java.util.Arrays.toString(write), () -> shown(codec.encodeStart(ops, stack(write).getComponentsPatch())));
        }
        p("patch codec " + how + " encode empty", () -> shown(codec.encodeStart(ops, DataComponentPatch.EMPTY)));
        p("patch codec " + how + " encode prefix", () -> shown(codec.encode(stack("level").getComponentsPatch(), ops, compound("z", IntTag.valueOf(9), "horizonprobe:level", IntTag.valueOf(1)))));
        p("patch codec " + how + " encode number prefix", () -> shown(codec.encode(stack("level").getComponentsPatch(), ops, IntTag.valueOf(9))));
        p("patch codec " + how + " encode empty number prefix", () -> shown(codec.encode(DataComponentPatch.EMPTY, ops, IntTag.valueOf(9))));
        Object[][] reads = {
            {},
            {"horizonprobe:energy", energy(3, 4)},
            {"horizonprobe:energy", energy(3, -4, 5)},
            {"horizonprobe:energy", new CompoundTag()},
            {"horizonprobe:energy", IntTag.valueOf(3)},
            {"horizonprobe:facing", StringTag.valueOf("down")},
            {"horizonprobe:facing", StringTag.valueOf("nope")},
            {"horizonprobe:level", IntTag.valueOf(7)},
            {"horizonprobe:level", IntTag.valueOf(11)},
            {"horizonprobe:unsaved", IntTag.valueOf(4)},
            {"!horizonprobe:unsaved", new CompoundTag()},
            {"!horizonprobe:level", new CompoundTag()},
            {"!horizonprobe:level", IntTag.valueOf(1)},
            {"!horizonprobe:level", compound("a", IntTag.valueOf(1))},
            {"horizonprobe:nope", IntTag.valueOf(1)},
            {"!horizonprobe:nope", new CompoundTag()},
            {"Bad Key", IntTag.valueOf(1)},
            {"!", new CompoundTag()},
            {"", IntTag.valueOf(1)},
            {"minecraft:max_stack_size", IntTag.valueOf(5)},
            {"minecraft:max_stack_size", IntTag.valueOf(100)},
            {"!minecraft:max_stack_size", new CompoundTag()},
            {"horizonprobe:level", IntTag.valueOf(5), "!horizonprobe:level", new CompoundTag()},
            {"horizonprobe:level", IntTag.valueOf(50), "minecraft:max_stack_size", IntTag.valueOf(100), "horizonprobe:facing", StringTag.valueOf("up")},
            {"horizonprobe:nope", IntTag.valueOf(1), "horizonprobe:energy", energy(-1), "horizonprobe:level", IntTag.valueOf(2)}};
        for (Object[] read : reads) {
            p("patch codec " + how + " parse " + java.util.Arrays.toString(read), () -> shown(codec.parse(ops, compound(read))));
        }
        p("patch codec " + how + " parse number", () -> shown(codec.parse(ops, IntTag.valueOf(1))));
        p("patch codec " + how + " parse list", () -> shown(codec.parse(ops, new ListTag())));
        p("patch codec " + how + " round", () -> {
            DataComponentPatch patch = stack("energy", "facing", "no max").getComponentsPatch();
            DataComponentPatch back = codec.parse(ops, codec.encodeStart(ops, patch).getOrThrow()).getOrThrow();
            return back + " " + back.equals(patch) + " " + (back.hashCode() == patch.hashCode()) + " " + back.size();
        });
    }

    static void oversized(DynamicOps<Tag> ops) {
        ItemStack[] stacks = {new ItemStack(Items.STONE), new ItemStack(Items.STONE, 64), new ItemStack(Items.DIAMOND, 1000), stack("energy", "no max"),
            new ItemStack(ComponentProbe.STACK16.get(), 200), stack("level bad"), ItemStack.EMPTY};
        stacks[3].setCount(300);
        for (int n = 0; n < stacks.length; n++) {
            ItemStack s = stacks[n];
            p("oversized codec encode " + n, () -> shown(OVERSIZED.encodeStart(ops, s)));
        }
        p("oversized codec save", () -> {
            try {
                return OVERSIZED.encodeStart(ops, stack("level bad")).getOrThrow();
            } catch (IllegalStateException e) {
                return "throws " + e.getMessage();
            }
        });
        Object[][] reads = {
            {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(500)},
            {"id", StringTag.valueOf("horizonprobe:plain"), "count", IntTag.valueOf(3), "components", compound("horizonprobe:energy", energy(7, 8))},
            {"id", StringTag.valueOf("minecraft:stone")},
            {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(0)},
            {"id", StringTag.valueOf("minecraft:stone"), "count", StringTag.valueOf("x")},
            {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(-5)},
            {"id", StringTag.valueOf("minecraft:air"), "count", IntTag.valueOf(1)},
            {"id", StringTag.valueOf("nope:x"), "count", IntTag.valueOf(1)},
            {"count", IntTag.valueOf(2)},
            {"id", IntTag.valueOf(3)},
            {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(2), "components", compound("horizonprobe:level", IntTag.valueOf(40))},
            {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(2), "components", IntTag.valueOf(3)},
            {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(2), "components", compound("horizonprobe:level", IntTag.valueOf(4), "horizonprobe:nope", IntTag.valueOf(1))},
            {"id", StringTag.valueOf("horizonprobe:plain"), "count", IntTag.valueOf(1), "components", compound("!minecraft:max_stack_size", new CompoundTag())},
            {"id", StringTag.valueOf("minecraft:air"), "count", IntTag.valueOf(0), "components", compound("horizonprobe:level", IntTag.valueOf(40))}};
        for (Object[] read : reads) {
            p("oversized codec parse " + java.util.Arrays.toString(read), () -> {
                DataResult<ItemStack> got = OVERSIZED.parse(ops, compound(read));
                java.util.List<String> heard = new java.util.ArrayList<>();
                java.util.Optional<ItemStack> taken = got.resultOrPartial(heard::add);
                return got.map(st -> st + " " + st.getComponentsPatch()) + " " + got.lifecycle() + " " + taken.map(st -> st + " " + st.getComponentsPatch()) + " " + heard;
            });
        }
        p("oversized codec parse number", () -> shown(OVERSIZED.parse(ops, IntTag.valueOf(1)).map(st -> st + " " + st.getComponentsPatch())));
        p("oversized codec round", () -> {
            ItemStack s = stack("energy", "facing");
            s.setCount(5000);
            Tag t = OVERSIZED.encodeStart(ops, s).getOrThrow();
            ItemStack back = OVERSIZED.parse(ops, t).getOrThrow();
            return t + " " + back + " " + back.getComponentsPatch() + " " + ItemStack.isSameItemSameComponents(s, back) + " " + (back.getCount() == s.getCount());
        });
    }

    /** ExtraCodecs.intRange, as a stack's count is read. */
    static void ranges(DynamicOps<Tag> ops) {
        Codec<Integer> codec = ExtraCodecs.intRange(-2, 7);
        for (int v : new int[] {-3, -2, 0, 7, 8, Integer.MAX_VALUE, Integer.MIN_VALUE}) {
            p("int range parse " + v, () -> shown(codec.parse(ops, IntTag.valueOf(v))));
            p("int range encode " + v, () -> shown(codec.encodeStart(ops, v)));
        }
        p("int range parse string", () -> shown(codec.parse(ops, StringTag.valueOf("3"))));
        p("int range parse double", () -> shown(codec.parse(ops, net.minecraft.nbt.DoubleTag.valueOf(7.9))));
        p("int range text", () -> String.valueOf(codec));
    }

    static String shown(ItemStack s) {
        return s + " " + s.getComponentsPatch() + (s == ItemStack.EMPTY ? " EMPTY" : "");
    }

    static String shown(FluidStack s) {
        return s.getAmount() + " " + s.getFluidHolder().getRegisteredName() + " " + s.getComponentsPatch() + (s == FluidStack.EMPTY ? " EMPTY" : "");
    }

    /** What a codec writes of each value, alone and after a prefix, and reads of each tag, with what is left and the errors heard. */
    static <A> void codec(String name, Codec<A> codec, DynamicOps<Tag> ops, java.util.function.Function<A, String> text, java.util.List<A> values, Object[][] reads) {
        for (int n = 0; n < values.size(); n++) {
            A value = values.get(n);
            p(name + " encode " + n + " " + text.apply(value), () -> shown(codec.encodeStart(ops, value)));
            Tag[] prefixes = {ops.empty(), IntTag.valueOf(3), new CompoundTag(), compound("z", IntTag.valueOf(9), "id", StringTag.valueOf("x")), new ListTag()};
            for (Tag prefix : prefixes) {
                p(name + " encode " + n + " prefix " + prefix, () -> {
                    String before = String.valueOf(prefix);
                    DataResult<Tag> written = codec.encode(value, ops, prefix);
                    return shown(written) + " " + String.valueOf(prefix).equals(before) + " " + written.result().map(t -> t == prefix);
                });
            }
        }
        java.util.List<Tag> tags = new java.util.ArrayList<>();
        for (Object[] read : reads) tags.add(compound(read));
        tags.addAll(java.util.List.of(IntTag.valueOf(4), StringTag.valueOf("minecraft:stone"), StringTag.valueOf("minecraft:air"), StringTag.valueOf("nope:x"), new ListTag(), net.minecraft.nbt.EndTag.INSTANCE));
        for (Tag tag : tags) {
            p(name + " decode " + tag, () -> {
                DataResult<com.mojang.datafixers.util.Pair<A, Tag>> got = codec.decode(ops, tag);
                java.util.List<String> heard = new java.util.ArrayList<>();
                java.util.Optional<com.mojang.datafixers.util.Pair<A, Tag>> taken = got.resultOrPartial(heard::add);
                return got.map(read -> text.apply(read.getFirst()) + " rest " + read.getSecond()) + " " + got.lifecycle() + " " + taken.map(read -> text.apply(read.getFirst())) + " " + heard;
            });
        }
    }

    /** Stacks of items, as they may be: none, too many, one that breaks a rule or two, with components good and bad. */
    static java.util.List<ItemStack> itemStacks() {
        ItemStack breaks = new ItemStack(Items.STONE), both = new ItemStack(Items.STONE, 80), one = new ItemStack(Items.STONE, 80);
        breaks.set(DataComponents.MAX_DAMAGE, 10);
        both.set(DataComponents.MAX_DAMAGE, 10);
        one.set(DataComponents.MAX_DAMAGE, 10);
        one.set(DataComponents.MAX_STACK_SIZE, 1);
        ItemStack charged = stack("energy", "facing");
        charged.setCount(3);
        return java.util.List.of(ItemStack.EMPTY, new ItemStack(Items.STONE, 3), new ItemStack(Items.STONE, 64), new ItemStack(Items.STONE, 65), new ItemStack(Items.STONE, 100),
                new ItemStack(Items.DIAMOND, 0), new ItemStack(Items.AIR, 3), new ItemStack(ComponentProbe.STACK16.get(), 17), charged, stack("no level", "no max"), stack("energy bad"), breaks, both, one);
    }

    static void itemStacks(DynamicOps<Tag> ops, String how, Codec<ItemStack> codec, String name) {
        codec("item " + name + " " + how, codec, ops, StackCodecProbe::shown, itemStacks(), ITEM_READS);
    }

    private static final Object[][] ITEM_READS = {
        {},
        {"id", StringTag.valueOf("minecraft:stone")},
        {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(3)},
        {"id", StringTag.valueOf("minecraft:stone"), "count", net.minecraft.nbt.ByteTag.valueOf((byte) 3)},
        {"id", StringTag.valueOf("minecraft:stone"), "count", net.minecraft.nbt.DoubleTag.valueOf(3.7)},
        {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(0)},
        {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(-1)},
        {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(65)},
        {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(99)},
        {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(100)},
        {"id", StringTag.valueOf("minecraft:stone"), "count", StringTag.valueOf("x")},
        {"id", StringTag.valueOf("minecraft:air"), "count", IntTag.valueOf(1)},
        {"id", StringTag.valueOf("nope:x"), "count", IntTag.valueOf(1)},
        {"id", IntTag.valueOf(3), "count", StringTag.valueOf("x")},
        {"count", IntTag.valueOf(1)},
        {"other", IntTag.valueOf(3)},
        {"id", StringTag.valueOf("horizonprobe:plain"), "count", IntTag.valueOf(3), "components", compound("horizonprobe:energy", energy(7, 8))},
        {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(1), "components", compound("minecraft:max_damage", IntTag.valueOf(10))},
        {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(80), "components", compound("minecraft:max_damage", IntTag.valueOf(10))},
        {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(1), "components", compound("minecraft:max_stack_size", IntTag.valueOf(200))},
        {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(1), "components", compound("nope:x", IntTag.valueOf(1))},
        {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(1), "components", IntTag.valueOf(3)},
        {"id", StringTag.valueOf("minecraft:stone"), "count", IntTag.valueOf(1), "components", new CompoundTag()},
        {"id", StringTag.valueOf("horizonprobe:stack16"), "count", IntTag.valueOf(17)}};

    static java.util.List<FluidStack> fluidStacks() {
        FluidStack part = new FluidStack(Fluids.WATER, 5), bad = new FluidStack(Fluids.WATER, 5);
        part.set(ComponentProbe.LEVEL.get(), 4);
        bad.set(ComponentProbe.LEVEL.get(), 40);
        return java.util.List.of(FluidStack.EMPTY, new FluidStack(Fluids.WATER, 3), new FluidStack(Fluids.LAVA, 5000), part, new FluidStack(Fluids.WATER, 0), new FluidStack(Fluids.EMPTY, 3),
                new FluidStack(Fluids.FLOWING_WATER, 9), new FluidStack(Fluids.LAVA, -4), new FluidStack(Fluids.WATER, Integer.MAX_VALUE), bad,
                new FluidStack(Fluids.LAVA.builtInRegistryHolder(), 7, part.getComponentsPatch()));
    }

    static void fluidStacks(DynamicOps<Tag> ops, String how, Codec<FluidStack> codec, String name) {
        codec("fluid " + name + " " + how, codec, ops, StackCodecProbe::shown, fluidStacks(), FLUID_READS);
    }

    private static final Object[][] FLUID_READS = {
        {},
        {"id", StringTag.valueOf("minecraft:water")},
        {"id", StringTag.valueOf("minecraft:water"), "amount", IntTag.valueOf(3)},
        {"id", StringTag.valueOf("minecraft:water"), "amount", net.minecraft.nbt.LongTag.valueOf(3L)},
        {"id", StringTag.valueOf("minecraft:water"), "amount", IntTag.valueOf(0)},
        {"id", StringTag.valueOf("minecraft:water"), "amount", IntTag.valueOf(-1)},
        {"id", StringTag.valueOf("minecraft:water"), "amount", IntTag.valueOf(Integer.MAX_VALUE)},
        {"id", StringTag.valueOf("minecraft:water"), "amount", StringTag.valueOf("x")},
        {"id", StringTag.valueOf("minecraft:empty"), "amount", IntTag.valueOf(1)},
        {"id", StringTag.valueOf("nope:x"), "amount", IntTag.valueOf(1)},
        {"id", StringTag.valueOf("Bad Id!"), "amount", IntTag.valueOf(1)},
        {"id", IntTag.valueOf(3), "amount", StringTag.valueOf("x")},
        {"id", StringTag.valueOf("minecraft:flowing_water"), "amount", IntTag.valueOf(1)},
        {"amount", IntTag.valueOf(1)},
        {"other", IntTag.valueOf(3)},
        {"id", StringTag.valueOf("minecraft:water"), "amount", IntTag.valueOf(1), "components", compound("horizonprobe:level", IntTag.valueOf(4))},
        {"id", StringTag.valueOf("minecraft:water"), "amount", IntTag.valueOf(1), "components", compound("horizonprobe:level", IntTag.valueOf(40))},
        {"id", StringTag.valueOf("minecraft:water"), "amount", IntTag.valueOf(1), "components", compound("!horizonprobe:level", new CompoundTag())},
        {"id", StringTag.valueOf("minecraft:water"), "amount", IntTag.valueOf(1), "components", IntTag.valueOf(3)}};

    /** ExtraCodecs.optionalEmptyMap over a number's codec and over a map's, and the one a fluid's id alone is read with. */
    static void optionals(DynamicOps<Tag> ops, String how) {
        Object[][] reads = {{}, {"a", IntTag.valueOf(1)}, {"a", StringTag.valueOf("x")}, {"b", IntTag.valueOf(1)}, {"a", IntTag.valueOf(1), "b", IntTag.valueOf(2)}};
        java.util.List<java.util.Optional<Integer>> values = java.util.List.of(java.util.Optional.empty(), java.util.Optional.of(3));
        codec("optional empty map, a number, " + how, ExtraCodecs.optionalEmptyMap(Codec.INT), ops, String::valueOf, values, reads);
        codec("optional empty map, a field, " + how, ExtraCodecs.optionalEmptyMap(Codec.INT.fieldOf("a").codec()), ops, String::valueOf, values, reads);
        codec("fluid not empty " + how, FluidStack.FLUID_NON_EMPTY_CODEC, ops, h -> h.getRegisteredName() + (h == h.value().builtInRegistryHolder()),
                java.util.List.of(Fluids.WATER.builtInRegistryHolder(), Fluids.EMPTY.builtInRegistryHolder(), Fluids.FLOWING_LAVA.builtInRegistryHolder()), new Object[][] {{}});
        for (String id : new String[] {"minecraft:water", "water", "minecraft:empty", "nope:x", "Bad!"}) {
            p("fluid not empty " + how + " parse " + id, () -> shown(FluidStack.FLUID_NON_EMPTY_CODEC.parse(ops, StringTag.valueOf(id)).map(Holder::getRegisteredName)));
        }
    }

    /** What a stack saves itself as, and is read back from. */
    static void saves(HolderLookup.Provider r) {
        java.util.List<ItemStack> items = itemStacks();
        for (int n = 0; n < items.size(); n++) {
            ItemStack s = items.get(n);
            p("item save " + n, () -> s.save(r));
            p("item save optional " + n, () -> s.saveOptional(r));
            p("item save after " + n, () -> {
                CompoundTag prefix = compound("z", IntTag.valueOf(9), "id", StringTag.valueOf("x"));
                Tag t = s.save(r, prefix);
                return t + " " + prefix + " " + (t == prefix);
            });
        }
        java.util.List<FluidStack> fluids = fluidStacks();
        for (int n = 0; n < fluids.size(); n++) {
            FluidStack s = fluids.get(n);
            p("fluid save " + n, () -> s.save(r));
            p("fluid save optional " + n, () -> s.saveOptional(r));
            p("fluid save after " + n, () -> {
                CompoundTag prefix = compound("z", IntTag.valueOf(9), "id", StringTag.valueOf("x"));
                Tag t = s.save(r, prefix);
                return t + " " + prefix + " " + (t == prefix);
            });
        }
        for (Object[] read : ITEM_READS) {
            CompoundTag tag = compound(read);
            p("item parse " + tag, () -> ItemStack.parse(r, tag).map(StackCodecProbe::shown) + " " + shown(ItemStack.parseOptional(r, tag)));
        }
        for (Object[] read : FLUID_READS) {
            CompoundTag tag = compound(read);
            p("fluid parse " + tag, () -> FluidStack.parse(r, tag).map(StackCodecProbe::shown) + " " + shown(FluidStack.parseOptional(r, tag)));
        }
        p("item parse not a compound", () -> ItemStack.parse(r, IntTag.valueOf(3)) + " " + ItemStack.parse(r, new ListTag()));
        p("fluid parse not a compound", () -> FluidStack.parse(r, IntTag.valueOf(3)) + " " + FluidStack.parse(r, new ListTag()));
    }

    static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
