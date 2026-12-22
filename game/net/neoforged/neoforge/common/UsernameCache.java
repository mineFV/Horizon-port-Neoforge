package net.neoforged.neoforge.common;

/** The stand-in for NeoForge's UsernameCache: the names of the players Horizon has told of since the game began (HorizonPlayer); NeoForge keeps those of the games before too. */
public final class UsernameCache {
    private UsernameCache() {}

    public static String getLastKnownUsername(java.util.UUID uuid) {
        return net.minecraft.server.level.HorizonPlayer.name(uuid);
    }

    public static boolean containsUUID(java.util.UUID uuid) {
        return getLastKnownUsername(uuid) != null;
    }
}
