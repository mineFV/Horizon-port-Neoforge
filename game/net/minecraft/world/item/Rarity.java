package net.minecraft.world.item;

import net.minecraft.util.StringRepresentable;

/** The stand-in for the game's Rarity: its constants and their names and what each does to a name (observed: VirtualsProbe). */
public enum Rarity implements StringRepresentable, net.neoforged.fml.common.asm.enumextension.IExtensibleEnum {
    COMMON("common"),
    UNCOMMON("uncommon"),
    RARE("rare"),
    EPIC("epic");

    private final String name;

    Rarity(String name) {
        this.name = name;
    }

    /** Its colour: white, yellow, aqua, light purple. */
    public net.minecraft.ChatFormatting color() {
        return switch (this) {
            case COMMON -> net.minecraft.ChatFormatting.WHITE;
            case UNCOMMON -> net.minecraft.ChatFormatting.YELLOW;
            case RARE -> net.minecraft.ChatFormatting.AQUA;
            default -> net.minecraft.ChatFormatting.LIGHT_PURPLE;
        };
    }

    public java.util.function.UnaryOperator<net.minecraft.network.chat.Style> getStyleModifier() {
        return style -> style.withColor(color());
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
