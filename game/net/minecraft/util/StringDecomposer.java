package net.minecraft.util;

import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;

/** The stand-in for the game's StringDecomposer: a text's letters one by one, half of a pair alone as U+FFFD, and what the signs of the old formats (§a, §l...) change of them (observed: probe/LettersProbe). */
public class StringDecomposer {
    private static final int BROKEN = 0xFFFD;

    private static boolean one(String text, int at, Style style, FormattedCharSink sink) {
        char letter = text.charAt(at);
        return sink.accept(at, style, Character.isSurrogate(letter) ? BROKEN : letter);
    }

    public static boolean iterate(String text, Style style, FormattedCharSink sink) {
        for (int i = 0; i < text.length(); i++) {
            char letter = text.charAt(i);
            if (Character.isHighSurrogate(letter) && i + 1 < text.length() && Character.isLowSurrogate(text.charAt(i + 1))) {
                if (!sink.accept(i, style, Character.toCodePoint(letter, text.charAt(i + 1)))) return false;
                i++;
            } else if (!one(text, i, style, sink)) {
                return false;
            }
        }
        return true;
    }

    public static boolean iterateBackwards(String text, Style style, FormattedCharSink sink) {
        for (int i = text.length() - 1; i >= 0; i--) {
            char letter = text.charAt(i);
            if (Character.isLowSurrogate(letter) && i > 0 && Character.isHighSurrogate(text.charAt(i - 1))) {
                i--;
                if (!sink.accept(i, style, Character.toCodePoint(text.charAt(i), letter))) return false;
            } else if (!one(text, i, style, sink)) {
                return false;
            }
        }
        return true;
    }

    public static boolean iterateFormatted(String text, Style style, FormattedCharSink sink) {
        return iterateFormatted(text, 0, style, sink);
    }

    public static boolean iterateFormatted(String text, int skip, Style style, FormattedCharSink sink) {
        return iterateFormatted(text, skip, style, style, sink);
    }

    public static boolean iterateFormatted(String text, int skip, Style currentStyle, Style defaultStyle, FormattedCharSink sink) {
        Style style = currentStyle;
        for (int i = skip; i < text.length(); i++) {
            char letter = text.charAt(i);
            if (letter == ChatFormatting.PREFIX_CODE) {
                if (i + 1 >= text.length()) break;
                ChatFormatting format = ChatFormatting.getByCode(text.charAt(i + 1));
                if (format != null) style = format == ChatFormatting.RESET ? defaultStyle : style.applyLegacyFormat(format);
                i++;
            } else if (Character.isHighSurrogate(letter) && i + 1 < text.length() && Character.isLowSurrogate(text.charAt(i + 1))) {
                if (!sink.accept(i, style, Character.toCodePoint(letter, text.charAt(i + 1)))) return false;
                i++;
            } else if (!one(text, i, style, sink)) {
                return false;
            }
        }
        return true;
    }

    public static boolean iterateFormatted(FormattedText text, Style style, FormattedCharSink sink) {
        return text.visit((own, part) -> iterateFormatted(part, 0, own, sink) ? Optional.empty() : FormattedText.STOP_ITERATION, style).isEmpty();
    }

    public static String filterBrokenSurrogates(String text) {
        StringBuilder kept = new StringBuilder();
        iterate(text, Style.EMPTY, (at, style, codePoint) -> {
            kept.appendCodePoint(codePoint);
            return true;
        });
        return kept.toString();
    }

    public static String getPlainText(FormattedText text) {
        StringBuilder kept = new StringBuilder();
        iterateFormatted(text, Style.EMPTY, (at, style, codePoint) -> {
            kept.appendCodePoint(codePoint);
            return true;
        });
        return kept.toString();
    }
}
