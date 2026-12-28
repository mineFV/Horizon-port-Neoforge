package net.minecraft.server.level;

import net.minecraft.world.level.block.entity.HorizonAfar;

/**
 * The stand-in for the game's PlayerMap: the players a level's chunk map knows. Those who are in the level, once one plays here from another game: the mod's code sends them what they are to know of its
 * blocks. None in a world played alone, whose one client has the server's own objects (a server without players gives none, observed); its other members refusing.
 */
public final class PlayerMap {
    /** Not the game's: the level whose chunks these players have. */
    ServerLevel horizonLevel;

    public PlayerMap() {}
    public java.util.Set<ServerPlayer> getAllPlayers() {
        // Asked to tell them of something: what Horizon's clients draw comes from the block entities' compounds.
        net.minecraft.world.level.block.entity.HorizonBridge.telling();
        if (HorizonAfar.guests == 0) return java.util.Set.of();
        java.util.Set<ServerPlayer> all = new java.util.LinkedHashSet<>();
        for (HorizonPlayer player : HorizonPlayer.all()) if (player.level() == horizonLevel) all.add(player);
        return all;
    }
}
