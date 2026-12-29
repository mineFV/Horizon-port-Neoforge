package net.minecraft.world.entity;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.world.item.ItemStack;

/** Not the game's: each of SlotAccess's own: how it is read, how it is written (null: it isn't), what it takes (null: anything). */
record HorizonSlotAccess(Supplier<ItemStack> getter, Consumer<ItemStack> setter, Predicate<ItemStack> takes) implements SlotAccess {
    @Override
    public ItemStack get() {
        return getter.get();
    }

    @Override
    public boolean set(ItemStack carried) {
        if (setter == null || takes != null && !takes.test(carried)) return false;
        setter.accept(carried);
        return true;
    }
}
