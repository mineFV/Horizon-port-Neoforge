package net.minecraft.network.chat;

import java.util.List;

/** The stand-in for the game's FormattedText: a text and its styles, read part by part (observed: probe/LettersProbe). */
public interface FormattedText {
    java.util.Optional<net.minecraft.util.Unit> STOP_ITERATION = java.util.Optional.of(net.minecraft.util.Unit.INSTANCE);
    FormattedText EMPTY = new HorizonFormattedText("{\"text\":\"\"}");

    /** Each part of it, until one is answered. */
    <T> java.util.Optional<T> visit(ContentConsumer<T> acceptor);

    /** The same with the style of each, over the one given. */
    <T> java.util.Optional<T> visit(StyledContentConsumer<T> acceptor, Style style);

    default String getString() {
        StringBuilder all = new StringBuilder();
        visit(part -> {
            all.append(part);
            return java.util.Optional.empty();
        });
        return all.toString();
    }

    interface ContentConsumer<T> {
        java.util.Optional<T> accept(String content);
    }

    interface StyledContentConsumer<T> {
        java.util.Optional<T> accept(Style style, String content);
    }

    static FormattedText of(String text) {
        return new HorizonFormattedText(HorizonText.json(Component.literal(text)));
    }

    static FormattedText of(String text, Style style) {
        return new HorizonFormattedText(HorizonText.json(Component.literal(text).withStyle(style)));
    }

    static FormattedText composite(FormattedText... parts) {
        return composite(List.of(parts));
    }

    static FormattedText composite(List<? extends FormattedText> parts) {
        StringBuilder json = new StringBuilder("{\"text\":\"\"");
        for (int i = 0; i < parts.size(); i++) json.append(i == 0 ? ",\"extra\":[" : ",").append(HorizonFormattedText.json(parts.get(i)));
        return new HorizonFormattedText(json.append(parts.isEmpty() ? "}" : "]}").toString());
    }
}
