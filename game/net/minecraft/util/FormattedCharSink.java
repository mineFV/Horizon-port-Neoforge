package net.minecraft.util;

import net.minecraft.network.chat.Style;

/** The stand-in for the game's FormattedCharSink: is given a text letter by letter, and says whether it wants more. */
@FunctionalInterface
public interface FormattedCharSink {
    boolean accept(int positionInCurrentSequence, Style style, int codePoint);
}
