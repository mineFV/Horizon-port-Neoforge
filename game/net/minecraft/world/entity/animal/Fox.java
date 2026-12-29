package net.minecraft.world.entity.animal;

/** The stand-in for the game's Fox: the type alone (which fox it is isn't modelled). */
public class Fox extends Animal implements net.minecraft.world.entity.VariantHolder<Fox.Type> {
    public Fox(net.minecraft.world.entity.EntityType<? extends Fox> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    public Fox(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }

    /** The stand-in for Fox.Type: observed, the two there are. */
    public enum Type implements net.minecraft.util.StringRepresentable {
        RED("red"),
        SNOW("snow");

        private final String name;

        Type(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    // ---- what the game's own says again of itself: here, as its supertype does (Horizon's own answer, for one of its world's)

    @Override
    public boolean isSleeping() {
        return super.isSleeping();
    }

    @Override
    public boolean isCrouching() {
        return super.isCrouching();
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder a0) {
        super.defineSynchedData(a0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
    }

    @Override
    public void aiStep() {
        super.aiStep();
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.addAdditionalSaveData(a0);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.readAdditionalSaveData(a0);
    }

    @Override
    public void tick() {
        super.tick();
    }

    /** Observed (essais' explore Dispense): only what it holds in its mouth. */
    @Override
    public boolean canTakeItem(net.minecraft.world.item.ItemStack stack) {
        return getEquipmentSlotForItem(stack) == net.minecraft.world.entity.EquipmentSlot.MAINHAND && super.canTakeItem(stack);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void handleEntityEvent(byte a0) {
        super.handleEntityEvent(a0);
    }

    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return horizonEats(stack);
    }

    @Override
    public Fox getBreedOffspring(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.AgeableMob otherParent) {
        throw net.minecraft.HorizonRefused.of("the young of the game's own animals");
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected boolean isImmobile() {
        return super.isImmobile();
    }

    @Override
    public net.minecraft.world.entity.SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor a0, net.minecraft.world.DifficultyInstance a1, net.minecraft.world.entity.MobSpawnType a2, net.minecraft.world.entity.SpawnGroupData a3) {
        return super.finalizeSpawn(a0, a1, a2, a3);
    }

    @Override
    protected void usePlayerItem(net.minecraft.world.entity.player.Player a0, net.minecraft.world.InteractionHand a1, net.minecraft.world.item.ItemStack a2) {
        super.usePlayerItem(a0, a1, a2);
    }

    @Override
    public void setTarget(net.minecraft.world.entity.LivingEntity a0) {
        super.setTarget(a0);
    }

    @Override
    public void playAmbientSound() {
        super.playAmbientSound();
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return net.minecraft.sounds.SoundEvents.FOX_AMBIENT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource a0) {
        return net.minecraft.sounds.SoundEvents.FOX_HURT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return net.minecraft.sounds.SoundEvents.FOX_DEATH;
    }

    @Override
    protected void dropAllDeathLoot(net.minecraft.server.level.ServerLevel a0, net.minecraft.world.damagesource.DamageSource a1) {
        super.dropAllDeathLoot(a0, a1);
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected net.minecraft.world.entity.EntityDimensions getDefaultDimensions(net.minecraft.world.entity.Pose a0) {
        return super.getDefaultDimensions(a0);
    }
}
