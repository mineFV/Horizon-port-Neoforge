package net.minecraft.server.level;

/**
 * The stand-in for the game's PlayerMap: the players a level's chunk map knows, none, players not being modelled (a
 * server without players gives none, observed); its other members refusing.
 */
public final class PlayerMap {
    public PlayerMap() {}
    public java.util.Set<ServerPlayer> getAllPlayers() {
        // Asked to tell them of something: what Horizon's clients draw comes from the block entities' compounds.
        net.minecraft.world.level.block.entity.HorizonBridge.telling();
        return java.util.Set.of();
    }
}
