package net.minecraft.world.level;

import net.neoforged.neoforge.attachment.AttachmentHolder;
import net.neoforged.neoforge.common.extensions.ILevelExtension;

/**
 * The stand-in for the game's Level. The translation runs on the server's side (FMLEnvironment.dist is
 * DEDICATED_SERVER): every level it sees is a server's, so isClientSide is false, always; the translator counts on it
 * (MethodRust.sides). The world itself is Horizon's, reached through the hook points.
 */
public abstract class Level extends AttachmentHolder implements LevelAccessor, AutoCloseable, ILevelExtension {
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

    protected Level() {
        this.isClientSide = false;
    }

    /** False: a server's (see above). */
    @Override
    public boolean isClientSide() {
        return isClientSide;
    }

    /** The state at a position, from Horizon's world (HorizonWorld): its block, in its default state. */
    public net.minecraft.world.level.block.state.BlockState getBlockState(net.minecraft.core.BlockPos pos) {
        return HorizonWorld.blockState(pos);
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
     * Whether a position is within the world's bounds (30,000,000 blocks on x and z, and the level's build height), as
     * Horizon's world answers it (HorizonWorld: "bounds").
     */
    public boolean isInWorldBounds(net.minecraft.core.BlockPos pos) {
        return HorizonWorld.inWorldBounds(pos);
    }

    /** Whether a position is inside the level's height and its chunk loaded, as Horizon's world answers it (HorizonWorld: "isloaded"). */
    public boolean isLoaded(net.minecraft.core.BlockPos pos) {
        return HorizonWorld.isLoaded(pos);
    }

    /** Refused: the fluids of Horizon's world aren't asked yet. */
    @Override
    public net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.core.BlockPos pos) {
        throw new UnsupportedOperationException("a level's fluids aren't modelled (horizon-port-neoforge): getFluidState(" + pos + ")");
    }

    /**
     * Sets the state at a position, through Horizon's world (HorizonWorld): a change of the properties of the block
     * there; another block isn't set yet (false), as Horizon's hook points don't write whole blocks.
     */
    public boolean setBlock(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, int flags) {
        return HorizonWorld.setBlock(pos, state, flags);
    }

    /**
     * A chunk of the level. Null for a whole chunk (FULL) that isn't loaded, without making it (create false), as the
     * game gives null where hasChunk is false (observed in a server, 2026-11-22). A chunk as an object isn't modelled:
     * any other call refuses, saying so.
     */
    @Override
    public net.minecraft.world.level.chunk.ChunkAccess getChunk(int x, int z, net.minecraft.world.level.chunk.status.ChunkStatus status, boolean create) {
        if (status == net.minecraft.world.level.chunk.status.ChunkStatus.FULL && !create && !hasChunk(x, z)) return null;
        throw new UnsupportedOperationException("a level's chunks as objects aren't modelled (horizon-port-neoforge): getChunk(" + x + ", " + z + ", " + status + ", " + create + ")");
    }

    /** The key of the level Horizon runs this in (HorizonWorld: "dimension"). */
    public net.minecraft.resources.ResourceKey<Level> dimension() {
        return HorizonWorld.dimension();
    }

    /** The level's random generator (`random`). */
    public net.minecraft.util.RandomSource getRandom() {
        return random;
    }

    /** The game time of Horizon's world (HorizonWorld: "time"). */
    public long getGameTime() {
        return HorizonWorld.gameTime();
    }

    /** setBlock with flags 3 (update neighbours and clients), as the API documents it. */
    public boolean setBlockAndUpdate(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        return setBlock(pos, state, 3);
    }

    /** Not modelled: what closing a level does is the game's. */
    @Override
    public native void close();
}
