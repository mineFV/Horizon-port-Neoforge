package net.neoforged.neoforge.capabilities;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * The stand-in for NeoForge's BlockCapabilityCache: a block's capability at a position of a level, which NeoForge asks
 * again when the level says it may have changed. Made as NeoForge makes it (null refused, the position kept as an
 * immutable copy, observed in a server). Asked, it asks the level each time: the invalidations the level hears here (a
 * block entity of the mod's kept or let go, HorizonBridge) aren't all the game's (a chunk loaded, a block without a
 * block entity placed or broken, which its own onPlace and onRemove say), so one kept could go stale; where the game
 * invalidates, its cache gives what a new question gives anyway. It listens to its level's invalidations at its
 * position (ServerLevel) while valid, and tells its own listener of the first after it was asked, as the game's does
 * (observed: never before it was asked).
 */
public final class BlockCapabilityCache<T, C> {
    private final BlockCapability<T, C> capability;
    private final ServerLevel level;
    private final BlockPos pos;
    private final C context;
    /** Whether it was asked since its level last invalidated its position: the game's would hold a capability then. */
    private boolean asked;

    private BlockCapabilityCache(BlockCapability<T, C> capability, ServerLevel level, BlockPos pos, C context) {
        this.capability = capability;
        this.level = level;
        this.pos = pos;
        this.context = context;
    }

    public static <T, C> BlockCapabilityCache<T, C> create(BlockCapability<T, C> capability, ServerLevel level, BlockPos pos, C context) {
        return create(capability, level, pos, context, () -> true, () -> {});
    }

    /** Observed: what isn't given is refused (a NullPointerException), the level last, as NeoForge registers the cache with it. */
    public static <T, C> BlockCapabilityCache<T, C> create(BlockCapability<T, C> capability, ServerLevel level, BlockPos pos, C context, BooleanSupplier isValid,
            Runnable invalidationListener) {
        Objects.requireNonNull(capability);
        Objects.requireNonNull(isValid);
        Objects.requireNonNull(invalidationListener);
        BlockPos at = pos.immutable();
        Objects.requireNonNull(level);
        BlockCapabilityCache<T, C> cache = new BlockCapabilityCache<>(capability, level, at, context);
        level.registerCapabilityListener(at, () -> {
            if (!isValid.getAsBoolean()) return false;
            if (cache.asked) {
                cache.asked = false;
                invalidationListener.run();
            }
            return true;
        });
        return cache;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public C context() {
        return context;
    }

    /** The capability at its position, asked of its level (none while that position isn't loaded). */
    public T getCapability() {
        asked = true;
        return level.isLoaded(pos) ? level.getCapability(capability, pos, context) : null;
    }
}
