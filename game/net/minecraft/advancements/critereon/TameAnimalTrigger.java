package net.minecraft.advancements.critereon;

/** The stand-in for the game's TameAnimalTrigger: a player tamed an animal, heard by the package's advancements (HorizonCriteria). */
public class TameAnimalTrigger extends SimpleCriterionTrigger {
    public TameAnimalTrigger() {}

    public void trigger(net.minecraft.server.level.ServerPlayer player, net.minecraft.world.entity.animal.Animal entity) {
        HorizonCriteria.entity(player, "tame_animal", entity);
    }

    public com.mojang.serialization.Codec codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.TameAnimalTrigger.codec");
    }
}
