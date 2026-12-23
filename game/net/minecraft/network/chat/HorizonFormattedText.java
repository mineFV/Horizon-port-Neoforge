package net.minecraft.network.chat;

/** Not the game's: a text that is no Component, kept in the game's JSON form, which Horizon measures and draws. */
public record HorizonFormattedText(String json) implements FormattedText {
    /** The JSON form of any text there is here. */
    public static String json(FormattedText text) {
        if (text instanceof Component component) return HorizonText.json(component);
        if (text instanceof HorizonFormattedText plain) return plain.json;
        throw new UnsupportedOperationException("a text of the mod's own kind isn't modelled (horizon-port-neoforge)");
    }
}
