package net.minecraft.world.level;

/** The stand-in for the game's BlockGetter: its supertypes, and what is at a position (game/README.md, "What isn't here"). */
public interface BlockGetter extends net.minecraft.world.level.LevelHeightAccessor, net.neoforged.neoforge.common.extensions.IBlockGetterExtension {
    net.minecraft.world.level.block.entity.BlockEntity getBlockEntity(net.minecraft.core.BlockPos pos);

    net.minecraft.world.level.block.state.BlockState getBlockState(net.minecraft.core.BlockPos pos);

    net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.core.BlockPos pos);

    /** What a ray meets first, block by block, by the shapes its context gives each (a level's own asks Horizon where that is the game's: Level). */
    default net.minecraft.world.phys.BlockHitResult clip(ClipContext context) {
        return traverseBlocks(context.getFrom(), context.getTo(), context, (ray, pos) -> {
            net.minecraft.world.level.block.state.BlockState state = getBlockState(pos);
            net.minecraft.world.phys.Vec3 from = ray.getFrom(), to = ray.getTo();
            net.minecraft.world.phys.BlockHitResult block = clipWithInteractionOverride(from, to, pos, ray.getBlockShape(state, this, pos), state);
            net.minecraft.world.phys.BlockHitResult fluid = ray.getFluidShape(getFluidState(pos), this, pos).clip(from, to, pos);
            double far = block == null ? Double.MAX_VALUE : from.distanceToSqr(block.getLocation()), wet = fluid == null ? Double.MAX_VALUE : from.distanceToSqr(fluid.getLocation());
            return far <= wet ? block : fluid;
        }, ray -> missed(ray.getFrom(), ray.getTo()));
    }

    private static net.minecraft.world.phys.BlockHitResult missed(net.minecraft.world.phys.Vec3 from, net.minecraft.world.phys.Vec3 to) {
        net.minecraft.world.phys.Vec3 back = from.subtract(to);
        return net.minecraft.world.phys.BlockHitResult.miss(to, net.minecraft.core.Direction.getNearest(back.x, back.y, back.z), net.minecraft.core.BlockPos.containing(to));
    }

    /** A block met is taken by the face of what is worked on in it, where that is met before (a cauldron's inside). */
    default net.minecraft.world.phys.BlockHitResult clipWithInteractionOverride(net.minecraft.world.phys.Vec3 startVec, net.minecraft.world.phys.Vec3 endVec, net.minecraft.core.BlockPos pos,
            net.minecraft.world.phys.shapes.VoxelShape shape, net.minecraft.world.level.block.state.BlockState state) {
        net.minecraft.world.phys.BlockHitResult hit = shape.clip(startVec, endVec, pos);
        if (hit == null) return null;
        net.minecraft.world.phys.BlockHitResult inside = state.getInteractionShape(this, pos).clip(startVec, endVec, pos);
        boolean before = inside != null && inside.getLocation().subtract(startVec).lengthSqr() < hit.getLocation().subtract(startVec).lengthSqr();
        return before ? hit.withDirection(inside.getDirection()) : hit;
    }

    default net.minecraft.world.phys.BlockHitResult isBlockInLine(ClipBlockStateContext context) {
        return traverseBlocks(context.getFrom(), context.getTo(), context, (ray, pos) -> {
            if (!ray.isTargetBlock().test(getBlockState(pos))) return null;
            net.minecraft.world.phys.Vec3 back = ray.getFrom().subtract(ray.getTo());
            return new net.minecraft.world.phys.BlockHitResult(ray.getTo(), net.minecraft.core.Direction.getNearest(back.x, back.y, back.z), net.minecraft.core.BlockPos.containing(ray.getTo()), false);
        }, ray -> missed(ray.getFrom(), ray.getTo()));
    }

    /** From block to block along a line, until something comes of one (Horizon's horizon-core/geometry/traversal.rs, MIT; compared: probe/BeingMoreProbe). */
    static <T, C> T traverseBlocks(net.minecraft.world.phys.Vec3 from, net.minecraft.world.phys.Vec3 to, C context, java.util.function.BiFunction<C, net.minecraft.core.BlockPos, T> tester,
            java.util.function.Function<C, T> onFail) {
        if (from.equals(to)) return onFail.apply(context);
        double[] start = {lerp(from.x, to.x), lerp(from.y, to.y), lerp(from.z, to.z)}, end = {lerp(to.x, from.x), lerp(to.y, from.y), lerp(to.z, from.z)}, step = new double[3], next = new double[3];
        int[] at = new int[3], way = new int[3];
        for (int i = 0; i < 3; i++) {
            double far = end[i] - start[i];
            at[i] = net.minecraft.util.Mth.floor(start[i]);
            way[i] = net.minecraft.util.Mth.sign(far);
            step[i] = way[i] == 0 ? Double.MAX_VALUE : way[i] / far;
            next[i] = step[i] * (way[i] > 0 ? 1.0 - net.minecraft.util.Mth.frac(start[i]) : net.minecraft.util.Mth.frac(start[i]));
        }
        while (true) {
            T found = tester.apply(context, new net.minecraft.core.BlockPos(at[0], at[1], at[2]));
            if (found != null) return found;
            if (!(next[0] <= 1.0 || next[1] <= 1.0 || next[2] <= 1.0)) return onFail.apply(context);
            int along = next[0] < next[1] ? next[0] < next[2] ? 0 : 2 : next[1] < next[2] ? 1 : 2;
            at[along] += way[along];
            next[along] += step[along];
        }
    }

    /** A ten-millionth beyond where it begins. */
    private static double lerp(double one, double other) {
        return net.minecraft.util.Mth.lerp(-1.0E-7, one, other);
    }

    default <T extends net.minecraft.world.level.block.entity.BlockEntity> java.util.Optional<T> getBlockEntity(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.entity.BlockEntityType<T> blockEntityType) {
        net.minecraft.world.level.block.entity.BlockEntity there = getBlockEntity(pos);
        @SuppressWarnings("unchecked")
        T one = there != null && there.getType() == blockEntityType ? (T) there : null;
        return java.util.Optional.ofNullable(one);
    }

    default int getMaxLightLevel() {
        return 15;
    }

    default java.util.stream.Stream<net.minecraft.world.level.block.state.BlockState> getBlockStates(net.minecraft.world.phys.AABB area) {
        return net.minecraft.core.BlockPos.betweenClosedStream(area).map(this::getBlockState);
    }

    /** How high one stands there: on what is in it, or on what stands out of the block below; nowhere. */
    default double getBlockFloorHeight(net.minecraft.world.phys.shapes.VoxelShape shape, java.util.function.Supplier<net.minecraft.world.phys.shapes.VoxelShape> belowShapeSupplier) {
        if (!shape.isEmpty()) return shape.max(net.minecraft.core.Direction.Axis.Y);
        double under = belowShapeSupplier.get().max(net.minecraft.core.Direction.Axis.Y);
        return under >= 1.0 ? under - 1.0 : Double.NEGATIVE_INFINITY;
    }

    default double getBlockFloorHeight(net.minecraft.core.BlockPos pos) {
        return getBlockFloorHeight(getBlockState(pos).getCollisionShape(this, pos), () -> getBlockState(pos.below()).getCollisionShape(this, pos.below()));
    }
}
