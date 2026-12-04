package mekanism.api.inventory;

/** Mekanism's API (mekanism.api, MIT): the member HorizonMekanism calls. Signatures only (apis/README.md). */
public interface IMekanismInventory {
    IInventorySlot getInventorySlot(int slot, net.minecraft.core.Direction side);
}
