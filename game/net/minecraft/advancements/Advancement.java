package net.minecraft.advancements;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public record Advancement(java.util.Optional parent, java.util.Optional display, net.minecraft.advancements.AdvancementRewards rewards, java.util.Map criteria, net.minecraft.advancements.AdvancementRequirements requirements, boolean sendsTelemetryEvent, java.util.Optional name) {
    public Advancement {
        if (true) throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.Advancement.<init>");
    }
    public Advancement(java.util.Optional p0, java.util.Optional p1, net.minecraft.advancements.AdvancementRewards p2, java.util.Map p3, net.minecraft.advancements.AdvancementRequirements p4, boolean p5) {
        this(net.minecraft.HorizonRefused.<java.util.Optional>value("net.minecraft.advancements.Advancement.<init>"), (java.util.Optional) null, (net.minecraft.advancements.AdvancementRewards) null, (java.util.Map) null, (net.minecraft.advancements.AdvancementRequirements) null, false, (java.util.Optional) null);
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static class Builder implements net.neoforged.neoforge.common.extensions.IAdvancementBuilderExtension {
        public Builder() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.Advancement$Builder.<init>");
        }
        public net.minecraft.advancements.Advancement.Builder addCriterion(java.lang.String p0, net.minecraft.advancements.Criterion p1) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.Advancement$Builder.addCriterion");
        }
        public net.minecraft.advancements.AdvancementHolder build(net.minecraft.resources.ResourceLocation p0) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.Advancement$Builder.build");
        }
        public net.minecraft.advancements.Advancement.Builder requirements(net.minecraft.advancements.AdvancementRequirements.Strategy p0) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.Advancement$Builder.requirements");
        }
        public net.minecraft.advancements.Advancement.Builder rewards(net.minecraft.advancements.AdvancementRewards.Builder p0) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.Advancement$Builder.rewards");
        }
    }
}
