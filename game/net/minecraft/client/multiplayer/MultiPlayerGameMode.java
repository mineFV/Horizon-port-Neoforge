package net.minecraft.client.multiplayer;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class MultiPlayerGameMode {
    public MultiPlayerGameMode(net.minecraft.client.Minecraft p0, net.minecraft.client.multiplayer.ClientPacketListener p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.MultiPlayerGameMode.<init>");
    }
    public boolean canHurtPlayer() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.MultiPlayerGameMode.canHurtPlayer");
    }
    public net.minecraft.world.level.GameType getPlayerMode() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.MultiPlayerGameMode.getPlayerMode");
    }
}
