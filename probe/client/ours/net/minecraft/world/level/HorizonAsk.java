package net.minecraft.world.level;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The stand-ins' questions to Horizon's client on the JVM that runs the client probe: letters 5 pixels wide and one apart, a space 4, an i 1, as the other canvas's. */
public final class HorizonAsk {
    private HorizonAsk() {}

    private static final Pattern WORDS = Pattern.compile("\"(text|translate)\":\"((?:[^\"\\\\]|\\\\.)*)\"");

    /** The letters of a text in its JSON form: its literals, its translations in English (the inventory's name alone). */
    public static String letters(String json) {
        StringBuilder out = new StringBuilder();
        for (Matcher m = WORDS.matcher(json); m.find();) {
            String s = m.group(2).replace("\\\"", "\"").replace("\\n", "\n").replace("\\\\", "\\");
            for (int at = s.indexOf("\\u"); at >= 0; at = s.indexOf("\\u")) s = s.substring(0, at) + (char) Integer.parseInt(s.substring(at + 2, at + 6), 16) + s.substring(at + 6);
            out.append(m.group(1).equals("translate") && s.equals("container.inventory") ? "Inventory" : s);
        }
        return out.toString();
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
            case "textwidth" -> String.valueOf(width(letters(about)));
            case "textsplit" -> split(Integer.parseInt(about.substring(0, about.indexOf(' '))), letters(about.substring(about.indexOf(' ') + 1)));
            case "bidi" -> "false";
            case "clipboard" -> "";
            case "text" -> "-";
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
