package net.minecraft.advancements.critereon;

/** The stand-in for the game's ShotCrossbowTrigger: a crossbow shot. Horizon fires it for the game's own; a mod that says so itself is heard by the package's advancements (HorizonCriteria). */
public class ShotCrossbowTrigger extends SimpleCriterionTrigger {
    public ShotCrossbowTrigger() {}

    public void trigger(net.minecraft.server.level.ServerPlayer shooter, net.minecraft.world.item.ItemStack stack) {
        HorizonCriteria.item(shooter, "shot_crossbow", stack);
    }

    public com.mojang.serialization.Codec codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.ShotCrossbowTrigger.codec");
    }
}
