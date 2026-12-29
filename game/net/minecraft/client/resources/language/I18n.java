package net.minecraft.client.resources.language;

import net.minecraft.locale.Language;

/** The stand-in for the client's I18n: a text of the player's language with what goes in it, the key itself where there is none (observed: ClientProbe). */
public class I18n {
    private I18n() {}

    public static String get(String key, Object... args) {
        String text = Language.getInstance().getOrDefault(key);
        try {
            return String.format(java.util.Locale.ROOT, text, args);
        } catch (java.util.IllegalFormatException e) {
            return "Format error: " + text;
        }
    }

    public static boolean exists(String key) {
        return Language.getInstance().has(key);
    }
}
