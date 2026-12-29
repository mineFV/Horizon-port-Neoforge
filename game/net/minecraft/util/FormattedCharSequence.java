package net.minecraft.util;

import it.unimi.dsi.fastutil.ints.Int2IntFunction;
import java.util.List;
import net.minecraft.network.chat.Style;

/** The stand-in for the game's FormattedCharSequence: a text that gives its letters, each in its style, as they are drawn (observed: probe/LettersProbe). */
@FunctionalInterface
public interface FormattedCharSequence {
    FormattedCharSequence EMPTY = sink -> true;

    /** Whether all of it was wanted. */
    boolean accept(FormattedCharSink sink);

    static FormattedCharSequence codepoint(int codePoint, Style style) {
        return sink -> sink.accept(0, style, codePoint);
    }

    static FormattedCharSequence forward(String text, Style style) {
        return text.isEmpty() ? EMPTY : sink -> StringDecomposer.iterate(text, style, sink);
    }

    static FormattedCharSequence forward(String text, Style style, Int2IntFunction codePointMapper) {
        return text.isEmpty() ? EMPTY : sink -> StringDecomposer.iterate(text, style, decorateOutput(sink, codePointMapper));
    }

    static FormattedCharSequence backward(String text, Style style) {
        return text.isEmpty() ? EMPTY : sink -> StringDecomposer.iterateBackwards(text, style, sink);
    }

    static FormattedCharSequence backward(String text, Style style, Int2IntFunction codePointMapper) {
        return text.isEmpty() ? EMPTY : sink -> StringDecomposer.iterateBackwards(text, style, decorateOutput(sink, codePointMapper));
    }

    static FormattedCharSink decorateOutput(FormattedCharSink sink, Int2IntFunction codePointMapper) {
        return (at, style, codePoint) -> sink.accept(at, style, codePointMapper.get(codePoint));
    }

    static FormattedCharSequence composite() {
        return EMPTY;
    }

    static FormattedCharSequence composite(FormattedCharSequence sequence) {
        return sequence;
    }

    static FormattedCharSequence composite(FormattedCharSequence first, FormattedCharSequence second) {
        return fromPair(first, second);
    }

    static FormattedCharSequence composite(FormattedCharSequence... parts) {
        return composite(List.of(parts));
    }

    static FormattedCharSequence composite(List<FormattedCharSequence> parts) {
        return switch (parts.size()) {
            case 0 -> EMPTY;
            case 1 -> parts.get(0);
            case 2 -> fromPair(parts.get(0), parts.get(1));
            default -> fromList(List.copyOf(parts));
        };
    }

    static FormattedCharSequence fromPair(FormattedCharSequence first, FormattedCharSequence second) {
        return sink -> first.accept(sink) && second.accept(sink);
    }

    static FormattedCharSequence fromList(List<FormattedCharSequence> parts) {
        return sink -> {
            for (FormattedCharSequence part : parts) if (!part.accept(sink)) return false;
            return true;
        };
    }
}
