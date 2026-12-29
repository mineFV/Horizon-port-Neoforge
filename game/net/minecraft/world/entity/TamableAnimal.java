package net.minecraft.world.entity;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

/** The stand-in for the game's TamableAnimal: one that may be someone's, sit, and come to them, after Horizon's mobs/tame.rs (MIT; compared: probe/MindProbe). */
public abstract class TamableAnimal extends Animal implements OwnableEntity {
    public static final int TELEPORT_WHEN_DISTANCE_IS_SQ = 144;
    protected static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(TamableAnimal.class, EntityDataSerializers.BYTE);
    protected static final EntityDataAccessor<Optional<UUID>> DATA_OWNERUUID_ID = SynchedEntityData.defineId(TamableAnimal.class, EntityDataSerializers.OPTIONAL_UUID);
    private boolean orderedToSit;

    protected TamableAnimal(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    protected TamableAnimal(HorizonFacts facts) {
        super(facts);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FLAGS_ID, (byte) 0);
        builder.define(DATA_OWNERUUID_ID, Optional.empty());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        if (getOwnerUUID() != null) compound.putUUID("Owner", getOwnerUUID());
        compound.putBoolean("Sitting", orderedToSit);
    }

    /** An owner saved by their name alone (from before Minecraft 1.7.6) isn't looked for. */
    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.hasUUID("Owner")) {
            setOwnerUUID(compound.getUUID("Owner"));
            setTame(true, false);
        }
        orderedToSit = compound.getBoolean("Sitting");
        setInSittingPose(orderedToSit);
    }

    @Override
    public boolean canBeLeashed() {
        return true;
    }

    protected void spawnTamingParticles(boolean tamed) {
        SimpleParticleType kind = tamed ? ParticleTypes.HEART : ParticleTypes.SMOKE;
        for (int i = 0; i < 7; i++) {
            double x = random.nextGaussian() * 0.02, y = random.nextGaussian() * 0.02, z = random.nextGaussian() * 0.02;
            level().addParticle(kind, getRandomX(1.0), getRandomY() + 0.5, getRandomZ(1.0), x, y, z);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 7) spawnTamingParticles(true);
        else if (id == 6) spawnTamingParticles(false);
        else super.handleEntityEvent(id);
    }

    private boolean marked(int bit) {
        return (entityData.get(DATA_FLAGS_ID) & bit) != 0;
    }

    private void mark(int bit, boolean on) {
        byte marks = entityData.get(DATA_FLAGS_ID);
        entityData.set(DATA_FLAGS_ID, (byte) (on ? marks | bit : marks & ~bit));
    }

    public boolean isTame() {
        return marked(4);
    }

    public void setTame(boolean tame, boolean applyTamingSideEffects) {
        mark(4, tame);
        if (applyTamingSideEffects) applyTamingSideEffects();
    }

    protected void applyTamingSideEffects() {}

    public boolean isInSittingPose() {
        return marked(1);
    }

    public void setInSittingPose(boolean sitting) {
        mark(1, sitting);
    }

    @Override
    public UUID getOwnerUUID() {
        return entityData.get(DATA_OWNERUUID_ID).orElse(null);
    }

    public void setOwnerUUID(UUID uuid) {
        entityData.set(DATA_OWNERUUID_ID, Optional.ofNullable(uuid));
    }

    public void tame(Player player) {
        setTame(true, true);
        setOwnerUUID(player.getUUID());
        if (player instanceof ServerPlayer server) CriteriaTriggers.TAME_ANIMAL.trigger(server, this);
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return !isOwnedBy(target) && super.canAttack(target);
    }

    public boolean isOwnedBy(LivingEntity entity) {
        return entity == getOwner();
    }

    public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
        return true;
    }

    /** A pet's friends are its owner's. */
    @Override
    public boolean isAlliedTo(Entity entity) {
        if (isTame()) {
            LivingEntity owner = getOwner();
            if (entity == owner) return true;
            if (owner != null) return owner.isAlliedTo(entity);
        }
        return super.isAlliedTo(entity);
    }

    /** Its owner is told, where the world says so. */
    @Override
    public void die(DamageSource cause) {
        net.minecraft.network.chat.Component said = getCombatTracker().getDeathMessage();
        super.die(cause);
        if (dead && !level().isClientSide && level().getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES) && getOwner() instanceof ServerPlayer owner) owner.sendSystemMessage(said);
    }

    public boolean isOrderedToSit() {
        return orderedToSit;
    }

    public void setOrderedToSit(boolean orderedToSit) {
        this.orderedToSit = orderedToSit;
    }

    public void tryToTeleportToOwner() {
        LivingEntity owner = getOwner();
        if (owner == null) return;
        BlockPos at = owner.blockPosition();
        for (int i = 0; i < 10; i++) {
            int x = random.nextIntBetweenInclusive(-3, 3), z = random.nextIntBetweenInclusive(-3, 3);
            if (Math.abs(x) < 2 && Math.abs(z) < 2) continue;
            int y = random.nextIntBetweenInclusive(-1, 1);
            if (comesTo(at.offset(x, y, z))) return;
        }
    }

    public boolean shouldTryTeleportToOwner() {
        LivingEntity owner = getOwner();
        return owner != null && distanceToSqr(getOwner()) >= TELEPORT_WHEN_DISTANCE_IS_SQ;
    }

    private boolean comesTo(BlockPos pos) {
        if (WalkNodeEvaluator.getPathTypeStatic(this, pos) != PathType.WALKABLE) return false;
        BlockState under = level().getBlockState(pos.below());
        if (!canFlyToOwner() && under.getBlock() instanceof LeavesBlock) return false;
        BlockPos way = pos.subtract(blockPosition());
        if (!level().noCollision(this, getBoundingBox().move(way))) return false;
        moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, getYRot(), getXRot());
        navigation.stop();
        return true;
    }

    public final boolean unableToMoveToOwner() {
        return isOrderedToSit() || isPassenger() || getOwner() != null && getOwner().isSpectator();
    }

    protected boolean canFlyToOwner() {
        return false;
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public net.minecraft.world.scores.PlayerTeam getTeam() {
        return super.getTeam();
    }
}
