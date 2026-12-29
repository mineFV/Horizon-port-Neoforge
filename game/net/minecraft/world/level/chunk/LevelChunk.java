package net.minecraft.world.level.chunk;

/**
 * Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run, but a
 * level's loaded chunk, made with its level and position (Level.getChunk), which it gives back (observed), and the
 * state and the block entity at one of its positions (observed).
 */
public class LevelChunk extends net.minecraft.world.level.chunk.ChunkAccess implements net.neoforged.neoforge.attachment.IAttachmentHolder {
    private final net.minecraft.world.level.Level level;
    private HorizonSections sections;

    public LevelChunk(net.minecraft.world.level.Level p0, net.minecraft.world.level.ChunkPos p1) {
        super(p1);
        this.level = p0;
    }

    public net.minecraft.world.level.Level getLevel() {
        return level;
    }

    /** Whether its level has it: Horizon's to say. */
    public void setLoaded(boolean loaded) {}
    /**
     * The block entity at a position of this chunk: the level's own object there (Level.getBlockEntity: the bridge's,
     * from its first tick in Horizon), whatever the position's class (a MutableBlockPos, as Mekanism's OrphanPathFinder
     * passes); null for a position in another chunk though one is there, outside the build height, with none, and for a
     * null position (observed in a server, essais/mekanism/trace-v118, 2026-12-18). One marked removed while its block
     * stays isn't given by the game's chunk, and the level then makes another: refused here, not modelled.
     */
    public net.minecraft.world.level.block.entity.BlockEntity getBlockEntity(net.minecraft.core.BlockPos pos) {
        if (pos == null) return null;
        // Another of the mod's threads: one the Java has already.
        if (net.minecraft.world.level.HorizonWorld.aside()) return net.minecraft.world.level.block.entity.HorizonBridge.keptAt(level, pos);
        net.minecraft.world.level.ChunkPos here = getPos();
        if (net.minecraft.core.SectionPos.blockToSectionCoord(pos.getX()) != here.x || net.minecraft.core.SectionPos.blockToSectionCoord(pos.getZ()) != here.z) return null;
        net.minecraft.world.level.block.entity.BlockEntity found = level.getBlockEntity(pos);
        if (found != null && found.isRemoved()) {
            throw new UnsupportedOperationException("a block entity marked removed while its block stays isn't modelled (horizon-port-neoforge): LevelChunk.getBlockEntity at " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ());
        }
        return found;
    }
    /**
     * The state at a position of this chunk, the level's there (observed in a server, 2026-12-22): a position of another
     * chunk is taken by its place in its own, as if it were here; above and below the world, air (not the void air the
     * level gives).
     */
    public net.minecraft.world.level.block.state.BlockState getBlockState(net.minecraft.core.BlockPos pos) {
        if (level.isOutsideBuildHeight(pos.getY())) return net.neoforged.neoforge.registries.HorizonRegistries.block("minecraft:air").defaultBlockState();
        net.minecraft.world.level.ChunkPos here = getPos();
        if (net.minecraft.world.level.HorizonWorld.aside()) {
            synchronized (this) {
                if (sections == null) sections = new HorizonSections(level, here);
            }
            return sections.at(pos.getX(), pos.getY(), pos.getZ());
        }
        return level.getBlockState(new net.minecraft.core.BlockPos(here.x * 16 + (pos.getX() & 15), pos.getY(), here.z * 16 + (pos.getZ() & 15)));
    }
    public net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.core.BlockPos p0) {
        return getBlockState(p0).getFluidState();
    }

    /** Whether there is only air from one height to the other, section by section (observed: essais' explore Potions). */
    @Override
    public boolean isYSpaceEmpty(int startY, int endY) {
        int least = level.getMinBuildHeight(), most = level.getMaxBuildHeight() - 1;
        for (int y = Math.max(startY, least) >> 4; y <= Math.min(endY, most) >> 4; y++) if (!net.minecraft.world.level.HorizonWorld.sectionEmpty(level, getPos().x, y, getPos().z)) return false;
        return true;
    }

    /** One that is there, with nothing in it: not this. */
    public boolean isEmpty() {
        return false;
    }

    /** Those there now, the mod's and the game's, by where they are ("blockentities"). */
    public java.util.Map<net.minecraft.core.BlockPos, net.minecraft.world.level.block.entity.BlockEntity> getBlockEntities() {
        java.util.Map<net.minecraft.core.BlockPos, net.minecraft.world.level.block.entity.BlockEntity> all = new java.util.HashMap<>();
        for (net.minecraft.core.BlockPos pos : net.minecraft.world.level.HorizonWorld.blockEntities(level, getPos().x, getPos().z)) {
            net.minecraft.world.level.block.entity.BlockEntity there = getBlockEntity(pos);
            if (there != null) all.put(pos, there);
        }
        net.minecraft.world.level.block.entity.BlockEntity own = net.minecraft.world.level.block.entity.HorizonBridge.ticking();
        if (own != null && !own.isRemoved() && own.getLevel() == level && getPos().equals(new net.minecraft.world.level.ChunkPos(own.getBlockPos()))) all.put(own.getBlockPos().immutable(), own);
        return all;
    }
}
