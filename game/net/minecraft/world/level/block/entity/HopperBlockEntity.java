package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's HopperBlockEntity: its items, and the two things mods ask of it: the container at a place, and a stack put in one by a side (observed: ContainerProbe). What it moves by itself is Horizon's. */
public class HopperBlockEntity extends RandomizableContainerBlockEntity implements Hopper {
    public static final int MOVE_ITEM_SPEED = 8;
    public static final int HOPPER_CONTAINER_SIZE = 5;
    private NonNullList<ItemStack> items = NonNullList.withSize(5, ItemStack.EMPTY);
    private int cooldownTime = -1;

    public HopperBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityType.HOPPER, pos, state);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        if (!tryLoadLootTable(tag)) ContainerHelper.loadAllItems(tag, items, registries);
        cooldownTime = tag.getInt("TransferCooldown");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (horizonThere) return;
        if (!trySaveLootTable(tag)) ContainerHelper.saveAllItems(tag, items, registries);
        tag.putInt("TransferCooldown", cooldownTime);
    }

    @Override
    public int getContainerSize() {
        return 5;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return super.removeItem(slot, amount);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        super.setItem(slot, stack);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void setBlockState(BlockState state) {
        super.setBlockState(state);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.hopper");
    }

    /** The container a block at a place is, as hoppers find it; null where there is none. Those of entities, and of what isn't a block entity's (a composter), aren't modelled. */
    public static Container getContainerAt(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof Container container ? container : null;
    }

    /** A stack put in a container through one of its sides (null: anywhere), slot after slot; what found no room. */
    public static ItemStack addItem(Container source, Container destination, ItemStack stack, Direction direction) {
        ItemStack left = stack;
        int[] slots = direction != null && destination instanceof WorldlyContainer sided ? sided.getSlotsForFace(direction) : null;
        int size = slots == null ? destination.getContainerSize() : slots.length;
        for (int i = 0; i < size && !left.isEmpty(); i++) left = put(destination, left, slots == null ? i : slots[i], direction);
        return left;
    }

    private static ItemStack put(Container into, ItemStack stack, int slot, Direction side) {
        if (!into.canPlaceItem(slot, stack) || into instanceof WorldlyContainer sided && !sided.canPlaceItemThroughFace(slot, stack, side)) return stack;
        ItemStack there = into.getItem(slot);
        if (there.isEmpty()) {
            into.setItem(slot, stack);
            into.setChanged();
            return ItemStack.EMPTY;
        }
        if (there.getCount() > there.getMaxStackSize() || !ItemStack.isSameItemSameComponents(there, stack)) return stack;
        int more = Math.min(stack.getCount(), stack.getMaxStackSize() - there.getCount());
        if (more <= 0) return stack;
        stack.shrink(more);
        there.grow(more);
        into.setChanged();
        return stack;
    }

    @Override
    public double getLevelX() {
        return worldPosition.getX() + 0.5;
    }

    @Override
    public double getLevelY() {
        return worldPosition.getY() + 0.5;
    }

    @Override
    public double getLevelZ() {
        return worldPosition.getZ() + 0.5;
    }

    @Override
    public boolean isGridAligned() {
        return true;
    }

    public void setCooldown(int cooldownTime) {
        this.cooldownTime = cooldownTime;
    }

    public boolean isOnCustomCooldown() {
        return cooldownTime > 8;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return horizonItems(items);
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        throw new UnsupportedOperationException("a hopper's menu isn't modelled (horizon-port-neoforge)");
    }
}
