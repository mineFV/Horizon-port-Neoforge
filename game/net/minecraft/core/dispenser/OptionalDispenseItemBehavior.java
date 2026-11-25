package net.minecraft.core.dispenser;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class OptionalDispenseItemBehavior extends net.minecraft.core.dispenser.DefaultDispenseItemBehavior {
    public OptionalDispenseItemBehavior() {
        super();
        throw net.minecraft.HorizonRefused.of("net.minecraft.core.dispenser.OptionalDispenseItemBehavior.<init>");
    }
    public void setSuccess(boolean p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.core.dispenser.OptionalDispenseItemBehavior.setSuccess");
    }
}
