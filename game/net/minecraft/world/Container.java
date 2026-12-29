package net.minecraft.world;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's Container: stacks by slot; its defaults observed (MenuProbe). */
public interface Container extends Clearable {
    float DEFAULT_DISTANCE_BUFFER = 4.0F;

    int getContainerSize();

    boolean isEmpty();

    ItemStack getItem(int slot);

    ItemStack removeItem(int slot, int amount);

    ItemStack removeItemNoUpdate(int slot);

    void setItem(int slot, ItemStack stack);

    default int getMaxStackSize() {
        return 99;
    }

    default int getMaxStackSize(ItemStack stack) {
        return Math.min(getMaxStackSize(), stack.getMaxStackSize());
    }

    void setChanged();

    boolean stillValid(Player player);

    default void startOpen(Player player) {}

    default void stopOpen(Player player) {}

    default boolean canPlaceItem(int slot, ItemStack stack) {
        return true;
    }

    default boolean canTakeItem(Container target, int slot, ItemStack stack) {
        return true;
    }

    /** Observed (ContainerProbe): how many of an item it holds. */
    default int countItem(net.minecraft.world.item.Item item) {
        int count = 0;
        for (int i = 0; i < getContainerSize(); i++) if (getItem(i).getItem() == item) count += getItem(i).getCount();
        return count;
    }

    default boolean hasAnyOf(java.util.Set<net.minecraft.world.item.Item> items) {
        return hasAnyMatching(stack -> !stack.isEmpty() && items.contains(stack.getItem()));
    }

    default boolean hasAnyMatching(java.util.function.Predicate<ItemStack> matches) {
        for (int i = 0; i < getContainerSize(); i++) if (matches.test(getItem(i))) return true;
        return false;
    }

    /** Whether a player may go on using it: it is still the one there, and they are near enough. */
    static boolean stillValidBlockEntity(net.minecraft.world.level.block.entity.BlockEntity entity, Player player) {
        return stillValidBlockEntity(entity, player, DEFAULT_DISTANCE_BUFFER);
    }

    static boolean stillValidBlockEntity(net.minecraft.world.level.block.entity.BlockEntity entity, Player player, float distance) {
        net.minecraft.world.level.Level level = entity.getLevel();
        return level != null && level.getBlockEntity(entity.getBlockPos()) == entity && player.canInteractWithBlock(entity.getBlockPos(), distance);
    }
}
