package net.minecraft.client.gui.components;

import java.util.List;
import java.util.function.BooleanSupplier;

/** What a CycleButton chooses among: one list, or another while something says so. */
record HorizonChoices<T>(BooleanSupplier otherwise, List<T> plain, List<T> other) implements CycleButton.ValueListSupplier<T> {
    @Override
    public List<T> getSelectedList() {
        return otherwise.getAsBoolean() ? other : plain;
    }

    @Override
    public List<T> getDefaultList() {
        return plain;
    }
}
