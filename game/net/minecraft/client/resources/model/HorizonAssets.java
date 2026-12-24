package net.minecraft.client.resources.model;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.HorizonAsk;

/** Not the game's: the client's files (a mod's models), as Horizon has them, its resource packs' first. */
public final class HorizonAssets {
    private HorizonAssets() {}

    /** What reads them as the game's ResourceManager does. */
    public static final net.minecraft.server.packs.resources.ResourceManager MANAGER = new Files();

    private static final class Files implements net.minecraft.server.packs.resources.ResourceManager {
        @Override
        public java.util.Optional<net.minecraft.server.packs.resources.Resource> getResource(ResourceLocation location) {
            byte[] bytes = bytes(location);
            return bytes == null ? java.util.Optional.empty() : java.util.Optional.of(new net.minecraft.server.packs.resources.Resource(bytes));
        }
    }

    /** A file's bytes ("bytes id": each in a char's low half); null when no pack has it. */
    public static byte[] bytes(ResourceLocation id) {
        String all = HorizonAsk.ask("bytes " + id);
        if (all == null) return null;
        byte[] out = new byte[all.length()];
        for (int i = 0; i < out.length; i++) out[i] = (byte) all.charAt(i);
        return out;
    }

    /** A file's text ("asset id"); null when no pack has it. */
    public static String find(ResourceLocation id) {
        return HorizonAsk.ask("asset " + id);
    }

    public static String text(ResourceLocation id) {
        String text = find(id);
        if (text == null) throw new RuntimeException("Could not find " + id, new java.io.FileNotFoundException(id.toString()));
        return text;
    }
}
