package net.minecraft.world.level;

import java.util.ArrayList;
import java.util.List;

/** The stand-ins' questions to Horizon's client on the JVM that runs the client probe: letters 5 pixels wide and one apart, a space 4, an i 1, as the other canvas's. */
public final class HorizonAsk {
    private HorizonAsk() {}

    /** The game's English texts that are asked here. */
    private static final java.util.Map<String, String> TEXTS = java.util.Map.of("container.inventory", "Inventory", "options.generic_value", "%s: %s", "options.on", "ON", "options.off", "OFF");

    /** The letters of a text in its JSON form. */
    public static String letters(String json) {
        return new net.minecraft.network.chat.HorizonFormattedText(json).getString();
    }

    /** A bold letter is one wider. */
    private static int wide(String json) {
        int[] all = {0};
        new net.minecraft.network.chat.HorizonFormattedText(json).visit((style, part) -> {
            all[0] += width(part) + (style.isBold() ? part.length() : 0);
            return java.util.Optional.empty();
        }, net.minecraft.network.chat.Style.EMPTY);
        return all[0];
    }

    private static int width(String s) {
        int w = 0;
        for (char c : s.toCharArray()) w += c == ' ' ? 4 : c == 'i' ? 2 : 6;
        return w;
    }

    public static String ask(String question) {
        int space = question.indexOf(' ');
        String what = space < 0 ? question : question.substring(0, space), about = question.substring(space + 1);
        return switch (what) {
            case "textwidth" -> String.valueOf(wide(about));
            case "textsplit" -> split(Integer.parseInt(about.substring(0, about.indexOf(' '))), letters(about.substring(about.indexOf(' ') + 1)));
            case "bidi" -> "false";
            case "clipboard" -> "";
            case "text" -> TEXTS.containsKey(about) ? "=" + TEXTS.get(about) : "-";
            case "bytes" -> null;
            case "asset" -> net.minecraft.client.renderer.texture.HorizonFiles.FILES.get(about);
            default -> null;
        };
    }

    /** Lines at most that wide, cut at the spaces, else where they are full. */
    private static String split(int width, String text) {
        List<String> lines = new ArrayList<>();
        if (!text.isEmpty()) {
            for (String part : text.split("\n", -1)) {
                while (width(part) > width) {
                    int fits = 0;
                    while (width(part.substring(0, fits + 1)) <= width) fits++;
                    int at = part.lastIndexOf(' ', fits);
                    lines.add(part.substring(0, at > 0 ? at : fits));
                    part = part.substring(at > 0 ? at + 1 : fits);
                }
                lines.add(part);
            }
        }
        StringBuilder out = new StringBuilder();
        for (String l : lines) out.append(out.length() > 0 ? "\n" : "").append("{\"text\":\"").append(l.replace("\\", "\\\\").replace("\"", "\\\"")).append("\"}");
        return out.toString();
    }
}
