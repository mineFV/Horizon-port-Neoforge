package net.minecraft.advancements;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface CriterionTrigger {
    default net.minecraft.advancements.Criterion createCriterion(net.minecraft.advancements.CriterionTriggerInstance p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.CriterionTrigger.createCriterion");
    }
}
