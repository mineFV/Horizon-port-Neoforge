package net.minecraft.world.entity.animal;

/** The stand-in for the game's Cow: the type alone. */
public class Cow extends Animal {
    public Cow(net.minecraft.world.entity.EntityType<? extends Cow> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    public Cow(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void registerGoals() {
        super.registerGoals();
    }

    /** The game's own animals walk in Horizon's world. */
    @Override
    protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        throw net.minecraft.HorizonRefused.of("the steps of the game's own animals");
    }

    /** What Horizon's own does as it is clicked is its game's. */
    @Override
    public net.minecraft.world.InteractionResult mobInteract(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.animal.Cow.mobInteract");
    }

    @Override
    public boolean isFood(net.minecraft.world.item.ItemStack stack) {
        return horizonEats(stack);
    }

    @Override
    public Cow getBreedOffspring(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.AgeableMob otherParent) {
        throw net.minecraft.HorizonRefused.of("the young of the game's own animals");
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return net.minecraft.sounds.SoundEvents.COW_AMBIENT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource a0) {
        return net.minecraft.sounds.SoundEvents.COW_HURT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return net.minecraft.sounds.SoundEvents.COW_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected net.minecraft.world.entity.EntityDimensions getDefaultDimensions(net.minecraft.world.entity.Pose a0) {
        return super.getDefaultDimensions(a0);
    }
}
