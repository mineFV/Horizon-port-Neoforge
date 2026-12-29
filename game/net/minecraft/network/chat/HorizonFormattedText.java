package net.minecraft.network.chat;

import java.util.Optional;

/** Not the game's: a text that is no Component, kept in the game's JSON form, which Horizon measures and draws. */
public record HorizonFormattedText(String json) implements FormattedText {
    /** The JSON form of any text there is here; one of the mod's own kind by its parts. */
    public static String json(FormattedText text) {
        if (text instanceof Component component) return HorizonText.json(component);
        if (text instanceof HorizonFormattedText plain) return plain.json;
        MutableComponent all = Component.empty();
        text.visit((style, part) -> {
            all.append(Component.literal(part).setStyle(style));
            return Optional.empty();
        }, Style.EMPTY);
        return HorizonText.json(all);
    }

    /** As a text of the game's. */
    private Component read() {
        return ComponentSerialization.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, com.google.gson.JsonParser.parseString(json)).getOrThrow();
    }

    @Override
    public <T> Optional<T> visit(ContentConsumer<T> acceptor) {
        return read().visit(acceptor);
    }

    @Override
    public <T> Optional<T> visit(StyledContentConsumer<T> acceptor, Style style) {
        return read().visit(acceptor, style);
    }
}
