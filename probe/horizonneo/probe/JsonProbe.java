package horizonneo.probe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import com.google.gson.internal.LazilyParsedNumber;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.ListBuilder;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

import static horizonneo.probe.CodecRunProbe.r;
import static horizonneo.probe.GameProbe.p;

/**
 * Gson's elements and DataFixerUpper's JsonOps, as GameProbe observes the rest (see there): the values an element gives
 * as each type, its text, equality and hash; plain JSON read; what JsonOps answers for each, its builders, and codecs run
 * through it. No server needed.
 */
final class JsonProbe {
    private JsonProbe() {}

    static final JsonOps OPS = JsonOps.INSTANCE;

    static final String[] TEXTS = {"null", "true", "false", "0", "-0", "1", "-7", "3.7", "-3.7", "1e3", "1E+2", "25e-1", "1e400", "-1.5e-400", "2147483647", "2147483648", "-2147483649", "9223372036854775807", "9223372036854775808",
        "-9223372036854775809", "123456789012345678901234567890.5", "12345678901234567890e-3", "1.25e19", "4e18", "0.1", "16777217", "100000000000000000000000", "\"\"", "\"a\"", "\"5\"", "\"-12\"", "\"2.5\"", "\"true\"", "\"TRUE\"",
        "\"a\\\"b\\\\c\\/d\\b\\f\\n\\r\\t\\u0001\\u001f\\u00e9\\u2028\\u2029\\ud83d\\ude00'<>&=\"", "[]", "[1]", "[null]", "[1,2.5,\"x\",null,[true],{\"k\":[]}]", "[\"7\"]", "[\"\"]", "[[3]]", "{}", "{\"a\":1}", "{\"a\":1,\"b\":\"x\",\"c\":null}", "{\"b\":2,\"a\":1,\"b\":3}",
        " { \"a\" : [ 1 , 2 ] ,\n\t\"\" : { \"q\\n\" : false } } ", "{\"a\":{\"a\":{\"a\":null}}}"};

    static JsonElement e(String text) {
        return JsonParser.parseString(text);
    }

    record Machine(String id, int count, Optional<Double> chance, List<Long> parts) {}

    static final Codec<Machine> MACHINE = RecordCodecBuilder.create(i -> i.group(Codec.STRING.fieldOf("id").forGetter(Machine::id), Codec.INT.optionalFieldOf("count", 1).forGetter(Machine::count),
        Codec.DOUBLE.optionalFieldOf("chance").forGetter(Machine::chance), Codec.LONG.listOf().fieldOf("parts").orElse(List.of()).forGetter(Machine::parts)).apply(i, Machine::new));

    static void run() {
        elements();
        ops();
        builders();
        codecs();
    }

    static String kind(Object o) {
        return o == null ? "null" : o.getClass().getSimpleName();
    }

    static void elements() {
        for (String t : TEXTS) {
            String n = "json " + t;
            p(n, () -> e(t) + " " + kind(e(t)) + " " + e(t).isJsonNull() + e(t).isJsonPrimitive() + e(t).isJsonArray() + e(t).isJsonObject() + " " + e(t).equals(e(t)) + " " + (e(t).hashCode() == e(t).hashCode()) + " " + (e(t).deepCopy() == e(t)) + " " + e(t).deepCopy());
            p(n + " hash", () -> e(t).isJsonNull() || t.contains("null") ? "the class's" : e(t).hashCode() + "");
            p(n + " string", () -> e(t).getAsString());
            p(n + " boolean", () -> e(t).getAsBoolean() + "");
            p(n + " number", () -> e(t).getAsNumber() + " " + kind(e(t).getAsNumber()) + " " + e(t).getAsNumber().equals(e(t).getAsNumber()) + " " + e(t).getAsNumber().hashCode());
            p(n + " int", () -> e(t).getAsInt() + "");
            p(n + " long", () -> e(t).getAsLong() + "");
            p(n + " short", () -> e(t).getAsShort() + "");
            p(n + " byte", () -> e(t).getAsByte() + "");
            p(n + " float", () -> Float.floatToRawIntBits(e(t).getAsFloat()) + "");
            p(n + " double", () -> Double.doubleToRawLongBits(e(t).getAsDouble()) + "");
            p(n + " char", () -> (int) e(t).getAsCharacter() + "");
            p(n + " object", () -> e(t).getAsJsonObject() + "");
            p(n + " array", () -> e(t).getAsJsonArray() + "");
            p(n + " primitive", () -> e(t).getAsJsonPrimitive() + " " + e(t).getAsJsonPrimitive().isBoolean() + e(t).getAsJsonPrimitive().isNumber() + e(t).getAsJsonPrimitive().isString());
            p(n + " null", () -> e(t).getAsJsonNull() + "");
        }
        Number[] numbers = {5, 5L, (short) 5, (byte) 5, 5.0, 5.0f, 5.5, 5.5f, -1, -1L, -1.0, 0, 0.0, -0.0, 0.1, 0.1f, Double.NaN, Float.NaN, Double.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, Long.MAX_VALUE, (double) Long.MAX_VALUE, 1L << 40, 4.9e-324, 1e21,
            new LazilyParsedNumber("5"), new LazilyParsedNumber("5.0"), new java.util.concurrent.atomic.AtomicInteger(5)};
        for (int i = 0; i < numbers.length; i++) {
            JsonPrimitive a = new JsonPrimitive(numbers[i]);
            p("json number " + i, () -> a + " " + a.hashCode() + " " + a.getAsString() + " " + a.getAsInt() + " " + a.getAsLong() + " " + a.getAsDouble() + " " + a.getAsFloat() + " " + a.getAsShort() + " " + a.getAsByte());
            p("json number equal " + i, () -> {
                StringBuilder s = new StringBuilder();
                for (Number other : numbers) s.append(a.equals(new JsonPrimitive(other)) ? 1 : 0);
                return s.append(' ').append(a.equals(new JsonPrimitive("5"))).append(a.equals(null)).append(a.equals(JsonNull.INSTANCE)).toString();
            });
        }
        for (String t : new String[] {"abc", "", "05", "+5", "5.", ".5", "1e", "-", "0x10", "1_0", "-NaN", "Infinity", "-Infinity"}) {
            p("json lazy " + t, () -> new JsonPrimitive(new LazilyParsedNumber(t)) + " " + new LazilyParsedNumber(t).equals(new LazilyParsedNumber(t)));
        }
        p("json lazy numbers", () -> {
            StringBuilder s = new StringBuilder();
            for (String t : new String[] {"5", "+5", "05", "5.", ".5", "-.5", "+1.5e1", "1e63", "1e64", "3e65", "184467440737095516165", "-184467440737095516165.9", "1234567890123456789012345e-20", "1e-2147483647", "000000000000000000000012e1"}) {
                LazilyParsedNumber n = new LazilyParsedNumber(t);
                s.append(t).append('=').append(n.intValue()).append(',').append(n.longValue()).append(',').append(n.shortValue()).append(',').append(n.byteValue()).append(' ');
            }
            return s.toString();
        });
        p("json primitives", () -> new JsonPrimitive('x') + " " + new JsonPrimitive('x').isString() + " " + new JsonPrimitive("5").equals(new JsonPrimitive("5")) + " " + new JsonPrimitive(true).hashCode() + " " + new JsonPrimitive("ab").hashCode() + " " + new JsonPrimitive(true).equals(new JsonPrimitive("true"))
            + " " + new JsonPrimitive(new LazilyParsedNumber("5")).equals(new JsonPrimitive(5)) + new JsonPrimitive(5).equals(new JsonPrimitive(new LazilyParsedNumber("5"))));
        p("json primitive null", () -> new JsonPrimitive((String) null) + "");
        p("json object", () -> {
            JsonObject o = new JsonObject();
            o.addProperty("s", "t");
            o.addProperty("n", 5);
            o.addProperty("b", true);
            o.addProperty("c", 'c');
            o.add("z", null);
            o.addProperty("y", (String) null);
            String before = o + " " + o.size() + o.isEmpty() + o.has("s") + o.has("no") + o.get("no") + o.get("z") + " " + o.keySet() + " " + o.entrySet();
            JsonElement gone = o.remove("n"), none = o.remove("no");
            o.addProperty("n", 6L);
            o.addProperty("s", "again");
            return before + " | " + gone + none + " " + o + " " + o.getAsJsonPrimitive("s") + o.getAsJsonPrimitive("no") + " " + new JsonObject().isEmpty() + new JsonObject().equals(new JsonObject()) + new JsonObject().hashCode();
        });
        p("json object null name", () -> {
            JsonObject o = new JsonObject();
            String s = o.get(null) + " " + o.has(null) + " " + o.remove(null);
            try {
                o.add(null, JsonNull.INSTANCE);
            } catch (NullPointerException e) {
                s += " " + e.getMessage();
            }
            return s;
        });
        p("json object order", () -> e("{\"a\":1,\"b\":2}").equals(e("{\"b\":2,\"a\":1}")) + " " + (e("{\"a\":1,\"b\":2}").hashCode() == e("{\"b\":2,\"a\":1}").hashCode()) + " " + e("[1,2]").equals(e("[2,1]")) + " " + e("{\"a\":1}").equals(e("{\"a\":1.0}")));
        p("json object copy", () -> {
            JsonObject o = e("{\"a\":[1],\"b\":{}}").getAsJsonObject(), copy = o.deepCopy();
            o.getAsJsonArray("a").add(2);
            o.getAsJsonObject("b").addProperty("k", 1);
            return o + " " + copy;
        });
        p("json object other kind", () -> e("{\"a\":[1]}").getAsJsonObject().getAsJsonArray("a") + " " + e("{\"a\":[1]}").getAsJsonObject().getAsJsonArray("b"));
        p("json array", () -> {
            JsonArray a = new JsonArray(3);
            a.add(1);
            a.add("s");
            a.add(true);
            a.add('c');
            a.add((JsonElement) null);
            a.add((Number) null);
            JsonElement was = a.set(1, null), gone = a.remove(0);
            boolean had = a.remove(new JsonPrimitive(true)), not = a.remove(new JsonPrimitive(9));
            JsonArray b = new JsonArray();
            b.addAll(a);
            b.add(a);
            List<String> seen = new ArrayList<>();
            for (JsonElement x : b) seen.add(String.valueOf(x));
            return a + " " + was + gone + had + not + " " + a.contains(JsonNull.INSTANCE) + a.contains(new JsonPrimitive("c")) + " " + b + b.size() + b.isEmpty() + b.get(3) + seen;
        });
        p("json array none", () -> new JsonArray().get(0) + "");
        p("json array empty as string", () -> new JsonArray().getAsString());
        p("json array two as string", () -> e("[1,2]").getAsString());
        p("json exceptions", () -> new JsonParseException("m") + " " + new JsonParseException("m", new IllegalStateException("c")).getCause() + " " + new JsonSyntaxException(new IllegalStateException("c")) + " " + (new JsonSyntaxException("x") instanceof JsonParseException));
    }

    static void ops() {
        p("json ops", () -> OPS + " " + OPS.empty() + (OPS.empty() == JsonNull.INSTANCE) + " " + OPS.emptyMap() + " " + OPS.emptyList() + " " + OPS.compressMaps());
        p("json ops create", () -> OPS.createByte((byte) 3) + " " + OPS.createShort((short) 4) + " " + OPS.createInt(5) + " " + OPS.createLong(6) + " " + OPS.createFloat(1.5f) + " " + OPS.createDouble(2.25) + " " + OPS.createBoolean(true) + " " + OPS.createString("a\"b") + " " + OPS.createNumeric(7)
            + " " + OPS.createIntList(IntStream.of(1, 2)) + OPS.createLongList(LongStream.of(3)) + OPS.createByteList(ByteBuffer.wrap(new byte[] {4, 5})) + " " + OPS.createList(Stream.of(e("1"), e("null"), e("\"x\""))) + " " + OPS.createList(Stream.empty())
            + " " + OPS.createMap(Stream.of(Pair.of(e("\"k\""), e("1")), Pair.of(e("5"), e("2")), Pair.of(e("\"k\""), e("null")))));
        for (String t : TEXTS) {
            String n = "json ops " + t;
            p(n + " values", () -> r(OPS.getNumberValue(e(t))) + " " + kind(OPS.getNumberValue(e(t)).result().orElse(null)) + " | " + r(OPS.getBooleanValue(e(t))) + " | " + r(OPS.getStringValue(e(t))));
            p(n + " map", () -> r(OPS.getMapValues(e(t)).map(s -> s.map(x -> x.getFirst() + "=" + x.getSecond() + kind(x.getSecond())).toList())) + " | " + r(OPS.getMapEntries(e(t)).map(c -> {
                List<String> seen = new ArrayList<>();
                c.accept((k, v) -> seen.add(k + "=" + v + kind(v)));
                return seen;
            })) + " | " + r(OPS.getMap(e(t)).map(m -> m + " " + m.get("a") + kind(m.get("c")) + m.get(e("\"b\"")) + m.entries().map(x -> x.getFirst() + "=" + kind(x.getSecond())).toList())));
            p(n + " list", () -> r(OPS.getStream(e(t)).map(s -> s.map(x -> x + kind(x)).toList())) + " | " + r(OPS.getList(e(t)).map(c -> {
                List<String> seen = new ArrayList<>();
                c.accept(x -> seen.add(x + kind(x)));
                return seen;
            })) + " | " + r(OPS.getIntStream(e(t)).map(s -> s.boxed().toList())) + " | " + r(OPS.getLongStream(e(t)).map(s -> s.boxed().toList())) + " | " + r(OPS.getByteBuffer(e(t)).map(CodecRunProbe::bytes)));
            p(n + " merge", () -> r(OPS.mergeToList(e(t), e("9"))) + " | " + r(OPS.mergeToList(e(t), List.of(e("9"), e("null"), e("{}")))) + " | " + r(OPS.mergeToMap(e(t), e("\"a\""), e("9"))) + " | " + r(OPS.mergeToMap(e(t), e("5"), e("9")))
                + " | " + r(OPS.mergeToPrimitive(e(t), e("9"))) + " | " + r(OPS.mergeToPrimitive(e("null"), e(t))));
            p(n + " merge map", () -> {
                Map<JsonElement, JsonElement> m = new LinkedHashMap<>();
                m.put(e("\"b\""), e("8"));
                m.put(e("\"zz\""), e("null"));
                Map<JsonElement, JsonElement> bad = new LinkedHashMap<>(m);
                bad.put(e("7"), e("1"));
                bad.put(e("[]"), e("1"));
                return r(OPS.mergeToMap(e(t), m)) + " | " + r(OPS.mergeToMap(e(t), bad)) + " | " + r(OPS.mergeToMap(e(t), MapLike.forMap(m, OPS))) + " | " + r(OPS.mergeToMap(e(t), Map.of()));
            });
            p(n + " remove", () -> {
                JsonElement x = e(t), a = OPS.remove(x, "a"), b = OPS.remove(x, "no");
                return a + " " + (a == x) + " " + b + " " + (b == x) + " | " + r(OPS.get(x, "a")) + " | " + r(OPS.getGeneric(x, e("\"zz\""))) + " | " + OPS.set(x, "c", e("3")) + " | " + OPS.update(x, "a", y -> e("\"u\""));
            });
        }
    }

    static void builders() {
        for (String prefix : new String[] {"null", "{}", "{\"a\":0,\"z\":1}", "[1]", "3"}) {
            p("json map builder " + prefix, () -> {
                RecordBuilder<JsonElement> b = OPS.mapBuilder();
                DataResult<JsonElement> first = b.add("a", e("1")).add("b", e("null")).add(e("\"c\""), e("[]")).build(e(prefix));
                DataResult<JsonElement> second = b.add("d", DataResult.success(e("4"))).build(e(prefix));
                return r(first) + " | " + r(second) + " " + (b.ops() == OPS);
            });
            p("json list builder " + prefix, () -> {
                ListBuilder<JsonElement> b = OPS.listBuilder();
                DataResult<JsonElement> first = b.add(e("1")).add(e("null")).build(e(prefix));
                DataResult<JsonElement> second = b.add(DataResult.success(e("4"))).build(e(prefix));
                return r(first) + " | " + r(second) + " " + (b.ops() == OPS);
            });
        }
        p("json map builder none", () -> r(OPS.mapBuilder().add("a", e("1")).build((JsonElement) null)) + " | " + r(OPS.mapBuilder().add("a", e("1")).build(DataResult.error(() -> "no prefix"))));
        p("json map builder errors", () -> r(OPS.mapBuilder().add("a", DataResult.error(() -> "bad a")).add("b", DataResult.error(() -> "half b", e("8"))).add(e("5"), e("1")).build(OPS.empty())) + " | "
            + r(OPS.mapBuilder().add("a", DataResult.error(() -> "bad a")).add("b", DataResult.error(() -> "half b", e("8"))).build(e("{\"q\":1}"))) + " | "
            + r(OPS.mapBuilder().add(DataResult.success(e("\"k\"")), DataResult.success(e("2"))).withErrorsFrom(DataResult.error(() -> "from")).mapError(m -> m + "!").setLifecycle(Lifecycle.experimental()).build(OPS.empty())));
        p("json list builder errors", () -> r(OPS.listBuilder().add(DataResult.error(() -> "e1")).add(e("2")).add(DataResult.error(() -> "half", e("9"))).build(OPS.empty())) + " | " + r(OPS.listBuilder().withErrorsFrom(DataResult.error(() -> "w")).mapError(m -> m + "?").add(e("2")).build(e("[0]"))));
    }

    static void codecs() {
        for (String t : new String[] {"{\"id\":\"x\"}", "{\"id\":\"x\",\"count\":3,\"chance\":0.25,\"parts\":[1,2.9,1e3]}", "{\"id\":\"x\",\"count\":null,\"chance\":null,\"parts\":null}", "{\"count\":3}", "{}", "[]", "\"x\"", "{\"id\":3,\"count\":\"x\",\"chance\":\"y\",\"parts\":[1,\"z\"]}", "{\"id\":\"x\",\"parts\":[1,null]}"}) {
            p("json codec " + t, () -> r(MACHINE.parse(OPS, e(t))));
            p("json codec list " + t, () -> r(MACHINE.listOf().parse(OPS, e("[" + t + "," + t + "]"))) + " | " + r(Codec.unboundedMap(Codec.STRING, MACHINE).parse(OPS, e("{\"k\":" + t + "}"))));
        }
        p("json codec encode", () -> r(MACHINE.encodeStart(OPS, new Machine("x", 1, Optional.empty(), List.of()))) + " | " + r(MACHINE.encodeStart(OPS, new Machine("x", 2, Optional.of(0.5), List.of(1L, 2L)))) + " | " + r(MACHINE.encode(new Machine("x", 2, Optional.of(0.5), List.of(1L, 2L)), OPS, e("{\"id\":0,\"q\":1}")))
            + " | " + r(MACHINE.encode(new Machine("x", 2, Optional.empty(), List.of()), OPS, e("[]"))) + " | " + r(MACHINE.listOf().encodeStart(OPS, List.of(new Machine("y", 1, Optional.empty(), List.of())))));
        Codec<?>[] codecs = {Codec.BOOL, Codec.BYTE, Codec.SHORT, Codec.INT, Codec.LONG, Codec.FLOAT, Codec.DOUBLE, Codec.STRING, Codec.INT.listOf(), Codec.unboundedMap(Codec.STRING, Codec.INT)};
        for (Codec<?> c : codecs) for (String t : TEXTS) p("json " + c + " " + t, () -> r(c.parse(OPS, e(t))) + " | " + r(c.decode(OPS, e(t))));
    }
}
