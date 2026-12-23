package net.neoforged.neoforge.common;

/**
 * The stand-in for NeoForge's UsernameCache: the names of the players Horizon has told of, in this world or since the game began (HorizonPlayer);
 * NeoForge keeps them in a file of the game's, for every world.
 */
public final class UsernameCache {
    private UsernameCache() {}

    public static String getLastKnownUsername(java.util.UUID uuid) {
        return net.minecraft.server.level.HorizonPlayer.name(uuid);
    }

    public static boolean containsUUID(java.util.UUID uuid) {
        return getLastKnownUsername(uuid) != null;
    }
}
