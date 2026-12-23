package net.minecraft.advancements.critereon;

/** The stand-in for the game's SummonedEntityTrigger: an entity summoned. Horizon gives a mod no way to fire it: refused. */
public class SummonedEntityTrigger extends SimpleCriterionTrigger {
    public SummonedEntityTrigger() {}

    public void trigger(net.minecraft.server.level.ServerPlayer player, net.minecraft.world.entity.Entity entity) {
        throw new UnsupportedOperationException("Horizon has no way for a mod to say an entity was summoned (horizon-port-neoforge)");
    }
}
