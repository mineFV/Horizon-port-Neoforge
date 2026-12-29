package net.neoforged.neoforge.items;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.wrapper.PlayerMainInvWrapper;

/** The stand-in for NeoForge's ItemHandlerHelper: a stack put in a handler (observed: probe/MatcherProbe). */
public class ItemHandlerHelper {
    /** In the first slots that take some of it; what is left. */
    public static ItemStack insertItem(IItemHandler dest, ItemStack stack, boolean simulate) {
        if (dest == null || stack.isEmpty()) return stack;
        for (int i = 0; i < dest.getSlots(); i++) {
            stack = dest.insertItem(i, stack, simulate);
            if (stack.isEmpty()) return ItemStack.EMPTY;
        }
        return stack;
    }

    /** On those of its kind first, then in the slots with nothing; what is left. */
    public static ItemStack insertItemStacked(IItemHandler inventory, ItemStack stack, boolean simulate) {
        if (inventory == null || stack.isEmpty()) return stack;
        if (!stack.isStackable()) return insertItem(inventory, stack, simulate);
        int slots = inventory.getSlots();
        for (int i = 0; i < slots; i++) {
            if (!ItemStack.isSameItemSameComponents(inventory.getStackInSlot(i), stack)) continue;
            stack = inventory.insertItem(i, stack, simulate);
            if (stack.isEmpty()) return stack;
        }
        for (int i = 0; i < slots; i++) {
            if (!inventory.getStackInSlot(i).isEmpty()) continue;
            stack = inventory.insertItem(i, stack, simulate);
            if (stack.isEmpty()) return stack;
        }
        return stack;
    }

    public static void giveItemToPlayer(Player player, ItemStack stack) {
        giveItemToPlayer(player, stack, -1);
    }

    /** In what they carry, that slot first; what has no place falls at their feet (as its documentation says; observed: probe/TankProbe). */
    public static void giveItemToPlayer(Player player, ItemStack stack, int preferredSlot) {
        if (stack.isEmpty()) return;
        IItemHandler pockets = new PlayerMainInvWrapper(player.getInventory());
        Level level = player.level();
        ItemStack left = preferredSlot >= 0 && preferredSlot < pockets.getSlots() ? pockets.insertItem(preferredSlot, stack, false) : stack;
        left = insertItemStacked(pockets, left, false);
        if (left.getCount() != stack.getCount()) {
            level.playSound(null, player.getX(), player.getY() + 0.5, player.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, ((level.random.nextFloat() - level.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
        }
        if (left.isEmpty() || level.isClientSide) return;
        ItemEntity falls = new ItemEntity(level, player.getX(), player.getY() + 0.5, player.getZ(), left);
        falls.setPickUpDelay(40);
        falls.setDeltaMovement(falls.getDeltaMovement().multiply(0.0, 1.0, 0.0));
        level.addFreshEntity(falls);
    }

    /** From 0 to 15, by how full its slots are; 1 at least when there is something (observed: probe/TankProbe). */
    public static int calcRedstoneFromInventory(IItemHandler inv) {
        if (inv == null) return 0;
        int some = 0;
        float full = 0.0F;
        for (int i = 0; i < inv.getSlots(); i++) {
            ItemStack there = inv.getStackInSlot(i);
            if (there.isEmpty()) continue;
            full += (float) there.getCount() / Math.min(inv.getSlotLimit(i), there.getMaxStackSize());
            some++;
        }
        return Mth.floor(full / inv.getSlots() * 14.0F) + (some > 0 ? 1 : 0);
    }
}
