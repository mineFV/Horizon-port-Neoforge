package net.minecraft.core.dispenser;

/** The stand-in for the game's OptionalDispenseItemBehavior: one that may fail, which sounds otherwise (Horizon's dispenser, 1001). */
public abstract class OptionalDispenseItemBehavior extends DefaultDispenseItemBehavior {
    private boolean success = true;

    public OptionalDispenseItemBehavior() {}

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    @Override
    protected void playSound(BlockSource source) {
        source.level().levelEvent(success ? 1000 : 1001, source.pos(), 0);
    }
}
