package net.minecraft.advancements.critereon;

/** The stand-in for the game's SummonedEntityTrigger: an entity a player made, heard by the package's advancements (HorizonCriteria). The game's that hear it each name one of the game's, whose summoning is Horizon's to tell. */
public class SummonedEntityTrigger extends SimpleCriterionTrigger {
    public SummonedEntityTrigger() {}

    public void trigger(net.minecraft.server.level.ServerPlayer player, net.minecraft.world.entity.Entity entity) {
        HorizonCriteria.entity(player, "summoned_entity", entity);
    }

    public com.mojang.serialization.Codec codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.SummonedEntityTrigger.codec");
    }
}
