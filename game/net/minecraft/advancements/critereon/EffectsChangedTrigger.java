package net.minecraft.advancements.critereon;

/** The stand-in for the game's EffectsChangedTrigger: a player's effects changed. Horizon gives a mod no way to fire it: refused. */
public class EffectsChangedTrigger extends SimpleCriterionTrigger {
    public EffectsChangedTrigger() {}

    public void trigger(net.minecraft.server.level.ServerPlayer player, net.minecraft.world.entity.Entity source) {
        // Horizon tells its own advancements of what happens in its world; it takes none of the game's triggers from a mod (HorizonCriteria).
    }

    public com.mojang.serialization.Codec codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.EffectsChangedTrigger.codec");
    }
}
