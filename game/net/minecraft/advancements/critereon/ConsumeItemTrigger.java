package net.minecraft.advancements.critereon;

/** The stand-in for the game's ConsumeItemTrigger: an item eaten or drunk. Horizon fires it for its own, and gives a mod no way to: refused. */
public class ConsumeItemTrigger extends SimpleCriterionTrigger {
    public ConsumeItemTrigger() {}

    public void trigger(net.minecraft.server.level.ServerPlayer player, net.minecraft.world.item.ItemStack item) {
        throw new UnsupportedOperationException("Horizon has no way for a mod to say an item was consumed (horizon-port-neoforge)");
    }
}
