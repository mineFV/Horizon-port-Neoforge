package net.minecraft.advancements;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public record Criterion(net.minecraft.advancements.CriterionTrigger trigger, net.minecraft.advancements.CriterionTriggerInstance triggerInstance) {
    public Criterion {
        if (true) throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.Criterion.<init>");
    }
}
