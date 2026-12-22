package net.minecraft.core.component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * The stand-in for the game's DataComponentPredicate: components, each listed one's value equal to its own there. What
 * it answers, its text, and how it is written and read (a map of the types' values, HorizonComponentCodecs) are observed
 * (RegistryCodecProbe).
 */
public final class DataComponentPredicate implements Predicate<DataComponentMap> {
    /** Written in the listed order, where the game's order is that of the types' identities: it changes from run to run. */
    public static final com.mojang.serialization.Codec<DataComponentPredicate> CODEC = HorizonComponentCodecs.valueMapCodec().xmap(HorizonComponentCodecs::toPredicate, DataComponentPredicate::horizonValues);
    public static final net.minecraft.network.codec.StreamCodec<Object, DataComponentPredicate> STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("DataComponentPredicate.STREAM_CODEC");
    public static final DataComponentPredicate EMPTY = new DataComponentPredicate(List.of());

    private final List<TypedDataComponent<?>> expectedComponents;

    DataComponentPredicate(List<TypedDataComponent<?>> expectedComponents) {
        this.expectedComponents = expectedComponents;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** All the components of a map. */
    public static DataComponentPredicate allOf(DataComponentMap components) {
        List<TypedDataComponent<?>> all = new ArrayList<>();
        for (TypedDataComponent<?> component : components) all.add(component);
        return new DataComponentPredicate(List.copyOf(all));
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof DataComponentPredicate predicate && expectedComponents.equals(predicate.expectedComponents);
    }

    @Override
    public int hashCode() {
        return expectedComponents.hashCode();
    }

    @Override
    public String toString() {
        return expectedComponents.toString();
    }

    @Override
    public boolean test(DataComponentMap components) {
        for (TypedDataComponent<?> expected : expectedComponents) {
            if (!Objects.equals(expected.value(), components.get(expected.type()))) return false;
        }
        return true;
    }

    public boolean test(DataComponentHolder holder) {
        return test(holder.getComponents());
    }

    public boolean alwaysMatches() {
        return expectedComponents.isEmpty();
    }

    /** The listed values, set. */
    public DataComponentPatch asPatch() {
        DataComponentPatch.Builder patch = DataComponentPatch.builder();
        for (TypedDataComponent<?> component : expectedComponents) patch.set(component);
        return patch.build();
    }

    /** The codec's: the listed values by their types, in the listed order. Not the game's API. */
    java.util.Map<DataComponentType<?>, Object> horizonValues() {
        java.util.Map<DataComponentType<?>, Object> values = new java.util.LinkedHashMap<>();
        for (TypedDataComponent<?> component : expectedComponents) values.put(component.type(), component.value());
        return values;
    }

    /** The stand-in for DataComponentPredicate.Builder: a value expected of a type, once each. */
    public static class Builder {
        private final List<TypedDataComponent<?>> expectedComponents = new ArrayList<>();

        Builder() {}

        /** Observed: a type given twice is refused, naming it. */
        public <T> Builder expect(DataComponentType<? super T> type, T value) {
            for (TypedDataComponent<?> component : expectedComponents) {
                if (component.type() == type) throw new IllegalArgumentException("Predicate already has component of type: '" + type + "'");
            }
            expectedComponents.add(new TypedDataComponent<>(type, value));
            return this;
        }

        public DataComponentPredicate build() {
            return new DataComponentPredicate(List.copyOf(expectedComponents));
        }
    }
}
