package net.minecraft.world.entity;

/** The stand-in for the game's Mob: one that thinks for itself, which is Horizon's. */
public abstract class Mob extends LivingEntity implements EquipmentUser, Leashable, Targeting {
    protected Mob(net.minecraft.world.entity.EntityType<? extends Mob> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
        goalSelector = new net.minecraft.world.entity.ai.goal.GoalSelector(null);
        targetSelector = new net.minecraft.world.entity.ai.goal.GoalSelector(null);
        lookControl = new net.minecraft.world.entity.ai.control.LookControl(this);
        moveControl = new net.minecraft.world.entity.ai.control.MoveControl(this);
        jumpControl = new net.minecraft.world.entity.ai.control.JumpControl(this);
        bodyRotationControl = createBodyControl();
        navigation = createNavigation(level);
        if (level != null && !level.isClientSide) registerGoals();
    }

    /** What it sets itself to do; null for one of Horizon's world's, whose goals are Horizon's. */
    public final net.minecraft.world.entity.ai.goal.GoalSelector goalSelector;
    public final net.minecraft.world.entity.ai.goal.GoalSelector targetSelector;

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    protected Mob(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
        goalSelector = null;
        targetSelector = null;
        lookControl = new net.minecraft.world.entity.ai.control.LookControl(this);
        moveControl = new net.minecraft.world.entity.ai.control.MoveControl(this);
        jumpControl = new net.minecraft.world.entity.ai.control.JumpControl(this);
        bodyRotationControl = new net.minecraft.world.entity.ai.control.BodyRotationControl(this);
    }

    private LivingEntity target;

    /** Whom it is after from now on: one of Horizon's is told; NeoForge's event before. */
    public void setTarget(LivingEntity target) {
        net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent event = net.neoforged.neoforge.common.CommonHooks.onLivingChangeTarget(this, target, net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent.LivingTargetType.MOB_TARGET);
        if (event.isCanceled()) return;
        this.target = event.getNewAboutToBeSetTarget();
        if (horizonThere()) HorizonEntities.did("settarget " + horizonKey() + " " + (this.target == null || !this.target.horizonThere() ? "-" : this.target.horizonKey()));
    }

    /** Whom it is after: Horizon's own answer; null for no one, and for one that isn't in the world. */
    @Override
    public LivingEntity getTarget() {
        if (!horizonThere() || horizonMoved()) return target;
        HorizonFacts after = HorizonFacts.of(net.minecraft.world.level.HorizonAsk.ask("target " + horizonKey()));
        return after != null && HorizonEntities.of(after) instanceof LivingEntity living ? living : null;
    }

    // ---- what the game's own says again of itself: here, as its supertype does (Horizon's own answer, for one of its world's)

    @Override
    public net.minecraft.world.entity.LivingEntity getControllingPassenger() {
        return super.getControllingPassenger();
    }

    @Override
    public Iterable<net.minecraft.world.item.ItemStack> getHandSlots() {
        return super.getHandSlots();
    }

    @Override
    public Iterable<net.minecraft.world.item.ItemStack> getArmorSlots() {
        return super.getArmorSlots();
    }

    @Override
    public net.minecraft.world.item.ItemStack getItemBySlot(net.minecraft.world.entity.EquipmentSlot slot) {
        return super.getItemBySlot(slot);
    }

    @Override
    public void setItemSlot(net.minecraft.world.entity.EquipmentSlot slot, net.minecraft.world.item.ItemStack stack) {
        super.setItemSlot(slot, stack);
    }

    /** Whether it picks up what it finds (Horizon's own flag of it). */
    public boolean canPickUpLoot() {
        return "true".equals(net.minecraft.world.level.HorizonAsk.ask("loots " + horizonKey()));
    }

    @Override
    public boolean canTakeItem(net.minecraft.world.item.ItemStack stack) {
        return canPickUpLoot() && super.canTakeItem(stack);
    }

    /** It stays in the world, however far players are. */
    public void setPersistenceRequired() {
        persistenceRequired = true;
        if (horizonThere()) HorizonEntities.did("persists " + horizonKey());
    }

    // ---- where it wears things: observed on each of the game's kinds (essais' explore Bodies)
    @Override
    public boolean canUseSlot(net.minecraft.world.entity.EquipmentSlot slot) {
        return super.canUseSlot(slot);
    }

    // ---- one of the mod's: what it means to do is its Java's, its body Horizon's (observed: probe/OwnEntityProbe, essais' explore Goals)

    protected net.minecraft.world.entity.ai.control.LookControl lookControl;
    protected net.minecraft.world.entity.ai.control.MoveControl moveControl;
    private final net.minecraft.world.entity.ai.control.BodyRotationControl bodyRotationControl;
    private final net.minecraft.world.entity.ai.sensing.Sensing sensing = new net.minecraft.world.entity.ai.sensing.Sensing(this);
    private boolean noAi;
    private boolean aggressive;
    private net.minecraft.core.BlockPos restrictCenter = net.minecraft.core.BlockPos.ZERO;
    private float restrictRadius = -1.0F;

    protected net.minecraft.world.entity.ai.control.BodyRotationControl createBodyControl() {
        return new net.minecraft.world.entity.ai.control.BodyRotationControl(this);
    }

    public net.minecraft.world.entity.ai.control.MoveControl getMoveControl() {
        return getControlledVehicle() instanceof Mob ridden ? ridden.getMoveControl() : moveControl;
    }

    public net.minecraft.world.entity.ai.sensing.Sensing getSensing() {
        return sensing;
    }

    /** Not the game's: whether it is one of Horizon's own, which does itself what it is told to. */
    public final boolean horizonTheirs() {
        return horizonThere() && !horizonMoved();
    }

    /** Not the game's: how far it looks for its way as it is made: its type's own. */
    @SuppressWarnings("unchecked")
    public final double horizonFollowRange() {
        net.minecraft.world.entity.ai.attributes.AttributeSupplier with = net.minecraft.world.entity.ai.attributes.DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) getType());
        return with == null || !with.hasAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE) ? 16.0 : with.getBaseValue(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE);
    }

    /** Whom it may attack: not a ghast. */
    @Override
    public boolean canAttackType(EntityType<?> type) {
        return type != EntityType.GHAST;
    }

    public void setZza(float amount) {
        zza = amount;
    }

    public void setYya(float amount) {
        yya = amount;
    }

    public void setXxa(float amount) {
        xxa = amount;
    }

    @Override
    public void setSpeed(float speed) {
        super.setSpeed(speed);
        setZza(speed);
    }

    public void stopInPlace() {
        getNavigation().stop();
        setXxa(0.0F);
        setYya(0.0F);
        setSpeed(0.0F);
    }

    public boolean isNoAi() {
        return noAi;
    }

    public void setNoAi(boolean noAi) {
        this.noAi = noAi;
        if (horizonTheirs()) horizonWants("noai", Boolean.toString(noAi));
    }

    public boolean isAggressive() {
        return aggressive;
    }

    @Override
    net.minecraft.nbt.CompoundTag horizonLook() {
        net.minecraft.nbt.CompoundTag look = super.horizonLook();
        look.putBoolean("aggressive", aggressive);
        look.putBoolean("left", leftHanded);
        look.putBoolean("still", noAi);
        return look;
    }

    @Override
    void horizonLooks(net.minecraft.nbt.CompoundTag look) {
        super.horizonLooks(look);
        aggressive = look.getBoolean("aggressive");
        leftHanded = look.getBoolean("left");
        noAi = look.getBoolean("still");
    }

    public void setAggressive(boolean aggressive) {
        this.aggressive = aggressive;
        horizonWants("aggressive", Boolean.toString(aggressive));
    }

    @Override
    public boolean isEffectiveAi() {
        return super.isEffectiveAi() && !isNoAi();
    }

    public boolean isWithinRestriction() {
        return isWithinRestriction(blockPosition());
    }

    public boolean isWithinRestriction(net.minecraft.core.BlockPos pos) {
        return restrictRadius == -1.0F || restrictCenter.distSqr(pos) < restrictRadius * restrictRadius;
    }

    public void restrictTo(net.minecraft.core.BlockPos pos, int distance) {
        restrictCenter = pos;
        restrictRadius = distance;
        if (horizonTheirs()) horizonWants("restrict", pos.getX() + " " + pos.getY() + " " + pos.getZ() + " " + distance);
    }

    public net.minecraft.core.BlockPos getRestrictCenter() {
        return restrictCenter;
    }

    public float getRestrictRadius() {
        return restrictRadius;
    }

    public void clearRestriction() {
        restrictRadius = -1.0F;
        if (horizonTheirs()) horizonWants("unrestrict", "");
    }

    public boolean hasRestriction() {
        return restrictRadius != -1.0F;
    }

    /** What it reaches with its blows: its box a little wider; what it rides counts with it. */
    protected net.minecraft.world.phys.AABB getAttackBoundingBox() {
        net.minecraft.world.phys.AABB box = getBoundingBox();
        Entity ridden = getVehicle();
        if (ridden != null) {
            net.minecraft.world.phys.AABB with = ridden.getBoundingBox();
            box = new net.minecraft.world.phys.AABB(Math.min(box.minX, with.minX), box.minY, Math.min(box.minZ, with.minZ), Math.max(box.maxX, with.maxX), box.maxY, Math.max(box.maxZ, with.maxZ));
        }
        return box.inflate(REACH, 0.0, REACH);
    }

    private static final double REACH = Math.sqrt(2.04F) - 0.6F;

    public boolean isWithinMeleeAttackRange(LivingEntity entity) {
        return getAttackBoundingBox().intersects(entity.getHitbox());
    }

    /** It strikes: by its attribute, what it holds and its enchantments, as Horizon's own strike ("strike"). */
    @Override
    public boolean doHurtTarget(Entity entity) {
        float harm = (float) getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        net.minecraft.world.damagesource.DamageSource source = damageSources().mobAttack(this);
        if (level() instanceof net.minecraft.server.level.ServerLevel server) harm = net.minecraft.world.item.enchantment.EnchantmentHelper.modifyDamage(server, getWeaponItem(), entity, source, harm);
        boolean hurt = entity.hurt(source, harm);
        if (!hurt) return false;
        float pushed = getKnockback(entity, source);
        if (pushed > 0.0F && entity instanceof LivingEntity living) {
            float turned = getYRot() * (float) (Math.PI / 180.0);
            living.knockback(pushed * 0.5F, net.minecraft.util.Mth.sin(turned), -net.minecraft.util.Mth.cos(turned));
            setDeltaMovement(getDeltaMovement().multiply(0.6, 1.0, 0.6));
        }
        if (level() instanceof net.minecraft.server.level.ServerLevel server) net.minecraft.world.item.enchantment.EnchantmentHelper.doPostAttackEffects(server, entity, source);
        setLastHurtMob(entity);
        playAttackSound();
        return true;
    }

    protected void playAttackSound() {}

    /** It turns to look at it, so far at most. */
    public void lookAt(Entity entity, float maxYRotIncrease, float maxXRotIncrease) {
        double x = entity.getX() - getX(), z = entity.getZ() - getZ();
        double y = entity instanceof LivingEntity living ? living.getEyeY() - getEyeY() : (entity.getBoundingBox().minY + entity.getBoundingBox().maxY) / 2.0 - getEyeY();
        double flat = Math.sqrt(x * x + z * z);
        float yaw = (float) (net.minecraft.util.Mth.atan2(z, x) * 180.0F / (float) Math.PI) - 90.0F, pitch = (float) -(net.minecraft.util.Mth.atan2(y, flat) * 180.0F / (float) Math.PI);
        setXRot(turnedTo(getXRot(), pitch, maxXRotIncrease));
        setYRot(turnedTo(getYRot(), yaw, maxYRotIncrease));
    }

    private static float turnedTo(float angle, float targetAngle, float maxIncrease) {
        return angle + net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.wrapDegrees(targetAngle - angle), -maxIncrease, maxIncrease);
    }

    @Override
    protected float tickHeadTurn(float yRot, float animStep) {
        bodyRotationControl.clientTick();
        return animStep;
    }

    @Override
    protected void jumpInLiquid(net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid> fluidTag) {
        if (getNavigation().canFloat()) super.jumpInLiquid(fluidTag);
        else setDeltaMovement(getDeltaMovement().add(0.0, 0.3, 0.0));
    }

    /** What it falls by itself: by how hurt it is, when it is after someone. */
    @Override
    public int getMaxFallDistance() {
        if (getTarget() == null) return getComfortableFallDistance(0.0F);
        int more = (int) (getHealth() - getMaxHealth() * 0.33F);
        more -= (3 - level().getDifficulty().getId()) * 4;
        return getComfortableFallDistance(Math.max(more, 0));
    }

    public void onPathfindingStart() {}

    public void onPathfindingDone() {}

    protected boolean shouldPassengersInheritMalus() {
        return false;
    }

    public boolean isPersistenceRequired() {
        return persistenceRequired;
    }

    private boolean persistenceRequired;

    public boolean requiresCustomPersistence() {
        return isPassenger();
    }

    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    /** It goes: at once where no player is near it, now and then where none is quite near; those that stay, and those of a peaceful world (after Horizon's mobs/ai.rs, check_despawn). */
    @Override
    public void checkDespawn() {
        if (level().getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL && shouldDespawnInPeaceful()) {
            discard();
            return;
        }
        if (isPersistenceRequired() || requiresCustomPersistence()) {
            noActionTime = 0;
            return;
        }
        Entity near = level().getNearestPlayer(this, -1.0);
        if (near == null) return;
        double far = near.distanceToSqr(this);
        int gone = getType().getCategory().getDespawnDistance(), stays = getType().getCategory().getNoDespawnDistance();
        if (far > gone * gone && removeWhenFarAway(far)) discard();
        if (noActionTime > 600 && random.nextInt(800) == 0 && far > stays * stays && removeWhenFarAway(far)) discard();
        else if (far < stays * stays) noActionTime = 0;
    }

    public int getAmbientSoundInterval() {
        return 80;
    }

    public int ambientSoundTime;
    protected int xpReward;

    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return null;
    }

    public void playAmbientSound() {
        makeSound(getAmbientSound());
    }

    /** What it is made of as it comes into the world: a little farther to follow, now and then left-handed. */
    public SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, MobSpawnType spawnType, SpawnGroupData spawnGroupData) {
        net.minecraft.util.RandomSource chance = level.getRandom();
        net.minecraft.world.entity.ai.attributes.AttributeInstance range = getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE);
        if (range != null && !range.hasModifier(RANDOM_SPAWN_BONUS_ID)) {
            range.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(RANDOM_SPAWN_BONUS_ID, chance.triangle(0.0, 0.11485000000000001), net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        setLeftHanded(chance.nextFloat() < 0.05F);
        this.spawnType = spawnType;
        return spawnGroupData;
    }

    protected static final net.minecraft.resources.ResourceLocation RANDOM_SPAWN_BONUS_ID = net.minecraft.resources.ResourceLocation.withDefaultNamespace("random_spawn_bonus");
    private MobSpawnType spawnType;

    /** NeoForge's: why it came; null for one that was loaded, or that came otherwise. */
    public final MobSpawnType getSpawnType() {
        return spawnType;
    }

    private boolean leftHanded;

    public void setLeftHanded(boolean leftHanded) {
        this.leftHanded = leftHanded;
        horizonWants("lefthand", Boolean.toString(leftHanded));
    }

    public void removeAllGoals(java.util.function.Predicate<net.minecraft.world.entity.ai.goal.Goal> filter) {
        if (goalSelector != null) goalSelector.removeAllGoals(filter);
    }

    /** It ate a block (EatBlockGoal). */
    public void ate() {
        gameEvent(net.minecraft.world.level.gameevent.GameEvent.EAT);
    }

    /** Its lead goes, falling as an item or not. */
    public void dropLeash(boolean broadcastPacket, boolean dropLeash) {
        if (horizonThere()) net.minecraft.world.level.HorizonAsk.ask("unleash " + horizonKey() + " " + dropLeash);
    }

    /** Whether one holds it by a lead: Horizon's ("leashed"). */
    public boolean isLeashed() {
        return horizonThere() && "true".equals(net.minecraft.world.level.HorizonAsk.ask("leashed " + horizonKey()));
    }

    public void removeFreeWill() {
        removeAllGoals(goal -> true);
    }

    public void setBaby(boolean baby) {}

    public boolean canBeLeashed() {
        return !(this instanceof net.minecraft.world.entity.monster.Enemy);
    }

    public int getMaxSpawnClusterSize() {
        return 4;
    }

    public boolean isMaxGroupSizeReached(int size) {
        return false;
    }

    public static boolean checkMobSpawnRules(EntityType<? extends Mob> type, net.minecraft.world.level.LevelAccessor level, MobSpawnType spawnType, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {
        net.minecraft.core.BlockPos under = pos.below();
        return spawnType == MobSpawnType.SPAWNER || level.getBlockState(under).isValidSpawn(level, under, type);
    }

    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level, MobSpawnType reason) {
        return true;
    }

    public boolean checkSpawnObstruction(net.minecraft.world.level.LevelReader level) {
        return !level.containsAnyLiquid(getBoundingBox()) && level.isUnobstructed(this);
    }
    protected net.minecraft.world.entity.ai.control.JumpControl jumpControl;
    protected net.minecraft.world.entity.ai.navigation.PathNavigation navigation;
    private final java.util.Map<net.minecraft.world.level.pathfinder.PathType, Float> pathfindingMalus = new java.util.EnumMap<>(net.minecraft.world.level.pathfinder.PathType.class);

    /** What it sets itself to do: called as it is made, before its class's own fields are. */
    protected void registerGoals() {}

    public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createMobAttributes() {
        return LivingEntity.createLivingAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE, 16.0);
    }

    protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(net.minecraft.world.level.Level level) {
        return new net.minecraft.world.entity.ai.navigation.GroundPathNavigation(this, level);
    }

    public net.minecraft.world.entity.ai.navigation.PathNavigation getNavigation() {
        if (getControlledVehicle() instanceof Mob ridden) return ridden.getNavigation();
        if (navigation == null) navigation = new net.minecraft.world.entity.ai.navigation.HorizonNavigation(this, level());
        return navigation;
    }

    public net.minecraft.world.entity.ai.control.LookControl getLookControl() {
        return lookControl;
    }

    public net.minecraft.world.entity.ai.control.JumpControl getJumpControl() {
        return jumpControl;
    }

    public float getPathfindingMalus(net.minecraft.world.level.pathfinder.PathType pathType) {
        Float own = pathfindingMalus.get(pathType);
        return own == null ? pathType.getMalus() : own;
    }

    public void setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType pathType, float malus) {
        pathfindingMalus.put(pathType, malus);
        if (horizonTheirs()) horizonWants("navmalus", pathType + " " + malus);
    }

    /** Not the game's: its body in Horizon's world is told; nothing before it has one: horizonBorn says again what lasts. */
    public void horizonWants(String what, String words) {
        horizonAsked(what, words);
    }

    /** Not the game's: Horizon's answer about its body ("" before it has one). */
    public String horizonAsked(String what, String words) {
        if (!horizonThere()) return "";
        String answer = net.minecraft.world.level.HorizonAsk.ask(what + " " + horizonKey() + (words.isEmpty() ? "" : " " + words));
        if (answer == null) throw new IllegalStateException("no world answers: " + what);
        return answer;
    }

    /** Not the game's: whether it swims up: in lava, or in water deeper than it jumps from. */
    public boolean horizonFloats() {
        return isInWater() && getFluidHeight(net.minecraft.tags.FluidTags.WATER) > getFluidJumpThreshold() || isInLava();
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {
        super.addAdditionalSaveData(compound);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {
        super.readAdditionalSaveData(compound);
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void baseTick() {
        super.baseTick();
        if (!horizonMoved()) return;
        if (isAlive() && random.nextInt(1000) < ambientSoundTime++) {
            ambientSoundTime = -getAmbientSoundInterval();
            playAmbientSound();
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
    }

    /** Observed: its goals think anew every second tick, by its number; those that ask for it are ticked between. */
    @Override
    protected final void serverAiStep() {
        super.serverAiStep();
        if (goalSelector == null) return;
        noActionTime++;
        sensing.tick();
        if ((tickCount + getId()) % 2 != 0 && tickCount > 1) {
            targetSelector.tickRunningGoals(false);
            goalSelector.tickRunningGoals(false);
        } else {
            targetSelector.tick();
            goalSelector.tick();
        }
        navigation.tick();
        customServerAiStep();
        moveControl.tick();
        lookControl.tick();
        jumpControl.tick();
    }

    protected void customServerAiStep() {}

    public int getMaxHeadXRot() {
        return 40;
    }

    public int getMaxHeadYRot() {
        return 75;
    }

    public int getHeadRotSpeed() {
        return 10;
    }

    /** Whether it goes when no one is near: Horizon's own do as their kind does; one of the mod's as its class says. */
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return true;
    }

    /** Whether it holds things in its left hand: Horizon's own say (its MobRef::left_handed). */
    public boolean isLeftHanded() {
        return horizonMoved() || !horizonThere() ? leftHanded : "true".equals(net.minecraft.world.level.HorizonAsk.ask("lefthanded " + horizonKey()));
    }

    @Override
    public HumanoidArm getMainArm() {
        return isLeftHanded() ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
    }

    /** What its kind does of it (mobInteract); a lead, a name tag and a spawn egg used on it are Horizon's. */
    @Override
    public final net.minecraft.world.InteractionResult interact(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        return isAlive() ? mobInteract(player, hand) : net.minecraft.world.InteractionResult.PASS;
    }

    protected net.minecraft.world.InteractionResult mobInteract(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        return net.minecraft.world.InteractionResult.PASS;
    }

    /** The egg that makes one like it, in the game. */
    @Override
    public net.minecraft.world.item.ItemStack getPickResult() {
        throw new UnsupportedOperationException("the egg one picks of a mob isn't modelled (horizon-port-neoforge)");
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void handleEntityEvent(byte a0) {
        super.handleEntityEvent(a0);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void playHurtSound(net.minecraft.world.damagesource.DamageSource a0) {
        ambientSoundTime = -getAmbientSoundInterval();
        super.playHurtSound(a0);
    }

    @Override
    protected int getBaseExperienceReward() {
        if (xpReward <= 0) return xpReward;
        int all = xpReward;
        // What it wears and holds is worth some more: each by the chance of a thing one wears (Horizon's mobs/drops.rs, `base_experience`).
        for (EquipmentSlot slot : EquipmentSlot.values()) if (!getItemBySlot(slot).isEmpty()) all += 1 + random.nextInt(3);
        return all;
    }

    @Override
    protected void dropFromLootTable(net.minecraft.world.damagesource.DamageSource a0, boolean a1) {
        super.dropFromLootTable(a0, a1);
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel a0, net.minecraft.world.damagesource.DamageSource a1, boolean a2) {
        super.dropCustomDeathLoot(a0, a1, a2);
    }
}
