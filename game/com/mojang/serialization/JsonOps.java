package com.mojang.serialization;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * The stand-in for DataFixerUpper's JsonOps (MIT): what a codec writes JSON with and reads it from, its text "JSON". Its
 * empty value is JsonNull; a null member or element is read as none (Java's null); lists and maps merged are new ones,
 * the prefix's first. Observed against it (`standins`, JsonProbe). Compressed maps (COMPRESSED, KeyCompressor) and
 * converting to other ops aren't modelled.
 */
public class JsonOps implements DynamicOps<JsonElement> {
    public static final JsonOps INSTANCE = new JsonOps(false);

    protected JsonOps(boolean compressed) {
        if (compressed) throw new UnsupportedOperationException("compressed JSON isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public JsonElement empty() {
        return JsonNull.INSTANCE;
    }

    @Override
    public <U> U convertTo(DynamicOps<U> outOps, JsonElement input) {
        throw new UnsupportedOperationException("converting JSON to other ops isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public DataResult<Number> getNumberValue(JsonElement input) {
        if (input instanceof JsonPrimitive p && p.isNumber()) return DataResult.success(p.getAsNumber());
        return DataResult.error(() -> "Not a number: " + input);
    }

    @Override
    public JsonElement createNumeric(Number i) {
        return new JsonPrimitive(i);
    }

    @Override
    public DataResult<Boolean> getBooleanValue(JsonElement input) {
        if (input instanceof JsonPrimitive p && p.isBoolean()) return DataResult.success(p.getAsBoolean());
        return DataResult.error(() -> "Not a boolean: " + input);
    }

    @Override
    public JsonElement createBoolean(boolean value) {
        return new JsonPrimitive(value);
    }

    @Override
    public DataResult<String> getStringValue(JsonElement input) {
        if (input instanceof JsonPrimitive p && p.isString()) return DataResult.success(p.getAsString());
        return DataResult.error(() -> "Not a string: " + input);
    }

    @Override
    public JsonElement createString(String value) {
        return new JsonPrimitive(value);
    }

    @Override
    public DataResult<JsonElement> mergeToList(JsonElement list, JsonElement value) {
        if (!(list instanceof JsonArray) && list != empty()) return DataResult.error(() -> "mergeToList called with not a list: " + list, list);
        JsonArray result = horizonArray(list);
        result.add(value);
        return DataResult.success(result);
    }

    @Override
    public DataResult<JsonElement> mergeToList(JsonElement list, List<JsonElement> values) {
        if (!(list instanceof JsonArray) && list != empty()) return DataResult.error(() -> "mergeToList called with not a list: " + list, list);
        JsonArray result = horizonArray(list);
        values.forEach(result::add);
        return DataResult.success(result);
    }

    @Override
    public DataResult<JsonElement> mergeToMap(JsonElement map, JsonElement key, JsonElement value) {
        if (!(map instanceof JsonObject) && map != empty()) return DataResult.error(() -> "mergeToMap called with not a map: " + map, map);
        if (!horizonString(key)) return DataResult.error(() -> "key is not a string: " + key, map);
        JsonObject output = horizonObject(map);
        output.add(key.getAsString(), value);
        return DataResult.success(output);
    }

    @Override
    public DataResult<JsonElement> mergeToMap(JsonElement map, MapLike<JsonElement> values) {
        if (!(map instanceof JsonObject) && map != empty()) return DataResult.error(() -> "mergeToMap called with not a map: " + map, map);
        JsonObject output = horizonObject(map);
        List<JsonElement> missed = new ArrayList<>();
        values.entries().forEach(entry -> {
            JsonElement key = entry.getFirst();
            if (horizonString(key)) output.add(key.getAsString(), entry.getSecond());
            else missed.add(key);
        });
        if (!missed.isEmpty()) return DataResult.error(() -> "some keys are not strings: " + missed, output);
        return DataResult.success(output);
    }

    @Override
    public DataResult<Stream<Pair<JsonElement, JsonElement>>> getMapValues(JsonElement input) {
        if (!(input instanceof JsonObject object)) return DataResult.error(() -> "Not a JSON object: " + input);
        return DataResult.success(object.entrySet().stream().map(e -> Pair.of(new JsonPrimitive(e.getKey()), horizonNone(e.getValue()))));
    }

    @Override
    public DataResult<Consumer<BiConsumer<JsonElement, JsonElement>>> getMapEntries(JsonElement input) {
        if (!(input instanceof JsonObject object)) return DataResult.error(() -> "Not a JSON object: " + input);
        return DataResult.success(consumer -> {
            for (Map.Entry<String, JsonElement> e : object.entrySet()) consumer.accept(createString(e.getKey()), horizonNone(e.getValue()));
        });
    }

    @Override
    public DataResult<MapLike<JsonElement>> getMap(JsonElement input) {
        if (!(input instanceof JsonObject object)) return DataResult.error(() -> "Not a JSON object: " + input);
        return DataResult.success(new MapLike<JsonElement>() {
            @Override
            public JsonElement get(JsonElement key) {
                return horizonNone(object.get(key.getAsString()));
            }

            @Override
            public JsonElement get(String key) {
                return horizonNone(object.get(key));
            }

            /** Observed: a null member is JsonNull here, as nowhere else. */
            @Override
            public Stream<Pair<JsonElement, JsonElement>> entries() {
                return object.entrySet().stream().map(e -> Pair.of(new JsonPrimitive(e.getKey()), e.getValue()));
            }

            @Override
            public String toString() {
                return "MapLike[" + object + "]";
            }
        });
    }

    @Override
    public JsonElement createMap(Stream<Pair<JsonElement, JsonElement>> map) {
        JsonObject result = new JsonObject();
        map.forEach(p -> result.add(p.getFirst().getAsString(), p.getSecond()));
        return result;
    }

    @Override
    public DataResult<Stream<JsonElement>> getStream(JsonElement input) {
        if (!(input instanceof JsonArray array)) return DataResult.error(() -> "Not a json array: " + input);
        return DataResult.success(StreamSupport.stream(array.spliterator(), false).map(JsonOps::horizonNone));
    }

    @Override
    public DataResult<Consumer<Consumer<JsonElement>>> getList(JsonElement input) {
        if (!(input instanceof JsonArray array)) return DataResult.error(() -> "Not a json array: " + input);
        return DataResult.success(consumer -> {
            for (JsonElement e : array) consumer.accept(horizonNone(e));
        });
    }

    @Override
    public JsonElement createList(Stream<JsonElement> input) {
        JsonArray result = new JsonArray();
        input.forEach(result::add);
        return result;
    }

    @Override
    public JsonElement remove(JsonElement input, String key) {
        if (!(input instanceof JsonObject object)) return input;
        JsonObject result = new JsonObject();
        for (Map.Entry<String, JsonElement> e : object.entrySet()) {
            if (!Objects.equals(e.getKey(), key)) result.add(e.getKey(), e.getValue());
        }
        return result;
    }

    @Override
    public String toString() {
        return "JSON";
    }

    @Override
    public ListBuilder<JsonElement> listBuilder() {
        return new ArrayBuilder();
    }

    @Override
    public boolean compressMaps() {
        return false;
    }

    @Override
    public RecordBuilder<JsonElement> mapBuilder() {
        return new JsonRecordBuilder(this);
    }

    /** A null member or element, as none. */
    private static JsonElement horizonNone(JsonElement element) {
        return element instanceof JsonNull ? null : element;
    }

    private static boolean horizonString(JsonElement key) {
        return key instanceof JsonPrimitive p && p.isString();
    }

    /** A new array with a list's elements, none for the empty value. */
    private static JsonArray horizonArray(JsonElement list) {
        JsonArray result = new JsonArray();
        if (list instanceof JsonArray array) result.addAll(array);
        return result;
    }

    /** A new object with a map's members, none for the empty value. */
    private static JsonObject horizonObject(JsonElement map) {
        JsonObject result = new JsonObject();
        if (map instanceof JsonObject object) {
            for (Map.Entry<String, JsonElement> e : object.entrySet()) result.add(e.getKey(), e.getValue());
        }
        return result;
    }

    /** Observed: the builder's elements after a list prefix's, its ops INSTANCE. */
    private static final class ArrayBuilder implements ListBuilder<JsonElement> {
        private DataResult<JsonArray> builder = DataResult.success(new JsonArray(), Lifecycle.stable());

        @Override
        public DynamicOps<JsonElement> ops() {
            return INSTANCE;
        }

        @Override
        public ListBuilder<JsonElement> add(JsonElement value) {
            builder = builder.map(b -> {
                b.add(value);
                return b;
            });
            return this;
        }

        @Override
        public ListBuilder<JsonElement> add(DataResult<JsonElement> value) {
            builder = builder.apply2stable((b, element) -> {
                b.add(element);
                return b;
            }, value);
            return this;
        }

        @Override
        public ListBuilder<JsonElement> withErrorsFrom(DataResult<?> result) {
            builder = builder.flatMap(r -> result.map(v -> r));
            return this;
        }

        @Override
        public ListBuilder<JsonElement> mapError(UnaryOperator<String> onError) {
            builder = builder.mapError(onError);
            return this;
        }

        @Override
        public DataResult<JsonElement> build(JsonElement prefix) {
            DataResult<JsonElement> result = builder.flatMap(b -> {
                if (!(prefix instanceof JsonArray) && prefix != ops().empty()) return DataResult.error(() -> "Cannot append a list to not a list: " + prefix, prefix);
                JsonArray array = horizonArray(prefix);
                array.addAll(b);
                return DataResult.success(array, Lifecycle.stable());
            });
            builder = DataResult.success(new JsonArray(), Lifecycle.stable());
            return result;
        }
    }

    /** Observed: the builder's members after an object prefix's, or alone for the empty value (or none). */
    private static final class JsonRecordBuilder extends RecordBuilder.AbstractStringBuilder<JsonElement, JsonObject> {
        JsonRecordBuilder(JsonOps ops) {
            super(ops);
        }

        @Override
        protected JsonObject initBuilder() {
            return new JsonObject();
        }

        @Override
        protected JsonObject append(String key, JsonElement value, JsonObject builder) {
            builder.add(key, value);
            return builder;
        }

        @Override
        protected DataResult<JsonElement> build(JsonObject builder, JsonElement prefix) {
            if (prefix == null || prefix instanceof JsonNull) return DataResult.success(builder);
            if (!(prefix instanceof JsonObject)) return DataResult.error(() -> "mergeToMap called with not a map: " + prefix, prefix);
            JsonObject result = horizonObject(prefix);
            for (Map.Entry<String, JsonElement> e : builder.entrySet()) result.add(e.getKey(), e.getValue());
            return DataResult.success(result);
        }
    }
}
