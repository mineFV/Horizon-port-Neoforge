package com.example.counter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/**
 * A pile of one kind of item, up to 1000 of them: its handler gives them all in its one slot, more than a stack, as a bin does. And it
 * builds: at its first tick it reads the counter north of it, which may not have ticked yet; at the second it sets one above it, and uses
 * its block entity at once; at the fourth it puts a pump in its place, and at the fifth it takes that away. It notes what it finds
 * each time, with what the counter was told (CounterBlockEntity.GOINGS, x = 1000 and beyond).
 * Through its top it gives some energy and a tank of water too; through its bottom, those of what is below it, another mod's (Counter.capabilities).
 */
public class PileBlockEntity extends BlockEntity implements IItemHandlerModifiable {
    static final int MOST = 1000;
    final net.neoforged.neoforge.energy.EnergyStorage energy = new net.neoforged.neoforge.energy.EnergyStorage(1000, 200, 50);
    final net.neoforged.neoforge.fluids.capability.templates.FluidTank tank = new net.neoforged.neoforge.fluids.capability.templates.FluidTank(2000,
            stack -> stack.getFluid() == net.minecraft.world.level.material.Fluids.WATER);
    private ItemStack held = ItemStack.EMPTY;
    private int ticks;
    private String notes = "";

    public PileBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PILE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PileBlockEntity pile) {
        BlockPos above = pos.above();
        pile.ticks++;
        switch (pile.ticks) {
            case 1 -> pile.note("north " + (level.getBlockEntity(pos.north()) instanceof CounterBlockEntity c ? c.seconds() + " again " + (level.getBlockEntity(pos.north()) == c) : "none"));
            case 2 -> {
                int told = CounterBlockEntity.GOINGS.length();
                boolean set = level.setBlockAndUpdate(above, ModBlocks.COUNTER.get().defaultBlockState());
                BlockEntity made = level.getBlockEntity(above);
                pile.note("built " + set + " " + (made instanceof CounterBlockEntity) + " " + (made != null && made.getLevel() == level && !made.isRemoved()) + " [" + CounterBlockEntity.GOINGS.substring(told).trim() + "]");
                if (made instanceof CounterBlockEntity counter) counter.add(40);
            }
            case 3 -> pile.note("there " + (level.getBlockEntity(above) instanceof CounterBlockEntity c ? c.seconds() : "none"));
            case 4 -> {
                int told = CounterBlockEntity.GOINGS.length();
                BlockEntity before = level.getBlockEntity(above);
                boolean set = level.setBlockAndUpdate(above, ModBlocks.PUMP.get().defaultBlockState());
                pile.note("replaced " + set + " " + (before != null && before.isRemoved()) + " " + (level.getBlockEntity(above) instanceof PumpBlockEntity) + " [" + CounterBlockEntity.GOINGS.substring(told).trim() + "]");
            }
            case 5 -> {
                BlockEntity before = level.getBlockEntity(above);
                boolean gone = level.removeBlock(above, false);
                pile.note("taken " + gone + " " + (before != null && before.isRemoved()) + " " + (level.getBlockEntity(above) == null) + " " + level.getBlockState(above).isAir());
            }
            default -> { }
        }
    }

    private void note(String what) {
        notes = notes.isEmpty() ? what : notes + "; " + what;
        setChanged();
    }

    @Override
    public int getSlots() {
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return held;
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        held = stack;
        setChanged();
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || !held.isEmpty() && !ItemStack.isSameItemSameComponents(held, stack)) return stack;
        int more = Math.min(MOST - held.getCount(), stack.getCount());
        if (more <= 0) return stack;
        if (!simulate) setStackInSlot(slot, stack.copyWithCount(held.getCount() + more));
        return more == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - more);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (held.isEmpty() || amount <= 0) return ItemStack.EMPTY;
        int taken = Math.min(Math.min(amount, held.getMaxStackSize()), held.getCount());
        ItemStack out = held.copyWithCount(taken);
        if (!simulate) setStackInSlot(slot, taken == held.getCount() ? ItemStack.EMPTY : held.copyWithCount(held.getCount() - taken));
        return out;
    }

    @Override
    public int getSlotLimit(int slot) {
        return MOST;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return true;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ticks = tag.getInt("ticks");
        notes = tag.getString("notes");
        held = ItemStack.parseOptional(registries, tag.getCompound("one"));
        if (!held.isEmpty()) held = held.copyWithCount(tag.getInt("many"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("ticks", ticks);
        tag.putString("notes", notes);
        if (held.isEmpty()) return;
        tag.put("one", held.copyWithCount(1).save(registries));
        tag.putInt("many", held.getCount());
    }
}
