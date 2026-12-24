package net.minecraft.advancements.critereon;

/**
 * The stand-in for the game's UsingItemTrigger: an item in use, heard by the package's advancements (HorizonCriteria). The game's that hear it each name an item of the game's (its spyglass): one of a
 * mod's is heard by none of them.
 */
public class UsingItemTrigger extends SimpleCriterionTrigger {
    public UsingItemTrigger() {}

    public void trigger(net.minecraft.server.level.ServerPlayer player, net.minecraft.world.item.ItemStack item) {
        if (item.getItem().horizonId().getNamespace().equals("minecraft")) throw new UnsupportedOperationException("Horizon has no way for a mod to say an item of the game's is in use (horizon-port-neoforge)");
        HorizonCriteria.item(player, "using_item", item);
    }

    public com.mojang.serialization.Codec codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.UsingItemTrigger.codec");
    }
}
