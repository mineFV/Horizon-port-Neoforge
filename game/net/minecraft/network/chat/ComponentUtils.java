package net.minecraft.network.chat;

/** The stand-in for the game's ComponentUtils: what a mod uses of it, observed (`standins`: StorageProbe). */
public class ComponentUtils {
    public ComponentUtils() {}

    public static MutableComponent wrapInSquareBrackets(Component text) {
        return Component.translatable("chat.square_brackets", text);
    }
}
