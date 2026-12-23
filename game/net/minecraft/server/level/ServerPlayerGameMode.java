package net.minecraft.server.level;

/** The stand-in for the game's ServerPlayerGameMode: which game mode a player is in, as they are said to be (HorizonPlayer). What it does as they dig is Horizon's. */
public class ServerPlayerGameMode {
    private final ServerPlayer player;

    public ServerPlayerGameMode(ServerPlayer player) {
        this.player = player;
    }

    public net.minecraft.world.level.GameType getGameModeForPlayer() {
        if (player.isSpectator()) return net.minecraft.world.level.GameType.SPECTATOR;
        if (player.isCreative()) return net.minecraft.world.level.GameType.CREATIVE;
        return player.getAbilities().mayBuild ? net.minecraft.world.level.GameType.SURVIVAL : net.minecraft.world.level.GameType.ADVENTURE;
    }

    public boolean isCreative() {
        return getGameModeForPlayer() == net.minecraft.world.level.GameType.CREATIVE;
    }

    /** Observed: in survival and adventure. */
    public boolean isSurvival() {
        return !player.isSpectator() && !player.isCreative();
    }
}
