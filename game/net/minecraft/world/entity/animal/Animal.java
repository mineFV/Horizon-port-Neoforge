package net.minecraft.world.entity.animal;

/** The stand-in for the game's Animal: the type alone. */
public abstract class Animal extends net.minecraft.world.entity.AgeableMob {
    protected Animal(net.minecraft.world.entity.EntityType<? extends Animal> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    protected Animal(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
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
    public boolean removeWhenFarAway(double a0) {
        return false;
    }

    /** What Horizon's own does as it is clicked is its game's. */
    @Override
    public net.minecraft.world.InteractionResult mobInteract(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.animal.Animal.mobInteract");
    }
}
