package net.minecraft.locale;

import java.util.HashMap;
import java.util.Map;

/**
 * Not the game's: the language Language.getInstance() gives, its texts as given (given): those of some keys, and
 * whether no other key has one (all). A key it wasn't given is asked of whoever runs the mod's Java (HorizonWorld.text:
 * Horizon's client, in the player's language, for a screen's tooltip); where no one answers (a server's tick), it says
 * it can't.
 */
public final class HorizonLanguage extends Language {
    static final HorizonLanguage INSTANCE = new HorizonLanguage();

    private final Map<String, String> texts = new HashMap<>();
    private boolean all;

    private HorizonLanguage() {}

    /** The texts of some keys ("key=text" lines), and whether they are all there are. Not the game's API. */
    public static synchronized void given(String lines, boolean all) {
        for (String line : lines.split("\n")) {
            int eq = line.indexOf('=');
            if (eq > 0) INSTANCE.texts.put(line.substring(0, eq), line.substring(eq + 1));
        }
        INSTANCE.all = all;
    }

    @Override
    public synchronized String getOrDefault(String key, String fallback) {
        String text = texts.get(key);
        if (text != null) return text;
        if (all) return fallback;
        String asked = net.minecraft.world.level.HorizonWorld.text(key);
        if (asked != null) return asked.startsWith("=") ? asked.substring(1) : fallback;
        throw new IllegalStateException("the game's text of " + key + " isn't known here (horizon-port-neoforge)");
    }

    @Override
    public synchronized boolean has(String key) {
        if (texts.containsKey(key)) return true;
        if (all) return false;
        String asked = net.minecraft.world.level.HorizonWorld.text(key);
        if (asked != null) return asked.startsWith("=");
        throw new IllegalStateException("the game's text of " + key + " isn't known here (horizon-port-neoforge)");
    }

    @Override
    public boolean isDefaultRightToLeft() {
        return false;
    }
}
