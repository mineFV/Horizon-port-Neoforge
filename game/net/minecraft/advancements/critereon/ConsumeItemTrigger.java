package net.minecraft.advancements.critereon;

/** The stand-in for the game's ConsumeItemTrigger: an item eaten or drunk. Horizon fires it for what is eaten or drunk in its world; a mod that says so itself is heard by the package's advancements (HorizonCriteria). */
public class ConsumeItemTrigger extends SimpleCriterionTrigger {
    public ConsumeItemTrigger() {}

    public void trigger(net.minecraft.server.level.ServerPlayer player, net.minecraft.world.item.ItemStack item) {
        HorizonCriteria.item(player, "consume_item", item);
    }

    public com.mojang.serialization.Codec codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.ConsumeItemTrigger.codec");
    }
}
