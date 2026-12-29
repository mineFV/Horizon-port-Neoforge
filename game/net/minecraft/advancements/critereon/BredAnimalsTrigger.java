package net.minecraft.advancements.critereon;

/** The stand-in for the game's BredAnimalsTrigger: two animals had a young one, whom a player had fed, heard by the package's advancements (HorizonCriteria). */
public class BredAnimalsTrigger extends SimpleCriterionTrigger {
    public BredAnimalsTrigger() {}

    public void trigger(net.minecraft.server.level.ServerPlayer player, net.minecraft.world.entity.animal.Animal parent, net.minecraft.world.entity.animal.Animal partner, net.minecraft.world.entity.AgeableMob child) {
        HorizonCriteria.fire(player, "horizon_port:bred_animals", conditions -> HorizonCriteria.either(conditions, parent, partner) && HorizonCriteria.meets(conditions, "child", child));
    }

    public com.mojang.serialization.Codec codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.BredAnimalsTrigger.codec");
    }
}
