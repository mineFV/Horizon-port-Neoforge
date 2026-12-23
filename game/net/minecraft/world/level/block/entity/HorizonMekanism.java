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
 * an energy container's energy, for its screens, and the text its energy gauge shows. Compiled against apis/
 * (signatures alone): Mekanism's classes stand where it names them.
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

    /**
     * The text Mekanism's energy gauge shows while the cursor is over it, for `energy` of `max`, as GuiEnergyGauge's
     * getTooltipText makes it (read with javap in 10.7.19): MekanismLang.EMPTY when it holds none, else
     * EnergyDisplay.of(energy, max)'s text (Mekanism's own: infinite, or its energy and the most in the configured unit);
     * then its plain text (Component.getString), in the language of whoever asks (HorizonLanguage).
     */
    public static String energyText(long energy, long max) {
        net.minecraft.network.chat.Component text = energy == 0 ? mekanism.common.MekanismLang.EMPTY.translate()
                : mekanism.common.util.text.EnergyDisplay.of(energy, max).getTextComponent();
        return text.getString();
    }

    private static boolean fluidsAsked;

    /**
     * How Mekanism's fluids look, for its gauges: its client's listener registers that last (ClientRegistration's
     * registerClientExtensions, read with javap in 10.7.19), after its armour's and items' renderers, which stop here (Horizon draws
     * those): then the part for its fluids (ClientRegistrationUtil.registerFluidExtensions) is asked alone, once.
     */
    public static void fluidLooks() {
        if (fluidsAsked) return;
        fluidsAsked = true;
        if (net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent.horizonFluids() > 0) return;
        try {
            mekanism.client.ClientRegistrationUtil.registerFluidExtensions(new net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent(), mekanism.common.registries.MekanismFluids.FLUIDS);
        } catch (UnsupportedOperationException | LinkageError e) {
            com.mojang.logging.LogUtils.getLogger().warn("how the mod's fluids look couldn't be asked: " + e);
        }
    }
}
