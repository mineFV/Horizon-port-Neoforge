package net.minecraft.client.gui;

import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.HorizonFormattedText;
import net.minecraft.util.FormattedCharSequence;

/**
 * Not the game's: a line of text as it is drawn, kept as the text it was made of: Horizon, which draws it, orders its letters and
 * measures it (Font). It says what the text says when it is read, as the game's does (observed, ClientProbe: a text added to after its
 * line was taken). A line of another kind can't be drawn.
 */
public final class HorizonLine implements FormattedCharSequence {
    private final FormattedText text;

    public HorizonLine(FormattedText text) {
        this.text = text;
    }

    /** In the game's JSON form. */
    public String json() {
        return HorizonFormattedText.json(text);
    }
}
