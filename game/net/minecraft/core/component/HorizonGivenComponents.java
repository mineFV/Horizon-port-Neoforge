package net.minecraft.core.component;

import java.util.Map;
import java.util.Set;

/**
 * Not the game's: the components of an item of the game's, as they were given (HorizonRegistries.known). The modelled
 * types' values are answered; when the game's item has types that aren't modelled (complete false), what lists them
 * (keySet) can't be answered and says so. Not given at all, nothing can be answered.
 */
public final class HorizonGivenComponents implements DataComponentMap {
    private final String item;
    private final Map<DataComponentType<?>, Object> values;
    private final boolean complete;

    public HorizonGivenComponents(String item, Map<DataComponentType<?>, Object> values, boolean complete) {
        this.item = item;
        this.values = values;
        this.complete = complete;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(DataComponentType<? extends T> type) {
        if (values == null) throw new IllegalStateException("the game's components of " + item + " weren't given (HorizonRegistries.known)");
        if (!complete && !values.containsKey(type) && !HorizonComponentCodecs.never(type)) throw new IllegalStateException("the game's components of " + item + " aren't all modelled: " + type + " can't be answered");
        return (T) values.get(type);
    }

    @Override
    public Set<DataComponentType<?>> keySet() {
        if (values == null || !complete) throw new IllegalStateException("the game's components of " + item + " aren't all modelled");
        return new HorizonKeys(values.keySet());
    }

    @Override
    public String toString() {
        if (values == null || !complete) throw new IllegalStateException("the game's components of " + item + " aren't all modelled");
        return HorizonKeys.text(this);
    }

    /**
     * As the game's (its DataComponentMap.Builder's SimpleMap, observed in a server: CustomMapProbe.strategies), each
     * type's identity hash xor its value's, summed. Its types not all modelled, the map's own identity hash stands for
     * the sum, as before: its stacks' hashes keep their laws among themselves, not with another item's. Not given at all,
     * nothing can be answered.
     */
    @Override
    public int hashCode() {
        if (values == null) throw new IllegalStateException("the game's components of " + item + " weren't given (HorizonRegistries.known)");
        if (!complete) return System.identityHashCode(this);
        int h = 0;
        for (Map.Entry<DataComponentType<?>, Object> e : values.entrySet()) h += System.identityHashCode(e.getKey()) ^ java.util.Objects.hashCode(e.getValue());
        return h;
    }

    /** As Object's: one map for each item, so equal only to itself (the game's compares their components). */
    @Override
    public boolean equals(Object o) {
        return this == o;
    }
}
