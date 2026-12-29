package net.neoforged.neoforge.common;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.Function;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * The stand-in for NeoForge's ModConfigSpec (decision 3): a mod's config values, by path. Once loaded (the bridge loads
 * the configs a mod registered, HorizonModContainer), each value is its default, as a new world's config file has it;
 * the player's values in Horizon's settings aren't read yet. Observed (`standins --horizon-src`).
 */
public class ModConfigSpec implements net.neoforged.fml.config.IConfigSpec {
    final List<ConfigValue<?>> values;
    /** The comments of the levels pushed, by path. */
    final java.util.Map<List<String>, String> levelComments;
    private boolean loaded;

    private ModConfigSpec(List<ConfigValue<?>> values, java.util.Map<List<String>, String> levelComments) {
        this.values = values;
        this.levelComments = levelComments;
    }

    @Override
    public boolean isEmpty() {
        return values.isEmpty();
    }

    public boolean isLoaded() {
        return loaded;
    }

    /** Its file in `config/`, once Horizon read it there; null: there is none, nothing is kept. */
    private String horizonFile;

    void horizonIn(String file) {
        horizonFile = file;
    }

    /** Its file written again with the values it has now (HorizonConfigToml), by Horizon's side ("configsave", bridge.rs), which reads it again as it does one the player changed. */
    public void save() {
        if (horizonFile != null) net.minecraft.world.level.HorizonAsk.ask("configsave " + horizonFile + "\n" + HorizonConfigToml.write(this, true));
    }

    /** The bridge's: the config loaded, each value its default. Not the game's API. */
    public void horizonLoad() {
        loaded = true;
        for (ConfigValue<?> v : values) v.horizonReset();
    }

    /**
     * The bridge's: the config loaded from its file's text, as NeoForge reads and corrects it (HorizonConfigToml): a value
     * missing or not valid is its default. A reload clears what was read. Not the game's API.
     */
    public void horizonLoad(String file, String text) {
        horizonIn(file);
        horizonLoad(text);
    }

    public void horizonLoad(String text) {
        java.util.Map<List<String>, Object> read = HorizonConfigToml.read(text);
        loaded = true;
        for (ConfigValue<?> v : values) v.horizonLoad(read == null ? null : read.get(v.path));
    }

    /** The text NeoForge writes for this config's new file (HorizonConfigToml). Not the game's API. */
    public String horizonDefaultText() {
        return HorizonConfigToml.write(this, false);
    }

    public static class Builder {
        private final List<String> path = new ArrayList<>();
        private final List<ConfigValue<?>> values = new ArrayList<>();
        private final java.util.Map<List<String>, String> levelComments = new java.util.LinkedHashMap<>();
        private String comment;

        public Builder() {}

        public Builder comment(String comment) {
            this.comment = comment;
            return this;
        }

        public Builder comment(String... comment) {
            this.comment = String.join("\n", comment);
            return this;
        }

        public Builder translation(String key) {
            return this;
        }

        public Builder worldRestart() {
            return this;
        }

        public Builder gameRestart() {
            return this;
        }

        public Builder push(String name) {
            for (String part : name.split("\\.")) path.add(part);
            if (comment != null) levelComments.put(List.copyOf(path), comment);
            comment = null;
            return this;
        }

        public Builder push(List<String> names) {
            path.addAll(names);
            if (comment != null) levelComments.put(List.copyOf(path), comment);
            comment = null;
            return this;
        }

        /** Observed: popping more than was pushed says so. */
        public Builder pop() {
            return pop(1);
        }

        public Builder pop(int count) {
            if (count > path.size()) throw new IllegalArgumentException("Attempted to pop " + count + " elements when we only had: " + path);
            for (int i = 0; i < count; i++) path.remove(path.size() - 1);
            return this;
        }

        /** Observed: a default its validator refuses isn't refused here (a config file holding it would be corrected). */
        private <T, V extends ConfigValue<T>> V add(V value) {
            value.comment = comment;
            comment = null;
            values.add(value);
            return value;
        }

        private List<String> at(List<String> names) {
            List<String> full = new ArrayList<>(path);
            full.addAll(names);
            return List.copyOf(full);
        }

        private static List<String> split(String path) {
            return List.of(path.split("\\."));
        }

        /** A config made from its values by its own class, and its spec (observed: LoadProbe). */
        public <T> org.apache.commons.lang3.tuple.Pair<T, ModConfigSpec> configure(Function<Builder, T> consumer) {
            T made = consumer.apply(this);
            return org.apache.commons.lang3.tuple.Pair.of(made, build());
        }

        public <T> ConfigValue<T> define(String path, T defaultValue) {
            return define(split(path), defaultValue);
        }

        public <T> ConfigValue<T> define(List<String> path, T defaultValue) {
            return define(path, defaultValue, o -> o != null && defaultValue.getClass().isInstance(o));
        }

        public <T> ConfigValue<T> define(String path, T defaultValue, Predicate<Object> validator) {
            return define(split(path), defaultValue, validator);
        }

        public <T> ConfigValue<T> define(List<String> path, T defaultValue, Predicate<Object> validator) {
            return define(path, () -> defaultValue, validator);
        }

        public <T> ConfigValue<T> define(String path, Supplier<T> defaultSupplier, Predicate<Object> validator) {
            return define(split(path), defaultSupplier, validator);
        }

        public <T> ConfigValue<T> define(List<String> path, Supplier<T> defaultSupplier, Predicate<Object> validator) {
            return add(new ConfigValue<>(this, at(path), defaultSupplier, validator));
        }

        public <T> ConfigValue<T> define(List<String> path, Supplier<T> defaultSupplier, Predicate<Object> validator, Class<?> clazz) {
            return define(path, defaultSupplier, validator);
        }

        public BooleanValue define(String path, boolean defaultValue) {
            return define(split(path), defaultValue);
        }

        public BooleanValue define(List<String> path, boolean defaultValue) {
            return define(path, () -> defaultValue);
        }

        public BooleanValue define(String path, Supplier<Boolean> defaultSupplier) {
            return define(split(path), defaultSupplier);
        }

        public BooleanValue define(List<String> path, Supplier<Boolean> defaultSupplier) {
            return add(new BooleanValue(this, at(path), defaultSupplier));
        }

        private <T, V extends ConfigValue<T>> V ranged(V value, T min, T max) {
            value.range = new Object[] {min, max};
            return add(value);
        }

        public <V extends Comparable<? super V>> ConfigValue<V> defineInRange(String path, V defaultValue, V min, V max, Class<V> clazz) {
            return defineInRange(split(path), defaultValue, min, max, clazz);
        }

        public <V extends Comparable<? super V>> ConfigValue<V> defineInRange(List<String> path, V defaultValue, V min, V max, Class<V> clazz) {
            Supplier<V> given = () -> defaultValue;
            return defineInRange(path, given, min, max, clazz);
        }

        public <V extends Comparable<? super V>> ConfigValue<V> defineInRange(String path, Supplier<V> defaultSupplier, V min, V max, Class<V> clazz) {
            return defineInRange(split(path), defaultSupplier, min, max, clazz);
        }

        /** Observed (LoadProbe): ends the wrong way round are refused. */
        public <V extends Comparable<? super V>> ConfigValue<V> defineInRange(List<String> path, Supplier<V> defaultSupplier, V min, V max, Class<V> clazz) {
            if (min.compareTo(max) > 0) throw new IllegalArgumentException("Range min must be less then max.");
            return ranged(new ConfigValue<>(this, at(path), defaultSupplier, o -> clazz.isInstance(o) && clazz.cast(o).compareTo(min) >= 0 && clazz.cast(o).compareTo(max) <= 0), min, max);
        }

        public IntValue defineInRange(String path, int defaultValue, int min, int max) {
            return defineInRange(split(path), defaultValue, min, max);
        }

        public IntValue defineInRange(List<String> path, int defaultValue, int min, int max) {
            return defineInRange(path, () -> defaultValue, min, max);
        }

        public IntValue defineInRange(String path, Supplier<Integer> defaultSupplier, int min, int max) {
            return defineInRange(split(path), defaultSupplier, min, max);
        }

        public IntValue defineInRange(List<String> path, Supplier<Integer> defaultSupplier, int min, int max) {
            if (min > max) throw new IllegalArgumentException("Range min must be less then max.");
            return ranged(new IntValue(this, at(path), defaultSupplier, o -> o instanceof Integer i && i >= min && i <= max), min, max);
        }

        public LongValue defineInRange(String path, long defaultValue, long min, long max) {
            return defineInRange(split(path), defaultValue, min, max);
        }

        public LongValue defineInRange(List<String> path, long defaultValue, long min, long max) {
            return defineInRange(path, () -> defaultValue, min, max);
        }

        public LongValue defineInRange(String path, Supplier<Long> defaultSupplier, long min, long max) {
            return defineInRange(split(path), defaultSupplier, min, max);
        }

        public LongValue defineInRange(List<String> path, Supplier<Long> defaultSupplier, long min, long max) {
            if (min > max) throw new IllegalArgumentException("Range min must be less then max.");
            return ranged(new LongValue(this, at(path), defaultSupplier, o -> o instanceof Long l && l >= min && l <= max), min, max);
        }

        public DoubleValue defineInRange(String path, double defaultValue, double min, double max) {
            return defineInRange(split(path), defaultValue, min, max);
        }

        public DoubleValue defineInRange(List<String> path, double defaultValue, double min, double max) {
            return defineInRange(path, () -> defaultValue, min, max);
        }

        public DoubleValue defineInRange(String path, Supplier<Double> defaultSupplier, double min, double max) {
            return defineInRange(split(path), defaultSupplier, min, max);
        }

        public DoubleValue defineInRange(List<String> path, Supplier<Double> defaultSupplier, double min, double max) {
            if (Double.compare(min, max) > 0) throw new IllegalArgumentException("Range min must be less then max.");
            return ranged(new DoubleValue(this, at(path), defaultSupplier, o -> o instanceof Double d && d >= min && d <= max), min, max);
        }

        public <T> ConfigValue<T> defineInList(String path, T defaultValue, Collection<? extends T> acceptableValues) {
            return defineInList(split(path), defaultValue, acceptableValues);
        }

        public <T> ConfigValue<T> defineInList(String path, Supplier<T> defaultSupplier, Collection<? extends T> acceptableValues) {
            return defineInList(split(path), defaultSupplier, acceptableValues);
        }

        public <T> ConfigValue<T> defineInList(List<String> path, T defaultValue, Collection<? extends T> acceptableValues) {
            return defineInList(path, () -> defaultValue, acceptableValues);
        }

        public <T> ConfigValue<T> defineInList(List<String> path, Supplier<T> defaultSupplier, Collection<? extends T> acceptableValues) {
            return define(path, defaultSupplier, acceptableValues::contains);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue) {
            return defineEnum(split(path), defaultValue);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, V defaultValue) {
            return defineEnum(path, defaultValue, o -> o != null && defaultValue.getDeclaringClass().isInstance(o));
        }

        @SafeVarargs
        @SuppressWarnings("varargs")
        public final <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue, V... acceptableValues) {
            return defineEnum(split(path), defaultValue, List.of(acceptableValues));
        }

        @SafeVarargs
        @SuppressWarnings("varargs")
        public final <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, V defaultValue, V... acceptableValues) {
            return defineEnum(path, defaultValue, List.of(acceptableValues));
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue, Collection<V> acceptableValues) {
            return defineEnum(split(path), defaultValue, acceptableValues);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, V defaultValue, Collection<V> acceptableValues) {
            return defineEnum(path, defaultValue, o -> o != null && acceptableValues.contains(o));
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(String path, V defaultValue, Predicate<Object> validator) {
            return defineEnum(split(path), defaultValue, validator);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, V defaultValue, Predicate<Object> validator) {
            return defineEnum(path, () -> defaultValue, validator, defaultValue.getDeclaringClass());
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(String path, Supplier<V> defaultSupplier, Predicate<Object> validator, Class<V> clazz) {
            return defineEnum(split(path), defaultSupplier, validator, clazz);
        }

        public <V extends Enum<V>> EnumValue<V> defineEnum(List<String> path, Supplier<V> defaultSupplier, Predicate<Object> validator, Class<V> clazz) {
            return add(new EnumValue<>(this, at(path), defaultSupplier, validator));
        }

        public <T> ConfigValue<List<? extends T>> defineList(String path, List<? extends T> defaultValue, Predicate<Object> elementValidator) {
            return list(split(path), () -> defaultValue, elementValidator, false);
        }

        public <T> ConfigValue<List<? extends T>> defineList(String path, List<? extends T> defaultValue, Supplier<T> newElementSupplier, Predicate<Object> elementValidator) {
            return list(split(path), () -> defaultValue, elementValidator, false);
        }

        public <T> ConfigValue<List<? extends T>> defineList(String path, Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator) {
            return list(split(path), defaultSupplier, elementValidator, false);
        }

        public <T> ConfigValue<List<? extends T>> defineList(String path, Supplier<List<? extends T>> defaultSupplier, Supplier<T> newElementSupplier, Predicate<Object> elementValidator) {
            return list(split(path), defaultSupplier, elementValidator, false);
        }

        public <T> ConfigValue<List<? extends T>> defineList(List<String> path, List<? extends T> defaultValue, Predicate<Object> elementValidator) {
            return list(path, () -> defaultValue, elementValidator, false);
        }

        public <T> ConfigValue<List<? extends T>> defineList(List<String> path, List<? extends T> defaultValue, Supplier<T> newElementSupplier, Predicate<Object> elementValidator) {
            return list(path, () -> defaultValue, elementValidator, false);
        }

        public <T> ConfigValue<List<? extends T>> defineList(List<String> path, Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator) {
            return list(path, defaultSupplier, elementValidator, false);
        }

        public <T> ConfigValue<List<? extends T>> defineList(List<String> path, Supplier<List<? extends T>> defaultSupplier, Supplier<T> newElementSupplier, Predicate<Object> elementValidator) {
            return list(path, defaultSupplier, elementValidator, false);
        }

        public <T> ConfigValue<List<? extends T>> defineListAllowEmpty(String path, List<? extends T> defaultValue, Predicate<Object> elementValidator) {
            return list(split(path), () -> defaultValue, elementValidator, true);
        }

        public <T> ConfigValue<List<? extends T>> defineListAllowEmpty(String path, List<? extends T> defaultValue, Supplier<T> newElementSupplier, Predicate<Object> elementValidator) {
            return list(split(path), () -> defaultValue, elementValidator, true);
        }

        public <T> ConfigValue<List<? extends T>> defineListAllowEmpty(String path, Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator) {
            return list(split(path), defaultSupplier, elementValidator, true);
        }

        public <T> ConfigValue<List<? extends T>> defineListAllowEmpty(String path, Supplier<List<? extends T>> defaultSupplier, Supplier<T> newElementSupplier, Predicate<Object> elementValidator) {
            return list(split(path), defaultSupplier, elementValidator, true);
        }

        public <T> ConfigValue<List<? extends T>> defineListAllowEmpty(List<String> path, List<? extends T> defaultValue, Predicate<Object> elementValidator) {
            return list(path, () -> defaultValue, elementValidator, true);
        }

        public <T> ConfigValue<List<? extends T>> defineListAllowEmpty(List<String> path, List<? extends T> defaultValue, Supplier<T> newElementSupplier, Predicate<Object> elementValidator) {
            return list(path, () -> defaultValue, elementValidator, true);
        }

        public <T> ConfigValue<List<? extends T>> defineListAllowEmpty(List<String> path, Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator) {
            return list(path, defaultSupplier, elementValidator, true);
        }

        public <T> ConfigValue<List<? extends T>> defineListAllowEmpty(List<String> path, Supplier<List<? extends T>> defaultSupplier, Supplier<T> newElementSupplier, Predicate<Object> elementValidator) {
            return list(path, defaultSupplier, elementValidator, true);
        }

        /** A list whose elements are each one its validator takes; with one at least, unless it may be empty (observed: LoadProbe). */
        private <T> ConfigValue<List<? extends T>> list(List<String> path, Supplier<List<? extends T>> defaultSupplier, Predicate<Object> elementValidator, boolean empty) {
            ConfigValue<List<? extends T>> v = add(new ConfigValue<>(this, at(path), defaultSupplier, o -> {
                if (!(o instanceof List<?> list) || !empty && list.isEmpty()) return false;
                for (Object e : list) if (!elementValidator.test(e)) return false;
                return true;
            }));
            v.elementValidator = elementValidator;
            return v;
        }

        public ModConfigSpec build() {
            ModConfigSpec spec = new ModConfigSpec(List.copyOf(values), new java.util.LinkedHashMap<>(levelComments));
            for (ConfigValue<?> v : values) v.spec = spec;
            return spec;
        }
    }

    public static class ConfigValue<T> implements Supplier<T> {
        private final Builder parent;
        final List<String> path;
        final Supplier<T> defaultValue;
        final Predicate<Object> validator;
        ModConfigSpec spec;
        String comment;
        /** A list's elements' validator. */
        Predicate<Object> elementValidator;
        /** A ranged value's min and max. */
        Object[] range;
        private T value;
        private T cached;

        ConfigValue(Builder parent, List<String> path, Supplier<T> defaultValue, Predicate<Object> validator) {
            this.parent = parent;
            this.path = path;
            this.defaultValue = defaultValue;
            this.validator = validator;
        }

        void horizonReset() {
            value = defaultValue.get();
            cached = null;
        }

        /**
         * Its value read from a file (HorizonConfigToml's kinds), corrected as NeoForge does (observed): a number out of
         * its range is the nearest end, a list keeps its valid elements, anything else not valid is its default.
         */
        @SuppressWarnings({"unchecked", "rawtypes"})
        void horizonLoad(Object read) {
            Object v = HorizonConfigToml.convert(read, defaultValue.get());
            if (v != null && !validator.test(v) && range != null && v instanceof Comparable c && v.getClass() == range[0].getClass()) {
                if (c.compareTo(range[0]) < 0) v = range[0];
                else if (c.compareTo(range[1]) > 0) v = range[1];
            }
            if (v instanceof List<?> list && elementValidator != null && !validator.test(v)) {
                List<Object> kept = new ArrayList<>();
                for (Object e : list) if (elementValidator.test(e)) kept.add(e);
                v = kept;
            }
            value = v != null && validator.test(v) ? (T) v : defaultValue.get();
            cached = null;
        }

        public List<String> getPath() {
            return new ArrayList<>(path);
        }

        /** Observed: before its config is loaded, IllegalStateException; once read, the same value until the cache is cleared. */
        @Override
        public T get() {
            if (spec == null || !spec.isLoaded()) throw new IllegalStateException("Cannot get config value before config is loaded.");
            if (cached == null) cached = value;
            return cached;
        }

        public void clearCache() {
            cached = null;
        }

        public T getDefault() {
            return defaultValue.get();
        }

        public Builder next() {
            return parent;
        }

        public void save() {
            if (spec != null) spec.save();
        }

        /** What it was last set to or read as, whether or not get gives it yet. */
        T horizonNow() {
            return value;
        }

        /** Observed: what get gives doesn't change until the cache is cleared (a reload). */
        public void set(T value) {
            if (spec == null || !spec.isLoaded()) throw new IllegalStateException("Cannot set config value before config is loaded.");
            this.value = value;
        }
    }

    public static class BooleanValue extends ConfigValue<Boolean> implements BooleanSupplier {
        BooleanValue(Builder parent, List<String> path, Supplier<Boolean> defaultValue) {
            super(parent, path, defaultValue, o -> o instanceof Boolean);
        }

        @Override
        public boolean getAsBoolean() {
            return get();
        }

        public boolean isTrue() {
            return getAsBoolean();
        }

        public boolean isFalse() {
            return !getAsBoolean();
        }
    }

    public static class IntValue extends ConfigValue<Integer> implements IntSupplier {
        IntValue(Builder parent, List<String> path, Supplier<Integer> defaultValue, Predicate<Object> validator) {
            super(parent, path, defaultValue, validator);
        }

        @Override
        public int getAsInt() {
            return get();
        }
    }

    public static class LongValue extends ConfigValue<Long> implements LongSupplier {
        LongValue(Builder parent, List<String> path, Supplier<Long> defaultValue, Predicate<Object> validator) {
            super(parent, path, defaultValue, validator);
        }

        @Override
        public long getAsLong() {
            return get();
        }
    }

    public static class DoubleValue extends ConfigValue<Double> implements DoubleSupplier {
        DoubleValue(Builder parent, List<String> path, Supplier<Double> defaultValue, Predicate<Object> validator) {
            super(parent, path, defaultValue, validator);
        }

        @Override
        public double getAsDouble() {
            return get();
        }
    }

    public static class EnumValue<T extends Enum<T>> extends ConfigValue<T> {
        EnumValue(Builder parent, List<String> path, Supplier<T> defaultValue, Predicate<Object> validator) {
            super(parent, path, defaultValue, validator);
        }
    }
}
