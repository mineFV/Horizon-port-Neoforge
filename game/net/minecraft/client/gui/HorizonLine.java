package net.minecraft.client.gui;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.HorizonFormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;

/**
 * Not the game's: a line of text as it is drawn, kept as the text it was made of: Horizon, which draws it, orders its letters and
 * measures it (Font). It says what the text says when it is read, as the game's does (observed, ClientProbe: a text added to after its
 * line was taken). Read letter by letter, they come as they are written: those of a language written from right to left aren't turned.
 */
public final class HorizonLine implements FormattedCharSequence {
    private final FormattedText text;

    public HorizonLine(FormattedText text) {
        this.text = text;
    }

    /** One of the mod's own kind, by the letters it gives: those of one style together. */
    static HorizonLine of(FormattedCharSequence line) {
        if (line instanceof HorizonLine one) return one;
        MutableComponent all = Component.empty();
        StringBuilder run = new StringBuilder();
        Style[] last = {Style.EMPTY};
        line.accept((at, style, codePoint) -> {
            if (!style.equals(last[0]) && run.length() > 0) {
                all.append(Component.literal(run.toString()).setStyle(last[0]));
                run.setLength(0);
            }
            last[0] = style;
            run.appendCodePoint(codePoint);
            return true;
        });
        if (run.length() > 0) all.append(Component.literal(run.toString()).setStyle(last[0]));
        return new HorizonLine(all);
    }

    @Override
    public boolean accept(FormattedCharSink sink) {
        return StringDecomposer.iterateFormatted(text, Style.EMPTY, sink);
    }

    /** In the game's JSON form. */
    public String json() {
        return HorizonFormattedText.json(text);
    }
}
