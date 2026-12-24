package net.minecraft.world.entity.animal.goat;

/** The stand-in for the game's Goat: the type alone. */
public class Goat extends net.minecraft.world.entity.animal.Animal {
    public Goat(net.minecraft.world.entity.EntityType<? extends Goat> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    public Goat(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }

    @Override
    public void setYHeadRot(float yHeadRot) {
        super.setYHeadRot(yHeadRot);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
    }

    @Override
    public int getMaxHeadYRot() {
        return 15;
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
    public void aiStep() {
        super.aiStep();
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder a0) {
        super.defineSynchedData(a0);
    }

    /** The game's own animals walk in Horizon's world. */
    @Override
    protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        throw net.minecraft.HorizonRefused.of("the steps of the game's own animals");
    }

    /** What Horizon's own does as it is clicked is its game's. */
    @Override
    public net.minecraft.world.InteractionResult mobInteract(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.animal.goat.Goat.mobInteract");
    }
}
