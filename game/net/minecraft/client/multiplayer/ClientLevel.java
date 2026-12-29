package net.minecraft.client.multiplayer;

/**
 * The stand-in for the game's ClientLevel: the level the player's client shows (Minecraft.level), the same Horizon's world is asked of
 * as its server's: its time, its blocks, its light. The mod's own block entities are the server's own in single player, whose level is the server's. Changing
 * it, and who else is in it, isn't modelled.
 */
public class ClientLevel extends net.minecraft.world.level.Level {
    /** Not the game's: the one there is. */
    public static final ClientLevel HORIZON = new ClientLevel();

    protected ClientLevel() {
        super(true);
    }

    /** Horizon draws a block again itself. */
    @Override
    public void sendBlockUpdated(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState oldState, net.minecraft.world.level.block.state.BlockState newState, int flags) {}

    @Override
    public net.minecraft.world.level.chunk.ChunkSource getChunkSource() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientLevel.getChunkSource");
    }

    /** Its server's, in single player. */
    @Override
    public net.minecraft.world.TickRateManager tickRateManager() {
        return net.minecraft.server.HorizonServer.start().tickRateManager();
    }

    /** Only one near the eye is made, but for the kinds that always are (HorizonParticles). */
    @Override
    public void addParticle(net.minecraft.core.particles.ParticleOptions particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        net.minecraft.client.particle.HorizonParticles.made(particleData, particleData.getType().getOverrideLimiter(), x, y, z, xSpeed, ySpeed, zSpeed);
    }

    @Override
    public void addParticle(net.minecraft.core.particles.ParticleOptions particle, boolean forceAlwaysRender, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        net.minecraft.client.particle.HorizonParticles.made(particle, particle.getType().getOverrideLimiter() || forceAlwaysRender, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    @Override
    public void addAlwaysVisibleParticle(net.minecraft.core.particles.ParticleOptions particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        addParticle(particleData, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    @Override
    public void addAlwaysVisibleParticle(net.minecraft.core.particles.ParticleOptions particleData, boolean ignoreRange, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        addParticle(particleData, ignoreRange, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    /** The one whose client it is: no other's is known here. */
    @Override
    public java.util.List<net.minecraft.client.player.AbstractClientPlayer> players() {
        net.minecraft.client.player.LocalPlayer player = net.minecraft.client.Minecraft.getInstance().player;
        return player == null ? java.util.List.of() : java.util.List.of(player);
    }

    @Override
    public void levelEvent(net.minecraft.world.entity.player.Player player, int type, net.minecraft.core.BlockPos pos, int data) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientLevel.levelEvent");
    }

    public net.minecraft.world.entity.Entity getEntity(int id) {
        return net.minecraft.world.entity.HorizonEntities.seen(id);
    }

    /** Its server's, in single player. */
    public net.minecraft.world.item.crafting.RecipeManager getRecipeManager() {
        return net.minecraft.server.HorizonServer.start().getRecipeManager();
    }

    /** On another game's server its blocks are what that one says, which does the same (a barrel that opens): nothing is changed ahead of it. */
    public boolean setBlock(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, int flags, int recursionLeft) {
        if (net.neoforged.neoforge.network.registration.HorizonPayloads.away) return false;
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.multiplayer.ClientLevel.setBlock");
    }

    public String toString() {
        return "ClientLevel";
    }

    public long dayTime() {
        return getDayTime();
    }

    /** For this player alone. TODO: silent for now (SimpleSoundInstance with a place isn't modelled). */
    @Override
    public void playLocalSound(double x, double y, double z, net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource category, float volume, float pitch, boolean distanceDelay) {}

    /** Heard by the server's level alone. */
    @SuppressWarnings("rawtypes")
    public void gameEvent(net.minecraft.core.Holder gameEvent, net.minecraft.world.phys.Vec3 pos, net.minecraft.world.level.gameevent.GameEvent.Context context) {}

    public int getHeight() {
        return net.minecraft.world.level.HorizonWorld.height(this);
    }

    public int getMinBuildHeight() {
        return net.minecraft.world.level.HorizonWorld.minBuildHeight(this);
    }

    public boolean hasChunk(int chunkX, int chunkZ) {
        return net.minecraft.world.level.HorizonWorld.hasChunk(this, chunkX, chunkZ);
    }

    @Override
    public int getHeight(net.minecraft.world.level.levelgen.Heightmap.Types heightmapType, int x, int z) {
        return net.minecraft.world.level.HorizonWorld.surface(this, heightmapType, x, z);
    }
}
