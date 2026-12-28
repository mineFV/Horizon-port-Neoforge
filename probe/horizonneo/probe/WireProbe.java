package horizonneo.probe;

import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * What the network's codecs write in one game and read in another. The game's buffers hold bytes, which are copied; the stand-ins' hold values, which go as a text (io.netty.buffer.HorizonWire): both are
 * read back as what was sent. In a server only, for what is looked up in its registries.
 */
final class WireProbe {
    private WireProbe() {}

    private static RegistryFriendlyByteBuf buffer(HolderLookup.Provider registries) {
        return new RegistryFriendlyByteBuf(Unpooled.buffer(), (RegistryAccess) registries);
    }

    /** The buffer as another game has it. */
    private static RegistryFriendlyByteBuf through(RegistryFriendlyByteBuf written, HolderLookup.Provider registries) throws ReflectiveOperationException {
        Class<?> wire;
        try {
            wire = Class.forName("io.netty.buffer.HorizonWire");
        } catch (ClassNotFoundException e) {
            Object bytes = Unpooled.class.getMethod("copiedBuffer", io.netty.buffer.ByteBuf.class).invoke(null, written);
            return new RegistryFriendlyByteBuf((io.netty.buffer.ByteBuf) bytes, (RegistryAccess) registries);
        }
        java.lang.reflect.Field values = FriendlyByteBuf.class.getField("horizonValues");
        Object text = wire.getMethod("write", values.getType()).invoke(null, values.get(written));
        RegistryFriendlyByteBuf there = buffer(registries);
        values.set(there, wire.getMethod("read", String.class).invoke(null, text));
        return there;
    }

    /** A compound: the game's buffers write its bytes, the stand-ins' hold it as it is (no codec of its is modelled). */
    private static void put(RegistryFriendlyByteBuf buffer, Object tag) {
        try {
            try {
                FriendlyByteBuf.class.getMethod("writeNbt", net.minecraft.nbt.Tag.class).invoke(buffer, tag);
            } catch (NoSuchMethodException e) {
                Object values = FriendlyByteBuf.class.getField("horizonValues").get(buffer);
                values.getClass().getMethod("add", Object.class).invoke(values, tag);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static Object taken(RegistryFriendlyByteBuf buffer) {
        try {
            try {
                return FriendlyByteBuf.class.getMethod("readNbt").invoke(buffer);
            } catch (NoSuchMethodException e) {
                Object values = FriendlyByteBuf.class.getField("horizonValues").get(buffer);
                return values.getClass().getMethod("take").invoke(values);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @SafeVarargs
    private static <T> void p(String key, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, Function<T, Object> shown, T... values) {
        GameProbe.p("through another game: " + key, () -> {
            HolderLookup.Provider registries = GameProbe.registries();
            RegistryFriendlyByteBuf written = buffer(registries);
            for (T value : values) codec.encode(written, value);
            StringBuilder b = new StringBuilder();
            try {
                RegistryFriendlyByteBuf there = through(written, registries);
                for (T value : values) b.append(shown.apply(codec.decode(there))).append("; ");
            } catch (ReflectiveOperationException e) {
                return e.toString();
            }
            return b.toString();
        });
    }

    static void run() {
        p("whole numbers", ByteBufCodecs.VAR_INT, n -> n, 0, -1, 1, 127, 128, 0xFFFF, 0x10000, Integer.MAX_VALUE, Integer.MIN_VALUE);
        p("long ones", ByteBufCodecs.VAR_LONG, n -> n, 0L, -1L, 1L << 40, Long.MAX_VALUE, Long.MIN_VALUE);
        p("bytes", ByteBufCodecs.BYTE, n -> n, (byte) 0, (byte) -1, Byte.MAX_VALUE, Byte.MIN_VALUE);
        p("real numbers", ByteBufCodecs.FLOAT, Float::floatToRawIntBits, 0F, -0F, 1.5F, Float.NaN, Float.NEGATIVE_INFINITY, Float.MIN_VALUE);
        p("longer ones", ByteBufCodecs.DOUBLE, Double::doubleToRawLongBits, 0D, -0D, 0.1, Double.NaN, Double.MAX_VALUE);
        p("yes and no", ByteBufCodecs.BOOL, b -> b, true, false, true);
        p("texts", ByteBufCodecs.STRING_UTF8, s -> s.length() + s, "", "a", "a\u00e9\u4e2d", "\ud83d\ude00", "two\nlines", "x".repeat(300));
        p("bytes in a row", ByteBufCodecs.BYTE_ARRAY, java.util.Arrays::toString, new byte[0], new byte[] {1, -1, 0, 127, -128});
        p("who", UUIDUtil.STREAM_CODEC, id -> id, new UUID(1, -2), new UUID(Long.MIN_VALUE, Long.MAX_VALUE));
        p("places", BlockPos.STREAM_CODEC, pos -> pos, BlockPos.ZERO, new BlockPos(-30_000_000, -64, 29_999_999));
        p("places of a level", GlobalPos.STREAM_CODEC, at -> at.dimension().location() + " " + at.pos(), GlobalPos.of(Level.NETHER, new BlockPos(1, 2, 3)));
        p("sides", Direction.STREAM_CODEC, side -> side, Direction.values());
        p("names", ResourceLocation.STREAM_CODEC, id -> id, ResourceLocation.withDefaultNamespace("stone"), ResourceLocation.fromNamespaceAndPath("mod", "a/b"));
        p("maybe", ByteBufCodecs.optional(ByteBufCodecs.VAR_INT), one -> one, Optional.empty(), Optional.of(5));
        p("lists", ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), all -> all, List.of(), List.of("a", "b", "a"));
        p("texts shown", ComponentSerialization.STREAM_CODEC, text -> Component.Serializer.toJson(text, GameProbe.registries()), Component.empty(), Component.literal("plain"),
                Component.translatable("a.key", 1, "two").withStyle(net.minecraft.ChatFormatting.RED), Component.literal("a").append(Component.literal("b").withStyle(s -> s.withBold(true))));
        CompoundTag tag = new CompoundTag();
        tag.putInt("n", -7);
        tag.putString("s", "\u00e9");
        tag.put("bytes", new ByteArrayTag(new byte[] {1, 2}));
        tag.put("longs", new LongArrayTag(new long[] {-1, 1L << 50}));
        ListTag list = new ListTag();
        list.add(StringTag.valueOf("x"));
        list.add(StringTag.valueOf(""));
        tag.put("list", list);
        p("data", StreamCodec.<RegistryFriendlyByteBuf, Object>of(WireProbe::put, WireProbe::taken), t -> t, new CompoundTag(), tag);
        ItemStack named = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace("diamond_pickaxe")));
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Mine"));
        named.setDamageValue(12);
        Function<ItemStack, Object> saved = stack -> stack.saveOptional(GameProbe.registries());
        p("stacks", ItemStack.STREAM_CODEC, saved, new ItemStack(Items.STONE, 64), named);
        p("stacks or none", ItemStack.OPTIONAL_STREAM_CODEC, saved, ItemStack.EMPTY, new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace("dirt")), 3), ItemStack.EMPTY);
        p("fluids", FluidStack.OPTIONAL_STREAM_CODEC, stack -> stack.saveOptional(GameProbe.registries()), FluidStack.EMPTY, new FluidStack(Fluids.LAVA, 1_500));
        p("what changed of a stack", DataComponentPatch.STREAM_CODEC, patch -> patch.size() + " " + patch.get(DataComponents.DAMAGE), DataComponentPatch.EMPTY, named.getComponentsPatch());
        p("things of a registry", ByteBufCodecs.registry(Registries.ITEM), item -> item, Items.STONE, Items.AIR);
        p("holders of one", ByteBufCodecs.holderRegistry(Registries.ITEM), holder -> holder.unwrapKey().orElseThrow().location(), Items.STONE.builtInRegistryHolder());
        java.util.function.IntFunction<java.util.TreeMap<String, Integer>> sorted = n -> new java.util.TreeMap<>();
        StreamCodec<io.netty.buffer.ByteBuf, java.util.TreeMap<String, Integer>> map = ByteBufCodecs.map(sorted, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT);
        p("a map", map, all -> all, new java.util.TreeMap<>(Map.of("a", 1, "b", 2)));
    }
}
