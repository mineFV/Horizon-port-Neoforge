package net.minecraft.client.multiplayer;

/**
 * The stand-in for the game's ClientLevel: the level a mod's screen asks its client for (Minecraft.level): its time, its registries
 * (Level's own, asked of Horizon's client); what it holds isn't modelled: a screen's machine is the server's own (HorizonScreens).
 */
public class ClientLevel extends net.minecraft.world.level.Level {
    /** Not the game's: the one there is. */
    public static final ClientLevel HORIZON = new ClientLevel();

    protected ClientLevel() {
        super();
    }
    public void addParticle(net.minecraft.core.particles.ParticleOptions p0, double p1, double p2, double p3, double p4, double p5, double p6) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientLevel.addParticle");
    }
    /** Not modelled: who its client sees. */
    @Override
    public java.util.List<net.minecraft.client.player.AbstractClientPlayer> players() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientLevel.players");
    }
    @Override
    public void levelEvent(net.minecraft.world.entity.player.Player p0, int p1, net.minecraft.core.BlockPos p2, int p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientLevel.levelEvent");
    }
    public net.minecraft.world.entity.Entity getEntity(int p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientLevel.getEntity");
    }
    public net.minecraft.world.item.crafting.RecipeManager getRecipeManager() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientLevel.getRecipeManager");
    }
    public boolean setBlock(net.minecraft.core.BlockPos p0, net.minecraft.world.level.block.state.BlockState p1, int p2, int p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientLevel.setBlock");
    }
    public java.lang.String toString() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientLevel.toString");
    }
    public long dayTime() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientLevel.dayTime");
    }
    public void gameEvent(net.minecraft.core.Holder p0, net.minecraft.world.phys.Vec3 p1, net.minecraft.world.level.gameevent.GameEvent.Context p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientLevel.gameEvent");
    }
    public int getHeight() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientLevel.getHeight");
    }
    public int getMinBuildHeight() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientLevel.getMinBuildHeight");
    }
    public boolean hasChunk(int p0, int p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientLevel.hasChunk");
    }
}
