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
}
