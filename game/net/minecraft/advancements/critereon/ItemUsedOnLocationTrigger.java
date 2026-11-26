package net.minecraft.advancements.critereon;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class ItemUsedOnLocationTrigger extends net.minecraft.advancements.critereon.SimpleCriterionTrigger {
    public ItemUsedOnLocationTrigger() {
        super();
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger.<init>");
    }
    public void trigger(net.minecraft.server.level.ServerPlayer p0, net.minecraft.core.BlockPos p1, net.minecraft.world.item.ItemStack p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger.trigger");
    }
}
