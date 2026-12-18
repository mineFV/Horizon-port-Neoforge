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

/**
 * The codecs a mod builds a stack's own codec from, as Mekanism's SerializerHelper does for the items in a machine's
 * slots (an item's id that isn't air, a count of any size, the changed components): ResourceLocation.CODEC,
 * ItemStack.ITEM_NON_AIR_CODEC and DataComponentPatch.CODEC, written and read through the ops a stack is saved with
 * (RegistryOps over NbtOps) and through NbtOps alone, then such a record of them. As GameProbe observes the rest (see
 * there); in a server only (the probe's own items and component types, ComponentProbe's).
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

    static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
