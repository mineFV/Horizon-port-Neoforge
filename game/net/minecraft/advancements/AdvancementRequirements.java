package net.minecraft.advancements;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public record AdvancementRequirements(java.util.List requirements) {
    public AdvancementRequirements {
        if (true) throw net.minecraft.HorizonRefused.of("net.minecraft.advancements.AdvancementRequirements.<init>");
    }
    public AdvancementRequirements(net.minecraft.network.FriendlyByteBuf p0) {
        this(net.minecraft.HorizonRefused.<java.util.List>value("net.minecraft.advancements.AdvancementRequirements.<init>"));
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static interface Strategy {
        final net.minecraft.advancements.AdvancementRequirements.Strategy OR = net.minecraft.HorizonRefused.<net.minecraft.advancements.AdvancementRequirements.Strategy>value("net.minecraft.advancements.AdvancementRequirements$Strategy.OR");
    }
}
