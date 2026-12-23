package net.minecraft.advancements.critereon;

/** The stand-in for the game's EffectsChangedTrigger: a player's effects changed. Horizon gives a mod no way to fire it: refused. */
public class EffectsChangedTrigger extends SimpleCriterionTrigger {
    public EffectsChangedTrigger() {}

    public void trigger(net.minecraft.server.level.ServerPlayer player, net.minecraft.world.entity.Entity source) {
        throw new UnsupportedOperationException("Horizon has no way for a mod to say effects changed (horizon-port-neoforge)");
    }
}
