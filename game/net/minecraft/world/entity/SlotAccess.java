package net.minecraft.world.entity;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's SlotAccess: a place that holds a stack, read and written (observed: probe/ArrowProbe). */
public interface SlotAccess {
    SlotAccess NULL = new HorizonSlotAccess(() -> ItemStack.EMPTY, null, null);

    static SlotAccess of(Supplier<ItemStack> getter, Consumer<ItemStack> setter) {
        return new HorizonSlotAccess(getter, setter, null);
    }

    static SlotAccess forContainer(Container inventory, int slot, Predicate<ItemStack> stackFilter) {
        return new HorizonSlotAccess(() -> inventory.getItem(slot), stack -> inventory.setItem(slot, stack), stackFilter);
    }

    static SlotAccess forContainer(Container inventory, int slot) {
        return forContainer(inventory, slot, null);
    }

    static SlotAccess forEquipmentSlot(LivingEntity entity, EquipmentSlot slot, Predicate<ItemStack> stackFilter) {
        return new HorizonSlotAccess(() -> entity.getItemBySlot(slot), stack -> entity.setItemSlot(slot, stack), stackFilter);
    }

    static SlotAccess forEquipmentSlot(LivingEntity entity, EquipmentSlot slot) {
        return forEquipmentSlot(entity, slot, null);
    }

    ItemStack get();

    boolean set(ItemStack carried);
}
