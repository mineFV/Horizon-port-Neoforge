package net.minecraft.server.level;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;

/** The stand-in for the game's ServerLevel: the level a server's block entities tick in (HorizonBridge makes it). */
public class ServerLevel extends Level implements WorldGenLevel {
    /** HorizonBridge's: the game's own constructor takes the server, which isn't modelled. */
    public ServerLevel() {
        super();
    }

    private final ServerChunkCache chunkSource = new ServerChunkCache();

    /** The level's chunk cache, one for the level, with its chunk map (whose players are none: PlayerMap). */
    public ServerChunkCache getChunkSource() {
        return chunkSource;
    }

    /** What is attached to it is saved with its world (HorizonBridge.savedData). */
    @Override
    protected boolean horizonKeeps() {
        return true;
    }

    /** Not the game's: what was attached to it in the world opened now (HorizonBridge.serverStarted). */
    public void horizonAttached(net.minecraft.nbt.CompoundTag tag) {
        deserializeAttachments(net.minecraft.core.HorizonAccess.INSTANCE, tag);
    }

    private net.minecraft.world.level.storage.DimensionDataStorage dataStorage = new net.minecraft.world.level.storage.DimensionDataStorage(null, null, net.minecraft.core.HorizonAccess.INSTANCE);

    /** Its saved data, one storage for the level (observed). */
    public net.minecraft.world.level.storage.DimensionDataStorage getDataStorage() {
        return dataStorage;
    }

    /** Not the game's: its world is gone (HorizonBridge.serverStopped), and with it what was asked of it. */
    public void horizonGone() {
        blockEvents.clear();
        synchronized (this) {
            capabilityListeners.clear();
        }
        horizonForgetChunks();
        horizonDetached();
        dataStorage = new net.minecraft.world.level.storage.DimensionDataStorage(null, null, net.minecraft.core.HorizonAccess.INSTANCE);
    }

    /** Not the game's: another world's, the server starting (HorizonBridge.serverStarted). */
    public void horizonDataStorage(net.minecraft.world.level.storage.DimensionDataStorage storage) {
        dataStorage = storage;
    }

    /** The server it is of: Horizon's (HorizonServer), the one there is, before its first tick too, as in the game. */
    @Override
    public net.minecraft.server.MinecraftServer getServer() {
        return net.minecraft.server.HorizonServer.start();
    }

    /** Its server's (observed: the same object). */
    @Override
    public net.minecraft.world.item.crafting.RecipeManager getRecipeManager() {
        return getServer().getRecipeManager();
    }

    /** None: players aren't modelled (as the server's list, PlayerList). */
    public java.util.List<ServerPlayer> players() {
        return java.util.List.of();
    }

    /** The blocks' events waiting for the level's next turn: one asked twice comes once. */
    private final java.util.Set<net.minecraft.world.level.BlockEventData> blockEvents = new java.util.LinkedHashSet<>();

    /**
     * An event of a block's (a chest's lid): its block's triggerEvent runs it at the level's next turn, if that block is still
     * there, as Horizon's own does (its LevelRef::block_event's documentation): here for the mod's blocks, which Horizon gives none.
     */
    @Override
    public void blockEvent(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block block, int eventID, int eventParam) {
        blockEvents.add(new net.minecraft.world.level.BlockEventData(pos.immutable(), block, eventID, eventParam));
    }

    /** Not the game's: the level's turn comes (HorizonBridge.levelTick): the events waiting, and those they ask for in turn, run. */
    public void horizonBlockEvents() {
        while (!blockEvents.isEmpty()) {
            net.minecraft.world.level.BlockEventData event = blockEvents.iterator().next();
            blockEvents.remove(event);
            net.minecraft.world.level.block.state.BlockState state = getBlockState(event.pos());
            if (state.is(event.block())) state.triggerEvent(this, event.pos(), event.paramA(), event.paramB());
        }
    }

    /** A game event, heard by Horizon's world (HorizonWorld.gameEvent), a player's or no one's; another entity's: not modelled. */
    @Override
    public void gameEvent(net.minecraft.core.Holder<net.minecraft.world.level.gameevent.GameEvent> gameEvent, net.minecraft.world.phys.Vec3 pos, net.minecraft.world.level.gameevent.GameEvent.Context context) {
        if (context.sourceEntity() != null && !(context.sourceEntity() instanceof net.minecraft.world.entity.player.Player)) {
            throw new UnsupportedOperationException("a game event of an entity's isn't modelled (horizon-port-neoforge)");
        }
        net.minecraft.world.level.HorizonWorld.gameEvent(gameEvent.unwrapKey().orElseThrow().location().toString(), pos, context.affectedState(), (net.minecraft.world.entity.player.Player) context.sourceEntity());
    }

    /** Tells the six blocks around that this block changed there: Horizon's own. */
    @Override
    public void updateNeighborsAt(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block block) {
        net.minecraft.world.level.HorizonWorld.neighbours(pos, block, null);
    }

    @Override
    public void updateNeighborsAtExceptFromFacing(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block block, net.minecraft.core.Direction skipSide) {
        net.minecraft.world.level.HorizonWorld.neighbours(pos, block, skipSide);
    }

    /** Not modelled: what closing a level does is the game's. */
    @Override
    public native void close();

    /**
     * Observed (`dump`'s exporter): "ServerLevel[" and the level's name "]". The name is the server's default one,
     * "world": the name of the world Horizon runs isn't read (game/README.md).
     */
    @Override
    public String toString() {
        return "ServerLevel[world]";
    }

    /** The capability listeners registered at each position, in their order. */
    private final java.util.Map<net.minecraft.core.BlockPos, java.util.List<net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener>> capabilityListeners = new java.util.HashMap<>();

    /**
     * Observed: a listener told of each invalidation at its position until it says it no longer listens. NeoForge keeps
     * them by weak reference (a listener nothing else holds goes with the collector); here they stay until they say so.
     */
    public synchronized void registerCapabilityListener(net.minecraft.core.BlockPos pos, net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener listener) {
        capabilityListeners.computeIfAbsent(pos.immutable(), k -> new java.util.ArrayList<>()).add(listener);
    }

    /** Observed: each listener at the position told, in its order, those that no longer listen let go. */
    @Override
    public void invalidateCapabilities(net.minecraft.core.BlockPos pos) {
        java.util.List<net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener> at;
        synchronized (this) {
            at = capabilityListeners.get(pos);
            if (at == null) return;
            at = new java.util.ArrayList<>(at);
        }
        for (net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener l : at) {
            if (!l.onInvalidate()) {
                synchronized (this) {
                    java.util.List<net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener> now = capabilityListeners.get(pos);
                    if (now != null) {
                        now.remove(l);
                        if (now.isEmpty()) capabilityListeners.remove(pos);
                    }
                }
            }
        }
    }

    /** Every position of the chunk with listeners, as invalidateCapabilities(BlockPos) does each. */
    @Override
    public void invalidateCapabilities(net.minecraft.world.level.ChunkPos chunk) {
        java.util.List<net.minecraft.core.BlockPos> at = new java.util.ArrayList<>();
        synchronized (this) {
            for (net.minecraft.core.BlockPos p : capabilityListeners.keySet()) if (p.getX() >> 4 == chunk.x && p.getZ() >> 4 == chunk.z) at.add(p);
        }
        for (net.minecraft.core.BlockPos p : at) invalidateCapabilities(p);
    }
}
