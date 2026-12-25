package net.neoforged.neoforge.capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.HorizonWorld;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/**
 * Not NeoForge's: the items of a block that isn't the mod's, as one side of it reaches them (a chest, both halves of it as one, a furnace, another mod's): Horizon's own handler of them there, by its
 * container's sides, asked each time, for what NeoForge gives is the container itself. Observed on each of 1.21.1's blocks (essais' explore Handlers): which give one, how many slots through which
 * side, what goes in and out of each; a slot's limit is its container's, 99 or 1, whatever its item's.
 */
final class HorizonBlockItems implements IItemHandlerModifiable {
    private final Level level;
    private final BlockPos pos;
    private final String at;

    private HorizonBlockItems(Level level, BlockPos pos, String at) {
        this.level = level;
        this.pos = pos;
        this.at = at;
    }

    /** That one through that side (null: none in particular); null where there is none. */
    static HorizonBlockItems of(Level level, BlockPos pos, Direction side) {
        HorizonBlockItems items = new HorizonBlockItems(level, pos.immutable(), " " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " " + (side == null ? "-" : side.ordinal()));
        String size = items.ask("size", "");
        return size == null || size.equals("-") ? null : items;
    }

    private String ask(String what, String about) {
        return HorizonWorld.ask(level, "store " + what + at + about);
    }

    private int number(String what, String about) {
        String answer = ask(what, about);
        return answer == null || answer.equals("-") ? 0 : Integer.parseInt(answer);
    }

    /** What the last one asked held then, all of it: for as long as the turn lasts and none of these changes anything. */
    private static HorizonBlockItems seen;
    private static ItemStack[] stacks;
    private static int turn = -1;

    private ItemStack[] stacks() {
        int now = net.minecraft.world.entity.HorizonEntities.era();
        if (turn == now && equals(seen)) return stacks;
        ItemStack[] all = new ItemStack[getSlots()];
        java.util.Arrays.fill(all, ItemStack.EMPTY);
        CompoundTag held = HorizonWorld.asked(level, "store all" + at) instanceof CompoundTag tag ? tag : new CompoundTag();
        for (String slot : held.getAllKeys()) {
            int i = Integer.parseInt(slot);
            if (i < all.length) all[i] = ItemStack.parseOptional(net.minecraft.core.HorizonAccess.INSTANCE, held.getCompound(slot));
        }
        seen = this;
        stacks = all;
        turn = now;
        return all;
    }

    @Override
    public int getSlots() {
        return number("size", "");
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        ItemStack[] all = stacks();
        return slot < 0 || slot >= all.length ? ItemStack.EMPTY : all[slot];
    }

    private static String saved(ItemStack stack) {
        return " " + stack.save(net.minecraft.core.HorizonAccess.INSTANCE);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        int went = number("put", " " + slot + " " + !simulate + saved(stack));
        if (!simulate) turn = -1;
        return went <= 0 ? stack : went >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - went);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemStack there = amount <= 0 ? ItemStack.EMPTY : getStackInSlot(slot);
        if (there.isEmpty()) return ItemStack.EMPTY;
        int came = number("take", " " + slot + " " + !simulate + " " + amount);
        if (!simulate) turn = -1;
        return came <= 0 ? ItemStack.EMPTY : there.copyWithCount(came);
    }

    @Override
    public int getSlotLimit(int slot) {
        return number("limit", " " + slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return !stack.isEmpty() && "true".equals(ask("fits", " " + slot + saved(stack)));
    }

    /** What is there goes, then that stack in its place, as far as the block lets it. */
    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        extractItem(slot, Integer.MAX_VALUE, false);
        insertItem(slot, stack, false);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof HorizonBlockItems o && at.equals(o.at) && level.dimension().equals(o.level.dimension());
    }

    @Override
    public int hashCode() {
        return pos.hashCode();
    }
}
