package net.minecraft.advancements.critereon;

/** The stand-in for the game's ItemUsedOnLocationTrigger: an item used on a block, which Horizon fires for a mod ("usedon"). */
public class ItemUsedOnLocationTrigger extends SimpleCriterionTrigger {
    public ItemUsedOnLocationTrigger() {}

    public void trigger(net.minecraft.server.level.ServerPlayer player, net.minecraft.core.BlockPos pos, net.minecraft.world.item.ItemStack stack) {
        if (stack.isEmpty()) throw new UnsupportedOperationException("nothing used on a block isn't modelled (horizon-port-neoforge)");
        net.minecraft.world.level.HorizonAsk.ask("usedon " + player.getUUID() + " " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " " + stack.save(net.minecraft.core.HorizonAccess.INSTANCE));
    }

    public com.mojang.serialization.Codec codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger.codec");
    }
}
