package net.minecraft.world.level.storage.loot;

import java.util.Map;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;

/** The stand-in for the game's LootContext: what a loot function may ask of what is dropped, a broken block's block entity alone (HorizonLoot). */
public class LootContext {
    private final Map<LootContextParam<?>, Object> params;

    LootContext(Map<LootContextParam<?>, Object> params) {
        this.params = params;
    }

    @SuppressWarnings("unchecked")
    public <T> T getParam(LootContextParam<T> param) {
        Object value = params.get(param);
        if (value == null) throw net.minecraft.HorizonRefused.of("the loot context's " + param);
        return (T) value;
    }
}
