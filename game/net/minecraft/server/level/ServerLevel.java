package net.minecraft.server.level;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;

/** The stand-in for the game's ServerLevel: the level a server's block entities tick in (HorizonBridge makes it). */
public class ServerLevel extends Level implements WorldGenLevel {
    /** How long it doesn't rain, in ticks (observed: probe/ShownProbe). */
    public static final net.minecraft.util.valueproviders.IntProvider RAIN_DELAY = net.minecraft.util.valueproviders.UniformInt.of(12000, 180000);

    private final String horizonName;

    /** HorizonBridge's, one for each of Horizon's dimensions: the game's own constructor takes the server, which isn't modelled. */
    public ServerLevel(String dimension) {
        super(dimension);
        this.horizonName = dimension;
    }

    /** Not the game's: its dimension's id. */
    public String horizonName() {
        return horizonName;
    }

    /**
     * Not the game's: the block entities Horizon's side keeps there, by position: each one made by its block and loaded from its compound there (HorizonBridge.keep), until that side lets it go
     * (removed, unloaded, forget). Only the Java's own thread changes it.
     */
    public final java.util.Map<net.minecraft.core.BlockPos, net.minecraft.world.level.block.entity.BlockEntity> horizonKept = new java.util.concurrent.ConcurrentHashMap<>();
    /** The positions whose block entity is being made (HorizonBridge.at), which finds none there meanwhile. */
    public final java.util.Set<net.minecraft.core.BlockPos> horizonFinding = new java.util.HashSet<>();

    private final ServerChunkCache chunkSource = new ServerChunkCache(this);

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
        horizonKept.clear();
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

    @Override
    public long getSeed() {
        String seed = net.minecraft.world.level.HorizonAsk.ask("seed");
        if (seed == null) throw new IllegalStateException("no world answers for its seed");
        return Long.parseLong(seed);
    }

    /** Within the world's border: what a dedicated server keeps around its spawn from those who don't run it isn't asked of Horizon. */
    @Override
    public boolean mayInteract(net.minecraft.world.entity.player.Player player, net.minecraft.core.BlockPos pos) {
        return getWorldBorder().isWithinBounds(pos);
    }

    @Override
    public void sendBlockUpdated(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState oldState, net.minecraft.world.level.block.state.BlockState newState, int flags) {
        net.minecraft.world.level.HorizonWorld.ask(this, "blockupdated " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        net.minecraft.world.level.block.entity.HorizonAfar.updated(this, pos);
    }

    /** Whether the blocks of that chunk tick (ChunkPos.asLong). */
    public boolean shouldTickBlocksAt(long chunkPos) {
        int x = net.minecraft.world.level.ChunkPos.getX(chunkPos), z = net.minecraft.world.level.ChunkPos.getZ(chunkPos);
        return "true".equals(net.minecraft.world.level.HorizonWorld.ask(this, "ticksblocks " + (x << 4) + " " + getMinBuildHeight() + " " + (z << 4)));
    }

    public void setWeatherParameters(int clearTime, int weatherTime, boolean isRaining, boolean isThundering) {
        if (!"true".equals(net.minecraft.world.level.HorizonWorld.ask(this, "setweather " + clearTime + " " + weatherTime + " " + isRaining + " " + isThundering))) {
            throw new IllegalStateException("no world took its weather");
        }
    }

    /** The time of day isn't set through Horizon's API. */
    /** Horizon has one clock for all its levels, set as its own command sets it. */
    public void setDayTime(long time) {
        if (!net.minecraft.world.entity.HorizonEntities.did("settime " + time)) throw new UnsupportedOperationException("the time of day isn't set (horizon-port-neoforge)");
    }

    /** One above the highest block that counts for that map; the world's bottom of a column with none (observed), or that isn't loaded. */
    @Override
    public int getHeight(net.minecraft.world.level.levelgen.Heightmap.Types heightmapType, int x, int z) {
        return net.minecraft.world.level.HorizonWorld.surface(this, heightmapType, x, z);
    }

    /** The flows asked for: where, and at which game time. Horizon runs each then, of the fluid it has there (its LevelRef::fluid_tick). */
    private final java.util.Map<net.minecraft.core.BlockPos, Long> flows = new java.util.LinkedHashMap<>();

    @Override
    public void scheduleTick(net.minecraft.core.BlockPos pos, net.minecraft.world.level.material.Fluid fluid, int delay) {
        flows.putIfAbsent(pos.immutable(), getGameTime() + delay);
    }

    /** Not the game's: the level's turn comes: the flows whose time has come. */
    public void horizonFlows() {
        net.minecraft.world.ticks.HorizonBlockTicks.turns(this);
        if (flows.isEmpty()) return;
        long now = getGameTime();
        for (java.util.Iterator<java.util.Map.Entry<net.minecraft.core.BlockPos, Long>> i = flows.entrySet().iterator(); i.hasNext();) {
            java.util.Map.Entry<net.minecraft.core.BlockPos, Long> e = i.next();
            if (e.getValue() > now) continue;
            i.remove();
            net.minecraft.world.level.HorizonWorld.ask(this, "flow " + e.getKey().getX() + " " + e.getKey().getY() + " " + e.getKey().getZ());
        }
    }

    @Override
    public net.minecraft.world.TickRateManager tickRateManager() {
        return getServer().tickRateManager();
    }

    /** Its server's (observed: the same object). */
    @Override
    public net.minecraft.world.item.crafting.RecipeManager getRecipeManager() {
        return getServer().getRecipeManager();
    }

    /** The players in it, as Horizon has them (HorizonEntities). */
    @Override
    public java.util.List<ServerPlayer> players() {
        java.util.List<ServerPlayer> all = new java.util.ArrayList<>();
        for (net.minecraft.world.entity.Entity player : net.minecraft.world.entity.HorizonEntities.players(this)) all.add((ServerPlayer) player);
        return all;
    }

    /** By its UUID; null for none loaded. */
    public net.minecraft.world.entity.Entity getEntity(java.util.UUID uniqueId) {
        return net.minecraft.world.entity.HorizonEntities.byUuid(uniqueId);
    }

    @Override
    public ServerLevel getLevel() {
        return this;
    }

    /**
     * An entity the mod made put in the world, unless a listener keeps it out (EntityJoinLevelEvent): an item on the ground, a bolt of
     * lightning, which Horizon's makes. Observed: not one that is gone, nor one that is there already; an item of nothing goes at once.
     */
    @Override
    public boolean addFreshEntity(net.minecraft.world.entity.Entity entity) {
        if (entity.isRemoved() || entity.horizonThere()) return false;
        if (net.minecraft.world.level.block.entity.HorizonBridge.keptOut(entity, this, false)) return false;
        if (entity instanceof net.minecraft.world.entity.item.ItemEntity item) return item.getItem().isEmpty() || item.horizonAdd();
        if (entity instanceof net.minecraft.world.entity.LightningBolt bolt) return bolt.horizonAdd();
        if (!net.minecraft.world.entity.EntityType.getKey(entity.getType()).getNamespace().equals("minecraft")) return entity.horizonAddOwn();
        return entity.horizonSummon();
    }

    /** A tick of one of the mod's own, as the level ticks one that rides nothing (observed): where it was is kept, its count goes up, its tick is between NeoForge's two events. */
    public void tickNonPassenger(net.minecraft.world.entity.Entity entity) {
        entity.setOldPosAndRot();
        entity.tickCount++;
        if (net.neoforged.neoforge.event.EventHooks.fireEntityTickPre(entity).isCanceled()) return;
        entity.tick();
        net.neoforged.neoforge.event.EventHooks.fireEntityTickPost(entity);
    }

    /** A sound or particles the game has a number for, there, for the players near: Horizon's own (HorizonWorld.levelEvent). */
    @Override
    public void levelEvent(net.minecraft.world.entity.player.Player player, int type, net.minecraft.core.BlockPos pos, int data) {
        net.minecraft.world.level.HorizonWorld.levelEvent(this, type, pos, data);
    }

    /**
     * Particles for one player, when they are near enough (32 blocks, 512 for those seen from afar): the mod's own made by its own client, which
     * is this program's in single player; the game's sent by Horizon to all near ("sendparticles").
     */
    public <T extends net.minecraft.core.particles.ParticleOptions> boolean sendParticles(ServerPlayer player, T type, boolean longDistance, double posX, double posY, double posZ, int particleCount, double xOffset, double yOffset,
            double zOffset, double speed) {
        double range = longDistance ? 512.0 : 32.0;
        if (player.blockPosition().getCenter().distanceToSqr(posX, posY, posZ) >= range * range) return false;
        net.minecraft.resources.ResourceLocation id = net.neoforged.neoforge.registries.HorizonRegistries.idOf(type.getType());
        if (id != null && !id.getNamespace().equals("minecraft")) {
            net.minecraft.client.particle.HorizonParticles.sent(type, longDistance, posX, posY, posZ, xOffset, yOffset, zOffset, speed, particleCount);
            return true;
        }
        return horizonSends(type, posX, posY, posZ, particleCount, xOffset, yOffset, zOffset, speed);
    }

    private boolean horizonSends(net.minecraft.core.particles.ParticleOptions type, double x, double y, double z, int count, double xOffset, double yOffset, double zOffset, double speed) {
        return "true".equals(net.minecraft.world.level.HorizonWorld.ask(this, "sendparticles " + x + " " + y + " " + z + " " + count + " " + xOffset + " " + yOffset + " " + zOffset + " " + speed + " "
                + net.minecraft.client.particle.HorizonParticles.named(type)));
    }

    /** For each player near: how many there are. */
    public <T extends net.minecraft.core.particles.ParticleOptions> int sendParticles(T type, double posX, double posY, double posZ, int particleCount, double xOffset, double yOffset, double zOffset, double speed) {
        int told = 0;
        boolean games = false;
        for (ServerPlayer player : players()) {
            if (player.blockPosition().getCenter().distanceToSqr(posX, posY, posZ) >= 32.0 * 32.0) continue;
            net.minecraft.resources.ResourceLocation id = net.neoforged.neoforge.registries.HorizonRegistries.idOf(type.getType());
            if (id != null && !id.getNamespace().equals("minecraft")) sendParticles(player, type, false, posX, posY, posZ, particleCount, xOffset, yOffset, zOffset, speed);
            else games = true;
            told++;
        }
        // Horizon's own reaches all of them at once.
        if (games) horizonSends(type, posX, posY, posZ, particleCount, xOffset, yOffset, zOffset, speed);
        return told;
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

    /** A game event, heard by Horizon's world (HorizonWorld.gameEvent), an entity's or no one's. */
    @Override
    public void gameEvent(net.minecraft.core.Holder<net.minecraft.world.level.gameevent.GameEvent> gameEvent, net.minecraft.world.phys.Vec3 pos, net.minecraft.world.level.gameevent.GameEvent.Context context) {
        net.minecraft.world.level.HorizonWorld.gameEvent(this, gameEvent.unwrapKey().orElseThrow().location().toString(), pos, context.affectedState(), context.sourceEntity());
    }

    /** Tells the six blocks around that this block changed there: Horizon's own. */
    @Override
    public void updateNeighborsAt(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block block) {
        net.minecraft.world.level.HorizonWorld.neighbours(this, pos, block, null);
    }

    @Override
    public void updateNeighborsAtExceptFromFacing(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block block, net.minecraft.core.Direction skipSide) {
        net.minecraft.world.level.HorizonWorld.neighbours(this, pos, block, skipSide);
    }

    /** The block there told that one beside it changed (observed: probe/ShownProbe): at once, by the state it has there. */
    @Override
    public void neighborChanged(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block neighborBlock, net.minecraft.core.BlockPos neighborPos) {
        neighborChanged(getBlockState(pos), pos, neighborBlock, neighborPos, false);
    }

    /** That state's block told so, whatever stands there. */
    @Override
    public void neighborChanged(net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block neighborBlock,
            net.minecraft.core.BlockPos neighborPos, boolean movedByPiston) {
        state.handleNeighborChanged(this, pos, neighborBlock, neighborPos, movedByPiston);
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

    /** What a block that isn't the mod's was last seen to give at each position with listeners; none kept for one never looked at. */
    private final java.util.Map<net.minecraft.core.BlockPos, java.util.Optional<String>> horizonGives = new java.util.HashMap<>();

    /**
     * Not the game's: a block that isn't the mod's may have changed there, as its neighbours are told: its listeners are, of one that gave something and is gone and of one that comes. Observed
     * (essais' explore Invalid): a block with a block entity, whatever its state but a chest's side and half, a cauldron whatever is in it, a composter. The mod's own say so themselves.
     */
    public void horizonChanged(net.minecraft.core.BlockPos pos) {
        synchronized (this) {
            if (!capabilityListeners.containsKey(pos)) {
                horizonGives.remove(pos);
                return;
            }
        }
        java.util.Optional<String> before = horizonGives.get(pos), now = java.util.Optional.ofNullable(horizonGiven(getBlockState(pos)));
        if (now.equals(before)) return;
        horizonGives.put(pos.immutable(), now);
        if (before == null || before.isPresent()) invalidateCapabilities(pos);
        if (before != null && now.isPresent()) invalidateCapabilities(pos);
    }

    private static String horizonGiven(net.minecraft.world.level.block.state.BlockState state) {
        if (state.isAir() || !state.getBlock().horizonOther()) return null;
        // As the game writes a state: Block{minecraft:chest}[facing=north,type=single,waterlogged=false].
        String text = state.toString(), id = text.substring(text.indexOf('{') + 1, text.indexOf('}'));
        if (id.startsWith("minecraft:") && id.endsWith("cauldron")) return "cauldron";
        if (id.equals("minecraft:composter")) return id;
        if (!state.hasBlockEntity()) return null;
        String half = horizonSays(text, "type");
        return half.equals("single") || half.equals("left") || half.equals("right") ? id + " " + half + " " + horizonSays(text, "facing") : id;
    }

    /** A property's value in a state's text; "" for none of that name. */
    private static String horizonSays(String text, String name) {
        int at = Math.max(text.indexOf("[" + name + "="), text.indexOf("," + name + "="));
        if (at < 0) return "";
        int from = at + name.length() + 2, end = text.indexOf(',', from);
        return text.substring(from, end < 0 ? text.indexOf(']', from) : end);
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

    // ---- what the game's own says again of itself: here, as its supertype does (by Horizon's number, or the mod's own)

    @Override
    public net.minecraft.world.entity.Entity getEntity(int id) {
        return super.getEntity(id);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void broadcastEntityEvent(net.minecraft.world.entity.Entity a0, byte a1) {
        super.broadcastEntityEvent(a0, a1);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void destroyBlockProgress(int a0, net.minecraft.core.BlockPos a1, int a2) {
        super.destroyBlockProgress(a0, a1, a2);
    }

    private net.minecraft.world.entity.ai.village.poi.PoiManager points;

    public net.minecraft.world.entity.ai.village.poi.PoiManager getPoiManager() {
        if (points == null) points = new net.minecraft.world.entity.ai.village.poi.PoiManager(this);
        return points;
    }

    @Override
    public net.minecraft.world.ticks.LevelTickAccess<net.minecraft.world.level.block.Block> getBlockTicks() {
        return net.minecraft.world.ticks.HorizonBlockTicks.of(this);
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
    public void blockUpdated(net.minecraft.core.BlockPos a0, net.minecraft.world.level.block.Block a1) {
        super.blockUpdated(a0, a1);
    }
}
