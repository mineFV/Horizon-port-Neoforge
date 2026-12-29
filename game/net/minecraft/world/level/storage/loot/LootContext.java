package net.minecraft.world.level.storage.loot;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;

/** The stand-in for the game's LootContext: what a loot function of a mod's may ask of what is dropped: what the roll was told (HorizonLoot), its level's chance. */
public class LootContext {
    private final LootParams params;
    private final RandomSource random;

    LootContext(LootParams params, RandomSource random) {
        this.params = params;
        this.random = random;
    }

    public boolean hasParam(LootContextParam<?> param) {
        return params.hasParam(param);
    }

    public <T> T getParam(LootContextParam<T> param) {
        return params.getParameter(param);
    }

    public <T> T getParamOrNull(LootContextParam<T> param) {
        return params.getParamOrNull(param);
    }

    public RandomSource getRandom() {
        if (random == null) throw net.minecraft.HorizonRefused.of("chance in a loot function no world runs");
        return random;
    }

    public float getLuck() {
        return params.getLuck();
    }

    public ServerLevel getLevel() {
        if (params.getLevel() == null) throw net.minecraft.HorizonRefused.of("the level of a loot function no world runs");
        return params.getLevel();
    }
}
