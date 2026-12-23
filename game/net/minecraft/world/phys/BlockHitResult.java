package net.minecraft.world.phys;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** The stand-in for the game's BlockHitResult: the block a player's hand is on, and its face (observed, MenuProbe). */
public class BlockHitResult extends HitResult {
    private final Direction direction;
    private final BlockPos blockPos;
    private final boolean miss;
    private final boolean inside;

    public static BlockHitResult miss(Vec3 location, Direction direction, BlockPos pos) {
        return new BlockHitResult(true, location, direction, pos, false);
    }

    public BlockHitResult(Vec3 location, Direction direction, BlockPos blockPos, boolean inside) {
        this(false, location, direction, blockPos, inside);
    }

    private BlockHitResult(boolean miss, Vec3 location, Direction direction, BlockPos blockPos, boolean inside) {
        super(location);
        this.miss = miss;
        this.direction = direction;
        this.blockPos = blockPos;
        this.inside = inside;
    }

    public BlockHitResult withDirection(Direction newFace) {
        return new BlockHitResult(miss, location, newFace, blockPos, inside);
    }

    public BlockHitResult withPosition(BlockPos pos) {
        return new BlockHitResult(miss, location, direction, pos, inside);
    }

    public BlockPos getBlockPos() {
        return blockPos;
    }

    public Direction getDirection() {
        return direction;
    }

    @Override
    public Type getType() {
        return miss ? Type.MISS : Type.BLOCK;
    }

    public boolean isInside() {
        return inside;
    }
}
