package net.minecraft.world.effect;

/** The stand-in for the game's MobEffectCategory: whether an effect is good for one who has it, and how its line is coloured (observed: essais' explore Slots). */
public enum MobEffectCategory {
    BENEFICIAL(net.minecraft.ChatFormatting.BLUE),
    HARMFUL(net.minecraft.ChatFormatting.RED),
    NEUTRAL(net.minecraft.ChatFormatting.BLUE);

    private final net.minecraft.ChatFormatting tooltipFormatting;

    MobEffectCategory(net.minecraft.ChatFormatting tooltipFormatting) {
        this.tooltipFormatting = tooltipFormatting;
    }

    public net.minecraft.ChatFormatting getTooltipFormatting() {
        return tooltipFormatting;
    }
}
