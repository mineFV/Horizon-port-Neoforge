package horizonneo.probe;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.ListBuilder;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapDecoder;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/**
 * Codecs run, as GameProbe observes the rest (see there): NbtOps' own answers (what a codec writes NBT with and reads
 * it from), and DataFixerUpper's codecs encoding and decoding through it, their results, errors, partial values and
 * lifecycles. No server needed.
 */
final class CodecRunProbe {
    private CodecRunProbe() {}

    static final NbtOps OPS = NbtOps.INSTANCE;

    record Energy(List<Long> containers) {}

    record Two(long a, String b) {}

    record Opt(Optional<Long> a, int b) {}

    record Three(int a, String b, boolean c) {}

    record Four(int a, int b, int c, int d) {}

    record Five(int a, int b, int c, int d, int e) {}

    record Six(int a, int b, int c, int d, int e, int f) {}

    record Named(String kind, int n) {}

    record Seven(int a, int b, int c, int d, int e, int f, int g) {}

    record Eight(int a, int b, int c, int d, int e, int f, int g, int h) {}

    record Nine(int a, int b, int c, int d, int e, int f, int g, int h, int i) {}

    record Thirteen(int a, int b, int c, int d, int e, int f, int g, int h, int i, int j, int k, int l, int m) {}

    record Ten(int a, int b, int c, int d, int e, int f, int g, int h, int i, int j) {}

    record Eleven(int a, int b, int c, int d, int e, int f, int g, int h, int i, int j, int k) {}

    record Twelve(int a, int b, int c, int d, int e, int f, int g, int h, int i, int j, int k, int l) {}

    record Fourteen(int a, int b, int c, int d, int e, int f, int g, int h, int i, int j, int k, int l, int m, int n) {}

    record Fifteen(int a, int b, int c, int d, int e, int f, int g, int h, int i, int j, int k, int l, int m, int n, int o) {}

    record Sixteen(int a, int b, int c, int d, int e, int f, int g, int h, int i, int j, int k, int l, int m, int n, int o, int p) {}

    static void run() {
        ops();
        builders();
        primitives();
        lists();
        fields();
        records();
        dependent();
        derived();
        maps();
        names();
    }

    // What NbtOps answers.

    static void ops() {
        p("ops empty", () -> OPS.empty() + " " + kind(OPS.empty()) + " " + OPS.empty().getId() + " " + (OPS.empty() == OPS.empty()) + " " + OPS.empty().getAsString()
                + " " + OPS.empty().copy() + " " + (OPS.empty().copy() == OPS.empty()));
        p("ops empty map and list", () -> OPS.emptyMap() + " " + kind(OPS.emptyMap()) + " " + OPS.emptyList() + " " + kind(OPS.emptyList()));
        p("ops create", () -> shown(OPS.createByte((byte) 3)) + " " + shown(OPS.createShort((short) 4)) + " " + shown(OPS.createInt(5)) + " " + shown(OPS.createLong(6))
                + " " + shown(OPS.createFloat(1.5f)) + " " + shown(OPS.createDouble(2.25)) + " " + shown(OPS.createBoolean(true)) + " " + shown(OPS.createBoolean(false))
                + " " + shown(OPS.createString("a\"b'c")) + " " + shown(OPS.createString("")));
        p("ops create numeric", () -> shown(OPS.createNumeric(5)) + " " + shown(OPS.createNumeric(5L)) + " " + shown(OPS.createNumeric(2.5f)) + " " + shown(OPS.createNumeric((byte) 7))
                + " " + shown(OPS.createNumeric(new java.math.BigDecimal("1.25"))));
        Tag[] all = all();
        for (int i = 0; i < all.length; i++) {
            Tag t = all[i];
            p("ops number " + i, () -> {
                DataResult<Number> n = OPS.getNumberValue(t);
                return r(n) + " " + n.result().map(v -> v.getClass().getSimpleName()).orElse("-") + " " + OPS.getNumberValue(t, 9);
            });
            p("ops boolean " + i, () -> r(OPS.getBooleanValue(t)));
            p("ops string " + i, () -> r(OPS.getStringValue(t)));
            p("ops map " + i, () -> r(OPS.getMap(t)) + " | " + r(OPS.getMapValues(t).map(s -> s.map(Pair::toString).toList())) + " | " + r(OPS.getMapEntries(t).map(c -> {
                List<String> seen = new ArrayList<>();
                c.accept((k, v) -> seen.add(k + "=" + v + " " + kind(k)));
                return seen;
            })));
            p("ops stream " + i, () -> r(OPS.getStream(t).map(s -> s.map(x -> x + " " + kind(x)).toList())) + " | " + r(OPS.getList(t).map(c -> {
                List<String> seen = new ArrayList<>();
                c.accept(x -> seen.add(x + " " + kind(x)));
                return seen;
            })));
            p("ops arrays " + i, () -> r(OPS.getByteBuffer(t).map(CodecRunProbe::bytes)) + " | " + r(OPS.getIntStream(t).map(s -> s.boxed().toList()))
                    + " | " + r(OPS.getLongStream(t).map(s -> s.boxed().toList())));
            p("ops merge primitive " + i, () -> r(OPS.mergeToPrimitive(t, IntTag.valueOf(1))) + " | " + r(OPS.mergeToPrimitive(OPS.empty(), t)));
            p("ops merge list " + i, () -> {
                String before = String.valueOf(t);
                DataResult<Tag> a = OPS.mergeToList(t, IntTag.valueOf(1)), b = OPS.mergeToList(t, StringTag.valueOf("s")), c = OPS.mergeToList(t, LongTag.valueOf(2));
                DataResult<Tag> d = OPS.mergeToList(t, ByteTag.valueOf((byte) 3)), e = OPS.mergeToList(t, compound("k", IntTag.valueOf(4)));
                return rk(a) + " | " + rk(b) + " | " + rk(c) + " | " + rk(d) + " | " + rk(e) + " | " + before.equals(String.valueOf(t)) + " " + a.result().map(x -> x == t).orElse(null);
            });
            p("ops merge list many " + i, () -> rk(OPS.mergeToList(t, List.of(IntTag.valueOf(1), IntTag.valueOf(2)))) + " | " + rk(OPS.mergeToList(t, List.of()))
                    + " | " + rk(OPS.mergeToList(t, List.of(IntTag.valueOf(1), StringTag.valueOf("s")))) + " | " + rk(OPS.mergeToList(t, List.of(compound("", IntTag.valueOf(5))))));
            p("ops merge map " + i, () -> {
                String before = String.valueOf(t);
                DataResult<Tag> a = OPS.mergeToMap(t, StringTag.valueOf("k"), IntTag.valueOf(1)), b = OPS.mergeToMap(t, IntTag.valueOf(5), IntTag.valueOf(1));
                DataResult<Tag> c = OPS.mergeToMap(t, StringTag.valueOf("a"), StringTag.valueOf("over"));
                return rk(a) + " | " + rk(b) + " | " + rk(c) + " | " + before.equals(String.valueOf(t)) + " " + a.result().map(x -> x == t).orElse(null);
            });
            p("ops merge map many " + i, () -> {
                Map<Tag, Tag> m = new LinkedHashMap<>();
                m.put(StringTag.valueOf("b"), IntTag.valueOf(2));
                m.put(StringTag.valueOf("c"), IntTag.valueOf(3));
                Map<Tag, Tag> bad = new LinkedHashMap<>();
                bad.put(StringTag.valueOf("b"), IntTag.valueOf(2));
                bad.put(IntTag.valueOf(7), IntTag.valueOf(3));
                bad.put(LongTag.valueOf(8), IntTag.valueOf(4));
                return rk(OPS.mergeToMap(t, m)) + " | " + rk(OPS.mergeToMap(t, bad)) + " | " + rk(OPS.mergeToMap(t, Map.of())) + " | " + rk(OPS.mergeToMap(t, MapLike.forMap(m, OPS)));
            });
            p("ops remove " + i, () -> {
                String before = String.valueOf(t);
                Tag a = OPS.remove(t, "a"), b = OPS.remove(t, "zz");
                return a + " " + kind(a) + " " + (a == t) + " " + (b == t) + " " + before.equals(String.valueOf(t));
            });
            p("ops get " + i, () -> r(OPS.get(t, "a")) + " | " + r(OPS.get(t, "zz")) + " | " + r(OPS.getGeneric(t, StringTag.valueOf("a"))) + " | " + r(OPS.getGeneric(t, IntTag.valueOf(1))));
            p("ops set " + i, () -> {
                String before = String.valueOf(t);
                Tag a = OPS.set(t, "c", IntTag.valueOf(3)), b = OPS.update(t, "a", x -> StringTag.valueOf("u" + x)), c = OPS.update(t, "zz", x -> StringTag.valueOf("u"));
                return a + " " + kind(a) + " " + (a == t) + " | " + b + " " + (b == t) + " | " + c + " " + (c == t) + " | " + before.equals(String.valueOf(t));
            });
        }
        p("ops get map", () -> {
            CompoundTag c = compound("a", IntTag.valueOf(1));
            c.putString("b", "x");
            MapLike<Tag> m = OPS.getMap(c).getOrThrow();
            return m + " " + m.get("a") + " " + m.get("zz") + " " + m.get(StringTag.valueOf("b")) + " " + m.get(IntTag.valueOf(1)) + " " + m.entries().map(Pair::toString).toList();
        });
        p("ops get map later", () -> {
            CompoundTag c = compound("a", IntTag.valueOf(1));
            MapLike<Tag> m = OPS.getMap(c).getOrThrow();
            c.putInt("b", 2);
            return m + " " + m.get("b");
        });
        p("ops get map key", () -> OPS.getMap(compound("5", IntTag.valueOf(1))).getOrThrow().get(IntTag.valueOf(5)) + " " + OPS.getMap(compound("1b", IntTag.valueOf(1))).getOrThrow().get(ByteTag.valueOf((byte) 1)));
        p("ops create map", () -> {
            Tag a = OPS.createMap(Stream.of(Pair.of(StringTag.valueOf("a"), IntTag.valueOf(1)), Pair.of(StringTag.valueOf("b"), StringTag.valueOf("x"))));
            Map<Tag, Tag> m = new LinkedHashMap<>();
            m.put(StringTag.valueOf("k"), LongTag.valueOf(5));
            Tag b = OPS.createMap(m);
            Tag c = OPS.createMap(Stream.of());
            Tag d = OPS.createMap(Stream.of(Pair.of(StringTag.valueOf("a"), IntTag.valueOf(1)), Pair.of(StringTag.valueOf("a"), IntTag.valueOf(2))));
            return a + " " + kind(a) + " | " + b + " | " + c + " " + kind(c) + " | " + d;
        });
        p("ops create map other key", () -> OPS.createMap(Stream.of(Pair.of(IntTag.valueOf(5), IntTag.valueOf(1)))));
        p("ops create map list key", () -> OPS.createMap(Stream.of(Pair.of(new ListTag(), IntTag.valueOf(1)))));
        Object[][] lists = {
            {}, {b(1), b(2)}, {i(1), i(2)}, {l(1), l(2)}, {s(1)}, {str("a"), str("b")}, {i(1), l(2)}, {l(1), i(2)}, {b(1), i(2)}, {i(1), b(2)}, {b(1), l(2)},
            {i(1), str("a")}, {str("a"), i(1)}, {compound("a", i(1)), compound("b", i(2))}, {compound("", i(1))}, {compound("", i(1)), compound("", i(2))},
            {compound("a", i(1)), i(2)}, {i(1), compound("a", i(2))}, {i(1), compound("", i(2))}, {compound("", i(1)), str("x")}, {list(i(1)), list(str("a"))},
            {FloatTag.valueOf(1.5f), DoubleTag.valueOf(2.5)}, {new IntArrayTag(new int[] {1}), new LongArrayTag(new long[] {2})}, {i(1), i(2), str("z"), i(3)},
            {b(1), b(2), i(3)}, {l(1), str("q")}, {s(1), s(2)}, {compound("", i(1), "x", i(2))}, {str("a"), compound("", str("b"))}, {OPS.empty()}, {i(1), OPS.empty()}
        };
        for (int i = 0; i < lists.length; i++) {
            Object[] each = lists[i];
            p("ops create list " + i, () -> {
                Tag[] tags = new Tag[each.length];
                for (int j = 0; j < each.length; j++) tags[j] = (Tag) each[j];
                Tag made = OPS.createList(Stream.of(tags));
                DataResult<List<String>> back = OPS.getList(made).map(c -> {
                    List<String> seen = new ArrayList<>();
                    c.accept(x -> seen.add(x + " " + kind(x)));
                    return seen;
                });
                return made + " " + kind(made) + " | " + r(back) + " | " + rk(OPS.mergeToList(new ListTag(), List.of(tags)));
            });
        }
        Tag[] prefixes = {new ByteArrayTag(new byte[0]), new IntArrayTag(new int[0]), new LongArrayTag(new long[0]), list(compound("", i(1))), list(list(i(1)))};
        for (int i = 0; i < prefixes.length; i++) {
            Tag t = prefixes[i];
            p("ops merge list prefix " + i, () -> rk(OPS.mergeToList(t, i(1))) + " | " + rk(OPS.mergeToList(t, str("s"))) + " | " + rk(OPS.mergeToList(t, compound("", i(2))))
                    + " | " + rk(OPS.mergeToList(t, b(3))) + " | " + rk(OPS.mergeToList(t, List.<Tag>of())) + " | " + rk(OPS.mergeToList(t, (Tag) list(i(4)))));
        }
        p("ops create arrays", () -> {
            Tag a = OPS.createByteList(ByteBuffer.wrap(new byte[] {1, 2, 3})), b = OPS.createIntList(IntStream.of(4, 5)), c = OPS.createLongList(LongStream.of(6, 7));
            Tag d = OPS.createByteList(ByteBuffer.wrap(new byte[0])), e = OPS.createIntList(IntStream.empty()), f = OPS.createLongList(LongStream.empty());
            ByteBuffer moved = ByteBuffer.wrap(new byte[] {8, 9, 10});
            moved.get();
            Tag g = OPS.createByteList(moved);
            return a + " " + kind(a) + " " + b + " " + kind(b) + " " + c + " " + kind(c) + " " + d + " " + e + " " + f + " " + g + " " + moved.position();
        });
        for (int n : new int[] {6, 11, 12, 13, 24, 25}) {
            p("ops copies order " + n, () -> {
                CompoundTag c = new CompoundTag();
                for (int k = 0; k < n; k++) c.putInt("key" + (k * 7919 % 1000), k);
                String merged = String.join(",", ((CompoundTag) OPS.mergeToMap(c, str("zz"), i(1)).getOrThrow()).getAllKeys());
                String removed = String.join(",", ((CompoundTag) OPS.remove(c, "key0")).getAllKeys());
                String built = String.join(",", ((CompoundTag) OPS.mapBuilder().add("zz", i(1)).build(c).getOrThrow()).getAllKeys());
                String many = String.join(",", ((CompoundTag) OPS.mergeToMap(c, Map.of(str("zz"), i(1))).getOrThrow()).getAllKeys());
                return merged + " | " + removed + " | " + built + " | " + many;
            });
        }
        p("ops misc", () -> OPS.compressMaps() + " " + OPS + " " + OPS.equals(NbtOps.INSTANCE) + " " + com.mojang.datafixers.util.Unit.INSTANCE + " " + Codec.EMPTY
                + " " + r(Codec.EMPTY.codec().parse(OPS, new CompoundTag())));
    }

    // Record and list builders.

    static void builders() {
        p("map builder", () -> {
            RecordBuilder<Tag> b = OPS.mapBuilder();
            DataResult<Tag> r = b.add("a", IntTag.valueOf(1)).add("b", OPS.createString("x")).build(OPS.empty());
            return rk(r) + " " + (b.ops() == OPS);
        });
        p("map builder prefix", () -> {
            CompoundTag prefix = compound("z", i(9));
            prefix.putInt("a", 5);
            DataResult<Tag> r = OPS.mapBuilder().add("a", i(1)).build(prefix);
            return rk(r) + " " + prefix + " " + r.result().map(x -> x == prefix).orElse(null);
        });
        p("map builder prefixes", () -> rk(OPS.mapBuilder().add("a", i(1)).build(list(i(1)))) + " | " + rk(OPS.mapBuilder().add("a", i(1)).build((Tag) null))
                + " | " + rk(OPS.mapBuilder().build(OPS.empty())) + " | " + rk(OPS.mapBuilder().add("a", i(1)).build(i(3))) + " | " + rk(OPS.mapBuilder().add("a", i(1)).build(DataResult.success(compound("q", i(2)))))
                + " | " + rk(OPS.mapBuilder().add("a", i(1)).build(DataResult.error(() -> "no prefix"))));
        p("map builder errors", () -> {
            DataResult<Tag> one = OPS.mapBuilder().add("a", DataResult.error(() -> "bad a")).add("b", i(2)).build(OPS.empty());
            DataResult<Tag> two = OPS.mapBuilder().add("a", DataResult.error(() -> "bad a")).add("b", DataResult.error(() -> "bad b")).add("c", DataResult.success(i(3))).build(OPS.empty());
            DataResult<Tag> partial = OPS.mapBuilder().add("a", DataResult.error(() -> "half", i(7))).add("b", i(2)).build(OPS.empty());
            DataResult<Tag> partial2 = OPS.mapBuilder().add("a", DataResult.error(() -> "half", i(7))).add("b", DataResult.error(() -> "half b", i(8))).build(compound("p", i(0)));
            return rk(one) + " | " + rk(two) + " | " + rk(partial) + " | " + rk(partial2);
        });
        p("map builder keys", () -> rk(OPS.mapBuilder().add(StringTag.valueOf("a"), i(1)).add(i(5), i(2)).build(OPS.empty())) + " | "
                + rk(OPS.mapBuilder().add(i(5), DataResult.success(i(2))).build(OPS.empty())) + " | " + rk(OPS.mapBuilder().add(DataResult.success(str("k")), DataResult.success(i(2))).build(OPS.empty()))
                + " | " + rk(OPS.mapBuilder().add(DataResult.error(() -> "no key"), DataResult.success(i(2))).build(OPS.empty())) + " | "
                + rk(OPS.mapBuilder().add(DataResult.success(str("k")), DataResult.error(() -> "no value")).build(OPS.empty())));
        p("map builder more", () -> {
            RecordBuilder<Tag> b = OPS.mapBuilder();
            b.add("a", i(1));
            DataResult<Tag> first = b.build(OPS.empty());
            DataResult<Tag> second = b.add("b", i(2)).build(OPS.empty());
            DataResult<Tag> errs = OPS.mapBuilder().withErrorsFrom(DataResult.error(() -> "from")).add("c", i(3)).build(OPS.empty());
            DataResult<Tag> fine = OPS.mapBuilder().withErrorsFrom(DataResult.success(1)).add("c", i(3)).build(OPS.empty());
            DataResult<Tag> life = OPS.mapBuilder().setLifecycle(Lifecycle.deprecated(4)).add("c", i(3)).build(OPS.empty());
            DataResult<Tag> mapped = OPS.mapBuilder().add("a", DataResult.error(() -> "m")).mapError(m -> m + "!").add("b", DataResult.error(() -> "n")).build(OPS.empty());
            DataResult<Tag> enc = OPS.mapBuilder().add("n", 5, Codec.INT).add("s", "t", Codec.STRING).build(OPS.empty());
            return rk(first) + " | " + rk(second) + " | " + rk(errs) + " | " + rk(fine) + " | " + rk(life) + " | " + rk(mapped) + " | " + rk(enc);
        });
        p("list builder", () -> {
            ListBuilder<Tag> b = OPS.listBuilder();
            DataResult<Tag> r = b.add(i(1)).add(i(2)).build(OPS.empty());
            DataResult<Tag> again = b.add(str("x")).build(OPS.empty());
            return rk(r) + " | " + rk(again) + " " + (b.ops() == OPS);
        });
        p("list builder prefixes", () -> rk(OPS.listBuilder().add(i(1)).build(list(i(5)))) + " | " + rk(OPS.listBuilder().add(i(1)).build(compound("a", i(1))))
                + " | " + rk(OPS.listBuilder().build(OPS.empty())) + " | " + rk(OPS.listBuilder().add(i(1)).build(new IntArrayTag(new int[] {7}))) + " | "
                + rk(OPS.listBuilder().add(i(1)).build(DataResult.success(list(str("q"))))));
        p("list builder errors", () -> rk(OPS.listBuilder().add(DataResult.error(() -> "e1")).add(i(2)).add(DataResult.error(() -> "e2")).build(OPS.empty())) + " | "
                + rk(OPS.listBuilder().add(DataResult.error(() -> "half", i(9))).add(i(2)).build(OPS.empty())) + " | "
                + rk(OPS.listBuilder().withErrorsFrom(DataResult.error(() -> "w")).add(i(2)).build(OPS.empty())) + " | "
                + rk(OPS.listBuilder().add(DataResult.error(() -> "m")).mapError(m -> m + "?").build(OPS.empty())) + " | "
                + rk(OPS.listBuilder().add(5, Codec.INT).add(6, Codec.INT).build(OPS.empty())) + " | " + rk(OPS.listBuilder().addAll(List.of(1L, 2L), Codec.LONG).build(OPS.empty())));
    }

    // Primitive codecs.

    static void primitives() {
        Codec<?>[] codecs = {Codec.BOOL, Codec.BYTE, Codec.SHORT, Codec.INT, Codec.LONG, Codec.FLOAT, Codec.DOUBLE, Codec.STRING};
        Tag[] all = all();
        for (Codec<?> c : codecs) {
            for (int i = 0; i < all.length; i++) {
                Tag t = all[i];
                p("parse " + c + " " + i, () -> r(c.parse(OPS, t)) + " | " + r(c.decode(OPS, t)));
            }
        }
        p("encode primitives", () -> rk(Codec.BOOL.encodeStart(OPS, true)) + " " + rk(Codec.BYTE.encodeStart(OPS, (byte) -3)) + " " + rk(Codec.SHORT.encodeStart(OPS, (short) 300))
                + " " + rk(Codec.INT.encodeStart(OPS, 7)) + " " + rk(Codec.LONG.encodeStart(OPS, Long.MIN_VALUE)) + " " + rk(Codec.FLOAT.encodeStart(OPS, -0.0f))
                + " " + rk(Codec.DOUBLE.encodeStart(OPS, Double.NaN)) + " " + rk(Codec.STRING.encodeStart(OPS, "x y")));
        p("encode prefixes", () -> rk(Codec.INT.encode(3, OPS, i(4))) + " | " + rk(Codec.INT.encode(3, OPS, compound("a", i(1)))) + " | " + rk(Codec.STRING.encode("s", OPS, OPS.empty()))
                + " | " + rk(Codec.INT.encode(3, OPS, new ListTag())));
        p("parse values", () -> r(Codec.INT.parse(OPS, DoubleTag.valueOf(5.9))) + " " + r(Codec.INT.parse(OPS, DoubleTag.valueOf(-5.9))) + " " + r(Codec.INT.parse(OPS, LongTag.valueOf(1L << 40)))
                + " " + r(Codec.BYTE.parse(OPS, IntTag.valueOf(300))) + " " + r(Codec.FLOAT.parse(OPS, DoubleTag.valueOf(1e300))) + " " + r(Codec.SHORT.parse(OPS, IntTag.valueOf(70000)))
                + " " + r(Codec.DOUBLE.parse(OPS, FloatTag.valueOf(0.1f))) + " " + r(Codec.LONG.parse(OPS, DoubleTag.valueOf(1e19))) + " " + r(Codec.BOOL.parse(OPS, IntTag.valueOf(256))));
        p("streams", () -> rk(Codec.INT_STREAM.encodeStart(OPS, IntStream.of(1, 2))) + " | " + rk(Codec.LONG_STREAM.encodeStart(OPS, LongStream.of(3, 4))) + " | "
                + rk(Codec.BYTE_BUFFER.encodeStart(OPS, ByteBuffer.wrap(new byte[] {5}))) + " | " + r(Codec.INT_STREAM.parse(OPS, new IntArrayTag(new int[] {1, 2})).map(s -> s.boxed().toList()))
                + " | " + r(Codec.LONG_STREAM.parse(OPS, list(l(3), l(4))).map(s -> s.boxed().toList())) + " | " + r(Codec.LONG_STREAM.parse(OPS, str("no")).map(s -> s.boxed().toList()))
                + " | " + r(Codec.BYTE_BUFFER.parse(OPS, new ByteArrayTag(new byte[] {6, 7})).map(CodecRunProbe::bytes)) + " | " + Codec.INT_STREAM + " " + Codec.LONG_STREAM + " " + Codec.BYTE_BUFFER);
    }

    // Lists.

    static void lists() {
        p("list encode", () -> rk(Codec.LONG.listOf().encodeStart(OPS, List.of(1L, 2L))) + " | " + rk(Codec.LONG.listOf().encodeStart(OPS, List.of())) + " | "
                + rk(Codec.INT.listOf().encodeStart(OPS, List.of(1, 2))) + " | " + rk(Codec.BYTE.listOf().encodeStart(OPS, List.of((byte) 1))) + " | "
                + rk(Codec.STRING.listOf().encodeStart(OPS, List.of("a", "b"))) + " | " + rk(Codec.BOOL.listOf().encodeStart(OPS, List.of(true, false))) + " | "
                + rk(Codec.SHORT.listOf().encodeStart(OPS, List.of((short) 1))) + " | " + rk(Codec.INT.listOf().listOf().encodeStart(OPS, List.of(List.of(1), List.of())))
                + " | " + rk(Codec.withAlternative(Codec.INT, Codec.INT).listOf().encodeStart(OPS, List.of(3))));
        p("list encode prefix", () -> rk(Codec.INT.listOf().encode(List.of(1), OPS, list(i(5)))) + " | " + rk(Codec.INT.listOf().encode(List.of(1), OPS, compound("a", i(1))))
                + " | " + rk(Codec.INT.listOf().encode(List.of(1), OPS, new IntArrayTag(new int[] {9}))));
        p("list encode errors", () -> rk(Codec.intRange(0, 5).listOf().encodeStart(OPS, List.of(1, 9, 2, 7))) + " | " + rk(Codec.INT.listOf(2, 3).encodeStart(OPS, List.of(1)))
                + " | " + rk(Codec.INT.listOf(0, 1).encodeStart(OPS, List.of(1, 2))) + " | " + rk(Codec.INT.listOf(1, 2).encodeStart(OPS, List.of(1, 2))));
        Tag[] inputs = {new LongArrayTag(new long[] {3, 4}), new IntArrayTag(new int[] {3, 4}), list(l(3), l(4)), list(str("x"), str("y")), list(str("x")), l(3), new ListTag(),
            list(i(1), i(2), i(3)), list(compound("", i(1)), compound("", str("q"))), compound("a", i(1)), new ByteArrayTag(new byte[] {1}), list(DoubleTag.valueOf(1.5))};
        for (int i = 0; i < inputs.length; i++) {
            Tag t = inputs[i];
            p("list parse " + i, () -> r(Codec.LONG.listOf().parse(OPS, t)) + " | " + r(Codec.LONG.listOf().decode(OPS, t)) + " | " + r(Codec.LONG.listOf(1, 2).parse(OPS, t))
                    + " | " + r(Codec.LONG.listOf(3, 5).parse(OPS, t)) + " | " + r(Codec.STRING.listOf().parse(OPS, t)));
        }
        p("list parse past max", () -> r(Codec.INT.listOf(1, 2).decode(OPS, OPS.createList(Stream.of(str("x"), i(1), i(2), i(3))))) + " | "
                + r(Codec.INT.listOf(0, 1).decode(OPS, OPS.createList(Stream.of(i(1), str("x"), i(2))))));
        p("list of lists parse", () -> r(Codec.INT.listOf().listOf().parse(OPS, list(list(i(1)), list(str("b")), list(i(2), i(3))))) + " | "
                + r(Codec.INT.listOf().listOf().parse(OPS, OPS.createList(Stream.of(new IntArrayTag(new int[] {1}), list(str("c")))))));
    }

    // Fields, optional fields, records.

    static void fields() {
        Codec<Opt> opt = RecordCodecBuilder.create(i -> i.group(Codec.LONG.optionalFieldOf("a").forGetter(Opt::a), Codec.INT.optionalFieldOf("b", 7).forGetter(Opt::b)).apply(i, Opt::new));
        p("field", () -> {
            MapCodec<Integer> f = Codec.INT.fieldOf("n");
            Codec<Integer> c = f.codec();
            return rk(c.encodeStart(OPS, 4)) + " | " + r(c.parse(OPS, compound("n", i(5)))) + " | " + r(c.parse(OPS, compound("m", i(5)))) + " | " + r(c.parse(OPS, compound("n", str("x"))))
                    + " | " + r(c.decode(OPS, compound("n", i(5)))) + " | " + r(c.parse(OPS, i(3))) + " | " + rk(c.encode(4, OPS, compound("z", i(1)))) + " | " + rk(c.encode(4, OPS, i(1)))
                    + " | " + f.keys(OPS).map(Object::toString).toList();
        });
        p("field decode", () -> {
            MapCodec<Integer> f = Codec.INT.fieldOf("n");
            MapLike<Tag> m = OPS.getMap(compound("n", i(5))).getOrThrow(), none = OPS.getMap(new CompoundTag()).getOrThrow();
            return r(f.decode(OPS, m)) + " | " + r(f.decode(OPS, none)) + " | " + rk(f.encode(6, OPS, OPS.mapBuilder()).build(OPS.empty())) + " | " + r(f.compressedDecode(OPS, compound("n", i(8))));
        });
        p("optional field", () -> {
            Codec<Optional<Integer>> c = Codec.INT.optionalFieldOf("n").codec();
            Codec<Optional<Integer>> lenient = Codec.INT.lenientOptionalFieldOf("n").codec();
            return rk(c.encodeStart(OPS, Optional.of(4))) + " | " + rk(c.encodeStart(OPS, Optional.empty())) + " | " + r(c.parse(OPS, compound("n", i(5)))) + " | " + r(c.parse(OPS, new CompoundTag()))
                    + " | " + r(c.parse(OPS, compound("n", str("x")))) + " | " + r(lenient.parse(OPS, compound("n", str("x")))) + " | " + r(lenient.parse(OPS, compound("n", i(2))))
                    + " | " + Codec.INT.optionalFieldOf("n").keys(OPS).map(Object::toString).toList();
        });
        p("optional field default", () -> {
            Codec<Integer> c = Codec.INT.optionalFieldOf("n", 3).codec();
            Codec<Integer> lenient = Codec.INT.lenientOptionalFieldOf("n", 3).codec();
            return rk(c.encodeStart(OPS, 3)) + " | " + rk(c.encodeStart(OPS, 4)) + " | " + r(c.parse(OPS, new CompoundTag())) + " | " + r(c.parse(OPS, compound("n", str("x"))))
                    + " | " + r(lenient.parse(OPS, compound("n", str("x")))) + " | " + r(c.parse(OPS, compound("n", i(3)))) + " | " + lenient;
        });
        p("opt record", () -> rk(opt.encodeStart(OPS, new Opt(Optional.empty(), 7))) + " | " + rk(opt.encodeStart(OPS, new Opt(Optional.of(4L), 9))) + " | " + r(opt.parse(OPS, new CompoundTag()))
                + " | " + r(opt.parse(OPS, compound("a", str("q")))) + " | " + r(opt.parse(OPS, compound("b", str("q")))) + " | " + r(opt.parse(OPS, compound("a", i(2), "b", i(3)))));
        p("field of map", () -> {
            Codec<Integer> c = Codec.INT.fieldOf("n").fieldOf("m").codec();
            return rk(c.encodeStart(OPS, 4)) + " | " + r(c.parse(OPS, compound("m", compound("n", i(5))))) + " | " + r(c.parse(OPS, compound("m", i(5))));
        });
    }

    static void records() {
        Codec<Long> positive = Codec.LONG.validate(l -> l >= 0 ? DataResult.success(l) : DataResult.error(() -> "Value must be positive: " + l));
        Codec<Long> legacy = Codec.STRING.comapFlatMap(s -> {
            try {
                return DataResult.success(Long.parseLong(s));
            } catch (NumberFormatException e) {
                return DataResult.error(() -> "Not a long: " + s);
            }
        }, String::valueOf);
        Codec<Long> either = Codec.withAlternative(positive, legacy);
        Codec<Energy> energy = RecordCodecBuilder.create(i -> i.group(either.listOf().fieldOf("energy_containers").forGetter(Energy::containers)).apply(i, Energy::new));
        p("energy", () -> rk(energy.encodeStart(OPS, new Energy(List.of(9223372036854775807L)))) + " | " + rk(energy.encodeStart(OPS, new Energy(List.of(0L, 5L)))) + " | "
                + rk(energy.encodeStart(OPS, new Energy(List.of(-1L)))) + " | " + rk(energy.encodeStart(OPS, new Energy(List.of(3L, -1L, -2L)))));
        p("energy parse", () -> r(energy.parse(OPS, energy.encodeStart(OPS, new Energy(List.of(12L, 0L))).getOrThrow())) + " | " + r(energy.parse(OPS, compound("energy_containers", list(str("44")))))
                + " | " + r(energy.parse(OPS, new CompoundTag())) + " | " + r(energy.parse(OPS, compound("energy_containers", new LongArrayTag(new long[] {-3}))))
                + " | " + r(energy.parse(OPS, compound("energy_containers", list(str("zz"))))) + " | " + r(energy.parse(OPS, i(1))) + " | " + r(either.parse(OPS, new CompoundTag()))
                + " | " + r(energy.parse(OPS, compound("energy_containers", new LongArrayTag(new long[] {5, -3, 6})))) + " | " + r(energy.decode(OPS, compound("energy_containers", list(), "x", i(1)))));
        Codec<Two> two = RecordCodecBuilder.create(i -> i.group(Codec.LONG.fieldOf("a").forGetter(Two::a), Codec.STRING.fieldOf("b").forGetter(Two::b)).apply(i, Two::new));
        p("two", () -> rk(two.encodeStart(OPS, new Two(3, "x"))) + " | " + r(two.parse(OPS, compound("a", l(1)))) + " | " + r(two.parse(OPS, compound("a", str("q"), "b", i(2))))
                + " | " + r(two.parse(OPS, compound("a", l(1), "b", str("y"), "c", i(3)))) + " | " + rk(two.encode(new Two(1, "z"), OPS, compound("a", i(9), "q", i(8))))
                + " | " + rk(two.encode(new Two(1, "z"), OPS, list(i(1)))) + " | " + two);
        Codec<Integer> bad = Codec.INT.validate(n -> n >= 0 ? DataResult.success(n) : DataResult.error(() -> "neg " + n));
        Codec<Integer> half = Codec.INT.validate(n -> n >= 0 ? DataResult.success(n) : DataResult.error(() -> "neg " + n, -n));
        Codec<Three> three = RecordCodecBuilder.create(i -> i.group(bad.fieldOf("a").forGetter(Three::a), Codec.STRING.fieldOf("b").forGetter(Three::b), Codec.BOOL.fieldOf("c").forGetter(Three::c))
                .apply(i, Three::new));
        p("three", () -> rk(three.encodeStart(OPS, new Three(1, "s", true))) + " | " + rk(three.encodeStart(OPS, new Three(-1, "s", true))) + " | " + r(three.parse(OPS, new CompoundTag()))
                + " | " + r(three.parse(OPS, compound("a", i(-4), "b", i(1), "c", str("t")))) + " | " + r(three.parse(OPS, compound("a", i(4), "b", str("x"), "c", b(1)))));
        Codec<Four> four = RecordCodecBuilder.create(i -> i.group(bad.fieldOf("a").forGetter(Four::a), bad.fieldOf("b").forGetter(Four::b), half.fieldOf("c").forGetter(Four::c),
                bad.fieldOf("d").forGetter(Four::d)).apply(i, Four::new));
        p("four", () -> rk(four.encodeStart(OPS, new Four(1, 2, 3, 4))) + " | " + rk(four.encodeStart(OPS, new Four(-1, -2, -3, -4))) + " | " + rk(four.encodeStart(OPS, new Four(1, 2, -3, 4)))
                + " | " + r(four.parse(OPS, compound("a", i(-1), "b", i(-2), "c", i(-3), "d", i(-4)))) + " | " + r(four.parse(OPS, compound("a", i(1), "b", i(2), "c", i(-3), "d", i(4)))));
        Codec<Five> five = RecordCodecBuilder.create(i -> i.group(bad.fieldOf("a").forGetter(Five::a), bad.fieldOf("b").forGetter(Five::b), bad.fieldOf("c").forGetter(Five::c),
                bad.fieldOf("d").forGetter(Five::d), half.fieldOf("e").forGetter(Five::e)).apply(i, Five::new));
        p("five", () -> rk(five.encodeStart(OPS, new Five(1, 2, 3, 4, 5))) + " | " + rk(five.encodeStart(OPS, new Five(-1, -2, -3, -4, -5))) + " | "
                + r(five.parse(OPS, compound("a", i(-1), "b", i(-2), "c", i(-3), "d", i(-4), "e", i(-5)))) + " | " + r(five.parse(OPS, compound("a", i(1), "b", i(2), "c", i(3), "d", i(4), "e", i(-5)))));
        Codec<Six> six = RecordCodecBuilder.create(i -> i.group(bad.fieldOf("a").forGetter(Six::a), bad.fieldOf("b").forGetter(Six::b), bad.fieldOf("c").forGetter(Six::c),
                bad.fieldOf("d").forGetter(Six::d), bad.fieldOf("e").forGetter(Six::e), bad.fieldOf("f").forGetter(Six::f)).apply(i, Six::new));
        p("six", () -> rk(six.encodeStart(OPS, new Six(1, 2, 3, 4, 5, 6))) + " | " + rk(six.encodeStart(OPS, new Six(-1, -2, -3, -4, -5, -6))) + " | "
                + r(six.parse(OPS, compound("a", i(-1), "b", i(-2), "c", i(-3), "d", i(-4), "e", i(-5), "f", i(-6)))) + " | " + r(six.parse(OPS, new CompoundTag())));
        Codec<Seven> seven = RecordCodecBuilder.create(i -> i.group(bad.fieldOf("a").forGetter(Seven::a), bad.fieldOf("b").forGetter(Seven::b), bad.fieldOf("c").forGetter(Seven::c),
                bad.fieldOf("d").forGetter(Seven::d), bad.fieldOf("e").forGetter(Seven::e), bad.fieldOf("f").forGetter(Seven::f), bad.fieldOf("g").forGetter(Seven::g)).apply(i, Seven::new));
        p("seven", () -> rk(seven.encodeStart(OPS, new Seven(-1, -2, -3, -4, -5, -6, -7))) + " | " + r(seven.parse(OPS, new CompoundTag())) + " | "
                + rk(seven.encodeStart(OPS, new Seven(1, 2, 3, 4, 5, 6, 7))));
        Codec<Eight> eight = RecordCodecBuilder.create(i -> i.group(bad.fieldOf("a").forGetter(Eight::a), bad.fieldOf("b").forGetter(Eight::b), bad.fieldOf("c").forGetter(Eight::c),
                bad.fieldOf("d").forGetter(Eight::d), bad.fieldOf("e").forGetter(Eight::e), bad.fieldOf("f").forGetter(Eight::f), bad.fieldOf("g").forGetter(Eight::g),
                bad.fieldOf("h").forGetter(Eight::h)).apply(i, Eight::new));
        p("eight", () -> rk(eight.encodeStart(OPS, new Eight(-1, -2, -3, -4, -5, -6, -7, -8))) + " | " + r(eight.parse(OPS, new CompoundTag())));
        Codec<Nine> nine = RecordCodecBuilder.create(i -> i.group(bad.fieldOf("a").forGetter(Nine::a), bad.fieldOf("b").forGetter(Nine::b), bad.fieldOf("c").forGetter(Nine::c),
                bad.fieldOf("d").forGetter(Nine::d), bad.fieldOf("e").forGetter(Nine::e), bad.fieldOf("f").forGetter(Nine::f), bad.fieldOf("g").forGetter(Nine::g),
                bad.fieldOf("h").forGetter(Nine::h), bad.fieldOf("i").forGetter(Nine::i)).apply(i, Nine::new));
        p("nine", () -> rk(nine.encodeStart(OPS, new Nine(-1, -2, -3, -4, -5, -6, -7, -8, -9))) + " | " + r(nine.parse(OPS, new CompoundTag())));
        MapCodec<Thirteen> thirteen = RecordCodecBuilder.mapCodec(i -> i.group(bad.fieldOf("a").forGetter(Thirteen::a), bad.fieldOf("b").forGetter(Thirteen::b),
                bad.fieldOf("c").forGetter(Thirteen::c), bad.fieldOf("d").forGetter(Thirteen::d), bad.fieldOf("e").forGetter(Thirteen::e), bad.fieldOf("f").forGetter(Thirteen::f),
                bad.fieldOf("g").forGetter(Thirteen::g), bad.fieldOf("h").forGetter(Thirteen::h), bad.fieldOf("i").forGetter(Thirteen::i), bad.fieldOf("j").forGetter(Thirteen::j),
                bad.fieldOf("k").forGetter(Thirteen::k), bad.fieldOf("l").forGetter(Thirteen::l), bad.fieldOf("m").forGetter(Thirteen::m)).apply(i, Thirteen::new));
        p("thirteen", () -> rk(thirteen.codec().encodeStart(OPS, new Thirteen(-1, -2, -3, -4, -5, -6, -7, -8, -9, -10, -11, -12, -13))) + " | " + r(thirteen.codec().parse(OPS, new CompoundTag()))
                + " | " + thirteen.keys(OPS).map(Object::toString).toList() + " | " + rk(thirteen.codec().encodeStart(OPS, new Thirteen(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13))));
        MapCodec<Five> fiveMap = RecordCodecBuilder.mapCodec(i -> i.group(bad.fieldOf("a").forGetter(Five::a), bad.fieldOf("b").forGetter(Five::b), bad.fieldOf("c").forGetter(Five::c),
                bad.fieldOf("d").forGetter(Five::d), half.fieldOf("e").forGetter(Five::e)).apply(i, Five::new));
        MapCodec<Seven> sevenMap = RecordCodecBuilder.mapCodec(i -> i.group(bad.fieldOf("a").forGetter(Seven::a), bad.fieldOf("b").forGetter(Seven::b), bad.fieldOf("c").forGetter(Seven::c),
                bad.fieldOf("d").forGetter(Seven::d), bad.fieldOf("e").forGetter(Seven::e), bad.fieldOf("f").forGetter(Seven::f), bad.fieldOf("g").forGetter(Seven::g)).apply(i, Seven::new));
        p("record texts", () -> fiveMap + " | " + sevenMap + " | " + nine + " | " + thirteen);
        p("record key order", () -> String.join("", fiveMap.keys(OPS).map(t -> ((StringTag) t).getAsString()).toList()) + " "
                + String.join("", sevenMap.keys(OPS).map(t -> ((StringTag) t).getAsString()).toList()));
        MapCodec<Ten> tenMap = RecordCodecBuilder.mapCodec(i -> i.group(bad.fieldOf("a").forGetter(Ten::a), bad.fieldOf("b").forGetter(Ten::b), bad.fieldOf("c").forGetter(Ten::c), bad.fieldOf("d").forGetter(Ten::d), bad.fieldOf("e").forGetter(Ten::e), bad.fieldOf("f").forGetter(Ten::f), bad.fieldOf("g").forGetter(Ten::g), bad.fieldOf("h").forGetter(Ten::h), bad.fieldOf("i").forGetter(Ten::i), bad.fieldOf("j").forGetter(Ten::j)).apply(i, Ten::new));
        p("ten", () -> rk(tenMap.codec().encodeStart(OPS, new Ten(-1, -2, -3, -4, -5, -6, -7, -8, -9, -10))) + " | " + String.join("", tenMap.keys(OPS).map(t -> ((StringTag) t).getAsString()).toList()));
        MapCodec<Eleven> elevenMap = RecordCodecBuilder.mapCodec(i -> i.group(bad.fieldOf("a").forGetter(Eleven::a), bad.fieldOf("b").forGetter(Eleven::b), bad.fieldOf("c").forGetter(Eleven::c), bad.fieldOf("d").forGetter(Eleven::d), bad.fieldOf("e").forGetter(Eleven::e), bad.fieldOf("f").forGetter(Eleven::f), bad.fieldOf("g").forGetter(Eleven::g), bad.fieldOf("h").forGetter(Eleven::h), bad.fieldOf("i").forGetter(Eleven::i), bad.fieldOf("j").forGetter(Eleven::j), bad.fieldOf("k").forGetter(Eleven::k)).apply(i, Eleven::new));
        p("eleven", () -> rk(elevenMap.codec().encodeStart(OPS, new Eleven(-1, -2, -3, -4, -5, -6, -7, -8, -9, -10, -11))) + " | " + String.join("", elevenMap.keys(OPS).map(t -> ((StringTag) t).getAsString()).toList()));
        MapCodec<Twelve> twelveMap = RecordCodecBuilder.mapCodec(i -> i.group(bad.fieldOf("a").forGetter(Twelve::a), bad.fieldOf("b").forGetter(Twelve::b), bad.fieldOf("c").forGetter(Twelve::c), bad.fieldOf("d").forGetter(Twelve::d), bad.fieldOf("e").forGetter(Twelve::e), bad.fieldOf("f").forGetter(Twelve::f), bad.fieldOf("g").forGetter(Twelve::g), bad.fieldOf("h").forGetter(Twelve::h), bad.fieldOf("i").forGetter(Twelve::i), bad.fieldOf("j").forGetter(Twelve::j), bad.fieldOf("k").forGetter(Twelve::k), bad.fieldOf("l").forGetter(Twelve::l)).apply(i, Twelve::new));
        p("twelve", () -> rk(twelveMap.codec().encodeStart(OPS, new Twelve(-1, -2, -3, -4, -5, -6, -7, -8, -9, -10, -11, -12))) + " | " + String.join("", twelveMap.keys(OPS).map(t -> ((StringTag) t).getAsString()).toList()));
        MapCodec<Fourteen> fourteenMap = RecordCodecBuilder.mapCodec(i -> i.group(bad.fieldOf("a").forGetter(Fourteen::a), bad.fieldOf("b").forGetter(Fourteen::b), bad.fieldOf("c").forGetter(Fourteen::c), bad.fieldOf("d").forGetter(Fourteen::d), bad.fieldOf("e").forGetter(Fourteen::e), bad.fieldOf("f").forGetter(Fourteen::f), bad.fieldOf("g").forGetter(Fourteen::g), bad.fieldOf("h").forGetter(Fourteen::h), bad.fieldOf("i").forGetter(Fourteen::i), bad.fieldOf("j").forGetter(Fourteen::j), bad.fieldOf("k").forGetter(Fourteen::k), bad.fieldOf("l").forGetter(Fourteen::l), bad.fieldOf("m").forGetter(Fourteen::m), bad.fieldOf("n").forGetter(Fourteen::n)).apply(i, Fourteen::new));
        p("fourteen", () -> rk(fourteenMap.codec().encodeStart(OPS, new Fourteen(-1, -2, -3, -4, -5, -6, -7, -8, -9, -10, -11, -12, -13, -14))) + " | " + String.join("", fourteenMap.keys(OPS).map(t -> ((StringTag) t).getAsString()).toList()));
        MapCodec<Fifteen> fifteenMap = RecordCodecBuilder.mapCodec(i -> i.group(bad.fieldOf("a").forGetter(Fifteen::a), bad.fieldOf("b").forGetter(Fifteen::b), bad.fieldOf("c").forGetter(Fifteen::c), bad.fieldOf("d").forGetter(Fifteen::d), bad.fieldOf("e").forGetter(Fifteen::e), bad.fieldOf("f").forGetter(Fifteen::f), bad.fieldOf("g").forGetter(Fifteen::g), bad.fieldOf("h").forGetter(Fifteen::h), bad.fieldOf("i").forGetter(Fifteen::i), bad.fieldOf("j").forGetter(Fifteen::j), bad.fieldOf("k").forGetter(Fifteen::k), bad.fieldOf("l").forGetter(Fifteen::l), bad.fieldOf("m").forGetter(Fifteen::m), bad.fieldOf("n").forGetter(Fifteen::n), bad.fieldOf("o").forGetter(Fifteen::o)).apply(i, Fifteen::new));
        p("fifteen", () -> rk(fifteenMap.codec().encodeStart(OPS, new Fifteen(-1, -2, -3, -4, -5, -6, -7, -8, -9, -10, -11, -12, -13, -14, -15))) + " | " + String.join("", fifteenMap.keys(OPS).map(t -> ((StringTag) t).getAsString()).toList()));
        MapCodec<Sixteen> sixteenMap = RecordCodecBuilder.mapCodec(i -> i.group(bad.fieldOf("a").forGetter(Sixteen::a), bad.fieldOf("b").forGetter(Sixteen::b), bad.fieldOf("c").forGetter(Sixteen::c), bad.fieldOf("d").forGetter(Sixteen::d), bad.fieldOf("e").forGetter(Sixteen::e), bad.fieldOf("f").forGetter(Sixteen::f), bad.fieldOf("g").forGetter(Sixteen::g), bad.fieldOf("h").forGetter(Sixteen::h), bad.fieldOf("i").forGetter(Sixteen::i), bad.fieldOf("j").forGetter(Sixteen::j), bad.fieldOf("k").forGetter(Sixteen::k), bad.fieldOf("l").forGetter(Sixteen::l), bad.fieldOf("m").forGetter(Sixteen::m), bad.fieldOf("n").forGetter(Sixteen::n), bad.fieldOf("o").forGetter(Sixteen::o), bad.fieldOf("p").forGetter(Sixteen::p)).apply(i, Sixteen::new));
        p("sixteen", () -> rk(sixteenMap.codec().encodeStart(OPS, new Sixteen(-1, -2, -3, -4, -5, -6, -7, -8, -9, -10, -11, -12, -13, -14, -15, -16))) + " | " + String.join("", sixteenMap.keys(OPS).map(t -> ((StringTag) t).getAsString()).toList()));
        p("record texts more", () -> tenMap + " | " + sixteenMap + " | " + elevenMap + " | " + fourteenMap);
        Codec<Three> anded = RecordCodecBuilder.create(i -> i.group(bad.fieldOf("a").forGetter(Three::a)).and(i.group(Codec.STRING.fieldOf("b").forGetter(Three::b),
                Codec.BOOL.fieldOf("c").forGetter(Three::c))).apply(i, Three::new));
        p("anded", () -> rk(anded.encodeStart(OPS, new Three(-1, "s", false))) + " | " + r(anded.parse(OPS, compound("a", i(-4), "b", i(1), "c", str("t")))));
        Codec<Three> pointed = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("a").forGetter(Three::a), i.point("p"), Codec.BOOL.optionalFieldOf("c", true).forGetter(Three::c))
                .apply(i, Three::new));
        p("pointed", () -> rk(pointed.encodeStart(OPS, new Three(1, "s", false))) + " | " + r(pointed.parse(OPS, compound("a", i(4)))) + " | " + r(pointed.parse(OPS, new CompoundTag())));
        MapCodec<Two> map = RecordCodecBuilder.mapCodec(i -> i.group(Codec.LONG.fieldOf("a").forGetter(Two::a), Codec.STRING.optionalFieldOf("b", "d").forGetter(Two::b)).apply(i, Two::new));
        p("record map", () -> r(map.decode(OPS, OPS.getMap(compound("a", l(2))).getOrThrow())) + " | " + rk(map.encode(new Two(5, "d"), OPS, OPS.mapBuilder()).build(OPS.empty()))
                + " | " + map.keys(OPS).map(Object::toString).toList() + " | " + rk(map.codec().encodeStart(OPS, new Two(5, "e"))));
        MapCodec<Three> pointedMap = RecordCodecBuilder.mapCodec(i -> i.group(Codec.INT.fieldOf("a").forGetter(Three::a), i.point("p"),
                Codec.BOOL.optionalFieldOf("c", true).forGetter(Three::c)).apply(i, Three::new));
        p("record keys", () -> three.toString() + " | " + pointedMap.keys(OPS).map(Object::toString).toList() + " | " + pointedMap);
        p("record lifecycles", () -> {
            Codec<Two> plain = RecordCodecBuilder.create(i -> i.group(Codec.LONG.fieldOf("a").forGetter(Two::a), Codec.STRING.fieldOf("b").forGetter(Two::b)).apply(i, Two::new));
            Codec<Two> stable = plain.stable();
            Codec<Two> dep = RecordCodecBuilder.create(i -> i.group(Codec.LONG.fieldOf("a").forGetter(Two::a), Codec.STRING.fieldOf("b").deprecated(3).forGetter(Two::b)).apply(i, Two::new));
            return r(stable.parse(OPS, compound("a", l(1), "b", str("x")))) + " | " + r(dep.parse(OPS, compound("a", l(1), "b", str("x")))) + " | "
                    + rk(dep.encodeStart(OPS, new Two(1, "x"))) + " | " + rk(stable.encodeStart(OPS, new Two(1, "x")));
        });
    }

    record Three3(Optional<Integer> a, Optional<String> b, Optional<Long> c) {}

    /** What a field is read with when nothing may be there: an error where the map has its key, else nothing. */
    static final class Needed<A> extends MapDecoder.Implementation<Optional<A>> {
        private final MapCodec<Optional<A>> codec;
        private final String why;

        Needed(MapCodec<Optional<A>> codec, String why) {
            this.codec = codec;
            this.why = why;
        }

        @Override
        public <T> DataResult<Optional<A>> decode(DynamicOps<T> ops, MapLike<T> input) {
            DataResult<Optional<A>> read = codec.decode(ops, input);
            return read.error().isPresent() || read.result().orElse(Optional.empty()).isPresent() ? read : DataResult.error(() -> why);
        }

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return codec.keys(ops);
        }
    }

    /** Fields read by the decoder another field's value chooses, as a mod's recipes have them (one of two needed, one with another). */
    static void dependent() {
        Codec<Integer> bad = Codec.INT.validate(n -> n >= 0 ? DataResult.success(n) : DataResult.error(() -> "neg " + n));
        Codec<Integer> half = Codec.INT.validate(n -> n >= 0 ? DataResult.success(n) : DataResult.error(() -> "neg " + n, -n));
        MapCodec<Optional<String>> b = Codec.STRING.optionalFieldOf("b");
        MapCodec<Optional<Long>> c = Codec.LONG.optionalFieldOf("c");
        for (boolean partial : new boolean[] {false, true}) {
            RecordCodecBuilder<Three3, Optional<Integer>> a = (partial ? half : bad).optionalFieldOf("a").forGetter(Three3::a);
            MapCodec<Three3> map = RecordCodecBuilder.mapCodec(i -> i.group(a, a.dependent(Three3::b, b, read -> read.isPresent() ? b : new Needed<>(b, "a or b")),
                    a.dependent(Three3::c, c, read -> read.isEmpty() ? c : new Needed<>(c, "c with a"))).apply(i, Three3::new));
            Tag[] maps = {new CompoundTag(), compound("a", i(1)), compound("b", str("x")), compound("a", i(1), "c", l(4)), compound("a", i(1), "b", str("x"), "c", l(4)), compound("b", i(3), "c", l(4)),
                compound("a", i(-2), "b", str("x"), "c", l(4)), compound("a", str("q")), compound("a", i(-2), "c", str("w")), compound("a", i(5), "b", i(6), "c", str("w"))};
            for (int k = 0; k < maps.length; k++) {
                Tag m = maps[k];
                p("dependent " + partial + " " + k, () -> r(map.codec().parse(OPS, m)));
            }
            p("dependent " + partial + " writes", () -> rk(map.codec().encodeStart(OPS, new Three3(Optional.of(1), Optional.of("x"), Optional.empty()))) + " | "
                    + rk(map.codec().encodeStart(OPS, new Three3(Optional.of(-1), Optional.empty(), Optional.of(3L)))) + " | " + map.keys(OPS).map(Object::toString).toList());
            p("dependent " + partial + " text", () -> map + " | " + map.codec());
        }
        // One whose choice is a value, a group's, or of another lifecycle; an encoder and a decoder that aren't codecs.
        p("dependent others", () -> {
            RecordCodecBuilder<Two, Long> two = RecordCodecBuilder.point(2L);
            Codec<Two> onPoint = RecordCodecBuilder.create(i -> i.group(two.dependent(Two::a, Codec.LONG.fieldOf("a"), n -> Codec.LONG.fieldOf("a").map(v -> v * n)),
                    RecordCodecBuilder.<Two, Long>stable(3L).dependent(Two::b, Codec.STRING.fieldOf("b"), n -> Codec.STRING.fieldOf("b"))).apply(i, Two::new));
            Codec<Two> old = RecordCodecBuilder.create(i -> i.group(Codec.LONG.fieldOf("a").forGetter(Two::a),
                    Codec.LONG.fieldOf("a").deprecated(4).<Two>forGetter(Two::a).dependent(Two::b, Codec.STRING.fieldOf("b").comap(s -> s + "!"), n -> Codec.STRING.fieldOf("b").map(s -> s + n))).apply(i, Two::new));
            return r(onPoint.parse(OPS, compound("a", l(5), "b", str("x")))) + " | " + rk(onPoint.encodeStart(OPS, new Two(7, "y"))) + " | " + r(onPoint.parse(OPS, compound("a", l(5)))) + " | " + r(old.parse(OPS, compound("a", l(5), "b", str("x"))))
                    + " | " + rk(old.encodeStart(OPS, new Two(7, "y"))) + " | " + r(old.parse(OPS, new CompoundTag()));
        });
    }

    // Codecs made from others.

    static void derived() {
        p("xmap", () -> {
            Codec<Integer> c = Codec.INT.xmap(n -> n * 2, n -> n / 2);
            return r(c.parse(OPS, i(4))) + " | " + rk(c.encodeStart(OPS, 8)) + " | " + r(c.parse(OPS, str("x"))) + " | " + r(c.decode(OPS, i(1)));
        });
        p("flat maps", () -> {
            Codec<Integer> cf = Codec.INT.comapFlatMap(n -> n > 0 ? DataResult.success(n) : DataResult.error(() -> "not > 0: " + n), n -> n);
            Codec<Integer> fc = Codec.INT.flatComapMap(n -> n, n -> n > 0 ? DataResult.success(n) : DataResult.error(() -> "enc not > 0: " + n));
            Codec<Integer> fx = Codec.INT.flatXmap(n -> n > 0 ? DataResult.success(n + 1) : DataResult.error(() -> "dec " + n, 0), n -> n > 0 ? DataResult.success(n - 1) : DataResult.error(() -> "enc " + n, 1));
            return r(cf.parse(OPS, i(2))) + " " + r(cf.parse(OPS, i(-2))) + " " + rk(cf.encodeStart(OPS, -2)) + " | " + r(fc.parse(OPS, i(-2))) + " " + rk(fc.encodeStart(OPS, -2)) + " "
                    + rk(fc.encodeStart(OPS, 2)) + " | " + r(fx.parse(OPS, i(2))) + " " + r(fx.parse(OPS, i(-2))) + " " + rk(fx.encodeStart(OPS, 2)) + " " + rk(fx.encodeStart(OPS, -2))
                    + " " + r(fx.parse(OPS, str("s")));
        });
        p("validate", () -> {
            Codec<Integer> v = Codec.INT.validate(n -> n % 2 == 0 ? DataResult.success(n) : DataResult.error(() -> "odd " + n));
            return r(v.parse(OPS, i(2))) + " " + r(v.parse(OPS, i(3))) + " " + rk(v.encodeStart(OPS, 3)) + " " + rk(v.encodeStart(OPS, 4)) + " | " + r(Codec.intRange(0, 5).parse(OPS, i(7)))
                    + " " + rk(Codec.intRange(0, 5).encodeStart(OPS, 7)) + " " + r(Codec.doubleRange(0, 1).parse(OPS, DoubleTag.valueOf(1.5))) + " " + r(Codec.floatRange(0, 1).parse(OPS, i(1)));
        });
        p("alternative", () -> {
            Codec<Integer> alt = Codec.withAlternative(Codec.INT, Codec.STRING.xmap(Integer::parseInt, String::valueOf));
            Codec<Integer> conv = Codec.withAlternative(Codec.INT, Codec.STRING, s -> s.length());
            return r(alt.parse(OPS, i(3))) + " " + r(alt.parse(OPS, str("4"))) + " " + r(alt.parse(OPS, list())) + " " + rk(alt.encodeStart(OPS, 5)) + " | " + r(conv.parse(OPS, str("abc")))
                    + " " + rk(conv.encodeStart(OPS, 6)) + " " + r(conv.parse(OPS, b(1)));
        });
        p("either", () -> {
            Codec<Either<Integer, String>> e = Codec.either(Codec.INT, Codec.STRING);
            Codec<Either<Integer, String>> pe = Codec.either(Codec.INT.validate(n -> DataResult.error(() -> "never", n)), Codec.STRING);
            return r(e.parse(OPS, i(1))) + " " + r(e.parse(OPS, str("s"))) + " " + r(e.parse(OPS, list())) + " " + rk(e.encodeStart(OPS, Either.left(2))) + " " + rk(e.encodeStart(OPS, Either.right("t")))
                    + " | " + r(pe.parse(OPS, i(1))) + " " + r(pe.parse(OPS, str("s"))) + " | " + e;
        });
        p("or else", () -> {
            List<String> heard = new ArrayList<>();
            java.util.function.Consumer<String> hear = heard::add;
            java.util.function.UnaryOperator<String> mark = m -> {
                heard.add("u:" + m);
                return m + "#";
            };
            Codec<Integer> a = Codec.INT.orElse(9), b = Codec.INT.orElse(hear, 8), c = Codec.INT.orElseGet(() -> 7), u = Codec.INT.orElse(mark, 6);
            return r(a.parse(OPS, str("x"))) + " " + r(a.parse(OPS, i(1))) + " " + rk(a.encodeStart(OPS, 2)) + " " + r(b.parse(OPS, str("x"))) + " " + r(b.parse(OPS, i(1))) + " "
                    + r(c.parse(OPS, str("x"))) + " " + r(a.decode(OPS, str("x"))) + " " + heard + " " + rk(Codec.intRange(0, 1).orElse(hear, 0).encodeStart(OPS, 5)) + " " + heard
                    + " " + r(u.parse(OPS, str("x"))) + " " + rk(Codec.intRange(0, 1).orElse(mark, 0).encodeStart(OPS, 5)) + " " + heard;
        });
        p("promote partial", () -> {
            List<String> heard = new ArrayList<>();
            Codec<Integer> half = Codec.INT.validate(n -> n >= 0 ? DataResult.success(n) : DataResult.error(() -> "neg " + n, -n)).promotePartial(heard::add);
            return r(half.parse(OPS, i(-3))) + " " + r(half.parse(OPS, i(3))) + " " + r(half.parse(OPS, str("s"))) + " " + rk(half.encodeStart(OPS, -3)) + " " + heard;
        });
        p("units", () -> r(Codec.unit(5).parse(OPS, i(1))) + " " + rk(Codec.unit(5).encodeStart(OPS, 6)) + " " + r(Codec.unit(() -> "u").parse(OPS, str("x"))) + " "
                + r(MapCodec.unit(4).decode(OPS, OPS.getMap(new CompoundTag()).getOrThrow())) + " " + MapCodec.unit(4).keys(OPS).count() + " " + rk(Codec.unit(5).encode(6, OPS, compound("a", i(1)))));
        p("lazy", () -> {
            Codec<Integer> lazy = Codec.lazyInitialized(() -> Codec.INT);
            return r(lazy.parse(OPS, i(3))) + " " + rk(lazy.encodeStart(OPS, 4));
        });
        p("string resolver", () -> {
            Codec<Integer> c = Codec.stringResolver(n -> n == 0 ? null : "n" + n, s -> s.startsWith("n") ? Integer.parseInt(s.substring(1)) : null);
            return r(c.parse(OPS, str("n5"))) + " " + r(c.parse(OPS, str("q"))) + " " + rk(c.encodeStart(OPS, 3)) + " " + rk(c.encodeStart(OPS, 0)) + " " + r(c.parse(OPS, i(1)));
        });
        p("dispatch", () -> {
            Codec<Named> d = Codec.STRING.dispatch(Named::kind, k -> k.equals("int") ? Codec.INT.fieldOf("n").xmap(n -> new Named("int", n), Named::n)
                    : RecordCodecBuilder.mapCodec(i -> i.group(Codec.INT.fieldOf("m").forGetter(Named::n)).apply(i, m -> new Named(k, m))));
            return rk(d.encodeStart(OPS, new Named("int", 3))) + " " + rk(d.encodeStart(OPS, new Named("rec", 4))) + " " + r(d.parse(OPS, compound("type", str("int"), "n", i(5))))
                    + " " + r(d.parse(OPS, compound("type", str("rec"), "m", i(6)))) + " " + r(d.parse(OPS, compound("n", i(5)))) + " " + r(d.parse(OPS, compound("type", i(1), "n", i(5))))
                    + " " + r(d.parse(OPS, compound("type", str("int")))) + " " + r(d.parse(OPS, i(1)));
        });
        p("dispatch keys", () -> {
            MapCodec<Named> d = Codec.STRING.dispatchMap("kind", Named::kind, k -> Codec.INT.fieldOf("n").xmap(n -> new Named(k, n), Named::n));
            return d.keys(OPS).map(Object::toString).toList() + " " + r(d.codec().parse(OPS, compound("kind", str("b"), "n", str("x")))) + " " + rk(d.codec().encodeStart(OPS, new Named("a", 3)));
        });
        p("or else texts", () -> Codec.INT.orElseGet(() -> 7) + " | " + Codec.INT.fieldOf("n").orElseGet(() -> 8) + " | " + r(Codec.INT.fieldOf("n").orElseGet(() -> 8).codec().parse(OPS, new CompoundTag())));
        p("dispatch keyed", () -> {
            Codec<Named> d = Codec.STRING.dispatch("kind", Named::kind, k -> Codec.INT.fieldOf("n").xmap(n -> new Named(k, n), Named::n));
            return rk(d.encodeStart(OPS, new Named("a", 3))) + " " + r(d.parse(OPS, compound("kind", str("b"), "n", i(5)))) + " " + rk(d.encode(new Named("a", 3), OPS, compound("x", i(1))));
        });
        p("map codec derived", () -> {
            MapCodec<Integer> f = Codec.INT.fieldOf("n");
            MapCodec<Integer> x = f.xmap(n -> n * 3, n -> n / 3), v = f.validate(n -> n > 0 ? DataResult.success(n) : DataResult.error(() -> "mneg " + n)), o = f.orElse(11);
            MapCodec<Integer> fx = f.flatXmap(n -> n > 0 ? DataResult.success(n) : DataResult.error(() -> "fx " + n), n -> n > 0 ? DataResult.success(n) : DataResult.error(() -> "fxe " + n));
            return r(x.codec().parse(OPS, compound("n", i(2)))) + " " + rk(x.codec().encodeStart(OPS, 9)) + " | " + r(v.codec().parse(OPS, compound("n", i(-2)))) + " " + rk(v.codec().encodeStart(OPS, -2))
                    + " | " + r(o.codec().parse(OPS, compound("n", str("q")))) + " " + r(o.codec().parse(OPS, new CompoundTag())) + " " + o + " | " + r(fx.codec().parse(OPS, compound("n", i(-1))))
                    + " " + rk(fx.codec().encodeStart(OPS, -1)) + " | " + x.keys(OPS).map(Object::toString).toList();
        });
        p("map codec partial", () -> {
            MapCodec<Integer> f = Codec.INT.fieldOf("n").setPartial(() -> 3);
            return r(f.codec().parse(OPS, compound("n", str("q")))) + " " + r(f.codec().parse(OPS, compound("n", i(2)))) + " " + f;
        });
        p("map either", () -> {
            MapCodec<Either<Integer, String>> e = Codec.mapEither(Codec.INT.fieldOf("i"), Codec.STRING.fieldOf("s"));
            return r(e.codec().parse(OPS, compound("i", i(1)))) + " " + r(e.codec().parse(OPS, compound("s", str("x")))) + " " + r(e.codec().parse(OPS, new CompoundTag()))
                    + " " + rk(e.codec().encodeStart(OPS, Either.right("y"))) + " " + e.keys(OPS).map(Object::toString).toList() + " " + e;
        });
        p("codec of map parts", () -> {
            MapCodec<Integer> f = Codec.INT.fieldOf("n");
            MapCodec<Integer> made = Codec.of(f, f.map(n -> n + 100), () -> "Made");
            return r(made.codec().parse(OPS, compound("n", i(1)))) + " " + rk(made.codec().encodeStart(OPS, 5)) + " " + made + " " + made.keys(OPS).map(Object::toString).toList();
        });
        p("map codec of", () -> {
            MapCodec<Integer> f = Codec.INT.fieldOf("n");
            MapCodec<Integer> made = MapCodec.of(f.flatComap(n -> n > 0 ? DataResult.success(n) : DataResult.error(() -> "fc " + n)), f);
            return rk(made.codec().encodeStart(OPS, -1)) + " " + rk(made.codec().encodeStart(OPS, 1)) + " " + made;
        });
        p("decoders and encoders", () -> {
            DataResult<Pair<Integer, Tag>> d = Codec.INT.map(n -> n + 1).decode(OPS, i(1));
            DataResult<Pair<Integer, Tag>> fm = Codec.INT.flatMap(n -> n > 1 ? DataResult.success(n) : DataResult.error(() -> "fm " + n)).decode(OPS, i(1));
            DataResult<Tag> cm = Codec.INT.comap((String s) -> s.length()).encodeStart(OPS, "abc");
            DataResult<Tag> fcm = Codec.INT.flatComap((String s) -> s.isEmpty() ? DataResult.error(() -> "empty") : DataResult.success(s.length())).encodeStart(OPS, "");
            return r(d) + " " + r(fm) + " " + rk(cm) + " " + rk(fcm);
        });
    }

    /** A game's enum by its name (Direction.CODEC, StringRepresentable's). */
    static void names() {
        p("enum codec", () -> rk(net.minecraft.core.Direction.CODEC.encodeStart(OPS, net.minecraft.core.Direction.NORTH)) + " " + r(net.minecraft.core.Direction.CODEC.parse(OPS, str("up")))
                + " " + r(net.minecraft.core.Direction.CODEC.parse(OPS, str("sideways"))) + " " + r(net.minecraft.core.Direction.CODEC.parse(OPS, i(1)))
                + " " + r(net.minecraft.core.Direction.CODEC.decode(OPS, str("east"))) + " " + rk(net.minecraft.core.Direction.CODEC.encode(net.minecraft.core.Direction.UP, OPS, i(3)))
                + " " + net.minecraft.core.Direction.CODEC.byName("west") + " " + r(net.minecraft.core.Direction.CODEC.listOf().parse(OPS, list(str("up"), str("q"), str("down")))));
    }

    static void maps() {
        Codec<Map<String, Integer>> m = Codec.unboundedMap(Codec.STRING, Codec.INT);
        p("map encode", () -> {
            Map<String, Integer> in = new LinkedHashMap<>();
            in.put("a", 1);
            in.put("b", 2);
            return rk(m.encodeStart(OPS, in)) + " | " + rk(m.encodeStart(OPS, Map.of())) + " | " + rk(m.encode(in, OPS, compound("z", i(0)))) + " | " + rk(m.encode(in, OPS, list()));
        });
        p("map encode errors", () -> {
            Map<String, Integer> in = new LinkedHashMap<>();
            in.put("a", -1);
            in.put("b", 2);
            in.put("c", -3);
            return rk(Codec.unboundedMap(Codec.STRING, Codec.intRange(0, 5)).encodeStart(OPS, in));
        });
        p("map parse", () -> r(m.parse(OPS, compound("a", i(1), "b", i(2)))) + " | " + r(m.parse(OPS, compound("a", i(1), "b", str("x"), "c", str("y")))) + " | " + r(m.parse(OPS, list()))
                + " | " + r(m.decode(OPS, compound("a", i(1)))) + " | " + r(Codec.unboundedMap(Codec.INT, Codec.INT).parse(OPS, compound("1", i(1)))));
        p("map parse order", () -> {
            CompoundTag c = new CompoundTag();
            for (int k = 0; k < 20; k++) c.putInt("k" + k, k);
            return r(m.parse(OPS, c).map(x -> String.join(",", x.keySet())));
        });
    }

    // Helpers.

    static Tag[] all() {
        return new Tag[] {b(3), s(4), i(5), l(6), FloatTag.valueOf(1.5f), DoubleTag.valueOf(2.5), str("7"), new ListTag(), list(i(1), i(2)), list(compound("", i(1)), compound("a", i(2))),
            new CompoundTag(), compound("a", i(1), "b", str("x")), OPS.empty(), new ByteArrayTag(new byte[] {1, 2}), new IntArrayTag(new int[] {3, 4}), new LongArrayTag(new long[] {5, 6}),
            list(str("a")), list(b(1), b(0)), list(l(7)), b(0), DoubleTag.valueOf(0.5), i(256)};
    }

    static String kind(Object o) {
        return o == null ? "null" : o.getClass().getSimpleName();
    }

    static String shown(Tag t) {
        return t + "(" + kind(t) + ")";
    }

    static String bytes(ByteBuffer b) {
        StringBuilder s = new StringBuilder("[");
        while (b.hasRemaining()) s.append(b.get()).append(b.hasRemaining() ? "," : "");
        return s.append(']').toString();
    }

    /** A result, its lifecycle. */
    static String r(DataResult<?> d) {
        return d + " " + d.lifecycle();
    }

    /** A result of a tag: its kind too. */
    static String rk(DataResult<Tag> d) {
        return d + " " + d.lifecycle() + " " + d.result().map(CodecRunProbe::kind).orElse("-");
    }

    static ByteTag b(int v) {
        return ByteTag.valueOf((byte) v);
    }

    static ShortTag s(int v) {
        return ShortTag.valueOf((short) v);
    }

    static IntTag i(int v) {
        return IntTag.valueOf(v);
    }

    static LongTag l(long v) {
        return LongTag.valueOf(v);
    }

    static StringTag str(String v) {
        return StringTag.valueOf(v);
    }

    static ListTag list(Tag... tags) {
        ListTag l = new ListTag();
        for (Tag t : tags) l.add(t);
        return l;
    }

    static CompoundTag compound(Object... pairs) {
        CompoundTag c = new CompoundTag();
        for (int k = 0; k < pairs.length; k += 2) c.put((String) pairs[k], (Tag) pairs[k + 1]);
        return c;
    }

    static void p(String key, Supplier<Object> call) {
        CodecProbe.p(key, call);
    }
}
