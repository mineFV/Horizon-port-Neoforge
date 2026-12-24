package net.minecraft.world.inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's ItemCombinerMenuSlotDefinition: where a menu that makes one thing of several has its slots, and what each takes (observed: probe/StationProbe). */
public class ItemCombinerMenuSlotDefinition {
    private final List<SlotDefinition> slots;
    private final SlotDefinition resultSlot;

    ItemCombinerMenuSlotDefinition(List<SlotDefinition> slots, SlotDefinition resultSlot) {
        this.slots = slots;
        this.resultSlot = resultSlot;
    }

    public static Builder create() {
        return new Builder();
    }

    public boolean hasSlot(int slot) {
        return slots.size() >= slot;
    }

    public SlotDefinition getSlot(int slot) {
        return slots.get(slot);
    }

    public SlotDefinition getResultSlot() {
        return resultSlot;
    }

    public List<SlotDefinition> getSlots() {
        return slots;
    }

    public int getNumOfInputSlots() {
        return slots.size();
    }

    public int getResultSlotIndex() {
        return getNumOfInputSlots();
    }

    public List<Integer> getInputSlotIndexes() {
        List<Integer> indexes = new ArrayList<>();
        for (SlotDefinition slot : slots) indexes.add(slot.slotIndex());
        return indexes;
    }

    /** The stand-in for ItemCombinerMenuSlotDefinition.Builder. */
    public static class Builder {
        private final List<SlotDefinition> slots = new ArrayList<>();
        private SlotDefinition resultSlot = SlotDefinition.EMPTY;

        public Builder withSlot(int slotIndex, int x, int y, Predicate<ItemStack> mayPlace) {
            slots.add(new SlotDefinition(slotIndex, x, y, mayPlace));
            return this;
        }

        public Builder withResultSlot(int slotIndex, int x, int y) {
            resultSlot = new SlotDefinition(slotIndex, x, y, stack -> false);
            return this;
        }

        public ItemCombinerMenuSlotDefinition build() {
            if (slots.isEmpty() || resultSlot == SlotDefinition.EMPTY) throw new IllegalArgumentException("Need to define both inputSlots and resultSlot");
            return new ItemCombinerMenuSlotDefinition(slots, resultSlot);
        }
    }

    /** The stand-in for ItemCombinerMenuSlotDefinition.SlotDefinition. */
    public static record SlotDefinition(int slotIndex, int x, int y, Predicate<ItemStack> mayPlace) {
        static final SlotDefinition EMPTY = new SlotDefinition(0, 0, 0, stack -> true);
    }
}
