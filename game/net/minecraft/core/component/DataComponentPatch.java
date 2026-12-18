package net.minecraft.core.component;

import it.unimi.dsi.fastutil.objects.ObjectSets;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The stand-in for the game's DataComponentPatch: what a stack changed of its item's components, a value set or a
 * type taken out (an empty Optional), in the order they were changed, in fastutil's Reference2ObjectArrayMap. It holds
 * the map of what gave it (a builder, a stack and the stack's copies), so a change through its entries is theirs too,
 * until they change themselves (observed). Its text is observed.
 */
public final class DataComponentPatch {
    public static final DataComponentPatch EMPTY = new DataComponentPatch(new Reference2ObjectArrayMap<>());
    // The game's codecs: built as objects that don't run yet (HorizonCodecs, HorizonStreamCodecs).
    /** Observed (StackCodecProbe): a dispatched map of the changes (HorizonComponentCodecs). */
    public static final com.mojang.serialization.Codec<DataComponentPatch> CODEC = HorizonComponentCodecs.patchCodec();
    public static final net.minecraft.network.codec.StreamCodec<Object, DataComponentPatch> STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("DataComponentPatch.STREAM_CODEC");


    final Reference2ObjectArrayMap<DataComponentType<?>, Optional<?>> map;

    DataComponentPatch(Reference2ObjectArrayMap<DataComponentType<?>, Optional<?>> map) {
        this.map = map;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** The stand-in for DataComponentPatch.Builder: values set and types removed, in their order (observed). */
    public static class Builder {
        private final Reference2ObjectArrayMap<DataComponentType<?>, Optional<?>> map = new Reference2ObjectArrayMap<>();

        Builder() {}

        public <T> Builder set(DataComponentType<T> type, T value) {
            map.put(type, Optional.of(value));
            return this;
        }

        public <T> Builder remove(DataComponentType<T> type) {
            map.put(type, Optional.empty());
            return this;
        }

        public <T> Builder set(TypedDataComponent<T> component) {
            return set(component.type(), component.value());
        }

        /**
         * Observed: EMPTY when nothing was set nor removed, else a new patch over this builder's own map, which what the
         * builder is given afterwards changes.
         */
        public DataComponentPatch build() {
            return map.isEmpty() ? EMPTY : new DataComponentPatch(map);
        }
    }

    @SuppressWarnings("unchecked")
    public <T> Optional<? extends T> get(DataComponentType<? extends T> type) {
        return (Optional<? extends T>) map.get(type);
    }

    /** Its map's entries, which change it (observed); EMPTY's are fastutil's empty set, as the game's empty map gives. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public Set<Map.Entry<DataComponentType<?>, Optional<?>>> entrySet() {
        return this == EMPTY ? (Set) ObjectSets.emptySet() : map.entrySet();
    }

    public int size() {
        return map.size();
    }

    public boolean isEmpty() {
        return map.isEmpty();
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof DataComponentPatch p && map.equals(p.map);
    }

    @Override
    public int hashCode() {
        return map.hashCode();
    }

    /** Observed: {type=>value, !type, ...}. */
    @Override
    public String toString() {
        StringBuilder b = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<DataComponentType<?>, Optional<?>> e : map.entrySet()) {
            if (!first) b.append(", ");
            first = false;
            if (e.getValue().isPresent()) b.append(e.getKey()).append("=>").append(e.getValue().get());
            else b.append('!').append(e.getKey());
        }
        return b.append('}').toString();
    }
}
