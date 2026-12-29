package net.minecraft.world.level;

/**
 * The stand-in for the game's CollisionGetter: what is in the way of what is put or moved somewhere (observed: probe/ShownProbe). Not modelled:
 * the world's border, and the boats and shulkers an entity bumps into.
 */
public interface CollisionGetter extends net.minecraft.world.level.BlockGetter {
    /** Whether nothing there stops that shape: an entity no one builds over. */
    default boolean isUnobstructed(net.minecraft.world.entity.Entity entity, net.minecraft.world.phys.shapes.VoxelShape shape) {
        return true;
    }

    default boolean isUnobstructed(net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        net.minecraft.world.phys.shapes.VoxelShape shape = state.getCollisionShape(this, pos, context);
        return shape.isEmpty() || isUnobstructed(null, shape.move(pos.getX(), pos.getY(), pos.getZ()));
    }

    default boolean isUnobstructed(net.minecraft.world.entity.Entity entity) {
        return isUnobstructed(entity, net.minecraft.world.phys.shapes.Shapes.create(entity.getBoundingBox()));
    }

    /** In that shape, the place nearest to `pos` where one so large, its middle there, meets no block (Horizon's mobs/living.rs, `free_position`). */
    default java.util.Optional<net.minecraft.world.phys.Vec3> findFreePosition(net.minecraft.world.entity.Entity entity, net.minecraft.world.phys.shapes.VoxelShape shape, net.minecraft.world.phys.Vec3 pos, double x, double y, double z) {
        if (shape.isEmpty()) return java.util.Optional.empty();
        net.minecraft.world.phys.shapes.VoxelShape met = net.minecraft.world.phys.shapes.Shapes.empty();
        java.util.List<net.minecraft.world.phys.shapes.VoxelShape> there = HorizonWorld.boxes(this, shape.bounds().inflate(x, y, z), entity);
        if (there == null) throw new UnsupportedOperationException("no world says what one would meet there (horizon-port-neoforge): " + shape);
        for (net.minecraft.world.phys.shapes.VoxelShape block : there) for (net.minecraft.world.phys.AABB box : block.toAabbs()) {
            met = net.minecraft.world.phys.shapes.Shapes.or(met, net.minecraft.world.phys.shapes.Shapes.create(box.inflate(x / 2.0, y / 2.0, z / 2.0)));
        }
        return net.minecraft.world.phys.shapes.Shapes.join(shape, met, net.minecraft.world.phys.shapes.BooleanOp.ONLY_FIRST).closestPointTo(pos);
    }

    default boolean noCollision(net.minecraft.world.phys.AABB collisionBox) {
        return noCollision(null, collisionBox);
    }

    default boolean noCollision(net.minecraft.world.entity.Entity entity) {
        return noCollision(entity, entity.getBoundingBox());
    }

    /** Whether no block's shape is met there: a whole block's as a box, another's by more than a hair. */
    default boolean noCollision(net.minecraft.world.entity.Entity entity, net.minecraft.world.phys.AABB collisionBox) {
        net.minecraft.world.phys.shapes.CollisionContext who = entity == null ? net.minecraft.world.phys.shapes.CollisionContext.empty() : net.minecraft.world.phys.shapes.CollisionContext.of(entity);
        net.minecraft.world.phys.shapes.VoxelShape box = net.minecraft.world.phys.shapes.Shapes.create(collisionBox);
        double hair = 1.0E-7;
        for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(net.minecraft.util.Mth.floor(collisionBox.minX - hair) - 1, net.minecraft.util.Mth.floor(collisionBox.minY - hair) - 1,
                net.minecraft.util.Mth.floor(collisionBox.minZ - hair) - 1, net.minecraft.util.Mth.floor(collisionBox.maxX + hair) + 1, net.minecraft.util.Mth.floor(collisionBox.maxY + hair) + 1,
                net.minecraft.util.Mth.floor(collisionBox.maxZ + hair) + 1)) {
            net.minecraft.world.level.block.state.BlockState state = getBlockState(pos);
            if (state.isAir()) continue;
            net.minecraft.world.phys.shapes.VoxelShape shape = state.getCollisionShape(this, pos, who);
            if (shape == net.minecraft.world.phys.shapes.Shapes.block()) {
                if (collisionBox.intersects(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0, pos.getY() + 1.0, pos.getZ() + 1.0)) return false;
                continue;
            }
            if (!shape.isEmpty() && net.minecraft.world.phys.shapes.Shapes.joinIsNotEmpty(shape.move(pos.getX(), pos.getY(), pos.getZ()), box, net.minecraft.world.phys.shapes.BooleanOp.AND)) return false;
        }
        return true;
    }
}
