package horizonneo.probe;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;

/** A text read part by part and letter by letter: a component's and its siblings', a translation's own words and arguments, the old signs of formats, halves of pairs of letters. */
final class LettersProbe {
    private LettersProbe() {}

    private static final String[] BITS = {"a", "Zz", " ", "§a", "§l", "§r", "§", "§x", "§C", "\ud83d\ude00", "\ud83d", "\ude00", "é", "%", "\n", ""};

    private static String brief(Style s) {
        return s.isEmpty() ? "" : "{" + s.getColor() + (s.isBold() ? "b" : "") + (s.isItalic() ? "i" : "") + (s.isUnderlined() ? "u" : "") + (s.isObfuscated() ? "o" : "") + "}";
    }

    private static FormattedCharSink into(StringBuilder b, int most) {
        int[] left = {most};
        return (at, style, codePoint) -> {
            b.append(at).append(brief(style)).append(Integer.toHexString(codePoint)).append(' ');
            return --left[0] != 0;
        };
    }

    private static String parts(FormattedText text) {
        StringBuilder b = new StringBuilder();
        Optional<String> none = text.visit(part -> {
            b.append('[').append(part).append(']');
            return Optional.empty();
        });
        b.append(none).append(' ');
        text.visit((style, part) -> {
            b.append('[').append(brief(style)).append(part).append(']');
            return Optional.empty();
        }, Style.EMPTY.withItalic(true));
        // Stopped at its second part.
        int[] count = {0};
        b.append(text.visit(part -> ++count[0] == 2 ? Optional.of(part) : Optional.empty())).append(text.visit((style, part) -> FormattedText.STOP_ITERATION, Style.EMPTY));
        return b.append(" '").append(text.getString()).append("' '").append(StringDecomposer.getPlainText(text)).append('\'').toString();
    }

    private static Component made(int seed) {
        Random random = new Random(seed);
        MutableComponent all = random.nextInt(4) == 0 ? Component.empty() : Component.literal(BITS[random.nextInt(BITS.length)] + seed);
        if (random.nextBoolean()) all.withStyle(ChatFormatting.values()[random.nextInt(22)]);
        for (int i = random.nextInt(4); i > 0; i--) {
            MutableComponent one = switch (random.nextInt(4)) {
                case 0 -> Component.empty();
                case 1 -> Component.literal("");
                case 2 -> Component.translatable("chat.type.text", Component.literal("who").withStyle(ChatFormatting.BOLD), i);
                default -> Component.literal(BITS[random.nextInt(BITS.length)] + BITS[random.nextInt(BITS.length)]);
            };
            if (random.nextBoolean()) one.withStyle(ChatFormatting.values()[random.nextInt(22)]);
            if (random.nextInt(3) == 0) one.append(Component.literal("in").withStyle(ChatFormatting.UNDERLINE));
            all.append(one);
        }
        return all;
    }

    static void run() {
        for (int seed = 0; seed < 60; seed++) {
            Component text = made(seed);
            GameProbe.p("letters parts " + seed, () -> parts(text));
            GameProbe.p("letters flat " + seed, () -> text.toFlatList() + " " + text.toFlatList(Style.EMPTY.withColor(ChatFormatting.RED)) + " " + text.tryCollapseToString() + " " + text.getString(0) + "|" + text.getString(1) + "|" + text.getString(4) + "|" + text.getString(90));
            GameProbe.p("letters formatted " + seed, () -> {
                StringBuilder b = new StringBuilder();
                b.append(StringDecomposer.iterateFormatted(text, Style.EMPTY.withBold(true), into(b, 100))).append(' ').append(StringDecomposer.iterateFormatted(text, Style.EMPTY, into(b, 3)));
                return b.toString();
            });
        }
        String[] templates = {"%s", "%s %s", "%2$s %1$s", "a%%b", "%", "%d", "%3$s", "%0$s", "50% off", "a %s", "%s a", "%1$s%1$s", "", "%%", "a%1$sb%sc%s"};
        for (String template : templates) {
            GameProbe.p("letters template '" + template + "'", () -> parts(Component.translatableWithFallback("horizonprobe.none", template, Component.literal("X").withStyle(ChatFormatting.RED), 7)) + parts(Component.translatableWithFallback("horizonprobe.none", template)));
        }
        for (int seed = 0; seed < 80; seed++) {
            Random random = new Random(1000 + seed);
            StringBuilder made = new StringBuilder();
            for (int i = random.nextInt(7); i >= 0; i--) made.append(BITS[random.nextInt(BITS.length)]);
            String text = made.toString();
            Style style = seed % 3 == 0 ? Style.EMPTY : seed % 3 == 1 ? Style.EMPTY.withColor(ChatFormatting.GOLD) : Style.EMPTY.withBold(true).withColor(0x123456);
            GameProbe.p("letters text " + seed, () -> {
                StringBuilder b = new StringBuilder();
                for (int most : new int[] {100, 2}) {
                    b.append(StringDecomposer.iterate(text, style, into(b, most))).append(' ').append(StringDecomposer.iterateBackwards(text, style, into(b, most))).append(' ').append(StringDecomposer.iterateFormatted(text, style, into(b, most))).append(' ');
                    b.append(StringDecomposer.iterateFormatted(text, Math.min(1, text.length()), style.withItalic(true), style, into(b, most))).append('|');
                }
                return b.append(StringDecomposer.filterBrokenSurrogates(text)).append(StringDecomposer.getPlainText(FormattedText.of(text, style))).toString();
            });
        }
        GameProbe.p("letters sequences", () -> {
            StringBuilder b = new StringBuilder();
            FormattedCharSequence one = FormattedCharSequence.codepoint('a', Style.EMPTY), ahead = FormattedCharSequence.forward("b§lc", Style.EMPTY), back = FormattedCharSequence.backward("def", Style.EMPTY.withBold(true));
            List<FormattedCharSequence> all = new ArrayList<>(List.of(FormattedCharSequence.EMPTY, one, ahead, back, FormattedCharSequence.forward("", Style.EMPTY), FormattedCharSequence.composite(), FormattedCharSequence.composite(one), FormattedCharSequence.composite(one, back),
                    FormattedCharSequence.composite(one, ahead, back), FormattedCharSequence.composite(List.of(back, one)), FormattedCharSequence.fromPair(ahead, one), FormattedCharSequence.fromList(List.of(one, one, one)),
                    FormattedCharSequence.forward("xyz", Style.EMPTY, c -> c + 1), FormattedCharSequence.backward("xyz", Style.EMPTY, c -> c - 1)));
            for (FormattedCharSequence s : all) for (int most : new int[] {100, 1, 2}) b.append(s.accept(into(b, most))).append(' ');
            b.append(FormattedCharSequence.composite(one) == one).append(FormattedCharSequence.composite() == FormattedCharSequence.EMPTY).append(FormattedCharSequence.forward("", Style.EMPTY) == FormattedCharSequence.EMPTY);
            return b.toString();
        });
        GameProbe.p("letters contains", () -> {
            Component a = Component.literal("a"), red = Component.literal("a").withStyle(ChatFormatting.RED), both = Component.literal("x").append(a).append(red), under = Component.literal("x").withStyle(ChatFormatting.RED).append(a);
            StringBuilder b = new StringBuilder();
            for (Component in : List.of(a, red, both, under)) for (Component of : List.of(a, red, both, under, Component.empty(), Component.literal("x"))) b.append(in.contains(of) ? 'y' : 'n');
            return b.toString();
        });
        GameProbe.p("letters styles", () -> {
            StringBuilder b = new StringBuilder();
            List<Style> styles = List.of(Style.EMPTY, Style.EMPTY.withColor(ChatFormatting.RED), Style.EMPTY.withBold(true), Style.EMPTY.withColor(ChatFormatting.BLUE).withBold(false).withInsertion("i"));
            for (Style style : styles) {
                for (ChatFormatting f : ChatFormatting.values()) b.append(style.applyLegacyFormat(f)).append(' ');
                for (Style under : styles) b.append(ComponentUtils.mergeStyles(Component.literal("m").setStyle(style), under)).append(' ');
            }
            return b.toString();
        });
    }

}
