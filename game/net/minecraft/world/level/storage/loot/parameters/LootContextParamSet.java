package net.minecraft.world.level.storage.loot.parameters;

import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.world.level.storage.loot.LootContextUser;

/** The stand-in for the game's LootContextParamSet: what is told of a kind of loot, whole or perhaps (observed: essais' explore Sets). */
public class LootContextParamSet {
    private final Set<LootContextParam<?>> required;
    private final Set<LootContextParam<?>> all;

    LootContextParamSet(Set<LootContextParam<?>> required, Set<LootContextParam<?>> optional) {
        this.required = java.util.Collections.unmodifiableSet(new LinkedHashSet<>(required));
        Set<LootContextParam<?>> all = new LinkedHashSet<>(required);
        all.addAll(optional);
        this.all = java.util.Collections.unmodifiableSet(all);
    }

    public boolean isAllowed(LootContextParam<?> param) {
        return all.contains(param);
    }

    public Set<LootContextParam<?>> getRequired() {
        return required;
    }

    public Set<LootContextParam<?>> getAllowed() {
        return all;
    }

    @Override
    public String toString() {
        StringBuilder b = new StringBuilder("[");
        for (LootContextParam<?> param : all) b.append(b.length() == 1 ? "" : ", ").append(required.contains(param) ? "!" : "").append(param.getName());
        return b.append(']').toString();
    }

    public static Builder builder() {
        return new Builder();
    }

    /** The stand-in for LootContextParamSet.Builder. */
    public static class Builder {
        private final Set<LootContextParam<?>> required = new LinkedHashSet<>();
        private final Set<LootContextParam<?>> optional = new LinkedHashSet<>();

        public Builder() {}

        public Builder required(LootContextParam<?> parameter) {
            if (optional.contains(parameter)) throw new IllegalArgumentException("Parameter " + parameter.getName() + " is already optional");
            required.add(parameter);
            return this;
        }

        public Builder optional(LootContextParam<?> parameter) {
            if (required.contains(parameter)) throw new IllegalArgumentException("Parameter " + parameter.getName() + " is already required");
            optional.add(parameter);
            return this;
        }

        public LootContextParamSet build() {
            return new LootContextParamSet(required, optional);
        }
    }
}
