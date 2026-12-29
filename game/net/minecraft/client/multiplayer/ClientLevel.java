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

    /** One of the client's own (HorizonCopies) lives a tick more. */
    public void tickNonPassenger(net.minecraft.world.entity.Entity entity) {
        entity.setOldPosAndRot();
        entity.tickCount++;
        if (net.neoforged.neoforge.event.EventHooks.fireEntityTickPre(entity).isCanceled()) return;
        entity.tick();
        net.neoforged.neoforge.event.EventHooks.fireEntityTickPost(entity);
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

    /** A sound that is told of here is one its server tells the others of: only the one whose client it is makes it, when it is theirs. */
    @Override
    public void playSound(net.minecraft.world.entity.player.Player player, double x, double y, double z, net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource category, float volume, float pitch) {
        if (player != null && player == net.minecraft.client.Minecraft.getInstance().player) playLocalSound(x, y, z, sound, category, volume, pitch, false);
    }

    /** For this player alone; `distanceDelay`: one from afar comes later, as thunder does (Horizon's audio.rs, MIT). */
    @Override
    public void playLocalSound(double x, double y, double z, net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource category, float volume, float pitch, boolean distanceDelay) {
        double far = net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher.HORIZON.camera.getPosition().distanceToSqr(x, y, z);
        net.minecraft.client.resources.sounds.SimpleSoundInstance made = new net.minecraft.client.resources.sounds.SimpleSoundInstance(sound, category, volume, pitch,
                net.minecraft.util.RandomSource.create(random.nextLong()), x, y, z);
        net.minecraft.client.sounds.SoundManager sounds = net.minecraft.client.Minecraft.getInstance().getSoundManager();
        if (distanceDelay && far > 100.0) sounds.playDelayed(made, (int) (Math.sqrt(far) / 40.0 * 20.0));
        else sounds.play(made);
    }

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

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public boolean shouldTickDeath(net.minecraft.world.entity.Entity a0) {
        return super.shouldTickDeath(a0);
    }

    @Override
    public void destroyBlockProgress(int a0, net.minecraft.core.BlockPos a1, int a2) {
        super.destroyBlockProgress(a0, a1, a2);
    }

    /** A client's level ticks nothing later. */
    @Override
    public net.minecraft.world.ticks.LevelTickAccess<net.minecraft.world.level.block.Block> getBlockTicks() {
        return net.minecraft.world.ticks.HorizonNoTicks.NONE;
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void playSeededSound(net.minecraft.world.entity.player.Player a0, double a1, double a2, double a3, net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> a4, net.minecraft.sounds.SoundSource a5, float a6, float a7, long a8) {
        super.playSeededSound(a0, a1, a2, a3, a4, a5, a6, a7, a8);
    }

    @Override
    public void playSeededSound(net.minecraft.world.entity.player.Player a0, net.minecraft.world.entity.Entity a1, net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> a2, net.minecraft.sounds.SoundSource a3, float a4, float a5, long a6) {
        super.playSeededSound(a0, a1, a2, a3, a4, a5, a6);
    }

    @Override
    public net.minecraft.world.scores.Scoreboard getScoreboard() {
        return super.getScoreboard();
    }
}
