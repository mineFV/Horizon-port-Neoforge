package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;

/** The stand-in for the game's DispenserBlockEntity: nine stacks, one of them drawn at random (observed: ContainerProbe). */
public class DispenserBlockEntity extends RandomizableContainerBlockEntity {
    public static final int CONTAINER_SIZE = 9;
    private NonNullList<ItemStack> items = NonNullList.withSize(9, ItemStack.EMPTY);

    protected DispenserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public DispenserBlockEntity(BlockPos pos, BlockState state) {
        this(BlockEntityType.DISPENSER, pos, state);
    }

    @Override
    public int getContainerSize() {
        return 9;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.dispenser");
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        if (!tryLoadLootTable(tag)) ContainerHelper.loadAllItems(tag, items, registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!horizonThere && !trySaveLootTable(tag)) ContainerHelper.saveAllItems(tag, items, registries);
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
        throw new UnsupportedOperationException("a dispenser's menu isn't modelled (horizon-port-neoforge)");
    }

    /** Each filled slot as likely as another, drawn as the stacks are gone through; -1 for none. */
    public int getRandomSlot(RandomSource random) {
        unpackLootTable(null);
        int drawn = -1, filled = 0;
        NonNullList<ItemStack> all = getItems();
        for (int i = 0; i < all.size(); i++) if (!all.get(i).isEmpty() && random.nextInt(++filled) == 0) drawn = i;
        return drawn;
    }

    /** Put with those like it, then where there is nothing; what found no room. */
    public ItemStack insertItem(ItemStack stack) {
        int most = getMaxStackSize(stack);
        NonNullList<ItemStack> all = getItems();
        for (int i = 0; i < all.size(); i++) {
            ItemStack there = all.get(i);
            if (!there.isEmpty() && !ItemStack.isSameItemSameComponents(stack, there)) continue;
            int more = Math.min(stack.getCount(), most - there.getCount());
            if (more <= 0) continue;
            if (there.isEmpty()) setItem(i, stack.split(more));
            else {
                stack.shrink(more);
                setItem(i, there.copyWithCount(there.getCount() + more));
            }
            if (stack.isEmpty()) break;
        }
        return stack;
    }
}
