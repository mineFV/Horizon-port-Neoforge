package net.minecraft.world.level;

import net.neoforged.neoforge.attachment.AttachmentHolder;
import net.neoforged.neoforge.common.extensions.ILevelExtension;

/**
 * The stand-in for the game's Level: a server's (ServerLevel), or the one the client of the player who plays here shows (ClientLevel). The world itself is Horizon's, reached through the hook points.
 */
public abstract class Level extends AttachmentHolder implements LevelAccessor, AutoCloseable, ILevelExtension {
    /** While a mod puts back what it had placed, or notes what it places: its own to set (NeoForge's BlockSnapshot). */
    public boolean restoringBlockSnapshots;
    public boolean captureBlockSnapshots;

    /** The game's three levels' keys (observed). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final net.minecraft.resources.ResourceKey<Level> OVERWORLD = (net.minecraft.resources.ResourceKey) net.minecraft.resources.ResourceKey.create((net.minecraft.resources.ResourceKey) net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.ResourceLocation.withDefaultNamespace("overworld"));
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final net.minecraft.resources.ResourceKey<Level> NETHER = (net.minecraft.resources.ResourceKey) net.minecraft.resources.ResourceKey.create((net.minecraft.resources.ResourceKey) net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.ResourceLocation.withDefaultNamespace("the_nether"));
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final net.minecraft.resources.ResourceKey<Level> END = (net.minecraft.resources.ResourceKey) net.minecraft.resources.ResourceKey.create((net.minecraft.resources.ResourceKey) net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.ResourceLocation.withDefaultNamespace("the_end"));

    public final boolean isClientSide;

    /**
     * The level's random generator, a LegacyRandomSource from a unique seed: "made by RandomSource.create()", as
     * Horizon's own code says of vanilla's Level.random (horizon-core/src/random/owner.rs, MIT). One per level object.
     */
    public final net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create();

    /** A server's level saves them (ServerLevel). */
    @Override
    protected boolean horizonKeeps() {
        return false;
    }

    protected Level() {
        this(false);
    }

    protected Level(boolean isClientSide) {
        this.isClientSide = isClientSide;
    }

    /** Whether rain falls there now: Horizon's own (its LevelRef::is_raining_at). */
    public boolean isRainingAt(net.minecraft.core.BlockPos position) {
        String answer = HorizonWorld.ask(this, "rainingat " + position.getX() + " " + position.getY() + " " + position.getZ());
        if (answer == null) throw new IllegalStateException("no world says whether it rains there");
        return answer.equals("true");
    }

    private static final net.minecraft.world.level.border.WorldBorder BORDER = new net.minecraft.world.level.border.WorldBorder();

    /** Horizon's own, one for all its levels. */
    public net.minecraft.world.level.border.WorldBorder getWorldBorder() {
        return BORDER;
    }

    public boolean mayInteract(net.minecraft.world.entity.player.Player player, net.minecraft.core.BlockPos pos) {
        return true;
    }

    /** Its clients told that a block changed there. */
    public abstract void sendBlockUpdated(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState oldState, net.minecraft.world.level.block.state.BlockState newState, int flags);

    public abstract net.minecraft.world.level.chunk.ChunkSource getChunkSource();

    /** A client's flows nowhere. */
    @Override
    public void scheduleTick(net.minecraft.core.BlockPos pos, net.minecraft.world.level.material.Fluid fluid, int delay) {}

    /** Whether its world runs now: its server's (ServerLevel), and in single player its client's too. */
    public abstract net.minecraft.world.TickRateManager tickRateManager();

    /** Particles are a client's own business (ClientLevel): on a server's level, nothing (observed: ParticleProbe). */
    public void addParticle(net.minecraft.core.particles.ParticleOptions particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {}

    public void addParticle(net.minecraft.core.particles.ParticleOptions particle, boolean forceAlwaysRender, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {}

    public void addAlwaysVisibleParticle(net.minecraft.core.particles.ParticleOptions particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {}

    public void addAlwaysVisibleParticle(net.minecraft.core.particles.ParticleOptions particleData, boolean ignoreRange, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {}

    /** One that times nothing, as when no profiler is on. */
    public net.minecraft.util.profiling.ProfilerFiller getProfiler() {
        return net.minecraft.util.profiling.HorizonProfiler.INSTANCE;
    }

    public java.util.function.Supplier<net.minecraft.util.profiling.ProfilerFiller> getProfilerSupplier() {
        return () -> net.minecraft.util.profiling.HorizonProfiler.INSTANCE;
    }

    /** False: a server's (see above). */
    @Override
    public boolean isClientSide() {
        return isClientSide;
    }

    /** The state at a position, from Horizon's world (HorizonWorld): its block, in its default state. */
    public net.minecraft.world.level.block.state.BlockState getBlockState(net.minecraft.core.BlockPos pos) {
        return HorizonWorld.blockState(this, pos);
    }

    /**
     * The block entity at a position: the mod's one the bridge keeps there (made at its first tick in Horizon's world),
     * while the block there is still its block (HorizonBridge.at); null when there is none, none was made there yet, or
     * the block there is another one.
     */
    @Override
    public net.minecraft.world.level.block.entity.BlockEntity getBlockEntity(net.minecraft.core.BlockPos pos) {
        return net.minecraft.world.level.block.entity.HorizonBridge.at(this, pos);
    }

    /**
     * The mod's block entity kept at a position goes: the level no longer finds it, then it is told (setRemoved), in the
     * order observed in a server (essais' explore Removals). The comparators beside it, which the game then tells, are
     * Horizon's: its own removal of the block does it.
     */
    public void removeBlockEntity(net.minecraft.core.BlockPos pos) {
        net.minecraft.world.level.block.entity.HorizonBridge.removeBlockEntity((net.minecraft.server.level.ServerLevel) this, pos);
    }

    /**
     * Whether a position is within the world's bounds (30,000,000 blocks on x and z, and the level's build height), as
     * Horizon's world answers it (HorizonWorld: "bounds").
     */
    public boolean isInWorldBounds(net.minecraft.core.BlockPos pos) {
        return HorizonWorld.inWorldBounds(this, pos);
    }

    /** Whether a position is inside the level's height and its chunk loaded, as Horizon's world answers it (HorizonWorld: "isloaded"). */
    public boolean isLoaded(net.minecraft.core.BlockPos pos) {
        return HorizonWorld.isLoaded(this, pos);
    }

    /** The fluid of the state there (observed: the same object). */
    @Override
    public net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.core.BlockPos pos) {
        return getBlockState(pos).getFluidState();
    }

    /**
     * Sets the state at a position, through Horizon's world (HorizonWorld.setBlock), whose own neighbours hear of it as the
     * flags say. How far updates may go on (`recursion`) is Horizon's.
     */
    @Override
    public boolean setBlock(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, int flags, int recursion) {
        return HorizonWorld.setBlock(this, pos, state, flags);
    }

    @Override
    public boolean setBlock(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, int flags) {
        return setBlock(pos, state, flags, 512);
    }

    /** The block there gone, Horizon's own removal, its fluid left. */
    @Override
    public boolean removeBlock(net.minecraft.core.BlockPos pos, boolean moving) {
        return HorizonWorld.removeBlock(this, pos, moving);
    }

    /** The block there broken, Horizon's own way: its drops when asked, its particles and sound. By an entity: not modelled (none is known). */
    @Override
    public boolean destroyBlock(net.minecraft.core.BlockPos pos, boolean dropBlock, net.minecraft.world.entity.Entity entity, int recursion) {
        if (entity != null) throw new UnsupportedOperationException("a block broken by an entity isn't modelled (horizon-port-neoforge)");
        return HorizonWorld.destroyBlock(this, pos, dropBlock);
    }

    // ---- its entities, Horizon's (HorizonEntities) ----

    @Override
    public java.util.List<net.minecraft.world.entity.Entity> getEntities(net.minecraft.world.entity.Entity entity, net.minecraft.world.phys.AABB area, java.util.function.Predicate<? super net.minecraft.world.entity.Entity> predicate) {
        java.util.List<net.minecraft.world.entity.Entity> found = new java.util.ArrayList<>();
        for (net.minecraft.world.entity.Entity there : net.minecraft.world.entity.HorizonEntities.in(this, area)) if (there != entity && predicate.test(there)) found.add(there);
        return found;
    }

    @Override
    public <T extends net.minecraft.world.entity.Entity> java.util.List<T> getEntities(net.minecraft.world.level.entity.EntityTypeTest<net.minecraft.world.entity.Entity, T> entityTypeTest, net.minecraft.world.phys.AABB bounds,
            java.util.function.Predicate<? super T> predicate) {
        java.util.List<T> found = new java.util.ArrayList<>();
        for (net.minecraft.world.entity.Entity there : net.minecraft.world.entity.HorizonEntities.in(this, bounds)) {
            T one = entityTypeTest.tryCast(there);
            if (one != null && predicate.test(one)) found.add(one);
        }
        return found;
    }

    /** By its number; null for none. */
    public net.minecraft.world.entity.Entity getEntity(int id) {
        return net.minecraft.world.entity.HorizonEntities.byNumber(id);
    }

    /** What a ray meets first: Horizon's own (HorizonWorld.clip). */
    @Override
    public net.minecraft.world.phys.BlockHitResult clip(ClipContext context) {
        return context.getClass() == ClipContext.class ? HorizonWorld.clip(this, context) : LevelAccessor.super.clip(context);
    }

    /** The server's level's own (ServerLevel), the only one there is. */
    public void updateNeighborsAt(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block block) {}

    public void updateNeighborsAtExceptFromFacing(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block block, net.minecraft.core.Direction skipSide) {}

    /** Nothing but on the server's (ServerLevel; observed on a client: its blocks aren't told). */
    public void neighborChanged(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block neighborBlock, net.minecraft.core.BlockPos neighborPos) {}

    public void neighborChanged(net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block neighborBlock, net.minecraft.core.BlockPos neighborPos, boolean movedByPiston) {}

    /** Its server's, one object (observed). */
    public GameRules getGameRules() {
        return GameRules.horizonWorld();
    }

    /**
     * Tells the comparators beside a position that its output changed (Mekanism's notifyComparatorChange), as Horizon's
     * world does it for the game's own (HorizonWorld.outputSignal). Horizon takes the state there as the one that
     * changed: the block given is that state's where a mod calls it (a machine, for its own position).
     */
    public void updateNeighbourForOutputSignal(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block block) {
        HorizonWorld.outputSignal(this, pos);
    }

    /** Its loaded chunks given as objects (getChunk), one for each position. */
    private final java.util.Map<Long, net.minecraft.world.level.chunk.LevelChunk> horizonChunks = new java.util.HashMap<>();

    /** Not the game's: none any more, its world gone. */
    protected void horizonForgetChunks() {
        synchronized (horizonChunks) {
            horizonChunks.clear();
        }
    }

    /**
     * A chunk of the level, a whole one (FULL) without making it (create false): null where hasChunk is false (observed
     * in a server, 2026-11-22), else the loaded chunk, one object for each position, its level and position its own
     * (observed in a server, 2026-12-10: a LevelChunk, the same object asked again). One unloaded and loaded again is
     * the same object here, where the game makes a new one.
     * Making a chunk that isn't there (create), or another status, isn't modelled: it refuses, saying so.
     */
    @Override
    public net.minecraft.world.level.chunk.ChunkAccess getChunk(int x, int z, net.minecraft.world.level.chunk.status.ChunkStatus status, boolean create) {
        if (status != net.minecraft.world.level.chunk.status.ChunkStatus.FULL || create && !hasChunk(x, z)) {
            throw new UnsupportedOperationException("a level's chunks as objects aren't modelled (horizon-port-neoforge): getChunk(" + x + ", " + z + ", " + status + ", " + create + ")");
        }
        return hasChunk(x, z) ? horizonChunk(x, z) : null;
    }

    /** Not the game's: the object of one of its chunks, there now or not. */
    public net.minecraft.world.level.chunk.LevelChunk horizonChunk(int x, int z) {
        synchronized (horizonChunks) {
            return horizonChunks.computeIfAbsent(net.minecraft.world.level.ChunkPos.asLong(x, z), k -> new net.minecraft.world.level.chunk.LevelChunk(this, new net.minecraft.world.level.ChunkPos(x, z)));
        }
    }

    /** The key of a server's, one object for each (HorizonBridge); of a client's, that of the one it shows (HorizonWorld: "dimension"). */
    private net.minecraft.resources.ResourceKey<Level> horizonKey;

    public net.minecraft.resources.ResourceKey<Level> dimension() {
        return horizonKey != null ? horizonKey : HorizonWorld.dimension(this);
    }

    /** Not the game's: a server's, of that dimension. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    protected Level(String dimension) {
        this(false);
        horizonKey = (net.minecraft.resources.ResourceKey) net.minecraft.resources.ResourceKey.create((net.minecraft.resources.ResourceKey) net.minecraft.core.registries.Registries.DIMENSION,
                net.minecraft.resources.ResourceLocation.parse(dimension));
    }

    /** The level's random generator (`random`). */
    public net.minecraft.util.RandomSource getRandom() {
        return random;
    }

    /** Horizon's world's light (LevelLightEngine: checking a block again is Horizon's), the same object each time. */
    private final net.minecraft.world.level.lighting.LevelLightEngine horizonLight = net.minecraft.world.level.lighting.LevelLightEngine.horizonMade(this);

    @Override
    public net.minecraft.world.level.lighting.LevelLightEngine getLightEngine() {
        return horizonLight;
    }

    private final net.minecraft.world.level.biome.BiomeManager horizonBiomes = net.minecraft.world.level.biome.HorizonBiomes.of(this);

    /** The biomes of Horizon's world (BiomeManager: the biome a position has, as getBiome gives it). */
    @Override
    public net.minecraft.world.level.biome.BiomeManager getBiomeManager() {
        return horizonBiomes;
    }

    /** The game time of Horizon's world (HorizonWorld: "time"). */
    public long getGameTime() {
        return HorizonWorld.gameTime();
    }

    /** The day time of Horizon's world (HorizonWorld: "daytime"). */
    public long getDayTime() {
        return HorizonWorld.dayTime();
    }

    /** The level's dimension type, as Horizon gives it (HorizonWorld: "dimensiontype"), the same object each time. */
    @Override
    public net.minecraft.world.level.dimension.DimensionType dimensionType() {
        return HorizonWorld.dimensionType(this);
    }

    @Override
    public int getSeaLevel() {
        return 63;
    }

    /** Observed (essais' explore Lights): by how much the sky is darkened; neither, where the time is fixed. */
    public boolean isDay() {
        return !dimensionType().hasFixedTime() && getSkyDarken() < 4;
    }

    public boolean isNight() {
        return !dimensionType().hasFixedTime() && !isDay();
    }

    /** Whether a dead one goes on dying there. */
    public boolean shouldTickDeath(net.minecraft.world.entity.Entity entity) {
        return true;
    }

    /** A block's cracks as one breaks it, by who does (HorizonWorld: "cracks"): none for a number that is none of theirs. */
    public void destroyBlockProgress(int breakerId, net.minecraft.core.BlockPos pos, int progress) {
        net.minecraft.world.entity.HorizonEntities.did(HorizonWorld.in(this) + "cracks " + breakerId + " " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " " + progress);
    }

    /** How much the sky light is lowered, as Horizon's world has it (HorizonWorld: "skydarken"). */
    @Override
    public int getSkyDarken() {
        return HorizonWorld.skyDarken(this);
    }

    /**
     * The rain's level, 0 to 1, at the tick's end (HorizonWorld: "weather"); Horizon doesn't say what it was at its
     * start, so another partial tick refuses.
     */
    public float getRainLevel(float partialTick) {
        if (partialTick != 1.0F) throw new UnsupportedOperationException("the weather within a tick isn't known (horizon-port-neoforge): getRainLevel(" + partialTick + ")");
        return HorizonWorld.rainLevel(this);
    }

    /** The thunder's level, the rain's counted in it, as getRainLevel. */
    public float getThunderLevel(float partialTick) {
        if (partialTick != 1.0F) throw new UnsupportedOperationException("the weather within a tick isn't known (horizon-port-neoforge): getThunderLevel(" + partialTick + ")");
        return HorizonWorld.thunderLevel(this);
    }

    /** Whether it rains in Horizon's world (HorizonWorld: "weather"). */
    public boolean isRaining() {
        return HorizonWorld.isRaining(this);
    }

    /** Whether it thunders in Horizon's world (HorizonWorld: "weather"). */
    public boolean isThundering() {
        return HorizonWorld.isThundering(this);
    }

    /** A server's level gives its server (ServerLevel); no other is made here. */
    @Override
    /** None: a client's (ServerLevel has its own). */
    public net.minecraft.server.MinecraftServer getServer() {
        return null;
    }

    public abstract net.minecraft.world.item.crafting.RecipeManager getRecipeManager();

    /** Observed: its server's, one object (HorizonAccess). */
    @Override
    public net.minecraft.core.RegistryAccess registryAccess() {
        return net.minecraft.core.HorizonAccess.INSTANCE;
    }

    /** setBlock with flags 3 (update neighbours and clients), as the API documents it. */
    public boolean setBlockAndUpdate(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        return setBlock(pos, state, 3);
    }

    /** Not modelled: what closing a level does is the game's. */
    @Override
    public native void close();

    /** A chunk by one of its blocks. */
    public net.minecraft.world.level.chunk.LevelChunk getChunkAt(net.minecraft.core.BlockPos pos) {
        return (net.minecraft.world.level.chunk.LevelChunk) getChunk(net.minecraft.core.SectionPos.blockToSectionCoord(pos.getX()), net.minecraft.core.SectionPos.blockToSectionCoord(pos.getZ()), net.minecraft.world.level.chunk.status.ChunkStatus.FULL, true);
    }

    /**
     * NeoForge's own: what a level does once a chunk has a block's new state, told apart for who sets one without it. Here a state is set by Horizon, which has done it all by then: its clients are told again, and its neighbours when
     * the flags say so.
     */
    public void markAndNotifyBlock(net.minecraft.core.BlockPos pos, net.minecraft.world.level.chunk.LevelChunk chunk, net.minecraft.world.level.block.state.BlockState before, net.minecraft.world.level.block.state.BlockState now,
            int flags, int recursion) {
        if ((flags & 2) != 0) sendBlockUpdated(pos, before, now, flags);
        if ((flags & 1) == 0) return;
        updateNeighborsAt(pos, before.getBlock());
        if (!isClientSide && now.hasAnalogOutputSignal()) updateNeighbourForOutputSignal(pos, now.getBlock());
    }

    /** A sound for the player of this very client alone: a server's plays none. */
    public void playLocalSound(double x, double y, double z, net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource category, float volume, float pitch, boolean distanceDelay) {}

    /** An event of a block's: a server's level runs it (ServerLevel). */
    public void blockEvent(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block block, int eventID, int eventParam) {}

    /** A sound at a block's middle, at a point; a volume and a pitch of 1 when none are given (observed: essais' explore Sounds). Horizon's own. */
    @Override
    public void playSound(net.minecraft.world.entity.player.Player player, net.minecraft.core.BlockPos pos, net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource category, float volume, float pitch) {
        playSound(player, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, sound, category, volume, pitch);
    }

    public void playSound(net.minecraft.world.entity.player.Player player, double x, double y, double z, net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource category) {
        playSound(player, x, y, z, sound, category, 1.0F, 1.0F);
    }

    public void playSound(net.minecraft.world.entity.player.Player player, double x, double y, double z, net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource category, float volume, float pitch) {
        HorizonWorld.sound(this, sound, category, x, y, z, volume, pitch);
    }

    public void playSound(net.minecraft.world.entity.player.Player player, double x, double y, double z, net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> sound, net.minecraft.sounds.SoundSource category, float volume, float pitch) {
        playSound(player, x, y, z, sound.value(), category, volume, pitch);
    }

    public void playSound(net.minecraft.world.entity.player.Player player, net.minecraft.world.entity.Entity entity, net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource category, float volume, float pitch) {
        playSound(player, entity.getX(), entity.getY(), entity.getZ(), sound, category, volume, pitch);
    }

    /** Not heard by the one who makes it, a player whose client does by itself: Horizon has its own way with that, everyone hears it. */
    public void playSound(net.minecraft.world.entity.Entity entity, net.minecraft.core.BlockPos pos, net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource category, float volume, float pitch) {
        playSound(entity instanceof net.minecraft.world.entity.player.Player player ? player : null, pos, sound, category, volume, pitch);
    }

    /** With which of its variants: Horizon draws its own. */
    public void playSeededSound(net.minecraft.world.entity.player.Player player, double x, double y, double z, net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> sound, net.minecraft.sounds.SoundSource category, float volume, float pitch, long seed) {
        playSound(player, x, y, z, sound.value(), category, volume, pitch);
    }

    public void playSeededSound(net.minecraft.world.entity.player.Player player, double x, double y, double z, net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource category, float volume, float pitch, long seed) {
        playSound(player, x, y, z, sound, category, volume, pitch);
    }

    public void playSeededSound(net.minecraft.world.entity.player.Player player, net.minecraft.world.entity.Entity entity, net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> sound, net.minecraft.sounds.SoundSource category, float volume, float pitch, long seed) {
        playSound(player, entity, sound.value(), category, volume, pitch);
    }

    /** Its neighbours are told that it isn't what it was. */
    public void blockUpdated(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block block) {
        updateNeighborsAt(pos, block);
    }

    /** A client's own: its teams, as its server told them. */
    private final net.minecraft.world.scores.Scoreboard scoreboard = new net.minecraft.world.scores.Scoreboard();

    public net.minecraft.world.scores.Scoreboard getScoreboard() {
        return scoreboard;
    }

    private net.minecraft.world.damagesource.DamageSources damageSources;

    public net.minecraft.world.damagesource.DamageSources damageSources() {
        if (damageSources == null) damageSources = new net.minecraft.world.damagesource.DamageSources(registryAccess());
        return damageSources;
    }

    /** The world's, as Horizon says it ("difficulty"). */
    public net.minecraft.world.Difficulty getDifficulty() {
        String said = HorizonWorld.ask(this, "difficulty");
        if (said == null) throw new UnsupportedOperationException("no world says how hard it is (horizon-port-neoforge)");
        return net.minecraft.world.Difficulty.byName(said);
    }

    public net.minecraft.world.DifficultyInstance getCurrentDifficultyAt(net.minecraft.core.BlockPos pos) {
        String said = HorizonWorld.ask(this, "localdifficulty " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (said == null) throw new UnsupportedOperationException("no world says how hard it is at " + pos + " (horizon-port-neoforge)");
        return net.minecraft.world.DifficultyInstance.horizonOf(said);
    }

    /** What a server tells its clients of an entity by a number: Horizon's own ("entityevent"). */
    public void broadcastEntityEvent(net.minecraft.world.entity.Entity entity, byte state) {
        if (!isClientSide && entity.horizonMoved()) net.minecraft.world.entity.HorizonEntities.happens(entity, state & 0xFF);
        else if (!isClientSide && entity.horizonThere() && !entity.horizonAlone()) HorizonWorld.ask(this, "entityevent " + entity.horizonKey() + " " + (state & 255));
    }

    private long subTicks;

    @Override
    public long nextSubTickCount() {
        return subTicks++;
    }

    /** None but a server's (ServerLevel). */
    @Override
    public net.minecraft.world.ticks.LevelTickAccess<net.minecraft.world.level.block.Block> getBlockTicks() {
        return net.minecraft.world.ticks.HorizonNoTicks.NONE;
    }

    private final net.minecraft.world.level.storage.WritableLevelData levelData = new net.minecraft.world.level.storage.HorizonLevelData(this);

    @Override
    public net.minecraft.world.level.storage.LevelData getLevelData() {
        return levelData;
    }
}
