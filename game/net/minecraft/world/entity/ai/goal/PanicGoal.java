package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's PanicGoal: one runs from what hurt it, to water when it burns, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class PanicGoal extends Goal {
    public static final int WATER_CHECK_DISTANCE_VERTICAL = 1;
    protected final PathfinderMob mob;
    protected final double speedModifier;
    protected double posX;
    protected double posY;
    protected double posZ;
    protected boolean isRunning;
    private final Function<PathfinderMob, TagKey<DamageType>> panicCausingDamageTypes;

    public PanicGoal(PathfinderMob mob, double speedModifier) {
        this(mob, speedModifier, DamageTypeTags.PANIC_CAUSES);
    }

    public PanicGoal(PathfinderMob mob, double speedModifier, TagKey<DamageType> panicCausingDamageTypes) {
        this(mob, speedModifier, any -> panicCausingDamageTypes);
    }

    public PanicGoal(PathfinderMob mob, double speedModifier, Function<PathfinderMob, TagKey<DamageType>> panicCausingDamageTypes) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.panicCausingDamageTypes = panicCausingDamageTypes;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!shouldPanic()) return false;
        BlockPos water = mob.isOnFire() ? lookForWater(mob.level(), mob, 5) : null;
        if (water == null) return findRandomPosition();
        posX = water.getX();
        posY = water.getY();
        posZ = water.getZ();
        return true;
    }

    protected boolean shouldPanic() {
        DamageSource last = mob.getLastDamageSource();
        return last != null && last.is(panicCausingDamageTypes.apply(mob));
    }

    protected boolean findRandomPosition() {
        Vec3 to = DefaultRandomPos.getPos(mob, 5, 4);
        if (to == null) return false;
        posX = to.x;
        posY = to.y;
        posZ = to.z;
        return true;
    }

    public boolean isRunning() {
        return isRunning;
    }

    @Override
    public void start() {
        mob.getNavigation().moveTo(posX, posY, posZ, speedModifier);
        isRunning = true;
    }

    @Override
    public void stop() {
        isRunning = false;
    }

    @Override
    public boolean canContinueToUse() {
        return !mob.getNavigation().isDone();
    }

    /** The nearest water, by the blocks one walks to it; none for one that stands in something. */
    protected BlockPos lookForWater(BlockGetter level, Entity entity, int range) {
        BlockPos at = entity.blockPosition();
        if (!level.getBlockState(at).getCollisionShape(level, at).isEmpty()) return null;
        return BlockPos.findClosestMatch(at, range, WATER_CHECK_DISTANCE_VERTICAL, pos -> level.getFluidState(pos).is(FluidTags.WATER)).orElse(null);
    }
}
