package net.minecraft.world.item.alchemy;

import java.util.List;
import net.minecraft.world.effect.MobEffectInstance;

/** The stand-in for the game's Potion: what it does to who drinks it (observed: essais' explore Potions). */
public class Potion implements net.minecraft.world.flag.FeatureElement {
    private final String name;
    private final List<MobEffectInstance> effects;

    public Potion(MobEffectInstance... effects) {
        this(null, effects);
    }

    public Potion(String name, MobEffectInstance... effects) {
        this.name = name;
        this.effects = List.of(effects);
    }

    public List<MobEffectInstance> getEffects() {
        return effects;
    }

    public boolean hasInstantEffects() {
        for (MobEffectInstance effect : effects) if (effect.getEffect().value().isInstantenous()) return true;
        return false;
    }
}
