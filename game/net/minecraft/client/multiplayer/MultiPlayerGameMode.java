package net.minecraft.client.multiplayer;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.HorizonAsk;

/** The stand-in for the game's MultiPlayerGameMode: the client's player's game mode, asked of Horizon ("gamemode"); what they do with it is Horizon's. */
public class MultiPlayerGameMode {
    public MultiPlayerGameMode(Minecraft minecraft, ClientPacketListener connection) {}

    public GameType getPlayerMode() {
        String said = HorizonAsk.ask("gamemode");
        for (GameType type : GameType.values()) if (type.getName().equals(said)) return type;
        throw new UnsupportedOperationException("no client says its player's game mode (horizon-port-neoforge)");
    }

    /** Whether they take what they want without using it up. */
    public boolean hasInfiniteItems() {
        return getPlayerMode().isCreative();
    }

    /** Observed: in survival and adventure. */
    public boolean canHurtPlayer() {
        return getPlayerMode().isSurvival();
    }
}
