package net.minecraft.client.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.HorizonText;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.client.extensions.IFontExtension;
import org.joml.Matrix4f;

/**
 * The stand-in for the game's Font: Horizon's own, which measures a text and cuts it in lines ("textwidth", "textsplit": the
 * client's Font.width and Font.split, in the player's language, with their fonts) and draws it. What is drawn (the colour of a text
 * without alpha, what drawInBatch gives back) is observed (ClientProbe).
 */
public class Font implements IFontExtension {
    public static final int ALPHA_CUTOFF = 8;

    public final int lineHeight = 9;

    /** The widths asked already; a screen's opening asks them again (another language, other fonts). */
    private static final Map<String, Integer> WIDTHS = new HashMap<>();

    public Font(java.util.function.Function<net.minecraft.resources.ResourceLocation, net.minecraft.client.gui.font.FontSet> fonts, boolean filterFishyGlyphs) {}

    /** Not the game's: what was measured is forgotten. */
    public static void again() {
        WIDTHS.clear();
    }

    private static String json(FormattedText text) {
        return net.minecraft.network.chat.HorizonFormattedText.json(text);
    }

    private static int measured(String json) {
        Integer known = WIDTHS.get(json);
        if (known != null) return known;
        String answer = net.minecraft.world.level.HorizonAsk.ask("textwidth " + json);
        if (answer == null) throw new UnsupportedOperationException("no client measures a text (horizon-port-neoforge)");
        int width = Integer.parseInt(answer);
        if (WIDTHS.size() > 4096) WIDTHS.clear();
        WIDTHS.put(json, width);
        return width;
    }

    /** The colour a text is drawn with: one whose alpha is under 4 is opaque. */
    private static int adjustColor(int color) {
        return (color & -67108864) == 0 ? color | -16777216 : color;
    }

    public int drawInBatch(String text, float x, float y, int color, boolean dropShadow, Matrix4f matrix, MultiBufferSource buffer, DisplayMode displayMode, int backgroundColor, int packedLightCoords) {
        return drawInBatch(text, x, y, color, dropShadow, matrix, buffer, displayMode, backgroundColor, packedLightCoords, isBidirectional());
    }

    public int drawInBatch(String text, float x, float y, int color, boolean dropShadow, Matrix4f matrix, MultiBufferSource buffer, DisplayMode displayMode, int backgroundColor, int packedLightCoords, boolean bidirectional) {
        return drawInBatch(new HorizonLine(Component.literal(text)), x, y, color, dropShadow, matrix, buffer, displayMode, backgroundColor, packedLightCoords);
    }

    public int drawInBatch(Component text, float x, float y, int color, boolean dropShadow, Matrix4f matrix, MultiBufferSource buffer, DisplayMode displayMode, int backgroundColor, int packedLightCoords) {
        return drawInBatch(text.getVisualOrderText(), x, y, color, dropShadow, matrix, buffer, displayMode, backgroundColor, packedLightCoords);
    }

    public int drawInBatch(FormattedCharSequence text, float x, float y, int color, boolean dropShadow, Matrix4f matrix, MultiBufferSource buffer, DisplayMode displayMode, int backgroundColor, int packedLightCoords) {
        if (buffer instanceof net.minecraft.client.renderer.HorizonPainter world) {
            String of = HorizonLine.of(text).json();
            int wide = measured(of);
            if (wide > 0) world.text(of, x, y, adjustColor(color), dropShadow, matrix, displayMode == DisplayMode.SEE_THROUGH, displayMode == DisplayMode.POLYGON_OFFSET, backgroundColor, packedLightCoords);
            return (int) (x + wide) + (dropShadow ? 1 : 0);
        }
        if (displayMode != DisplayMode.NORMAL || backgroundColor != 0) throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.Font.drawInBatch, seen through or on a background");
        String json = HorizonLine.of(text).json();
        int width = measured(json);
        if (width > 0) HorizonDrawing.draw(HorizonDrawing.TEXT, json, null, matrix, new float[] {x, y}, HorizonDrawing.tint(adjustColor(color)), dropShadow ? 1 : 0);
        return (int) (x + width) + (dropShadow ? 1 : 0);
    }

    public int width(String text) {
        return text == null || text.isEmpty() ? 0 : measured(HorizonText.json(Component.literal(text)));
    }

    public int width(FormattedText text) {
        return measured(json(text));
    }

    public int width(FormattedCharSequence text) {
        return measured(HorizonLine.of(text).json());
    }

    /** The first characters of a text that are at most that wide together. */
    public String plainSubstrByWidth(String text, int maxWidth) {
        int length = text.length();
        while (length > 0 && width(text.substring(0, length)) > maxWidth) length--;
        return text.substring(0, length);
    }

    /** Its last ones, when from its end. */
    public String plainSubstrByWidth(String text, int maxWidth, boolean tail) {
        if (!tail) return plainSubstrByWidth(text, maxWidth);
        int from = 0;
        while (from < text.length() && width(text.substring(from)) > maxWidth) from++;
        return text.substring(from);
    }

    /** As much of its beginning as is no wider, each part in its own style (observed: probe/client/WidgetProbe). */
    public FormattedText substrByWidth(FormattedText text, int maxWidth) {
        java.util.List<FormattedText> kept = new java.util.ArrayList<>();
        int[] left = {maxWidth};
        text.visit((style, part) -> {
            int wide = width(FormattedText.of(part, style));
            if (wide <= left[0]) {
                left[0] -= wide;
                if (!part.isEmpty()) kept.add(FormattedText.of(part, style));
                return java.util.Optional.empty();
            }
            int end = 0;
            while (end < part.length()) {
                int next = part.offsetByCodePoints(end, 1);
                if (width(FormattedText.of(part.substring(0, next), style)) > left[0]) break;
                end = next;
            }
            if (end > 0) kept.add(FormattedText.of(part.substring(0, end), style));
            return FormattedText.STOP_ITERATION;
        }, net.minecraft.network.chat.Style.EMPTY);
        return kept.isEmpty() ? FormattedText.EMPTY : kept.size() == 1 ? kept.get(0) : FormattedText.composite(kept);
    }

    public int wordWrapHeight(String text, int maxWidth) {
        return 9 * split(Component.literal(text), maxWidth).size();
    }

    public int wordWrapHeight(FormattedText text, int maxWidth) {
        return 9 * split(text, maxWidth).size();
    }

    public List<FormattedCharSequence> split(FormattedText text, int maxWidth) {
        String answer = net.minecraft.world.level.HorizonAsk.ask("textsplit " + maxWidth + " " + json(text));
        if (answer == null) throw new UnsupportedOperationException("no client cuts a text in lines (horizon-port-neoforge)");
        List<FormattedCharSequence> lines = new ArrayList<>();
        int from = 0;
        while (from < answer.length()) {
            int to = answer.indexOf('\n', from);
            if (to < 0) to = answer.length();
            lines.add(new HorizonLine(new net.minecraft.network.chat.HorizonFormattedText(answer.substring(from, to))));
            from = to + 1;
        }
        return lines;
    }

    /** Whether the player's language is written from right to left ("bidi"). */
    public boolean isBidirectional() {
        return "true".equals(net.minecraft.world.level.HorizonAsk.ask("bidi"));
    }

    @Override
    public Font self() {
        return this;
    }

    public enum DisplayMode {
        NORMAL, SEE_THROUGH, POLYGON_OFFSET
    }
}
