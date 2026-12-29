package net.minecraft.world.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Not the game's: how far an entity of the mod's own goes before the blocks stop it, and how it steps up, after Horizon's horizon_core::geometry::movement and horizon_world::entity_move (MIT; compared:
 * probe/MoveProbe). The world's border and the entities one bumps into (boats, shulkers) aren't among what stops it.
 */
final class HorizonMoves {
    private HorizonMoves() {}

    /** What stops one there, block by block. */
    static List<VoxelShape> shapes(Level level, Entity who, AABB box) {
        List<VoxelShape> boxes = net.minecraft.world.level.HorizonWorld.boxes(level, box, who);
        if (boxes != null) return boxes;
        List<VoxelShape> all = new ArrayList<>();
        CollisionContext context = who == null ? CollisionContext.empty() : CollisionContext.of(who);
        VoxelShape whole = Shapes.create(box);
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX - 1.0E-7) - 1, Mth.floor(box.minY - 1.0E-7) - 1, Mth.floor(box.minZ - 1.0E-7) - 1, Mth.floor(box.maxX + 1.0E-7) + 1,
                Mth.floor(box.maxY + 1.0E-7) + 1, Mth.floor(box.maxZ + 1.0E-7) + 1)) {
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) continue;
            VoxelShape shape = state.getCollisionShape(level, pos, context);
            if (shape.isEmpty()) continue;
            VoxelShape there = shape.move(pos.getX(), pos.getY(), pos.getZ());
            if (shape == Shapes.block() ? box.intersects(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1.0, pos.getY() + 1.0, pos.getZ() + 1.0)
                    : Shapes.joinIsNotEmpty(there, whole, net.minecraft.world.phys.shapes.BooleanOp.AND)) all.add(there);
        }
        return all;
    }

    /** Down or up first, then the longer of the two others. */
    private static Vec3 along(Vec3 way, AABB box, List<VoxelShape> shapes) {
        if (shapes.isEmpty()) return way;
        double x = way.x, y = way.y, z = way.z;
        if (y != 0.0) {
            y = Shapes.collide(Direction.Axis.Y, box, shapes, y);
            if (y != 0.0) box = box.move(0.0, y, 0.0);
        }
        boolean zFirst = Math.abs(x) < Math.abs(z);
        if (zFirst && z != 0.0) {
            z = Shapes.collide(Direction.Axis.Z, box, shapes, z);
            if (z != 0.0) box = box.move(0.0, 0.0, z);
        }
        if (x != 0.0) {
            x = Shapes.collide(Direction.Axis.X, box, shapes, x);
            if (!zFirst && x != 0.0) box = box.move(x, 0.0, 0.0);
        }
        if (!zFirst && z != 0.0) z = Shapes.collide(Direction.Axis.Z, box, shapes, z);
        return new Vec3(x, y, z);
    }

    static Vec3 collide(Entity who, Vec3 way, float step, boolean onGround) {
        AABB box = who.getBoundingBox();
        Vec3 goes = way.lengthSqr() == 0.0 ? way : along(way, box, shapes(who.level(), who, box.expandTowards(way)));
        boolean landed = way.y != goes.y && way.y < 0.0;
        if (step <= 0.0F || !landed && !onGround || way.x == goes.x && way.z == goes.z) return goes;
        AABB from = landed ? box.move(0.0, goes.y, 0.0) : box;
        AABB over = from.expandTowards(way.x, step, way.z);
        if (!landed) over = over.expandTowards(0.0, -1.0E-5F, 0.0);
        List<VoxelShape> shapes = shapes(who.level(), who, over);
        TreeSet<Float> heights = new TreeSet<>();
        for (VoxelShape shape : shapes) {
            for (double y : shape.horizonHeights()) {
                float high = (float) (y - from.minY);
                if (high < 0.0F || high == (float) goes.y) continue;
                if (high > step) break;
                heights.add(high);
            }
        }
        for (float high : heights) {
            Vec3 stepped = along(new Vec3(way.x, high, way.z), from, shapes);
            if (stepped.horizontalDistanceSqr() > goes.horizontalDistanceSqr()) return stepped.add(0.0, -(box.minY - from.minY), 0.0);
        }
        return goes;
    }
}
