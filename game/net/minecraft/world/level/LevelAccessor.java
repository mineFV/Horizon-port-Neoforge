package net.minecraft.world.level;

/** The stand-in for the game's LevelAccessor: its supertypes, its server, its day time, and whether a chunk is loaded (game/README.md, "What isn't here"). */
public interface LevelAccessor extends net.minecraft.world.level.CommonLevelAccessor, net.minecraft.world.level.LevelTimeAccess {
    /**
     * Whether the chunk at chunk coordinates is loaded, asked of Horizon's world (HorizonWorld): Horizon answers the
     * game's hasChunk with the chunks its world holds (crates/horizon-client/src/game/raids.rs, `has_chunk`).
     */
    @Override
    default boolean hasChunk(int x, int z) {
        return HorizonWorld.hasChunk(this, x, z);
    }

    /** The day time of Horizon's world (HorizonWorld: "daytime"). */
    @Override
    default long dayTime() {
        return HorizonWorld.dayTime();
    }

    net.minecraft.server.MinecraftServer getServer();

    net.minecraft.util.RandomSource getRandom();

    /** The blocks that are to tick later (HorizonBlockTicks). */
    net.minecraft.world.ticks.LevelTickAccess<net.minecraft.world.level.block.Block> getBlockTicks();

    net.minecraft.world.level.storage.LevelData getLevelData();

    /** One more for each that is asked for: of those of one moment, the first asked comes first. */
    long nextSubTickCount();

    default void scheduleTick(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block block, int delay, net.minecraft.world.ticks.TickPriority priority) {
        getBlockTicks().schedule(new net.minecraft.world.ticks.ScheduledTick<>(block, pos, getLevelData().getGameTime() + delay, priority, nextSubTickCount()));
    }

    default void scheduleTick(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block block, int delay) {
        scheduleTick(pos, block, delay, net.minecraft.world.ticks.TickPriority.NORMAL);
    }

    default void scheduleTick(net.minecraft.core.BlockPos pos, net.minecraft.world.level.material.Fluid fluid, int delay, net.minecraft.world.ticks.TickPriority priority) {
        scheduleTick(pos, fluid, delay);
    }

    /** The flow of a fluid there, after so many ticks (ServerLevel). */
    void scheduleTick(net.minecraft.core.BlockPos pos, net.minecraft.world.level.material.Fluid fluid, int delay);

    void playSound(net.minecraft.world.entity.player.Player player, net.minecraft.core.BlockPos pos, net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource source, float volume, float pitch);

    default void playSound(net.minecraft.world.entity.player.Player player, net.minecraft.core.BlockPos pos, net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource source) {
        playSound(player, pos, sound, source, 1.0F, 1.0F);
    }

    void levelEvent(net.minecraft.world.entity.player.Player player, int type, net.minecraft.core.BlockPos pos, int data);

    default void levelEvent(int type, net.minecraft.core.BlockPos pos, int data) {
        levelEvent(null, type, pos, data);
    }

    void gameEvent(net.minecraft.core.Holder<net.minecraft.world.level.gameevent.GameEvent> gameEvent, net.minecraft.world.phys.Vec3 pos, net.minecraft.world.level.gameevent.GameEvent.Context context);

    /** Observed (essais' explore BlockFluids, NeoForge's VanillaGameEvent): of the entity and no state, at the block's middle. */
    default void gameEvent(net.minecraft.world.entity.Entity entity, net.minecraft.core.Holder<net.minecraft.world.level.gameevent.GameEvent> gameEvent, net.minecraft.core.BlockPos pos) {
        gameEvent(gameEvent, pos, new net.minecraft.world.level.gameevent.GameEvent.Context(entity, null));
    }

    default void gameEvent(net.minecraft.world.entity.Entity entity, net.minecraft.core.Holder<net.minecraft.world.level.gameevent.GameEvent> gameEvent, net.minecraft.world.phys.Vec3 pos) {
        gameEvent(gameEvent, pos, new net.minecraft.world.level.gameevent.GameEvent.Context(entity, null));
    }

    default void gameEvent(net.minecraft.core.Holder<net.minecraft.world.level.gameevent.GameEvent> gameEvent, net.minecraft.core.BlockPos pos, net.minecraft.world.level.gameevent.GameEvent.Context context) {
        gameEvent(gameEvent, net.minecraft.world.phys.Vec3.atCenterOf(pos), context);
    }
}
