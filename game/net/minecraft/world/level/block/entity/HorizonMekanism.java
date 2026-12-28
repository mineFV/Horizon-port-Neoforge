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

    /**
     * A tick of the client's for one of Mekanism's machines: its own ticker of the client's side (TileEntityMekanism.tickClient), which plays
     * its sound while it runs and moves what only a client moves (a vibrator's piston). In single player the client's object is the
     * server's. Its transmitters' own isn't run: it would move what they carry twice.
     */
    public static void clientTick(BlockEntity entity) {
        if (entity instanceof mekanism.common.tile.base.TileEntityMekanism tile) {
            mekanism.common.tile.base.TileEntityMekanism.tickClient(entity.getLevel(), entity.getBlockPos(), entity.getBlockState(), tile);
        }
    }

    /**
     * What of Mekanism's payloads for its clients the one of the player who plays here is given (read with javap in 10.7.19, each one's handle): those that change what only
     * its client keeps, an effect drawn, a view's own list. Its machines', menus' and networks' bring up to date objects which are the server's own here.
     */
    public static void client() {
        net.neoforged.neoforge.network.registration.HorizonPayloads.clients("mekanism:hit_block", "mekanism:render_bolt", "mekanism:portal_fx", "mekanism:set_delta_movement", "mekanism:player_data",
                "mekanism:reset_client", "mekanism:update_qio", "mekanism:environmental_radiation", "mekanism:player_radiation", "mekanism:batch_security", "mekanism:sync_security");
        net.neoforged.neoforge.network.registration.HorizonPayloads.atOnce("mekanism:update_container", HorizonMekanism::menuTold);
        net.minecraft.client.HorizonClient.setting("opaque", () -> mekanism.common.config.MekanismConfig.client.opaqueTransmitters.get());
        net.minecraft.client.gui.screens.HorizonScreens.own(menu -> menu instanceof mekanism.common.inventory.container.QIOItemViewerContainer);
        // A tank that is a bucket now (ItemBlockFluidTank.useOn, read with javap in 10.7.19).
        HorizonBridge.THROUGH.add(stack -> stack.getItem() instanceof mekanism.common.item.block.machine.ItemBlockFluidTank tank && tank.getMode(stack));
    }

    /** The machine's menu last told of, and what it tells its client that only that one keeps. */
    private static net.minecraft.world.inventory.AbstractContainerMenu menu;
    private static HorizonTracked tracked;

    /**
     * What a menu of the player who plays here tells its client (PacketUpdateContainer.handle, read with javap in 10.7.19), of which the most is the server's own objects: for a machine's, HorizonTracked;
     * for an item's or a Robit's, the lists and the numbers, which their setters keep in the menu alone (the frequency held, those to choose among, a teleporter's status, the skins unlocked), not the stacks,
     * which they would put in the player's hands again. A QIO viewer's client has its own menu (HorizonScreens.own): it is told there.
     */
    private static void menuTold(net.minecraft.network.protocol.common.custom.CustomPacketPayload payload, net.minecraft.world.entity.player.Player player) {
        if (!(payload instanceof mekanism.common.network.to_client.container.PacketUpdateContainer update) || !(player.containerMenu instanceof mekanism.common.inventory.container.MekanismContainer open)
                || (short) open.containerId != update.windowId()) return;
        mekanism.common.tile.base.TileEntityMekanism tile = open instanceof mekanism.common.inventory.container.tile.MekanismTileContainer<?> machine ? machine.getTileEntity()
                : open instanceof mekanism.common.inventory.container.tile.QIODashboardContainer dashboard ? dashboard.getTileEntity() : null;
        if (tile != null) {
            if (menu != open) {
                menu = open;
                tracked = new HorizonTracked(player.getInventory(), tile instanceof mekanism.common.tile.qio.TileEntityQIORedstoneAdapter);
                tile.addContainerTrackers(tracked);
            }
            tracked.told(player.registryAccess());
        }
        // One of its client's own is told all (whether a table's output may be taken) but the stacks, and the lists that are the machine's.
        if (net.minecraft.client.gui.screens.HorizonScreens.clients(open) instanceof mekanism.common.inventory.container.MekanismContainer own) {
            for (mekanism.common.network.to_client.container.property.PropertyData data : update.data()) {
                if (data.getType() != mekanism.common.network.to_client.container.property.PropertyType.ITEM_STACK
                        && (tile == null || data.getType() != mekanism.common.network.to_client.container.property.PropertyType.BYTE_ARRAY)) data.handleWindowProperty(own);
            }
            return;
        }
        if (tile != null) return;
        for (mekanism.common.network.to_client.container.property.PropertyData data : update.data()) {
            if (data.getType() == mekanism.common.network.to_client.container.property.PropertyType.BYTE_ARRAY || data.getType() == mekanism.common.network.to_client.container.property.PropertyType.INT) {
                data.handleWindowProperty(open);
            }
        }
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
