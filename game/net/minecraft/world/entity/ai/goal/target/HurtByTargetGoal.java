package net.minecraft.world.entity.ai.goal.target;

import java.util.EnumSet;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.AABB;

/** The stand-in for the game's HurtByTargetGoal: one goes after what hurt it, and may call those of its kind, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class HurtByTargetGoal extends TargetGoal {
    private static final TargetingConditions HURT_BY_TARGETING = TargetingConditions.forCombat().ignoreLineOfSight().ignoreInvisibilityTesting();
    private boolean alertSameType;
    private int timestamp;
    private final Class<?>[] toIgnoreDamage;
    private Class<?>[] toIgnoreAlert;

    public HurtByTargetGoal(PathfinderMob mob, Class<?>... toIgnoreDamage) {
        super(mob, true);
        this.toIgnoreDamage = toIgnoreDamage;
        setFlags(EnumSet.of(Flag.TARGET));
    }

    @Override
    public boolean canUse() {
        LivingEntity by = mob.getLastHurtByMob();
        if (by == null || mob.getLastHurtByMobTimestamp() == timestamp) return false;
        if (by.getType() == EntityType.PLAYER && mob.level().getGameRules().getBoolean(GameRules.RULE_UNIVERSAL_ANGER)) return false;
        for (Class<?> spared : toIgnoreDamage) if (spared.isAssignableFrom(by.getClass())) return false;
        return canAttack(by, HURT_BY_TARGETING);
    }

    public HurtByTargetGoal setAlertOthers(Class<?>... reinforcementTypes) {
        alertSameType = true;
        toIgnoreAlert = reinforcementTypes;
        return this;
    }

    @Override
    public void start() {
        mob.setTarget(mob.getLastHurtByMob());
        targetMob = mob.getTarget();
        timestamp = mob.getLastHurtByMobTimestamp();
        unseenMemoryTicks = 300;
        if (alertSameType) alertOthers();
        super.start();
    }

    protected void alertOthers() {
        double far = getFollowDistance();
        AABB area = AABB.unitCubeFromLowerCorner(mob.position()).inflate(far, 10.0, far);
        LivingEntity by = mob.getLastHurtByMob();
        for (Mob other : mob.level().getEntitiesOfClass(mob.getClass(), area, net.minecraft.world.entity.EntitySelector.NO_SPECTATORS)) {
            if (other == mob || other.getTarget() != null || mob instanceof TamableAnimal pet && pet.getOwner() != ((TamableAnimal) other).getOwner() || other.isAlliedTo(by) || spared(other)) continue;
            alertOther(other, by);
        }
    }

    private boolean spared(Mob other) {
        if (toIgnoreAlert == null) return false;
        for (Class<?> kind : toIgnoreAlert) if (other.getClass() == kind) return true;
        return false;
    }

    protected void alertOther(Mob mob, LivingEntity target) {
        mob.setTarget(target);
    }
}
