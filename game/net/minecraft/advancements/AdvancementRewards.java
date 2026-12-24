package net.minecraft.advancements;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public record AdvancementRewards(int experience, java.util.List loot, java.util.List recipes, java.util.Optional function) {
    public AdvancementRewards {
        if (true) throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.AdvancementRewards.<init>");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static class Builder {
        public Builder() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.AdvancementRewards$Builder.<init>");
        }
        public static net.minecraft.advancements.AdvancementRewards.Builder recipe(net.minecraft.resources.ResourceLocation p0) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.AdvancementRewards$Builder.recipe");
        }
    }
}
