package net.minecraft.advancements.critereon;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class RecipeUnlockedTrigger extends net.minecraft.advancements.critereon.SimpleCriterionTrigger {
    public RecipeUnlockedTrigger() {
        super();
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.RecipeUnlockedTrigger.<init>");
    }
    public com.mojang.serialization.Codec codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.RecipeUnlockedTrigger.codec");
    }

    public static net.minecraft.advancements.Criterion unlocked(net.minecraft.resources.ResourceLocation p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.critereon.RecipeUnlockedTrigger.unlocked");
    }
}
