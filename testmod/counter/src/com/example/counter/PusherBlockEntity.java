package com.example.counter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Looks at the block above it each server tick, as Mekanism's machines look at their neighbours: its block entity
 * (Level.getBlockEntity) and its item handler from below (a capability's cache, made at its first tick, which counts
 * how many times the level told it the capability above may have changed). It saves what it found: "above" (counter,
 * other or none), the handler's slots and what its first slot holds (-1: no handler), those invalidations, and whether
 * the level says the block above is loaded and in the world's bounds; and, as Mekanism's WorldUtils.markChunkDirty, its
 * own chunk as the level gives it (marked to be saved): its position, whether asked again it is the same, and whether a
 * chunk far away is none ("chunk"); as Mekanism's OrphanPathFinder finds its cables, the block entity above asked of its
 * chunk (through BlockGetter, with a MutableBlockPos), whether it is the level's, the chunk beside's answer for that
 * position (in a chunk it isn't, none), and a null position's ("inchunk"); whether the block above has a block entity,
 * as NeoForge's capability lookup asks
 * a machine's every neighbour ("entity": its state's hasBlockEntity, "unloaded" where it isn't loaded); two texts
 * translated in the language of whoever runs it, one with what it found, one whose key that language has no text for
 * ("text": in NeoForge, the game's language; in Horizon, the one its world gives, and none on a server, "unknown"); then
 * it tells the comparators beside it that its output changed.
 */
public class PusherBlockEntity extends BlockEntity {
    private BlockCapabilityCache<IItemHandler, Direction> above;
    private String found = "";
    private int slots = -1;
    private int first = -1;
    private int invalidated;
    private boolean loaded;
    private boolean bounded;
    private String chunk = "";
    private String inchunk = "";
    private String entity = "";
    private String text = "";

    public PusherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PUSHER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PusherBlockEntity pusher) {
        BlockPos up = pos.above();
        if (pusher.above == null) {
            pusher.above = BlockCapabilityCache.create(Capabilities.ItemHandler.BLOCK, (ServerLevel) level, up, Direction.DOWN, () -> !pusher.isRemoved(),
                    () -> pusher.invalidated++);
        }
        // As Mekanism's WorldUtils.getTileEntity: a block entity only where the level is loaded.
        BlockEntity there = level.isLoaded(up) ? level.getBlockEntity(up) : null;
        pusher.found = there == null ? "none" : there instanceof CounterBlockEntity ? "counter" : "other";
        IItemHandler handler = pusher.above.getCapability();
        pusher.slots = handler == null ? -1 : handler.getSlots();
        pusher.first = handler == null ? -1 : handler.getStackInSlot(0).getCount();
        pusher.loaded = level.isLoaded(up);
        pusher.bounded = level.isInWorldBounds(up) && !level.isOutsideBuildHeight(up) && level.getMaxBuildHeight() > up.getY();
        int cx = SectionPos.blockToSectionCoord(pos.getX()), cz = SectionPos.blockToSectionCoord(pos.getZ());
        ChunkAccess own = level.getChunk(cx, cz, ChunkStatus.FULL, false);
        if (own != null) own.setUnsaved(true);
        pusher.chunk = own == null ? "none" : own.getPos().x + "," + own.getPos().z + "," + (own == level.getChunk(cx, cz, ChunkStatus.FULL, false)) + ","
                + (level.getChunk(cx + 100, cz + 100, ChunkStatus.FULL, false) == null);
        if (own != null) {
            // Where the level says the block above is loaded: the test's world unloads one position, not its chunk.
            BlockEntity viaChunk = pusher.loaded ? ((BlockGetter) own).getBlockEntity(new BlockPos.MutableBlockPos().setWithOffset(pos, Direction.UP)) : null;
            ChunkAccess beside = level.getChunk(cx + 1, cz, ChunkStatus.FULL, false);
            BlockEntity besideAnswer = beside == null ? null : beside.getBlockEntity(up);
            pusher.inchunk = kind(viaChunk) + "," + (viaChunk == there) + "," + (beside == null ? "unloaded" : kind(besideAnswer)) + "," + kind(own.getBlockEntity(null));
        } else {
            pusher.inchunk = "none";
        }
        pusher.entity = level.isLoaded(up) ? String.valueOf(level.getBlockState(up).hasBlockEntity()) : "unloaded";
        try {
            pusher.text = Component.translatable("counter.pusher.found", pusher.found).getString() + "|" + Component.translatable("counter.pusher.none").getString();
        } catch (IllegalStateException e) {
            pusher.text = "unknown";
        }
        // As Mekanism's notifyComparatorChange: the comparators beside it told its output changed.
        level.updateNeighbourForOutputSignal(pos, state.getBlock());
        pusher.setChanged();
    }

    static String kind(BlockEntity entity) {
        return entity == null ? "none" : entity instanceof CounterBlockEntity ? "counter" : "other";
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("above", found);
        tag.putInt("slots", slots);
        tag.putInt("first", first);
        tag.putInt("invalidated", invalidated);
        tag.putBoolean("loaded", loaded);
        tag.putBoolean("bounded", bounded);
        tag.putString("chunk", chunk);
        tag.putString("inchunk", inchunk);
        tag.putString("entity", entity);
        tag.putString("text", text);
    }
}
