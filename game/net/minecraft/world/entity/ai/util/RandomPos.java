package net.minecraft.world.entity.ai.util;

import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's RandomPos: a place a mob takes at random, the best of ten, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class RandomPos {
    public RandomPos() {}

    public static BlockPos generateRandomDirection(RandomSource random, int horizontalDistance, int verticalDistance) {
        int x = random.nextInt(2 * horizontalDistance + 1) - horizontalDistance, y = random.nextInt(2 * verticalDistance + 1) - verticalDistance, z = random.nextInt(2 * horizontalDistance + 1) - horizontalDistance;
        return new BlockPos(x, y, z);
    }

    public static BlockPos generateRandomDirectionWithinRadians(RandomSource random, int maxHorizontalDifference, int yRange, int y, double x, double z, double maxAngleDelta) {
        double angle = Mth.atan2(z, x) - (float) (Math.PI / 2) + (2.0F * random.nextFloat() - 1.0F) * maxAngleDelta;
        double far = Math.sqrt(random.nextDouble()) * Mth.SQRT_OF_TWO * maxHorizontalDifference;
        double dx = -far * Math.sin(angle), dz = far * Math.cos(angle);
        return Math.abs(dx) > maxHorizontalDifference || Math.abs(dz) > maxHorizontalDifference ? null : BlockPos.containing(dx, random.nextInt(2 * yRange + 1) - yRange + y, dz);
    }

    public static BlockPos moveUpOutOfSolid(BlockPos pos, int maxY, Predicate<BlockPos> posPredicate) {
        if (!posPredicate.test(pos)) return pos;
        BlockPos up = pos.above();
        while (up.getY() < maxY && posPredicate.test(up)) up = up.above();
        return up;
    }

    public static BlockPos moveUpToAboveSolid(BlockPos pos, int aboveSolidAmount, int maxY, Predicate<BlockPos> posPredicate) {
        if (aboveSolidAmount < 0) throw new IllegalArgumentException("aboveSolidAmount was " + aboveSolidAmount + ", expected >= 0");
        if (!posPredicate.test(pos)) return pos;
        BlockPos out = moveUpOutOfSolid(pos, maxY, posPredicate), over = out;
        while (over.getY() < maxY && over.getY() - out.getY() < aboveSolidAmount) {
            BlockPos up = over.above();
            if (posPredicate.test(up)) break;
            over = up;
        }
        return over;
    }

    public static Vec3 generateRandomPos(PathfinderMob mob, Supplier<BlockPos> posSupplier) {
        return generateRandomPos(posSupplier, mob::getWalkTargetValue);
    }

    public static Vec3 generateRandomPos(Supplier<BlockPos> posSupplier, ToDoubleFunction<BlockPos> toDoubleFunction) {
        double best = Double.NEGATIVE_INFINITY;
        BlockPos found = null;
        for (int i = 0; i < 10; i++) {
            BlockPos pos = posSupplier.get();
            if (pos == null) continue;
            double worth = toDoubleFunction.applyAsDouble(pos);
            if (worth > best) {
                best = worth;
                found = pos;
            }
        }
        return found == null ? null : Vec3.atBottomCenterOf(found);
    }

    /** From where it is; half as far again to its home, at random, when it has one. */
    public static BlockPos generateRandomPosTowardDirection(PathfinderMob mob, int range, RandomSource random, BlockPos pos) {
        int x = pos.getX(), z = pos.getZ();
        if (mob.hasRestriction() && range > 1) {
            BlockPos home = mob.getRestrictCenter();
            x += mob.getX() > home.getX() ? -random.nextInt(range / 2) : random.nextInt(range / 2);
            z += mob.getZ() > home.getZ() ? -random.nextInt(range / 2) : random.nextInt(range / 2);
        }
        return BlockPos.containing(x + mob.getX(), pos.getY() + mob.getY(), z + mob.getZ());
    }
}
