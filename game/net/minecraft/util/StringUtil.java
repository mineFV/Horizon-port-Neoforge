package net.minecraft.util;

/** The stand-in for the game's StringUtil: what a player may type (observed, ClientProbe). */
public class StringUtil {
    public static boolean isNullOrEmpty(String string) {
        return string == null || string.isEmpty();
    }

    /** No section sign, no control character. */
    public static boolean isAllowedChatCharacter(char character) {
        return character != 167 && character >= ' ' && character != 127;
    }

    /** At most 16 characters from ! to ~. */
    public static boolean isValidPlayerName(String playerName) {
        if (playerName.length() > 16) return false;
        for (int i = 0; i < playerName.length(); i++) if (playerName.charAt(i) <= ' ' || playerName.charAt(i) >= 127) return false;
        return true;
    }

    public static String filterText(String text) {
        return filterText(text, false);
    }

    public static String filterText(String text, boolean allowLineBreaks) {
        StringBuilder kept = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (isAllowedChatCharacter(c) || allowLineBreaks && c == '\n') kept.append(c);
        }
        return kept.toString();
    }
}
