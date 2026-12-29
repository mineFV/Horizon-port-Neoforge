package net.minecraft.client;

/** The stand-in for the game's OptionInstance: one of the player's options, its value Horizon's. */
public final class OptionInstance<T> {
    @FunctionalInterface
    public interface TooltipSupplier<T> {
        net.minecraft.client.gui.components.Tooltip apply(T value);
    }

    private final T value;

    OptionInstance(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.OptionInstance.toString");
    }
}
