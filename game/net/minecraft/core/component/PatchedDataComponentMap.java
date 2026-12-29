package net.minecraft.core.component;

import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * The stand-in for the game's PatchedDataComponentMap: a prototype (an item's components) and what was changed of it.
 * Setting a type back to its prototype's value takes the change out (observed, `standins --horizon-src`). Its changes'
 * map is shared with the patches it gives and the copies it makes, and copied before it next changes (observed: a
 * change through a patch's entries is the stack's and its copies', until each changes in turn).
 */
public final class PatchedDataComponentMap implements DataComponentMap {
    private final DataComponentMap prototype;
    private Reference2ObjectArrayMap<DataComponentType<?>, Optional<?>> patch;
    private boolean copyOnWrite;

    /** Those of a prototype, changed as a patch says. */
    public static PatchedDataComponentMap fromPatch(DataComponentMap prototype, DataComponentPatch patch) {
        PatchedDataComponentMap made = new PatchedDataComponentMap(prototype);
        made.applyPatch(patch);
        return made;
    }

    public PatchedDataComponentMap(DataComponentMap prototype) {
        this(prototype, new Reference2ObjectArrayMap<>(), false);
    }

    private PatchedDataComponentMap(DataComponentMap prototype, Reference2ObjectArrayMap<DataComponentType<?>, Optional<?>> patch, boolean copyOnWrite) {
        this.prototype = prototype;
        this.patch = patch;
        this.copyOnWrite = copyOnWrite;
    }

    /** Its changes' map its own before it changes: a copy, when a patch or a copy shares it. */
    private void ensureMapOwnership() {
        if (copyOnWrite) {
            patch = new Reference2ObjectArrayMap<>(patch);
            copyOnWrite = false;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(DataComponentType<? extends T> type) {
        Optional<?> changed = patch.get(type);
        return changed != null ? (T) changed.orElse(null) : prototype.get(type);
    }

    /**
     * Observed: what it gives back is the change it replaces (the value it set, or the prototype's when it had taken the
     * type out), else the prototype's value.
     */
    @SuppressWarnings("unchecked")
    public <T> T set(DataComponentType<? super T> type, T value) {
        ensureMapOwnership();
        Object original = prototype.get(type);
        Optional<?> replaced = Objects.equals(original, value) ? patch.remove(type) : patch.put(type, Optional.ofNullable(value));
        return (T) (replaced != null ? replaced.map(v -> (Object) v).orElse(original) : original);
    }

    /** As set: the change it replaces, else the prototype's value (observed). */
    @SuppressWarnings("unchecked")
    public <T> T remove(DataComponentType<? extends T> type) {
        ensureMapOwnership();
        Object original = prototype.get(type);
        Optional<?> replaced = original != null ? patch.put(type, Optional.empty()) : patch.remove(type);
        return (T) (replaced != null ? replaced.map(v -> (Object) v).orElse(original) : original);
    }

    /** Each component of the map set, in the map's order (observed through ItemStack.applyComponents). */
    @SuppressWarnings("unchecked")
    public void setAll(DataComponentMap map) {
        for (DataComponentType<?> type : map.keySet()) set((DataComponentType<Object>) type, map.get(type));
    }

    /** The patch's changes in the place of its own (observed: none of its own is left). */
    public void restorePatch(DataComponentPatch changes) {
        patch = changes.map;
        copyOnWrite = true;
    }

    public void applyPatch(DataComponentPatch changes) {
        for (Map.Entry<DataComponentType<?>, Optional<?>> e : changes.map.entrySet()) {
            DataComponentType<?> type = e.getKey();
            Object value = e.getValue().orElse(null);
            if (value == null) remove(type);
            else set(cast(type), value);
        }
    }

    @SuppressWarnings("unchecked")
    private static DataComponentType<Object> cast(DataComponentType<?> type) {
        return (DataComponentType<Object>) type;
    }

    @Override
    public Set<DataComponentType<?>> keySet() {
        Set<DataComponentType<?>> keys = new HorizonKeys(prototype.keySet());
        for (Map.Entry<DataComponentType<?>, Optional<?>> e : patch.entrySet()) {
            if (e.getValue().isPresent()) keys.add(e.getKey());
            else keys.remove(e.getKey());
        }
        return keys;
    }

    /** EMPTY when nothing is changed, else a new patch over its changes' map, shared until it next changes (observed). */
    public DataComponentPatch asPatch() {
        if (patch.isEmpty()) return DataComponentPatch.EMPTY;
        copyOnWrite = true;
        return new DataComponentPatch(patch);
    }

    /** A copy sharing its changes' map, which each copies before it next changes (observed). */
    public PatchedDataComponentMap copy() {
        copyOnWrite = true;
        return new PatchedDataComponentMap(prototype, patch, true);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof PatchedDataComponentMap m && prototype.equals(m.prototype) && patch.equals(m.patch);
    }

    /**
     * Observed in a server (CustomMapProbe.strategies: the numbers on fourteen component types, and the law asked of
     * every stack there): the prototype's hash, plus for each change its value's hash (its Optional's: 0 for a type
     * taken out) times 31 to the power of one more than the low byte of its type's identity hash. So taking a type out,
     * or setting one to a value whose hash is 0, leaves the hash as it was.
     */
    @Override
    public int hashCode() {
        int h = prototype.hashCode();
        for (Map.Entry<DataComponentType<?>, Optional<?>> e : patch.entrySet()) {
            int w = 31;
            for (int i = System.identityHashCode(e.getKey()) & 0xFF; i > 0; i--) w *= 31;
            h += e.getValue().hashCode() * w;
        }
        return h;
    }

    /** Observed: {type=>value, ...}, the prototype's types in their order (those changed in place), then those added. */
    @Override
    public String toString() {
        return HorizonKeys.text(this);
    }
}
