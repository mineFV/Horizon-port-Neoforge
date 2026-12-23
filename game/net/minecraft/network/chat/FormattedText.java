package net.minecraft.network.chat;

import java.util.List;

/** The stand-in for the game's FormattedText: a text and its styles, made of plain ones (visiting a text isn't modelled). */
public interface FormattedText {
    FormattedText EMPTY = new HorizonFormattedText("{\"text\":\"\"}");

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
