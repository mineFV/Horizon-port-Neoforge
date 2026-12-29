package net.minecraft.world.level.storage.loot;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;

/** The stand-in for the game's LootParams: what a roll of loot is told (observed: essais' explore Sets). */
public class LootParams {
    private final ServerLevel level;
    private final Map<LootContextParam<?>, Object> params;
    private final Map<ResourceLocation, DynamicDrop> dynamicDrops;
    private final float luck;

    public LootParams(ServerLevel level, Map<LootContextParam<?>, Object> params, Map<ResourceLocation, DynamicDrop> dynamicDrops, float luck) {
        this.level = level;
        this.params = params;
        this.dynamicDrops = dynamicDrops;
        this.luck = luck;
    }

    public ServerLevel getLevel() {
        return level;
    }

    public boolean hasParam(LootContextParam<?> param) {
        return params.containsKey(param);
    }

    private static <T> T there(Map<LootContextParam<?>, Object> params, LootContextParam<T> param) {
        T value = perhaps(params, param);
        if (value == null) throw new NoSuchElementException(param.getName().toString());
        return value;
    }

    @SuppressWarnings("unchecked")
    private static <T> T perhaps(Map<LootContextParam<?>, Object> params, LootContextParam<T> param) {
        return (T) params.get(param);
    }

    public <T> T getParameter(LootContextParam<T> param) {
        return there(params, param);
    }

    public <T> T getOptionalParameter(LootContextParam<T> param) {
        return perhaps(params, param);
    }

    public <T> T getParamOrNull(LootContextParam<T> param) {
        return perhaps(params, param);
    }

    public void addDynamicDrops(ResourceLocation location, Consumer<ItemStack> consumer) {
        DynamicDrop drop = dynamicDrops.get(location);
        if (drop != null) drop.add(consumer);
    }

    public float getLuck() {
        return luck;
    }

    /** The stand-in for LootParams.DynamicDrop: what a block holds, dropped with it. */
    @FunctionalInterface
    public interface DynamicDrop {
        void add(Consumer<ItemStack> output);
    }

    /** The stand-in for LootParams.Builder. */
    public static class Builder {
        private final ServerLevel level;
        private final Map<LootContextParam<?>, Object> params = new HashMap<>();
        private final Map<ResourceLocation, DynamicDrop> dynamicDrops = new HashMap<>();
        private float luck;

        public Builder(ServerLevel level) {
            this.level = level;
        }

        public ServerLevel getLevel() {
            return level;
        }

        public <T> Builder withParameter(LootContextParam<T> parameter, T value) {
            params.put(parameter, value);
            return this;
        }

        public <T> Builder withOptionalParameter(LootContextParam<T> parameter, T value) {
            if (value == null) params.remove(parameter);
            else params.put(parameter, value);
            return this;
        }

        public <T> T getParameter(LootContextParam<T> parameter) {
            return there(params, parameter);
        }

        public <T> T getOptionalParameter(LootContextParam<T> parameter) {
            return perhaps(params, parameter);
        }

        public Builder withDynamicDrop(ResourceLocation name, DynamicDrop dynamicDrop) {
            if (dynamicDrops.put(name, dynamicDrop) != null) throw new IllegalStateException("Duplicated dynamic drop '" + name + "'");
            return this;
        }

        public Builder withLuck(float luck) {
            this.luck = luck;
            return this;
        }

        /** NeoForge lets one tell more than its kind of loot asks. */
        public LootParams create(LootContextParamSet params) {
            Set<LootContextParam<?>> missing = new LinkedHashSet<>(params.getRequired());
            missing.removeAll(this.params.keySet());
            if (!missing.isEmpty()) throw new IllegalArgumentException("Missing required parameters: " + missing);
            return new LootParams(level, this.params, dynamicDrops, luck);
        }
    }
}
