package horizonneo.probe;

import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.ExtraCodecs;
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs;

/**
 * NeoForge's codecs of codecs a mod's ingredients and recipes are read with (NeoForgeExtraCodecs): a field under several
 * names, an alternative, one of two and not both, a dispatch or else another map, a field always written; what each
 * reads and writes, its errors and partial values, its keys and its text. As GameProbe observes the rest.
 */
final class ExtraCodecProbe {
    private ExtraCodecProbe() {}

    /** A text without what changes from run to run or names our own classes: identity hashes and lambdas' names. */
    static String masked(Object o) {
        return String.valueOf(o).replaceAll("[\\w.$]+\\$\\$Lambda[^,\\] ]*", "<fn>").replaceAll("@[0-9a-f]+", "@?");
    }

    static String shown(DataResult<?> r) {
        return (r.isSuccess() ? "ok " : "error ") + r.result().map(ExtraCodecProbe::masked).orElse(r.error().map(e -> masked(e.message())).orElse("?"))
                + (r.isSuccess() ? "" : " partial " + r.resultOrPartial(s -> {}).map(ExtraCodecProbe::masked)) + " " + r.lifecycle();
    }

    static final List<String> TEXTS = List.of("{}", "{\"a\":\"x\"}", "{\"b\":\"x\"}", "{\"c\":\"x\"}", "{\"a\":1,\"b\":\"y\"}", "{\"a\":1,\"b\":2,\"c\":3}", "{\"a\":[1,\"x\"]}", "{\"a\":[1,\"x\"],\"b\":[2]}",
            "{\"a\":[1,\"x\"],\"b\":[2,\"y\"]}", "{\"b\":[2,\"y\"]}", "{\"name\":\"n\"}", "{\"size\":3}", "{\"size\":0}", "{\"name\":\"n\",\"size\":3}", "{\"name\":\"n\",\"size\":0}", "{\"name\":4,\"size\":0}",
            "{\"x\":[1,\"x\"]}", "{\"y\":[1,\"x\"]}", "{\"x\":[1,\"x\"],\"y\":[2]}", "{\"x\":[1],\"y\":[2,\"y\"]}", "{\"x\":[1,\"x\"],\"y\":[2,\"y\"]}", "{\"x\":[1],\"y\":[2]}", "{\"size\":0,\"other\":5}", "{\"size\":3,\"other\":5}",
            "{\"other\":\"x\"}", "{\"count\":2}", "{\"count\":0}", "{\"count\":\"x\"}", "{\"type\":\"k1\",\"v\":\"q\"}", "{\"type\":\"z\"}", "{\"type\":4,\"size\":3}", "{\"type\":null,\"size\":3}", "{\"type\":\"k1\",\"size\":3}", "[]", "null");

    /** A UUID's codecs: its four ints or its text, each way, and what isn't one. */
    static void uuids() {
        java.util.UUID id = new java.util.UUID(0x123456789ABCDEF0L, 0xFEDCBA9876543210L), low = new java.util.UUID(-1L, 5L);
        GameProbe.p("uuid's ints", () -> java.util.Arrays.toString(net.minecraft.core.UUIDUtil.uuidToIntArray(id)) + java.util.Arrays.toString(net.minecraft.core.UUIDUtil.uuidToIntArray(low)) + " "
                + net.minecraft.core.UUIDUtil.uuidFromIntArray(new int[] {-1, 2, -3, 4, 5}));
        Map<String, Codec<java.util.UUID>> codecs = new LinkedHashMap<>();
        codecs.put("ints", net.minecraft.core.UUIDUtil.CODEC);
        codecs.put("text", net.minecraft.core.UUIDUtil.STRING_CODEC);
        codecs.put("either", net.minecraft.core.UUIDUtil.LENIENT_CODEC);
        for (Map.Entry<String, Codec<java.util.UUID>> c : codecs.entrySet()) {
            for (java.util.UUID u : List.of(id, low)) {
                GameProbe.p("uuid " + c.getKey() + " written " + u, () -> shown(c.getValue().encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, u)) + " " + shown(c.getValue().encodeStart(JsonOps.INSTANCE, u)));
            }
            for (String text : List.of("[1,2,3,4]", "[-1,-2,-3,-4]", "[1,2,3]", "[1,2,3,4,5]", "[]", "[1,2,3,\"x\"]", "\"12345678-9abc-def0-fedc-ba9876543210\"", "\"1-2-3-4-5\"", "\"nothing\"", "\"\"", "7", "{}")) {
                GameProbe.p("uuid " + c.getKey() + " read " + text, () -> shown(c.getValue().parse(JsonOps.INSTANCE, JsonParser.parseString(text))));
            }
            GameProbe.p("uuid " + c.getKey() + " of an int array", () -> shown(c.getValue().parse(net.minecraft.nbt.NbtOps.INSTANCE, new net.minecraft.nbt.IntArrayTag(new int[] {1, 2, 3, 4}))) + " "
                    + shown(c.getValue().parse(net.minecraft.nbt.NbtOps.INSTANCE, new net.minecraft.nbt.IntArrayTag(new int[] {1, 2, 3}))) + " " + shown(c.getValue().parse(net.minecraft.nbt.NbtOps.INSTANCE, new net.minecraft.nbt.LongArrayTag(new long[] {1, 2, 3, 4}))));
        }
    }

    static void run() {
        uuids();
        Codec<Integer> positive = ExtraCodecs.POSITIVE_INT;
        Codec<List<Integer>> ints = Codec.INT.listOf();
        MapCodec<String> alias = NeoForgeExtraCodecs.aliasedFieldOf(Codec.STRING, "a", "b", "c"), one = NeoForgeExtraCodecs.aliasedFieldOf(Codec.STRING, "a");
        MapCodec<Either<String, Integer>> xor = NeoForgeExtraCodecs.xor(Codec.STRING.fieldOf("name"), positive.fieldOf("size"));
        MapCodec<Integer> alternative = NeoForgeExtraCodecs.withAlternative(positive.fieldOf("size"), Codec.INT.fieldOf("other"));
        MapCodec<Integer> mapAlternative = NeoForgeExtraCodecs.mapWithAlternative(positive.fieldOf("size"), Codec.INT.fieldOf("other"));
        MapCodec<Integer> always = NeoForgeExtraCodecs.optionalFieldAlwaysWrite(positive, "count", 4);
        MapCodec<Either<String, Integer>> dispatch = NeoForgeExtraCodecs.dispatchMapOrElse(Codec.STRING, (String e) -> "k" + e.length(),
                k -> k.startsWith("k") ? Codec.STRING.fieldOf("v").xmap(v -> v, v -> v) : MapCodec.unit("unit"), positive.fieldOf("size"));
        Map<String, MapCodec<?>> maps = new LinkedHashMap<>();
        maps.put("alias", alias);
        maps.put("alias one", one);
        maps.put("alias same", NeoForgeExtraCodecs.aliasedFieldOf(Codec.STRING, "a", "a"));
        maps.put("alias partial", NeoForgeExtraCodecs.aliasedFieldOf(ints, "a", "b"));
        maps.put("xor", xor);
        maps.put("xor partial", NeoForgeExtraCodecs.xor(ints.fieldOf("x"), ints.fieldOf("y")));
        maps.put("alternative", alternative);
        maps.put("map alternative", mapAlternative);
        maps.put("alternative partial", NeoForgeExtraCodecs.withAlternative(ints.fieldOf("x"), ints.fieldOf("y")));
        maps.put("always", always);
        maps.put("dispatch", dispatch);
        maps.forEach((name, map) -> {
            p("extra codec " + name, () -> masked(map) + " keys " + map.keys(JsonOps.INSTANCE).toList());
            for (String text : TEXTS) p("extra codec " + name + " " + text, () -> shown(map.codec().parse(JsonOps.INSTANCE, JsonParser.parseString(text))));
        });
        p("extra codec alias none", () -> masked(NeoForgeExtraCodecs.aliasedFieldOf(Codec.STRING)));
        p("extra codec alias write", () -> written(alias, "q") + " " + written(one, "q"));
        p("extra codec xor write", () -> written(xor, Either.left("q")) + " " + written(xor, Either.right(2)) + " " + written(xor, Either.right(0)));
        p("extra codec alternative write", () -> written(alternative, 2) + " " + written(alternative, -2) + " " + written(mapAlternative, 2) + " " + written(mapAlternative, -2));
        p("extra codec always write", () -> written(always, 2) + " " + written(always, 4) + " " + written(always, 0));
        p("extra codec dispatch write", () -> written(dispatch, Either.left("qq")) + " " + written(dispatch, Either.right(2)) + " " + written(dispatch, Either.right(0)));
        strict();
    }

    static String strictly(com.mojang.serialization.DataResult<?> r) {
        return r.result() + " " + r.error().map(e -> e.message() + " partial " + e.partialValue()) + " " + r.lifecycle();
    }

    /** ExtraCodecs.strictUnboundedMap: what it reads, its errors, what it writes. */
    static void strict() {
        Codec<String> key = Codec.STRING.validate(s -> s.length() > 3 ? com.mojang.serialization.DataResult.error(() -> "long key " + s) : com.mojang.serialization.DataResult.success(s));
        var map = net.minecraft.util.ExtraCodecs.strictUnboundedMap(key, Codec.INT);
        p("text", () -> map + " " + map.equals(net.minecraft.util.ExtraCodecs.strictUnboundedMap(key, Codec.INT)) + " " + (map.keyCodec() == key) + (map.elementCodec() == Codec.INT));
        for (String s : new String[] {"{}", "{\"a\":1,\"b\":2}", "{\"a\":1,\"b\":\"x\"}", "{\"a\":\"x\",\"b\":\"y\"}", "{\"long\":1,\"b\":2}", "{\"long\":\"x\"}", "{\"b\":2,\"long\":1,\"c\":\"z\"}", "[]", "\"x\"", "null", "{\"c\":3,\"a\":1,\"b\":2}"}) {
            p("strict map " + s, () -> strictly(map.parse(JsonOps.INSTANCE, JsonParser.parseString(s))) + " | " + strictly(map.decode(JsonOps.INSTANCE, JsonParser.parseString(s))));
        }
        p("strict map nbt", () -> {
            net.minecraft.nbt.CompoundTag c = new net.minecraft.nbt.CompoundTag();
            c.putInt("a", 5);
            c.putInt("b", 6);
            return strictly(map.parse(net.minecraft.nbt.NbtOps.INSTANCE, c)) + " | " + strictly(map.parse(net.minecraft.nbt.NbtOps.INSTANCE, net.minecraft.nbt.StringTag.valueOf("x")));
        });
        p("strict map written", () -> {
            java.util.Map<String, Integer> m = new java.util.LinkedHashMap<>();
            m.put("b", 2);
            m.put("a", 1);
            java.util.Map<String, Integer> wrong = new java.util.LinkedHashMap<>(m);
            wrong.put("long", 3);
            return strictly(map.encodeStart(JsonOps.INSTANCE, m)) + " | " + strictly(map.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, m)) + " | " + strictly(map.encodeStart(JsonOps.INSTANCE, wrong)) + " | " + strictly(map.encodeStart(JsonOps.INSTANCE, java.util.Map.of())) + " | " + strictly(map.encode(m, JsonOps.INSTANCE, JsonParser.parseString("{\"z\":0}")));
        });
        p("strict map partial", () -> {
            var partial = net.minecraft.util.ExtraCodecs.strictUnboundedMap(key, Codec.INT.listOf());
            return strictly(partial.parse(JsonOps.INSTANCE, JsonParser.parseString("{\"a\":[1,\"x\",2]}")));
        });
        p("strict map stable", () -> {
            var stable = net.minecraft.util.ExtraCodecs.strictUnboundedMap(key, Codec.INT.stable());
            return strictly(stable.parse(JsonOps.INSTANCE, JsonParser.parseString("{\"a\":1}"))) + strictly(stable.stable().parse(JsonOps.INSTANCE, JsonParser.parseString("{\"a\":1}")));
        });
    }

    static <A> String written(MapCodec<A> map, A value) {
        return shown(map.codec().encodeStart(JsonOps.INSTANCE, value));
    }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
