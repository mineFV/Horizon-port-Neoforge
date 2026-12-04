package net.minecraft.world.level.block.entity;

import mekanism.api.energy.IStrictEnergyHandler;
import mekanism.api.inventory.IInventorySlot;
import mekanism.api.inventory.IMekanismInventory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Not the game's: what the bridge asks of Mekanism's own API (its public mekanism.api, MIT), in Mekanism's
 * translation alone (Library.glue leaves this class out of any other mod's): a slot's rule as Mekanism's menu has it,
 * and an energy container's energy, for its screens. Compiled against apis/ (signatures alone): Mekanism's classes
 * stand where it names them.
 */
public final class HorizonMekanism {
    private HorizonMekanism() {}

    /**
     * Whether slot `slot` of the block entity's inventory (with no side, as its menu shows it) takes the stack saved as
     * `tag`, as Mekanism's menu asks the slot when a player puts the stack there: the slot the inventory slot makes for
     * the menu (IInventorySlot.createContainerSlot, Mekanism's InventoryContainerSlot), its mayPlace, then how many of
     * the stack it holds (getMaxStackSize). That many; 0 when it takes none or makes no menu slot.
     */
    public static int slotTakes(BlockEntity entity, int slot, CompoundTag tag) {
        if (!(entity instanceof IMekanismInventory inventory)) return 0;
        IInventorySlot inventorySlot = inventory.getInventorySlot(slot, null);
        Slot menuSlot = inventorySlot == null ? null : inventorySlot.createContainerSlot();
        ItemStack stack = ItemStack.parseOptional(HorizonBridge.REGISTRIES, tag);
        if (menuSlot == null || !menuSlot.mayPlace(stack)) return 0;
        return menuSlot.getMaxStackSize(stack);
    }

    /** The energy of the block entity's first energy container (with no side); -1 when it has none. */
    public static long energy(BlockEntity entity) {
        if (!(entity instanceof IStrictEnergyHandler handler) || handler.getEnergyContainerCount() < 1) return -1;
        return handler.getEnergy(0);
    }

    /** The most its first energy container holds (with no side); -1 when it has none. */
    public static long maxEnergy(BlockEntity entity) {
        if (!(entity instanceof IStrictEnergyHandler handler) || handler.getEnergyContainerCount() < 1) return -1;
        return handler.getMaxEnergy(0);
    }
}
