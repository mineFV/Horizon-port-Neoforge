package net.minecraft.util;

/** The stand-in for the game's StringUtil: what a player may type (observed, ClientProbe). */
public class StringUtil {
    public static boolean isNullOrEmpty(String string) {
        return string == null || string.isEmpty();
    }

    /** No section sign, no control character. */
    /** Observed: nothing in it but what Java holds for blank, or nothing at all (null too). */
    public static boolean isBlank(String string) {
        if (string == null) return true;
        for (int i = 0; i < string.length(); i++) if (!isWhitespace(string.charAt(i))) return false;
        return true;
    }

    public static boolean isWhitespace(int character) {
        return Character.isWhitespace(character) || Character.isSpaceChar(character);
    }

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

    /** So many ticks as minutes and seconds, the hours before them where there are any. */
    public static String formatTickDuration(int ticks, float ticksPerSecond) {
        int seconds = Mth.floor(ticks / ticksPerSecond), minutes = seconds / 60, hours = minutes / 60;
        String rest = two(minutes % 60) + ":" + two(seconds % 60);
        return hours > 0 ? two(hours) + ":" + rest : rest;
    }

    private static String two(int n) {
        return n >= 0 && n < 10 ? "0" + n : Integer.toString(n);
    }
}
