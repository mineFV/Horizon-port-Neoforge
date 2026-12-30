package net.minecraft.locale;

import java.util.HashMap;
import java.util.Map;

/**
 * Not the game's: the language Language.getInstance() gives, its texts as given (given): those of some keys, and
 * whether no other key has one (all). A key it wasn't given is asked of whoever runs the mod's Java (HorizonWorld.text:
 * Horizon's client, in the player's language, for a screen's tooltip); where no one answers (a server's tick), it is the client's when the same
 * game has one (NeoForge has one language for both: a QIO's items are sorted by their names there), its files read as one is first asked for so
 * (client); else the mod's own in English, as a server reads its jar's (`ownlang`), and for another it says it can't.
 */
public final class HorizonLanguage extends Language {
    static final HorizonLanguage INSTANCE = new HorizonLanguage();

    private final Map<String, String> texts = new HashMap<>();
    private boolean all;

    /** The mod's own texts in English; null until one is asked for. */
    private Map<String, String> own;

    /** The client's language's code, its files' texts until they are read, then what they say, the later over the earlier. */
    private String code;
    private java.util.List<String> files = java.util.List.of();
    private Map<String, String> clients;

    private HorizonLanguage() {}

    /** A tick of the client's: its language's files, when it isn't the one it was. */
    public static void client(java.util.List<net.neoforged.fml.HorizonModContainer> mods) {
        String now = net.minecraft.world.level.HorizonWorld.text("language.code");
        if (now == null || !now.startsWith("=") || now.equals(INSTANCE.code)) return;
        java.util.List<String> files = new java.util.ArrayList<>();
        for (String code : new String[] {"en_us", now.substring(1).toLowerCase(java.util.Locale.ROOT)}) {
            for (int i = -1; i < mods.size(); i++) {
                String file = net.minecraft.world.level.HorizonAsk.ask("asset " + (i < 0 ? "minecraft" : mods.get(i).getModId()) + ":lang/" + code + ".json");
                if (file != null && !files.contains(file)) files.add(file);
            }
        }
        INSTANCE.told(now, files);
    }

    private synchronized void told(String now, java.util.List<String> of) {
        code = now;
        files = of;
        clients = null;
    }

    /** The client's text of a key; null when it has none, or there is no client here. */
    private String clients(String key) {
        if (clients == null) {
            clients = new HashMap<>();
            for (String file : files) read(file, clients);
            files = java.util.List.of();
        }
        return clients.get(key);
    }

    private static void read(String file, Map<String, String> into) {
        for (Map.Entry<String, com.google.gson.JsonElement> e : com.google.gson.JsonParser.parseString(file).getAsJsonObject().entrySet()) {
            if (e.getValue().isJsonPrimitive()) into.put(e.getKey(), e.getValue().getAsString());
        }
    }

    private String own(String key) {
        if (own == null) {
            String file = net.minecraft.world.level.HorizonAsk.ask("ownlang");
            Map<String, String> read = new HashMap<>();
            if (file != null) read(file, read);
            own = read;
        }
        return own.get(key);
    }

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
        if (code != null) return clients(key) != null ? clients(key) : fallback;
        if (own(key) != null) return own(key);
        throw new IllegalStateException("the game's text of " + key + " isn't known here (horizon-port-neoforge)");
    }

    @Override
    public synchronized boolean has(String key) {
        if (texts.containsKey(key)) return true;
        if (all) return false;
        String asked = net.minecraft.world.level.HorizonWorld.text(key);
        if (asked != null) return asked.startsWith("=");
        if (code != null) return clients(key) != null;
        if (own(key) != null) return true;
        throw new IllegalStateException("the game's text of " + key + " isn't known here (horizon-port-neoforge)");
    }

    @Override
    public boolean isDefaultRightToLeft() {
        return false;
    }

    @Override
    public net.minecraft.util.FormattedCharSequence getVisualOrder(net.minecraft.network.chat.FormattedText text) {
        return new net.minecraft.client.gui.HorizonLine(text);
    }
}
