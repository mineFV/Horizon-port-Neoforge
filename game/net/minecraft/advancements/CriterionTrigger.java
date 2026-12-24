package net.minecraft.advancements;

import com.mojang.serialization.Codec;

/** The stand-in for the game's CriterionTrigger: what fires the criteria of advancements that name it; making one (a data generator's) refuses when run. */
public interface CriterionTrigger<T extends CriterionTriggerInstance> {
    /** What a criterion asks for, as its file says it. */
    Codec<T> codec();

    default Criterion createCriterion(T instance) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.CriterionTrigger.createCriterion");
    }
}
