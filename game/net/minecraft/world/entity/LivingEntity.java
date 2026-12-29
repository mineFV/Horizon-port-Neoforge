package net.minecraft.world.entity;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.HorizonAsk;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The stand-in for the game's LivingEntity (observed in a server: essais' explore Entities, Players, Shields). What one of
 * Horizon's world's wears, holds, feels and suffers is asked of it; the stacks it was asked for are the mod's to change in place
 * until its turn ends, and go back then.
 */
public abstract class LivingEntity extends Entity implements Attackable, net.neoforged.neoforge.common.extensions.ILivingEntityExtension {
    /** What it wears and holds, Horizon's, each once it was asked for. */
    private final Map<EquipmentSlot, HorizonStack> worn = new EnumMap<>(EquipmentSlot.class);
    /** What one that isn't in the world wears and holds. */
    private final Map<EquipmentSlot, ItemStack> own = new EnumMap<>(EquipmentSlot.class);

    protected LivingEntity(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    protected LivingEntity(HorizonFacts facts) {
        super(facts);
    }

    /** A player's (Entity). */
    protected LivingEntity() {}

    // ---- what one of the mod's does each tick, around what Horizon does of its body (observed, in this order: essais' explore Goals)

    /** The game's own data of what lives are Horizon's. */
    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}

    @Override
    public void onSyncedDataUpdated(net.minecraft.network.syncher.EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
    }

    /** Its health, effects, attributes and what it wears are saved by Horizon: here, the attributes its body there hasn't. */
    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {
        if (!horizonMoved() || ownAttributes.isEmpty()) return;
        net.minecraft.nbt.ListTag all = new net.minecraft.nbt.ListTag();
        for (net.minecraft.world.entity.ai.attributes.AttributeInstance one : ownAttributes.values()) all.add(one.save());
        compound.put("horizon:attributes", all);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {
        net.minecraft.nbt.ListTag all = compound.getList("horizon:attributes", 10);
        for (int i = 0; i < all.size(); i++) {
            Holder<Attribute> kind = net.minecraft.world.entity.ai.attributes.HorizonAttributes.named(all.getCompound(i).getString("id"));
            net.minecraft.world.entity.ai.attributes.AttributeInstance one = kind == null ? null : own(kind, horizonAttribute(kind));
            if (one != null) one.load(all.getCompound(i));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!horizonMoved()) {
            aiStep();
            return;
        }
        uses();
        if (!isRemoved()) aiStep();
        double x = getX() - xo, z = getZ() - zo;
        float far = (float) (x * x + z * z), turned = bodyTurn, steps = 0.0F;
        oRun = run;
        float runs = 0.0F;
        if (far > 0.0025000002F) {
            runs = 1.0F;
            steps = (float) Math.sqrt(far) * 3.0F;
            float way = (float) net.minecraft.util.Mth.atan2(z, x) * (180.0F / (float) Math.PI) - 90.0F;
            float aside = net.minecraft.util.Mth.abs(net.minecraft.util.Mth.wrapDegrees(getYRot()) - way);
            turned = 95.0F < aside && aside < 265.0F ? way - 180.0F : way;
        }
        if (attackAnim > 0.0F) turned = getYRot();
        if (!onGround()) runs = 0.0F;
        run += (runs - run) * 0.3F;
        steps = tickHeadTurn(turned, steps);
        while (getYRot() - yRotO < -180.0F) yRotO -= 360.0F;
        while (getYRot() - yRotO >= 180.0F) yRotO += 360.0F;
        while (bodyTurn - yBodyRotO < -180.0F) yBodyRotO -= 360.0F;
        while (bodyTurn - yBodyRotO >= 180.0F) yBodyRotO += 360.0F;
        while (getXRot() - xRotO < -180.0F) xRotO -= 360.0F;
        while (getXRot() - xRotO >= 180.0F) xRotO += 360.0F;
        while (getYHeadRot() - yHeadRotO < -180.0F) yHeadRotO -= 360.0F;
        while (getYHeadRot() - yHeadRotO >= 180.0F) yHeadRotO += 360.0F;
        animStep += steps;
    }

    /** How large it is of its kind by its age: half, while it is young. */
    public float getAgeScale() {
        return isBaby() ? 0.5F : 1.0F;
    }

    public int getMaxFallDistance() {
        return getComfortableFallDistance(0.0F);
    }

    protected final int getComfortableFallDistance(float health) {
        return net.minecraft.util.Mth.floor(health + 3.0F);
    }

    /** Not the game's: one that lives is moved by its Java, its body in Horizon's world a puppet of it ("puppet": it does nothing by itself, weighs nothing). */
    @Override
    void horizonComes(int number) {
        super.horizonComes(number);
        if (EntityType.getKey(getType()).getNamespace().equals("minecraft") || this instanceof net.minecraft.world.entity.player.Player) return;
        horizonMoves();
        HorizonEntities.did("puppet " + horizonKey());
    }

    public boolean canAttackType(EntityType<?> entityType) {
        return true;
    }

    /** Whom it may attack: one that can be harmed; no player in a peaceful world. */
    public boolean canAttack(LivingEntity target) {
        return !(target instanceof net.minecraft.world.entity.player.Player && level().getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) && target.canBeSeenAsEnemy();
    }

    public boolean canAttack(LivingEntity livingentity, net.minecraft.world.entity.ai.targeting.TargetingConditions condition) {
        return condition.test(this, livingentity);
    }

    public boolean canBeSeenAsEnemy() {
        return !isInvulnerable() && canBeSeenByAnyone();
    }

    public boolean canBeSeenByAnyone() {
        return !isSpectator() && isAlive();
    }

    /** How well another sees it: less one that crouches, hardly one that is invisible but for what it wears; a mob's head on it hides it from those of that kind. */
    public double getVisibilityPercent(Entity lookingEntity) {
        double seen = 1.0;
        if (isDiscrete()) seen *= 0.8;
        if (isInvisible()) {
            float worn = getArmorCoverPercentage();
            if (worn < 0.1F) worn = 0.1F;
            seen *= 0.7 * worn;
        }
        if (lookingEntity != null) {
            ItemStack head = getItemBySlot(EquipmentSlot.HEAD);
            EntityType<?> type = lookingEntity.getType();
            if (type == EntityType.SKELETON && head.is(net.minecraft.world.item.Items.SKELETON_SKULL) || type == EntityType.ZOMBIE && head.is(net.minecraft.world.item.Items.ZOMBIE_HEAD)
                    || type == EntityType.PIGLIN && head.is(net.minecraft.world.item.Items.PIGLIN_HEAD) || type == EntityType.PIGLIN_BRUTE && head.is(net.minecraft.world.item.Items.PIGLIN_HEAD)
                    || type == EntityType.CREEPER && head.is(net.minecraft.world.item.Items.CREEPER_HEAD)) seen *= 0.5;
        }
        return net.neoforged.neoforge.common.CommonHooks.getEntityVisibilityMultiplier(this, lookingEntity, seen);
    }

    public float getArmorCoverPercentage() {
        int slots = 0, worn = 0;
        for (ItemStack stack : getArmorSlots()) {
            if (!stack.isEmpty()) worn++;
            slots++;
        }
        return slots > 0 ? (float) worn / slots : 0.0F;
    }

    public net.minecraft.world.phys.AABB getHitbox() {
        return getBoundingBox();
    }

    public boolean doHurtTarget(Entity target) {
        setLastHurtMob(target);
        return false;
    }

    /** How far its blow pushes, by its attribute and what it holds. */
    protected float getKnockback(Entity attacker, DamageSource damageSource) {
        float pushes = (float) getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_KNOCKBACK);
        return level() instanceof net.minecraft.server.level.ServerLevel server ? net.minecraft.world.item.enchantment.EnchantmentHelper.modifyKnockback(server, getWeaponItem(), attacker, damageSource, pushes) : pushes;
    }

    public void makeSound(net.minecraft.sounds.SoundEvent sound) {
        if (sound != null) playSound(sound, getSoundVolume(), getVoicePitch());
    }

    protected float getSoundVolume() {
        return 1.0F;
    }

    /** Higher for a baby. */
    public float getVoicePitch() {
        return (random.nextFloat() - random.nextFloat()) * 0.2F + (isBaby() ? 1.5F : 1.0F);
    }

    // ---- how one of the mod's own moves (after Horizon's mobs/living.rs and horizon_world::living_motion, MIT, as 1.21.1 has it; compared: probe/MoveProbe)

    public float xxa;
    public float yya;
    public float zza;
    protected boolean jumping;
    private float speed;
    private int noJumpDelay;
    private boolean discardFriction;
    protected int noActionTime;
    /** How its body is turned, and was. */
    private float bodyTurn;
    public float yBodyRotO;
    public float yHeadRotO;
    protected float run;
    protected float oRun;
    protected float animStep;
    protected float animStepO;
    public float attackAnim;
    public float oAttackAnim;
    public int swingTime;
    public int hurtTime;
    public int hurtDuration;
    public int deathTime;
    public final WalkAnimationState walkAnimation = new WalkAnimationState();

    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public void setJumping(boolean jumping) {
        this.jumping = jumping;
    }

    public int getNoActionTime() {
        return noActionTime;
    }

    public void setNoActionTime(int idleTime) {
        noActionTime = idleTime;
    }

    public boolean shouldDiscardFriction() {
        return discardFriction;
    }

    public void setDiscardFriction(boolean discardFriction) {
        this.discardFriction = discardFriction;
    }

    public void setYBodyRot(float offset) {
        horizonPut_yBodyRot(offset);
    }

    protected boolean isImmobile() {
        return isDeadOrDying();
    }

    protected boolean isAffectedByFluids() {
        return true;
    }

    public boolean canStandOnFluid(net.minecraft.world.level.material.FluidState fluidState) {
        return false;
    }

    protected float getJumpPower() {
        return getJumpPower(1.0F);
    }

    protected float getJumpPower(float multiplier) {
        return (float) getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH) * multiplier * getBlockJumpFactor() + getJumpBoostPower();
    }

    public float getJumpBoostPower() {
        net.minecraft.world.effect.MobEffectInstance leaps = getEffect(net.minecraft.world.effect.MobEffects.JUMP);
        return leaps == null ? 0.0F : 0.1F * (leaps.getAmplifier() + 1.0F);
    }

    public void jumpFromGround() {
        float power = getJumpPower();
        if (power <= 1.0E-5F) return;
        Vec3 way = getDeltaMovement();
        setDeltaMovement(way.x, power, way.z);
        if (isSprinting()) {
            float turned = getYRot() * (float) (Math.PI / 180.0);
            addDeltaMovement(new Vec3(-net.minecraft.util.Mth.sin(turned) * 0.2, 0.0, net.minecraft.util.Mth.cos(turned) * 0.2));
        }
        hasImpulse = true;
        net.neoforged.neoforge.common.CommonHooks.onLivingJump(this);
    }

    protected void goDownInWater() {
        setDeltaMovement(getDeltaMovement().add(0.0, -0.04F, 0.0));
    }

    protected void jumpInLiquid(net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid> fluidTag) {
        setDeltaMovement(getDeltaMovement().add(0.0, 0.04F, 0.0));
    }

    protected float getWaterSlowDown() {
        return 0.8F;
    }

    protected float getFlyingSpeed() {
        return getControllingPassenger() instanceof net.minecraft.world.entity.player.Player ? getSpeed() * 0.1F : 0.02F;
    }

    private java.util.Optional<net.minecraft.core.BlockPos> lastClimbablePos = java.util.Optional.empty();

    public java.util.Optional<net.minecraft.core.BlockPos> getLastClimbablePos() {
        return lastClimbablePos;
    }

    /** On a ladder or what is like one, or a trapdoor open over one that faces as it does. */
    public boolean onClimbable() {
        if (!horizonMoved()) return horizonThere() && "true".equals(HorizonAsk.ask("climbing " + horizonKey()));
        if (isSpectator()) return false;
        net.minecraft.core.BlockPos at = blockPosition();
        net.minecraft.world.level.block.state.BlockState in = getInBlockState();
        boolean climbs = in.is(net.minecraft.tags.BlockTags.CLIMBABLE);
        if (!climbs && in.getBlock() instanceof net.minecraft.world.level.block.TrapDoorBlock && in.getValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN)) {
            net.minecraft.world.level.block.state.BlockState under = level().getBlockState(at.below());
            climbs = under.is(net.minecraft.world.level.block.Blocks.LADDER) && under.getValue(net.minecraft.world.level.block.LadderBlock.FACING) == in.getValue(net.minecraft.world.level.block.TrapDoorBlock.FACING);
        }
        if (climbs) lastClimbablePos = java.util.Optional.of(at);
        return climbs;
    }

    public boolean isSuppressingSlidingDownLadder() {
        return isShiftKeyDown();
    }

    private Vec3 climbing(Vec3 way) {
        if (!onClimbable()) return way;
        resetFallDistance();
        double x = net.minecraft.util.Mth.clamp(way.x, -0.15F, 0.15F), z = net.minecraft.util.Mth.clamp(way.z, -0.15F, 0.15F), y = Math.max(way.y, -0.15F);
        if (y < 0.0 && !getInBlockState().is(net.minecraft.world.level.block.Blocks.SCAFFOLDING) && isSuppressingSlidingDownLadder() && this instanceof net.minecraft.world.entity.player.Player) y = 0.0;
        return new Vec3(x, y, z);
    }

    /** How fast its own pushing makes it go: on the ground by how much that holds it. */
    private float influenced(float friction) {
        return onGround() ? getSpeed() * (0.21600002F / (friction * friction * friction)) : getFlyingSpeed();
    }

    public Vec3 handleRelativeFrictionAndCalculateMovement(Vec3 deltaMovement, float friction) {
        moveRelative(influenced(friction), deltaMovement);
        setDeltaMovement(climbing(getDeltaMovement()));
        move(MoverType.SELF, getDeltaMovement());
        Vec3 way = getDeltaMovement();
        // Up a ladder, and out of powder snow for those who walk on it.
        if ((horizonField_horizontalCollision() || jumping) && (onClimbable() || getInBlockState().is(net.minecraft.world.level.block.Blocks.POWDER_SNOW)
                && net.minecraft.world.level.block.PowderSnowBlock.canEntityWalkOnPowderSnow(this))) way = new Vec3(way.x, 0.2, way.z);
        return way;
    }

    public Vec3 getFluidFallingAdjustedMovement(double gravity, boolean isFalling, Vec3 deltaMovement) {
        if (gravity == 0.0 || isSprinting()) return deltaMovement;
        double y = isFalling && Math.abs(deltaMovement.y - 0.005) >= 0.003 && Math.abs(deltaMovement.y - gravity / 16.0) < 0.003 ? -0.003 : deltaMovement.y - gravity / 16.0;
        return new Vec3(deltaMovement.x, y, deltaMovement.z);
    }

    public void travel(Vec3 travelVector) {
        if (!isControlledByLocalInstance()) return;
        double gravity = getGravity();
        boolean falling = getDeltaMovement().y <= 0.0;
        if (falling && hasEffect(net.minecraft.world.effect.MobEffects.SLOW_FALLING)) gravity = Math.min(gravity, 0.01);
        net.minecraft.world.level.material.FluidState in = level().getFluidState(blockPosition());
        boolean wet = isInWater(), swims = (wet || isInLava()) && isAffectedByFluids() && !canStandOnFluid(in);
        if (swims) {
            double y = getY();
            if (wet) {
                float slow = isSprinting() ? 0.9F : getWaterSlowDown(), pushes = 0.02F;
                float efficient = (float) getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.WATER_MOVEMENT_EFFICIENCY);
                if (!onGround()) efficient *= 0.5F;
                if (efficient > 0.0F) {
                    slow += (0.54600006F - slow) * efficient;
                    pushes += (getSpeed() - pushes) * efficient;
                }
                pushes *= (float) horizonAttribute(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED, 1.0);
                moveRelative(pushes, travelVector);
                move(MoverType.SELF, getDeltaMovement());
                Vec3 way = getDeltaMovement();
                if (horizonField_horizontalCollision() && onClimbable()) way = new Vec3(way.x, 0.2, way.z);
                setDeltaMovement(way.multiply(slow, 0.8F, slow));
                setDeltaMovement(getFluidFallingAdjustedMovement(gravity, falling, getDeltaMovement()));
            } else {
                moveRelative(0.02F, travelVector);
                move(MoverType.SELF, getDeltaMovement());
                if (getFluidHeight(net.minecraft.tags.FluidTags.LAVA) <= getFluidJumpThreshold()) {
                    setDeltaMovement(getDeltaMovement().multiply(0.5, 0.8F, 0.5));
                    setDeltaMovement(getFluidFallingAdjustedMovement(gravity, falling, getDeltaMovement()));
                } else {
                    setDeltaMovement(getDeltaMovement().scale(0.5));
                }
                if (gravity != 0.0) setDeltaMovement(getDeltaMovement().add(0.0, -gravity / 4.0, 0.0));
            }
            Vec3 way = getDeltaMovement();
            if (horizonField_horizontalCollision() && isFree(way.x, way.y + 0.6F - getY() + y, way.z)) setDeltaMovement(way.x, 0.3F, way.z);
        } else {
            net.minecraft.core.BlockPos under = getBlockPosBelowThatAffectsMyMovement();
            float friction = level().getBlockState(under).getFriction(level(), under, this), kept = onGround() ? friction * 0.91F : 0.91F;
            Vec3 way = handleRelativeFrictionAndCalculateMovement(travelVector, friction);
            double y = way.y;
            net.minecraft.world.effect.MobEffectInstance lifted = getEffect(net.minecraft.world.effect.MobEffects.LEVITATION);
            if (lifted != null) y += (0.05 * (lifted.getAmplifier() + 1) - way.y) * 0.2;
            else y -= gravity;
            if (shouldDiscardFriction()) setDeltaMovement(way.x, y, way.z);
            else setDeltaMovement(way.x * kept, this instanceof net.minecraft.world.entity.animal.FlyingAnimal ? y * kept : y * 0.98F, way.z * kept);
        }
        calculateEntityAnimation(this instanceof net.minecraft.world.entity.animal.FlyingAnimal);
    }

    /** How its legs go, by how far it went. */
    public void calculateEntityAnimation(boolean includeHeight) {
        double x = getX() - xo, y = includeHeight ? getY() - yo : 0.0, z = getZ() - zo;
        updateWalkAnimation((float) Math.sqrt(x * x + y * y + z * z));
    }

    protected void updateWalkAnimation(float partialTick) {
        walkAnimation.update(Math.min(partialTick * 4.0F, 1.0F), 0.4F);
    }

    /** Its body turns after its way, a third of it each tick, and not far from where it looks. */
    protected float tickHeadTurn(float yRot, float animStep) {
        bodyTurn += net.minecraft.util.Mth.wrapDegrees(yRot - bodyTurn) * 0.3F;
        float aside = net.minecraft.util.Mth.wrapDegrees(getYRot() - bodyTurn), most = getMaxHeadRotationRelativeToBody();
        if (Math.abs(aside) > most) bodyTurn += aside - net.minecraft.util.Mth.sign(aside) * most;
        return aside < -90.0F || aside >= 90.0F ? animStep * -1.0F : animStep;
    }

    protected float getMaxHeadRotationRelativeToBody() {
        return 50.0F;
    }

    /** Not the game's: an attribute's value, or that one where it has none. */
    final double horizonAttribute(Holder<Attribute> attribute, double without) {
        net.minecraft.world.entity.ai.attributes.AttributeInstance there = getAttribute(attribute);
        return there == null ? without : there.getValue();
    }

    /** Whether it swims up, or down no more, by jumping: in lava, or in water deeper than it jumps from. */
    private void leaps() {
        if (!jumping || !isAffectedByFluids()) {
            noJumpDelay = 0;
            return;
        }
        double deep = isInLava() ? getFluidHeight(net.minecraft.tags.FluidTags.LAVA) : getFluidHeight(net.minecraft.tags.FluidTags.WATER), from = getFluidJumpThreshold();
        boolean wet = isInWater() && deep > 0.0;
        if (wet && (!onGround() || deep > from)) {
            jumpInLiquid(net.minecraft.tags.FluidTags.WATER);
        } else if (isInLava() && (!onGround() || deep > from)) {
            jumpInLiquid(net.minecraft.tags.FluidTags.LAVA);
        } else if ((onGround() || wet && deep <= from) && noJumpDelay == 0) {
            jumpFromGround();
            noJumpDelay = 10;
        }
    }

    @Override
    public void baseTick() {
        super.baseTick();
        if (!horizonMoved()) return;
        forgets();
        oAttackAnim = attackAnim;
        yBodyRotO = bodyTurn;
        yHeadRotO = getYHeadRot();
        yRotO = getYRot();
        xRotO = getXRot();
    }

    /** How one of Horizon's walks, falls and is pushed is Horizon's. */
    public void aiStep() {
        if (!horizonMoved()) {
            serverAiStep();
            pushEntities();
            return;
        }
        if (horizonCopy()) {
            horizonPlaces();
            calculateEntityAnimation(this instanceof net.minecraft.world.entity.animal.FlyingAnimal);
            return;
        }
        if (noJumpDelay > 0) noJumpDelay--;
        if (!isEffectiveAi()) setDeltaMovement(getDeltaMovement().scale(0.98));
        Vec3 way = getDeltaMovement();
        setDeltaMovement(Math.abs(way.x) < 0.003 ? 0.0 : way.x, Math.abs(way.y) < 0.003 ? 0.0 : way.y, Math.abs(way.z) < 0.003 ? 0.0 : way.z);
        if (isImmobile()) {
            jumping = false;
            xxa = 0.0F;
            zza = 0.0F;
        } else if (isEffectiveAi()) {
            serverAiStep();
        }
        leaps();
        xxa *= 0.98F;
        zza *= 0.98F;
        if (hasEffect(net.minecraft.world.effect.MobEffects.SLOW_FALLING) || hasEffect(net.minecraft.world.effect.MobEffects.LEVITATION)) resetFallDistance();
        travel(new Vec3(xxa, yya, zza));
        horizonFreezes();
        pushEntities();
    }

    protected void serverAiStep() {}

    protected void pushEntities() {}

    @Override
    protected void onBelowWorld() {
        super.onBelowWorld();
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    /** Observed, once it is in the world: alive, no spectator. One on a ladder isn't: Horizon's own answer. */
    public boolean isPushable() {
        return isAlive() && !isSpectator() && !(horizonThere() && "true".equals(HorizonAsk.ask("climbing " + horizonKey())));
    }

    /** Whether nothing solid is between its eyes and that one's: Horizon's own answer. */
    public boolean hasLineOfSight(Entity entity) {
        String sees = HorizonAsk.ask("sees " + horizonKey() + " " + entity.horizonKey());
        if (sees == null) throw unknown("what an entity sees");
        return sees.equals("true");
    }

    /** What each living thing is made with (observed). */
    public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createLivingAttributes() {
        return net.minecraft.world.entity.ai.attributes.AttributeSupplier.builder()
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_ABSORPTION)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.SCALE)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.GRAVITY)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.SAFE_FALL_DISTANCE)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.FALL_DAMAGE_MULTIPLIER)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.OXYGEN_BONUS)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.BURNING_TIME)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.EXPLOSION_KNOCKBACK_RESISTANCE)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.WATER_MOVEMENT_EFFICIENCY)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_EFFICIENCY)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_KNOCKBACK)
                .add(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED)
                .add(net.neoforged.neoforge.common.NeoForgeMod.NAMETAG_DISTANCE);
    }

    /** Not the game's: a new one of the mod's in Horizon's world has the attributes its type was given, and its health whole. */
    @SuppressWarnings("unchecked")
    void horizonBorn() {
        net.minecraft.world.entity.ai.attributes.AttributeSupplier with = net.minecraft.world.entity.ai.attributes.DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) getType());
        if (with == null) return;
        for (Holder<Attribute> one : with.horizonBases().keySet()) {
            net.minecraft.world.entity.ai.attributes.AttributeInstance mine = own(one, horizonAttribute(one)), there = getAttribute(one);
            if (there == null || there == mine) continue;
            mine.horizonGoesTo(there);
            ownAttributes.remove(horizonAttribute(one));
        }
        setHealth(getMaxHealth());
    }

    private static UnsupportedOperationException unknown(String what) {
        return new UnsupportedOperationException(what + " isn't modelled (horizon-port-neoforge)");
    }

    // ---- what it wears and holds

    /** One of Horizon's, by the slot's name (Minecraft 26.3's are the same words). */
    private HorizonStack worn(EquipmentSlot slot) {
        HorizonStack there = worn.get(slot);
        if (there == null) {
            String where = horizonKey() + " " + slot.getName();
            there = new HorizonStack("equipment " + where, "equip " + where);
            worn.put(slot, there);
        }
        return there;
    }

    /** What it has there, the game's own object, which the mod may change in place (HorizonStack). */
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        return horizonThere() ? worn(slot).get() : own.getOrDefault(slot, ItemStack.EMPTY);
    }

    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
        if (horizonThere()) worn(slot).set(stack);
        else own.put(slot, stack);
    }

    public ItemStack getMainHandItem() {
        return getItemBySlot(EquipmentSlot.MAINHAND);
    }

    public ItemStack getOffhandItem() {
        return getItemBySlot(EquipmentSlot.OFFHAND);
    }

    public ItemStack getItemInHand(InteractionHand hand) {
        return getItemBySlot(hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
    }

    public void setItemInHand(InteractionHand hand, ItemStack stack) {
        setItemSlot(hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND, stack);
    }

    public boolean hasItemInSlot(EquipmentSlot slot) {
        return !getItemBySlot(slot).isEmpty();
    }

    public boolean isHolding(net.minecraft.world.item.Item item) {
        return isHolding(stack -> stack.is(item));
    }

    public boolean isHolding(java.util.function.Predicate<ItemStack> predicate) {
        return predicate.test(getMainHandItem()) || predicate.test(getOffhandItem());
    }

    private List<ItemStack> slots(EquipmentSlot... slots) {
        List<ItemStack> all = new ArrayList<>();
        for (EquipmentSlot slot : slots) all.add(getItemBySlot(slot));
        return all;
    }

    /** Observed: its feet's first, its head's last. */
    public Iterable<ItemStack> getArmorSlots() {
        return slots(EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD);
    }

    public Iterable<ItemStack> getHandSlots() {
        return slots(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND);
    }

    public Iterable<ItemStack> getAllSlots() {
        return slots(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD);
    }

    public static EquipmentSlot getSlotForHand(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
    }

    /**
     * Where a stack is worn or held (observed: a helmet's its head, a shield's its other hand, any other's its main one): what a mod's
     * item says of itself, else its armour's place; one of the game's, by what Horizon says of it (HorizonWorld.worn).
     */
    /** Observed: whether its place for that is empty, for those that wear things (a player, an armour stand, a mob that picks things up); not what isn't alive. */
    public boolean canTakeItem(ItemStack stack) {
        return isAlive() && getItemBySlot(getEquipmentSlotForItem(stack)).isEmpty();
    }

    public EquipmentSlot getEquipmentSlotForItem(ItemStack stack) {
        EquipmentSlot said = stack.getItem().getEquipmentSlot(stack);
        if (said != null) return said;
        EquipmentSlot slot = stack.getItem() instanceof net.minecraft.world.item.Equipable equipable ? equipable.getEquipmentSlot() : null;
        net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (slot == null && id.getNamespace().equals("minecraft") && !stack.isEmpty()) slot = net.minecraft.world.level.HorizonWorld.worn(id.toString());
        return slot != null && canUseSlot(slot) ? slot : EquipmentSlot.MAINHAND;
    }

    /** Observed: any but an animal's armour; a horse's or a wolf's own isn't modelled. */
    public boolean canUseSlot(EquipmentSlot slot) {
        return slot != EquipmentSlot.BODY;
    }

    public boolean hasInfiniteMaterials() {
        return false;
    }

    // ---- what it uses

    /** What Horizon says it uses ("using"): the hand (main_hand, off_hand; "-" for none) and the ticks left. */
    private String[] using() {
        if (!horizonThere() || horizonMoved()) return ownUse;
        String answer = HorizonAsk.ask("using " + horizonKey());
        return answer == null || answer.equals("-") ? null : answer.split(" ");
    }

    /** What one that isn't in the world uses: which hand, and for how many ticks more; no tick passes for it. */
    private String[] ownUse;

    public boolean isUsingItem() {
        return using() != null;
    }

    public InteractionHand getUsedItemHand() {
        String[] now = using();
        return now != null && now[0].equals("off_hand") ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    public ItemStack getUseItem() {
        String[] now = using();
        return now == null ? ItemStack.EMPTY : getItemBySlot(now[0].equals("off_hand") ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND);
    }

    public int getUseItemRemainingTicks() {
        String[] now = using();
        return now == null ? 0 : Integer.parseInt(now[1]);
    }

    public void startUsingItem(InteractionHand hand) {
        String which = hand == InteractionHand.OFF_HAND ? "off_hand" : "main_hand";
        if (horizonThere() && !horizonMoved()) HorizonEntities.did("use " + horizonKey() + " " + which);
        else if (!getItemInHand(hand).isEmpty() && !isUsingItem()) ownUse = new String[] {which, String.valueOf(horizonMoved() ? getItemInHand(hand).getUseDuration(this) : 0)};
    }

    public void releaseUsingItem() {
        if (horizonThere() && !horizonMoved()) {
            HorizonEntities.did("release " + horizonKey());
            return;
        }
        if (horizonMoved() && isUsingItem()) getUseItem().releaseUsing(level(), this, getUseItemRemainingTicks());
        stopUsingItem();
    }

    /** It uses it no more, and nothing comes of it. */
    public void stopUsingItem() {
        if (horizonThere() && !horizonMoved()) throw unknown("stopping one of Horizon's own from using what it holds");
        ownUse = null;
    }

    public int getTicksUsingItem() {
        return isUsingItem() ? getUseItem().getUseDuration(this) - getUseItemRemainingTicks() : 0;
    }

    /** One of the mod's own uses what it holds a tick more. */
    private void uses() {
        if (ownUse == null) return;
        ItemStack held = getUseItem();
        if (held.isEmpty()) {
            stopUsingItem();
            return;
        }
        int left = getUseItemRemainingTicks();
        held.onUseTick(level(), this, left);
        if (ownUse == null) return;
        ownUse[1] = String.valueOf(--left);
        if (left > 0 || level().isClientSide || held.useOnRelease()) return;
        InteractionHand hand = getUsedItemHand();
        ItemStack kept = held.finishUsingItem(level(), this);
        if (kept != held) setItemInHand(hand, kept);
        stopUsingItem();
    }

    public void swing(InteractionHand hand) {
        swing(hand, false);
    }

    public void swing(InteractionHand hand, boolean updateSelf) {
        if (horizonMoved()) {
            // Past the first half of one it begins another (after Horizon's mobs/ai.rs, MIT).
            if (swinging && swingTime >= 0 && swingTime < SWING_DURATION / 2) return;
            swingTime = -1;
            swinging = true;
            swingingArm = hand;
            if (!horizonCopy()) HorizonCopies.happens(this, hand == InteractionHand.OFF_HAND ? HorizonCopies.SWINGS_OFF_HAND : HorizonCopies.SWINGS);
            return;
        }
        HorizonEntities.did("swing " + horizonKey() + " " + (hand == InteractionHand.OFF_HAND ? "off_hand" : "main_hand") + " " + updateSelf);
    }

    // ---- how it fares

    private HorizonFacts there(String what) {
        HorizonFacts now = horizonFacts();
        if (now == null) throw unknown(what + " of a living entity that isn't in the world");
        return now;
    }

    /** A client's copy's health, the most it may have and what it takes before that, as its server last said them: Horizon's client doesn't know those of a mob. */
    private float[] told;
    /** The same of a server's own, as its last turn began: what its clients are told is asked in a client's turn, where Horizon says none of it. */
    private float[] fared;

    @Override
    void horizonBody(HorizonFacts now) {
        super.horizonBody(now);
        fared = new float[] {now.health(), now.mostHealth(), now.absorption()};
    }

    public float getHealth() {
        return told != null ? told[0] : there("the health").health();
    }

    public void setHealth(float health) {
        HorizonEntities.did("health " + horizonKey() + " " + Float.floatToRawIntBits(health));
    }

    public void heal(float healAmount) {
        HorizonEntities.did("heal " + horizonKey() + " " + Float.floatToRawIntBits(healAmount));
    }

    public int getArmorValue() {
        return net.minecraft.util.Mth.floor(getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR));
    }

    /** Something it took up from the ground: who dropped it is told (Horizon's own advancement of it). */
    public void onItemPickup(net.minecraft.world.entity.item.ItemEntity itemEntity) {}

    public final float getMaxHealth() {
        return told != null ? told[1] : there("the most health").mostHealth();
    }

    public float getAbsorptionAmount() {
        return told != null ? told[2] : there("the absorption").absorption();
    }

    public boolean isDeadOrDying() {
        return getHealth() <= 0.0F;
    }

    @Override
    public boolean isAlive() {
        return !isRemoved() && (told != null ? told[0] > 0.0F : !horizonThere() || horizonFacts().is('A'));
    }

    public boolean isBaby() {
        return horizonThere() && horizonFacts().is('B');
    }

    public boolean isSleeping() {
        return horizonThere() && horizonFacts().is('Z');
    }

    public boolean isFallFlying() {
        return horizonThere() && horizonFacts().is('H');
    }

    /** Holding up a shield, for long enough: Horizon's own answer. */
    public boolean isBlocking() {
        return horizonThere() && horizonFacts().is('E');
    }

    /** Observed: asleep, it can't. */
    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return super.canUsePortal(allowPassengers) && !isSleeping();
    }

    /** Observed: what it burns for, by its attribute, rounded up. */
    @Override
    public void igniteForTicks(int ticks) {
        super.igniteForTicks(net.minecraft.util.Mth.ceil(ticks * getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.BURNING_TIME)));
    }

    /**
     * Whether the shield it holds up stops that (observed): from somewhere, not what goes through shields, and from before it: less
     * than a quarter turn from where its head faces, seen from above. An arrow that pierces isn't modelled.
     */
    public boolean isDamageSourceBlocked(DamageSource source) {
        if (source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile) throw unknown("whether a shield stops a projectile");
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD) || !isBlocking()) return false;
        Vec3 from = source.getSourcePosition();
        if (from == null) return false;
        Vec3 looks = calculateViewVector(0.0F, getYHeadRot()), at = position();
        return (from.x - at.x) * looks.x + (from.z - at.z) * looks.z > 0.0;
    }

    /** Observed: only a player's shield wears (ServerPlayer). */
    protected void hurtCurrentlyUsedShield(float damage) {}

    // ---- its attributes and effects

    /** By the name Minecraft 26.3 gives it: 1.21.1's without its first part (generic., player., zombie.). */
    static String horizonAttribute(Holder<Attribute> attribute) {
        net.minecraft.resources.ResourceLocation id = attribute.unwrapKey().orElseThrow().location();
        String path = id.getNamespace().equals("minecraft") ? id.getPath().substring(id.getPath().indexOf('.') + 1) : id.getPath();
        return id.getNamespace() + ":" + path;
    }

    /** Its attribute; null for one it hasn't (observed). */
    public net.minecraft.world.entity.ai.attributes.AttributeInstance getAttribute(Holder<Attribute> attribute) {
        String name = horizonAttribute(attribute);
        if (!horizonThere()) return own(attribute, name);
        String key = horizonKey();
        if (horizonMoved() && HorizonAsk.ask("attribute " + key + " " + name) == null) return own(attribute, name);
        return HorizonAsk.ask("attribute " + key + " " + name) == null ? null : net.minecraft.world.entity.ai.attributes.AttributeInstance.horizonOf(attribute, key + " " + name);
    }

    /** What it has of its type's before it is in the world, and what its body there hasn't of them (how fast it flies). */
    private final Map<String, net.minecraft.world.entity.ai.attributes.AttributeInstance> ownAttributes = new java.util.TreeMap<>();

    @SuppressWarnings("unchecked")
    private net.minecraft.world.entity.ai.attributes.AttributeInstance own(Holder<Attribute> attribute, String name) {
        net.minecraft.world.entity.ai.attributes.AttributeInstance there = ownAttributes.get(name);
        if (there != null || EntityType.getKey(getType()).getNamespace().equals("minecraft")) return there;
        net.minecraft.world.entity.ai.attributes.AttributeSupplier with = net.minecraft.world.entity.ai.attributes.DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) getType());
        if (with == null || !with.hasAttribute(attribute)) return null;
        there = new net.minecraft.world.entity.ai.attributes.AttributeInstance(attribute, one -> {});
        there.setBaseValue(with.getBaseValue(attribute));
        ownAttributes.put(name, there);
        return there;
    }

    /** Observed: one it hasn't can't be told. */
    public double getAttributeValue(Holder<Attribute> attribute) {
        String value = horizonThere() ? HorizonAsk.ask("attribute " + horizonKey() + " " + horizonAttribute(attribute)) : null;
        if (value == null && (!horizonThere() || horizonMoved())) {
            net.minecraft.world.entity.ai.attributes.AttributeInstance there = own(attribute, horizonAttribute(attribute));
            if (there != null) return there.getValue();
            if (!horizonThere()) return attribute.value().getDefaultValue();
        }
        if (value == null || value.isEmpty()) throw new IllegalArgumentException("Can't find attribute " + attribute.getRegisteredName());
        return Double.longBitsToDouble(Long.parseLong(value));
    }

    public double getAttributeBaseValue(Holder<Attribute> attribute) {
        net.minecraft.world.entity.ai.attributes.AttributeInstance there = getAttribute(attribute);
        if (there == null) throw new IllegalArgumentException("Can't find attribute " + attribute.getRegisteredName());
        return there.getBaseValue();
    }

    // ---- what the game's own says again of itself: here, as its supertype does (Horizon's own answer, for one of its world's)

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (asked) throw new HorizonBlow(amount);
        if (!Float.isNaN(done)) {
            float harm = done;
            done = Float.NaN;
            horizonHarmed(source, harm);
            return true;
        }
        sent = source;
        return super.hurt(source, amount);
    }

    /** Whether a harm is only asked about, or, once Horizon has done one, by how much it harmed. */
    private boolean asked;
    private float done = Float.NaN;

    /** Not the game's: a harm is coming to its body: how much of it its class lets through (its own `hurt`, as far as the game's); below zero, none. */
    public final float horizonLets(DamageSource source, float amount) {
        asked = true;
        try {
            hurt(source, amount);
            return -1.0F;
        } catch (HorizonBlow through) {
            return through.amount;
        } finally {
            asked = false;
        }
    }

    /** Not the game's: its body was harmed: its class's own `hurt` is run, where the game's does what it does once one is harmed. */
    public final void horizonHurt(DamageSource source, float original, float amount) {
        done = amount;
        try {
            hurt(source, original);
        } finally {
            if (!Float.isNaN(done)) {
                done = Float.NaN;
                horizonHarmed(source, amount);
            }
        }
    }

    /** Not the game's: its body is dying: whether it does, for all its listeners say. */
    public final boolean horizonDies(DamageSource source) {
        spared = false;
        die(source);
        return !spared;
    }

    private boolean spared;

    /** How it swims, as it is drawn: its pose. */
    public boolean isVisuallySwimming() {
        return horizonThere() && horizonFacts().is('w');
    }

    /** How many ticks it has been gliding. */
    public int getFallFlyingTicks() {
        String ticks = horizonThere() ? HorizonAsk.ask("glidingticks " + horizonKey()) : "0";
        if (ticks == null) throw new IllegalStateException("no world says how long it glides");
        return Integer.parseInt(ticks);
    }

    /** It takes something up: its clients see it fly to it. Horizon has no such thing for a mod's own: it is just gone. */
    public void take(Entity entity, int quantity) {}

    /** It puts on, or takes off, what is said: what goes there by itself sounds as it is put on (Horizon's armor_stands.rs, dispenser.rs); a game event for each. */
    public void onEquipItem(EquipmentSlot slot, ItemStack oldItem, ItemStack newItem) {
        if (newItem.isEmpty() && oldItem.isEmpty() || ItemStack.isSameItemSameComponents(oldItem, newItem)) return;
        if (isSpectator()) return;
        net.minecraft.world.item.Equipable equipable = net.minecraft.world.item.Equipable.get(newItem);
        if (!isSilent() && equipable != null && equipable.getEquipmentSlot() == slot) {
            level().playSound(null, getX(), getY(), getZ(), equipable.getEquipSound().value(), getSoundSource(), 1.0F, 1.0F);
        }
        gameEvent(equipable != null ? net.minecraft.world.level.gameevent.GameEvent.EQUIP : net.minecraft.world.level.gameevent.GameEvent.UNEQUIP);
    }

    @Override
    public void stopRiding() {
        super.stopRiding();
    }

    /** Where the head of one that isn't in the world is turned. */
    private float ownHead;

    // ---- fields of the game's class that a mod reads and writes itself: what Horizon says of them each time (the translator's JavaWorld.standsFor)

    /** How its body is turned while a screen draws it otherwise than it is (Mekanism's GuiEntityPreview), and the Java's turn that is so in. */
    private float drawnBody;
    private int drawnBodyIn = -1;

    public final float horizonField_yBodyRot() {
        if (drawnBodyIn == HorizonEntities.era() && drawing()) return drawnBody;
        return horizonMoved() || !horizonThere() ? bodyTurn : horizonFacts().bodyYaw();
    }

    public final void horizonPut_yBodyRot(float yBodyRot) {
        if ((horizonMoved() || !horizonThere()) && !drawing()) {
            bodyTurn = yBodyRot;
            return;
        }
        if (!drawing()) throw unknown("turning the body of one of Horizon's entities");
        drawnBody = yBodyRot;
        drawnBodyIn = HorizonEntities.era();
    }

    public final float horizonField_yHeadRot() {
        return getYHeadRot();
    }

    @Override
    public float getYHeadRot() {
        return horizonThere() && !horizonMoved() ? super.getYHeadRot() : ownHead;
    }

    /** How it is turned as it is drawn. */
    @Override
    public float getVisualRotationYInDegrees() {
        return horizonField_yBodyRot();
    }

    @Override
    public void setYHeadRot(float yHeadRot) {
        if (!horizonThere() || horizonMoved()) ownHead = yHeadRot;
        else HorizonEntities.did("turnhead " + horizonKey() + " " + yHeadRot);
    }

    @Override
    public float getViewYRot(float partialTicks) {
        return partialTicks == 1.0F || !horizonMoved() ? getYHeadRot() : net.minecraft.util.Mth.lerp(partialTicks, yHeadRotO, getYHeadRot());
    }

    @Override
    public float getViewXRot(float partialTicks) {
        return partialTicks == 1.0F || !horizonMoved() ? getXRot() : net.minecraft.util.Mth.lerp(partialTicks, xRotO, getXRot());
    }

    @Override
    public boolean isInvulnerableTo(net.minecraft.world.damagesource.DamageSource source) {
        return super.isInvulnerableTo(source);
    }

    // ---- effects: those of one of Horizon's, the mod's Java's to change in place (HorizonEffects)

    /** What the game marks when they changed, for its next look; Horizon looks by itself. */
    public boolean effectsDirty = true;
    private net.minecraft.world.effect.HorizonEffects effects;

    private Map<Holder<net.minecraft.world.effect.MobEffect>, net.minecraft.world.effect.MobEffectInstance> effects() {
        if (!horizonThere()) throw unknown("the effects of an entity that isn't in the world");
        if (effects == null) effects = new net.minecraft.world.effect.HorizonEffects(horizonKey());
        return effects.all();
    }

    public java.util.Collection<net.minecraft.world.effect.MobEffectInstance> getActiveEffects() {
        return effects().values();
    }

    public boolean hasEffect(Holder<net.minecraft.world.effect.MobEffect> effect) {
        return effects().containsKey(effect);
    }

    /** Null when it hasn't it. */
    public net.minecraft.world.effect.MobEffectInstance getEffect(Holder<net.minecraft.world.effect.MobEffect> effect) {
        return effects().get(effect);
    }

    /** As Horizon gives one: whether anything changed. */
    public final boolean addEffect(net.minecraft.world.effect.MobEffectInstance effectInstance) {
        return addEffect(effectInstance, null);
    }

    public boolean addEffect(net.minecraft.world.effect.MobEffectInstance effectInstance, Entity entity) {
        effects();
        return HorizonEntities.did("addeffect " + horizonKey() + " " + effectInstance.getEffect().unwrapKey().orElseThrow().location() + " " + effectInstance.getDuration() + " " + effectInstance.getAmplifier() + " "
                + effectInstance.isAmbient() + " " + effectInstance.isVisible() + " " + effectInstance.showIcon());
    }

    public boolean removeEffect(Holder<net.minecraft.world.effect.MobEffect> effect) {
        effects();
        return HorizonEntities.did("removeeffect " + horizonKey() + " " + effect.unwrapKey().orElseThrow().location());
    }

    /** Its attributes whole; each by itself, getAttribute. */
    public net.minecraft.world.entity.ai.attributes.AttributeMap getAttributes() {
        return new net.minecraft.world.entity.ai.attributes.AttributeMap(this);
    }

    public float getAttackAnim(float partialTick) {
        float on = attackAnim - oAttackAnim;
        return oAttackAnim + (on < 0.0F ? on + 1.0F : on) * partialTick;
    }

    /** One that sleeps in a bed: which way that is turned; null for none, and for one of Horizon's no more is asked. */
    public net.minecraft.core.Direction getBedOrientation() {
        return null;
    }

    /** Spun by a trident thrown in the rain: players alone are. */
    public boolean isAutoSpinAttack() {
        return false;
    }

    @Override
    public boolean canFreeze() {
        if (isSpectator()) return false;
        for (ItemStack worn : getArmorSlots()) if (worn.is(net.minecraft.tags.ItemTags.FREEZE_IMMUNE_WEARABLES)) return false;
        return super.canFreeze();
    }

    public static final int SWING_DURATION = 6;
    public InteractionHand swingingArm;

    /** How far its arm is swung, a tick more: for those whose class asks (Monster's). */
    protected void updateSwingTime() {
        if (swinging && ++swingTime >= SWING_DURATION) {
            swingTime = 0;
            swinging = false;
        } else if (!swinging) swingTime = 0;
        attackAnim = (float) swingTime / SWING_DURATION;
    }

    /** Not the game's: its client is told that it was harmed. */
    final void horizonShowsHurt() {
        walkAnimation.setSpeed(1.5F);
        hurtTime = hurtDuration = 10;
    }

    @Override
    void horizonTurnedBefore() {
        yHeadRotO = getYHeadRot();
        bodyTurn = yBodyRotO = getYHeadRot();
    }

    @Override
    net.minecraft.nbt.CompoundTag horizonLook() {
        net.minecraft.nbt.CompoundTag look = super.horizonLook();
        look.putInt("uses", !isUsingItem() ? -1 : getUsedItemHand().ordinal());
        if (fared != null) {
            look.putFloat("health", fared[0]);
            look.putFloat("most", fared[1]);
            look.putFloat("absorbs", fared[2]);
        }
        return look;
    }

    @Override
    void horizonLooks(net.minecraft.nbt.CompoundTag look) {
        super.horizonLooks(look);
        if (look.contains("health")) told = new float[] {look.getFloat("health"), look.getFloat("most"), look.getFloat("absorbs")};
        // Not a server's that has not ticked yet: it isn't dying for that.
        else if (told == null) told = new float[] {1.0F, 1.0F, 0.0F};
        int uses = look.getInt("uses");
        if (uses < 0) stopUsingItem();
        else if (!isUsingItem()) startUsingItem(InteractionHand.values()[uses]);
    }

    /** Whether its arm swings: a client's players', told of each of its ticks (HorizonClient). */
    public boolean swinging;

    /** What its attributes changed is Horizon's to see. */
    public void refreshDirtyAttributes() {}

    /** Its riders' clients are Horizon's to tell. */
    public void sendEffectToPassengers(net.minecraft.world.effect.MobEffectInstance effectInstance) {}

    public abstract HumanoidArm getMainArm();

    /** How far into swimming it is, and was a tick before: a client's own player's, told of its ticks (HorizonClient). */
    private float swimAmount, swimAmountO;

    /** Not the game's: a tick of it went by: 0.09 more while it swims, less while it doesn't (observed on a server: essais' explore Tools). */
    public void horizonSwims() {
        swimAmountO = swimAmount;
        swimAmount = isVisuallySwimming() ? Math.min(1.0F, swimAmount + 0.09F) : Math.max(0.0F, swimAmount - 0.09F);
    }

    public float getSwimAmount(float partialTicks) {
        return net.minecraft.util.Mth.lerp(partialTicks, swimAmountO, swimAmount);
    }

    // ---- blows and what is left of them

    private int arrows;

    /** How many arrows stick in it: Horizon's own count, for one of its world's. */
    public final int getArrowCount() {
        if (!horizonThere()) return arrows;
        String said = HorizonAsk.ask("number " + horizonKey() + " arrows");
        return said == null ? arrows : (int) Double.parseDouble(said);
    }

    public final void setArrowCount(int count) {
        arrows = count;
        if (horizonThere()) HorizonEntities.did("setnumber " + horizonKey() + " arrows " + count);
    }

    // ---- who struck it, and what comes of its death: one of the mod's own keeps it itself, told of each harm by Horizon ("entity_harmed", "entity_dies"; after Horizon's mobs/hurt_by.rs, mobs.rs, mobs/drops.rs;
    // compared: probe/MindProbe); of Horizon's own it is asked

    private LivingEntity lastHurtByMob;
    private int lastHurtByMobTimestamp;
    protected net.minecraft.world.entity.player.Player lastHurtByPlayer;
    protected int lastHurtByPlayerTime;
    private DamageSource lastDamageSource;
    /** What the Java harms it by, while Horizon does it. */
    private DamageSource sent;
    private long lastDamageStamp;
    protected boolean dead;
    private boolean skipDropExperience;
    private final net.minecraft.world.damagesource.CombatTracker combatTracker = new net.minecraft.world.damagesource.CombatTracker(this);

    public LivingEntity getLastHurtByMob() {
        if (!horizonThere() || horizonMoved() || toldOfBlow()) return lastHurtByMob;
        HorizonFacts by = HorizonFacts.of(HorizonAsk.ask("attacker " + horizonKey()));
        return by != null && HorizonEntities.of(by) instanceof LivingEntity living ? living : null;
    }

    public int getLastHurtByMobTimestamp() {
        if (!horizonThere() || horizonMoved() || toldOfBlow()) return lastHurtByMobTimestamp;
        String when = HorizonAsk.ask("attacked " + horizonKey());
        if (when == null) throw unknown("when one was last struck");
        return Integer.parseInt(when);
    }

    public void setLastHurtByMob(LivingEntity livingEntity) {
        lastHurtByMob = livingEntity;
        lastHurtByMobTimestamp = tickCount;
        blowTold = true;
    }

    /** Of one of Horizon's own, whether the mod's Java said who struck it last: that holds as long as the game remembers a blow. */
    private boolean blowTold;

    private boolean toldOfBlow() {
        if (blowTold && (tickCount - lastHurtByMobTimestamp > 100 || lastHurtByMob != null && !lastHurtByMob.isAlive())) {
            blowTold = false;
            lastHurtByMob = null;
        }
        return blowTold;
    }

    public void setLastHurtByPlayer(net.minecraft.world.entity.player.Player player) {
        lastHurtByPlayer = player;
        lastHurtByPlayerTime = tickCount;
    }

    /** Whoever struck it last, but for one that is no one's enemy. */
    public LivingEntity getLastAttacker() {
        return getLastHurtByMob();
    }

    /** What last harmed it, for two seconds. */
    public DamageSource getLastDamageSource() {
        if (horizonThere() && !horizonMoved()) throw unknown("what last harmed one of Horizon's own");
        if (level().getGameTime() - lastDamageStamp > 40L) lastDamageSource = null;
        return lastDamageSource;
    }

    public LivingEntity getKillCredit() {
        if (!horizonThere() || horizonMoved()) return lastHurtByPlayer != null ? lastHurtByPlayer : lastHurtByMob;
        HorizonFacts by = HorizonFacts.of(HorizonAsk.ask("credit " + horizonKey()));
        return by != null && HorizonEntities.of(by) instanceof LivingEntity living ? living : null;
    }

    public net.minecraft.world.damagesource.CombatTracker getCombatTracker() {
        return combatTracker;
    }

    public void onEnterCombat() {}

    public void onLeaveCombat() {}

    /** Its health goes down by it: Horizon has done it. */
    protected void actuallyHurt(DamageSource damageSource, float damageAmount) {}

    /** Not the game's: its body was harmed in Horizon's world: what its Java keeps and does of it. */
    public final void horizonHarmed(DamageSource source, float amount) {
        horizonTakes();
        // The one the Java harmed it by, as it made it, where it is that one that comes back.
        if (sent != null && sent.typeHolder().unwrapKey().equals(source.typeHolder().unwrapKey()) && sent.getEntity() == source.getEntity()) source = sent;
        sent = null;
        noActionTime = 0;
        actuallyHurt(source, amount);
        if (amount != 0.0F) combatTracker.horizonRecord(source, amount);
        lastDamageSource = source;
        lastDamageStamp = level().getGameTime();
        hurtTime = hurtDuration = 10;
        Entity by = source.getEntity();
        if (by instanceof LivingEntity living && !source.is(net.minecraft.tags.DamageTypeTags.NO_ANGER)) setLastHurtByMob(living);
        if (by instanceof net.minecraft.world.entity.player.Player player) {
            lastHurtByPlayer = player;
            lastHurtByPlayerTime = 100;
        } else if (by instanceof TamableAnimal pet && pet.isTame()) {
            lastHurtByPlayer = pet.getOwner() instanceof net.minecraft.world.entity.player.Player owner ? owner : null;
            lastHurtByPlayerTime = 100;
        }
        if (isDeadOrDying()) makeSound(getDeathSound());
        else playHurtSound(source);
        HorizonCopies.happens(this, HorizonCopies.HURT);
    }

    /** What it remembers of blows fades. */
    private void forgets() {
        if (hurtTime > 0) hurtTime--;
        if (isDeadOrDying() && level().shouldTickDeath(this)) tickDeath();
        if (lastHurtByPlayerTime > 0) lastHurtByPlayerTime--;
        else lastHurtByPlayer = null;
        if (lastHurtMob != null && !lastHurtMob.isAlive()) lastHurtMob = null;
        if (lastHurtByMob != null && (!lastHurtByMob.isAlive() || tickCount - lastHurtByMobTimestamp > 100)) setLastHurtByMob(null);
    }

    /** Not the game's: whether it was dying when it was last looked at. */
    final boolean horizonDied() {
        return dead || deathTime > 0;
    }

    /** Its body goes from Horizon's world by itself, a second after. */
    protected void tickDeath() {
        if (++deathTime >= 20 && !horizonCopy()) horizonGone();
    }

    protected void playHurtSound(DamageSource source) {
        makeSound(getHurtSound(source));
    }

    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource damageSource) {
        return net.minecraft.sounds.SoundEvents.GENERIC_HURT;
    }

    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return net.minecraft.sounds.SoundEvents.GENERIC_DEATH;
    }

    /** It dies: what it drops besides its loot table, which Horizon rolls. */
    public void die(DamageSource damageSource) {
        spared = net.neoforged.neoforge.common.CommonHooks.onLivingDeath(this, damageSource);
        if (spared || isRemoved() || dead) return;
        dead = true;
        getCombatTracker().recheckStatus();
        if (level() instanceof net.minecraft.server.level.ServerLevel server) dropAllDeathLoot(server, damageSource);
    }

    protected void dropAllDeathLoot(net.minecraft.server.level.ServerLevel level, DamageSource damageSource) {
        boolean recently = lastHurtByPlayerTime > 0;
        if (shouldDropLoot() && level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBLOOT)) {
            dropFromLootTable(damageSource, recently);
            dropCustomDeathLoot(level, damageSource, recently);
        }
        dropEquipment();
        dropExperience(damageSource.getEntity());
    }

    protected void dropEquipment() {}

    /** Horizon rolls its table as its body dies. */
    protected void dropFromLootTable(DamageSource damageSource, boolean hitByPlayer) {}

    protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level, DamageSource damageSource, boolean recentlyHit) {}

    protected void dropExperience(Entity entity) {
        if (!(level() instanceof net.minecraft.server.level.ServerLevel server) || wasExperienceConsumed()) return;
        if (!isAlwaysExperienceDropper() && !(lastHurtByPlayerTime > 0 && shouldDropExperience() && server.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBLOOT))) return;
        ExperienceOrb.award(server, position(), net.neoforged.neoforge.event.EventHooks.getExperienceDrop(this, lastHurtByPlayer, getExperienceReward(server, entity)));
    }

    public final int getExperienceReward(net.minecraft.server.level.ServerLevel level, Entity killer) {
        return net.minecraft.world.item.enchantment.EnchantmentHelper.processMobExperience(level, killer, this, getBaseExperienceReward());
    }

    protected int getBaseExperienceReward() {
        return 0;
    }

    protected boolean isAlwaysExperienceDropper() {
        return false;
    }

    public boolean shouldDropExperience() {
        return !isBaby();
    }

    protected boolean shouldDropLoot() {
        return !isBaby();
    }

    public void skipDropExperience() {
        skipDropExperience = true;
    }

    public boolean wasExperienceConsumed() {
        return skipDropExperience;
    }

    private LivingEntity lastHurtMob;
    private int lastHurtMobTimestamp;

    /** Whom it last harmed, as the mod's Java told it, or as Horizon says of its own ("struck": who, and when). */
    public LivingEntity getLastHurtMob() {
        if (lastHurtMob != null || !horizonThere() || horizonMoved()) return lastHurtMob;
        HorizonFacts whom = HorizonFacts.of(HorizonAsk.ask("struck " + horizonKey()));
        return whom != null && HorizonEntities.of(whom) instanceof LivingEntity living ? living : null;
    }

    public int getLastHurtMobTimestamp() {
        if (lastHurtMob != null || !horizonThere() || horizonMoved()) return lastHurtMobTimestamp;
        String when = HorizonAsk.ask("struckat " + horizonKey());
        if (when == null) throw unknown("when one last struck another");
        return Integer.parseInt(when);
    }

    public void setLastHurtMob(Entity entity) {
        lastHurtMob = entity instanceof LivingEntity living ? living : null;
        lastHurtMobTimestamp = tickCount;
    }

    /** Pushed back from a blow, less what it resists: after Horizon's mobs (combat_rules.rs), NeoForge's event before. */
    public void knockback(double strength, double x, double z) {
        net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent event = net.neoforged.neoforge.common.CommonHooks.onLivingKnockBack(this, (float) strength, x, z);
        if (event.isCanceled()) return;
        strength = event.getStrength() * (1.0 - getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE));
        x = event.getRatioX();
        z = event.getRatioZ();
        if (strength <= 0.0) return;
        hasImpulse = true;
        Vec3 way = getDeltaMovement();
        while (x * x + z * z < 1.0E-5F) {
            x = (Math.random() - Math.random()) * 0.01;
            z = (Math.random() - Math.random()) * 0.01;
        }
        Vec3 pushed = new Vec3(x, 0.0, z).normalize().scale(strength);
        setDeltaMovement(way.x / 2.0 - pushed.x, onGround() ? Math.min(0.4, way.y / 2.0 + strength) : way.y, way.z / 2.0 - pushed.z);
    }

    /** What it strikes with: what it holds. */
    @Override
    public ItemStack getWeaponItem() {
        return getMainHandItem();
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void checkFallDamage(double a0, boolean a1, net.minecraft.world.level.block.state.BlockState a2, net.minecraft.core.BlockPos a3) {
        // It may just have come into water, which breaks its fall.
        if (horizonMoved() && !isInWater()) comesIntoWater();
        super.checkFallDamage(a0, a1, a2, a3);
        // On the ground, what it climbed last is forgotten (observed: BeingMoreProbe).
        if (a1) lastClimbablePos = java.util.Optional.empty();
    }

    @Override
    protected float getBlockSpeedFactor() {
        return super.getBlockSpeedFactor();
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, net.minecraft.world.damagesource.DamageSource source) {
        if (HorizonFalls.noted(this, fallDistance, multiplier)) return false;
        net.neoforged.neoforge.event.entity.living.LivingFallEvent event = net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingFallEvent(this, fallDistance, multiplier));
        if (event.isCanceled()) return false;
        boolean hurts = super.causeFallDamage(event.getDistance(), event.getDamageMultiplier(), source);
        int harm = calculateFallDamage(event.getDistance(), event.getDamageMultiplier());
        if (harm <= 0) return hurts;
        playSound(harm > 4 ? getFallSounds().big() : getFallSounds().small(), 1.0F, 1.0F);
        playBlockFallSound();
        hurt(source, harm);
        return true;
    }

    protected int calculateFallDamage(float fallDistance, float damageMultiplier) {
        if (getType().is(net.minecraft.tags.EntityTypeTags.FALL_DAMAGE_IMMUNE)) return 0;
        float over = fallDistance - (float) getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.SAFE_FALL_DISTANCE);
        return net.minecraft.util.Mth.ceil(over * damageMultiplier * getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.FALL_DAMAGE_MULTIPLIER));
    }

    /** The block it falls on, half as loud, three quarters as high. */
    protected void playBlockFallSound() {
        if (isSilent()) return;
        net.minecraft.core.BlockPos on = new net.minecraft.core.BlockPos(net.minecraft.util.Mth.floor(getX()), net.minecraft.util.Mth.floor(getY() - 0.2F), net.minecraft.util.Mth.floor(getZ()));
        net.minecraft.world.level.block.state.BlockState state = level().getBlockState(on);
        if (state.isAir()) return;
        net.minecraft.world.level.block.SoundType sound = state.getSoundType(level(), on, this);
        playSound(sound.getFallSound(), sound.getVolume() * 0.5F, sound.getPitch() * 0.75F);
    }

    public LivingEntity.Fallsounds getFallSounds() {
        return new Fallsounds(net.minecraft.sounds.SoundEvents.GENERIC_SMALL_FALL, net.minecraft.sounds.SoundEvents.GENERIC_BIG_FALL);
    }

    /** The stand-in for LivingEntity.Fallsounds: how a fall sounds, a small one and a big one. */
    public record Fallsounds(net.minecraft.sounds.SoundEvent small, net.minecraft.sounds.SoundEvent big) {}

    @Override
    protected double getDefaultGravity() {
        return getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.GRAVITY);
    }

    @Override
    public void lerpTo(double a0, double a1, double a2, float a3, float a4, int a5) {
        super.lerpTo(a0, a1, a2, a3, a4, a5);
    }

    @Override
    public net.minecraft.world.entity.SlotAccess getSlot(int a0) {
        return super.getSlot(a0);
    }

    @Override
    public boolean isCurrentlyGlowing() {
        return super.isCurrentlyGlowing();
    }

    @Override
    public float maxUpStep() {
        return (float) getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT);
    }

    /** What it shoots with that weapon: nothing, unless its class says. */
    public ItemStack getProjectile(ItemStack weaponStack) {
        return net.neoforged.neoforge.common.CommonHooks.getProjectile(this, weaponStack, ItemStack.EMPTY);
    }

    /** What it holds there broke: its clients see and hear it (entity events 47 to 52, and 65). */
    public void onEquippedItemBroken(net.minecraft.world.item.Item item, EquipmentSlot slot) {
        level().broadcastEntityEvent(this, (byte) switch (slot) {
            case MAINHAND -> 47;
            case OFFHAND -> 48;
            case HEAD -> 49;
            case CHEST -> 50;
            case FEET -> 52;
            case LEGS -> 51;
            case BODY -> 65;
        });
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void handleEntityEvent(byte a0) {
        super.handleEntityEvent(a0);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void setSprinting(boolean a0) {
        super.setSprinting(a0);
    }

    protected static final EntityDimensions SLEEPING_DIMENSIONS = EntityDimensions.fixed(0.2F, 0.2F).withEyeHeight(0.2F);

    @Override
    public final EntityDimensions getDimensions(Pose pose) {
        return pose == Pose.SLEEPING ? SLEEPING_DIMENSIONS : getDefaultDimensions(pose).scale(getScale());
    }

    /** Its type's, half of it while it is young. */
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return getType().getDimensions().scale(getAgeScale());
    }

    /** How much larger than its kind it is made: by its attribute. */
    public float getScale() {
        return sanitizeScale((float) horizonAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE, 1.0));
    }

    protected float sanitizeScale(float scale) {
        return scale;
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public boolean shouldShowName() {
        return super.shouldShowName();
    }
}
