package net.minecraft.advancements.critereon;

/**
 * The stand-in for the game's PlayerTrigger: made as the game makes it (a SimpleCriterionTrigger, nothing more);
 * triggering it refuses, as SimpleCriterionTrigger's does.
 */
public class PlayerTrigger extends SimpleCriterionTrigger {
    public PlayerTrigger() {}

    public void trigger(net.minecraft.server.level.ServerPlayer player) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.PlayerTrigger.trigger");
    }
}
