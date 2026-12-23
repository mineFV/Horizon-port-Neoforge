package net.neoforged.neoforge.items.wrapper;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/** The stand-in for NeoForge's EntityEquipmentInvWrapper: what a living entity holds, or wears, by its slots (observed, EntityProbe). */
public abstract class EntityEquipmentInvWrapper implements IItemHandlerModifiable {
    protected final LivingEntity entity;
    protected final List<EquipmentSlot> slots;

    public EntityEquipmentInvWrapper(LivingEntity entity, EquipmentSlot.Type slotType) {
        this.entity = entity;
        List<EquipmentSlot> slots = new ArrayList<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) if (slot.getType() == slotType) slots.add(slot);
        this.slots = List.copyOf(slots);
    }

    @Override
    public int getSlots() {
        return slots.size();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return entity.getItemBySlot(validateSlotIndex(slot));
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        EquipmentSlot where = validateSlotIndex(slot);
        ItemStack there = entity.getItemBySlot(where);
        int limit = getStackLimit(slot, stack);
        if (!there.isEmpty()) {
            if (!ItemStack.isSameItemSameComponents(stack, there)) return stack;
            limit -= there.getCount();
        }
        if (limit <= 0) return stack;
        boolean over = stack.getCount() > limit;
        if (!simulate) {
            if (there.isEmpty()) entity.setItemSlot(where, over ? stack.copyWithCount(limit) : stack);
            else there.grow(over ? limit : stack.getCount());
        }
        return over ? stack.copyWithCount(stack.getCount() - limit) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount == 0) return ItemStack.EMPTY;
        EquipmentSlot where = validateSlotIndex(slot);
        ItemStack there = entity.getItemBySlot(where);
        if (there.isEmpty()) return ItemStack.EMPTY;
        int took = Math.min(amount, there.getMaxStackSize());
        if (there.getCount() <= took) {
            if (!simulate) entity.setItemSlot(where, ItemStack.EMPTY);
            return there;
        }
        if (!simulate) entity.setItemSlot(where, there.copyWithCount(there.getCount() - took));
        return there.copyWithCount(took);
    }

    @Override
    public int getSlotLimit(int slot) {
        return validateSlotIndex(slot).isArmor() ? 1 : 99;
    }

    protected int getStackLimit(int slot, ItemStack stack) {
        return Math.min(getSlotLimit(slot), stack.getMaxStackSize());
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        EquipmentSlot where = validateSlotIndex(slot);
        if (!ItemStack.matches(entity.getItemBySlot(where), stack)) entity.setItemSlot(where, stack);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return true;
    }

    protected EquipmentSlot validateSlotIndex(int slot) {
        if (slot < 0 || slot >= slots.size()) throw new IllegalArgumentException("Slot " + slot + " not in valid range - [0," + slots.size() + ")");
        return slots.get(slot);
    }
}
