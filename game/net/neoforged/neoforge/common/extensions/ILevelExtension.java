package net.neoforged.neoforge.common.extensions;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapability;

/**
 * The stand-in for NeoForge's ILevelExtension: a block's capability at a position of the level, and capabilities
 * invalidated (a server's level's, ServerLevel).
 */
public interface ILevelExtension {
    String TRANSLATION_PREFIX = "dimension";

    /** Observed (VirtualsProbe): "dimension", its dimension's namespace and its path. */
    default String getDescriptionKey() {
        return ((Level) this).dimension().location().toLanguageKey(TRANSLATION_PREFIX);
    }

    /** Its name, its dimension's id where no language has one (observed: VirtualsProbe). */
    default net.minecraft.network.chat.Component getDescription() {
        return net.minecraft.network.chat.Component.translatableWithFallback(getDescriptionKey(), ((Level) this).dimension().location().toString());
    }

    /** The capability at a position, its block's state and block entity the level's there (BlockCapability). */
    default <T, C> T getCapability(BlockCapability<T, C> cap, BlockPos pos, C context) {
        return cap.getCapability((Level) this, pos, null, null, context);
    }

    /** The capability at a position, with its state and block entity when they are known (null: the level's). */
    default <T, C> T getCapability(BlockCapability<T, C> cap, BlockPos pos, BlockState state, BlockEntity blockEntity, C context) {
        return cap.getCapability((Level) this, pos, state, blockEntity, context);
    }

    /** As getCapability with a context, for a capability without one. */
    default <T> T getCapability(BlockCapability<T, Void> cap, BlockPos pos) {
        return cap.getCapability((Level) this, pos, null, null, null);
    }

    /** As getCapability with a context, for a capability without one. */
    default <T> T getCapability(BlockCapability<T, Void> cap, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        return cap.getCapability((Level) this, pos, state, blockEntity, null);
    }

    /** Nothing here: a server's level runs its listeners (ServerLevel). */
    default void invalidateCapabilities(BlockPos pos) {}

    /** Nothing here: a server's level runs its listeners (ServerLevel). */
    default void invalidateCapabilities(net.minecraft.world.level.ChunkPos pos) {}
}
