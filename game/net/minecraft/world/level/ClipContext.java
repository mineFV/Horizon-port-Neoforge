package net.minecraft.world.level;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** The stand-in for the game's ClipContext: a ray, from where to where, and which shapes stop it (Level.clip: Horizon's own). */
public class ClipContext {
    private final Vec3 from;
    private final Vec3 to;
    private final Block block;
    private final Fluid fluid;
    private final CollisionContext collisionContext;

    public ClipContext(Vec3 from, Vec3 to, Block block, Fluid fluid, net.minecraft.world.entity.Entity entity) {
        this(from, to, block, fluid, CollisionContext.of(entity));
    }

    public ClipContext(Vec3 from, Vec3 to, Block block, Fluid fluid, CollisionContext collisionContext) {
        this.from = from;
        this.to = to;
        this.block = block;
        this.fluid = fluid;
        this.collisionContext = collisionContext;
    }

    public Vec3 getTo() {
        return to;
    }

    public Vec3 getFrom() {
        return from;
    }

    /** What of a block stops it, and of a fluid. */
    public net.minecraft.world.phys.shapes.VoxelShape getBlockShape(net.minecraft.world.level.block.state.BlockState blockState, BlockGetter level, net.minecraft.core.BlockPos pos) {
        return block.get(blockState, level, pos, collisionContext);
    }

    public net.minecraft.world.phys.shapes.VoxelShape getFluidShape(net.minecraft.world.level.material.FluidState state, BlockGetter level, net.minecraft.core.BlockPos pos) {
        return fluid.canPick(state) ? state.getShape(level, pos) : net.minecraft.world.phys.shapes.Shapes.empty();
    }

    /** Not the game's: which of a block's shapes stop it. */
    public Block horizonBlock() {
        return block;
    }

    /** Not the game's: which fluids stop it. */
    public Fluid horizonFluid() {
        return fluid;
    }

    /** Not the game's: whom its shapes are asked for. */
    public CollisionContext horizonFor() {
        return collisionContext;
    }

    /** Which of a block's shapes stop a ray: what one collides with, what one points at. */
    public enum Block implements ShapeGetter {
        COLLIDER,
        OUTLINE,
        VISUAL,
        FALLDAMAGE_RESETTING;

        @Override
        public net.minecraft.world.phys.shapes.VoxelShape get(net.minecraft.world.level.block.state.BlockState state, BlockGetter block, net.minecraft.core.BlockPos pos, CollisionContext collisionContext) {
            return switch (this) {
                case COLLIDER -> state.getCollisionShape(block, pos, collisionContext);
                case OUTLINE -> state.getShape(block, pos, collisionContext);
                case VISUAL -> state.getVisualShape(block, pos, collisionContext);
                case FALLDAMAGE_RESETTING -> state.is(net.minecraft.tags.BlockTags.FALL_DAMAGE_RESETTING) ? net.minecraft.world.phys.shapes.Shapes.block() : net.minecraft.world.phys.shapes.Shapes.empty();
            };
        }
    }

    /** Which fluids stop a ray (observed, EntityProbe): none, sources, any, water. */
    public enum Fluid {
        NONE,
        SOURCE_ONLY,
        ANY,
        WATER;

        public boolean canPick(net.minecraft.world.level.material.FluidState state) {
            return switch (this) {
                case NONE -> false;
                case SOURCE_ONLY -> state.isSource();
                case ANY -> !state.isEmpty();
                case WATER -> state.getType().builtInRegistryHolder().is(net.minecraft.tags.FluidTags.WATER);
            };
        }
    }

    /** The stand-in for ClipContext.ShapeGetter. */
    public interface ShapeGetter {
        net.minecraft.world.phys.shapes.VoxelShape get(net.minecraft.world.level.block.state.BlockState state, BlockGetter block, net.minecraft.core.BlockPos pos, CollisionContext collisionContext);
    }
}
