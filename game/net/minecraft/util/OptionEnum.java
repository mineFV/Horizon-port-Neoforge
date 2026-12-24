package net.minecraft.util;

/** The stand-in for the game's OptionEnum: one of an option's choices. */
public interface OptionEnum {
    int getId();

    String getKey();

    /** Its name in the options' screens. */
    default net.minecraft.network.chat.Component getCaption() {
        return net.minecraft.network.chat.Component.translatable(getKey());
    }
}
