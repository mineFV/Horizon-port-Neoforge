package net.minecraft.advancements.critereon;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class ConsumeItemTrigger extends net.minecraft.advancements.critereon.SimpleCriterionTrigger {
    public ConsumeItemTrigger() {
        super();
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.ConsumeItemTrigger.<init>");
    }
    public void trigger(net.minecraft.server.level.ServerPlayer p0, net.minecraft.world.item.ItemStack p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.ConsumeItemTrigger.trigger");
    }
}
