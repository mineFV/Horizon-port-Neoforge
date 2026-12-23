package net.minecraft.world.entity.player;

import java.util.OptionalInt;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for the game's Player: who they are, the menu they have open and what their game mode lets them do, as Horizon tells
 * it (HorizonPlayer; a client's own, LocalPlayer). What they hold, do and feel otherwise isn't modelled, and refuses.
 */
public abstract class Player extends net.minecraft.world.entity.LivingEntity implements net.neoforged.neoforge.common.extensions.IPlayerExtension {
    private final Inventory inventory = new Inventory(this);
    private final Abilities abilities = new Abilities();
    /** The menu they have open: the one of their inventory when it is no other. */
    public AbstractContainerMenu containerMenu;
    public final net.minecraft.world.inventory.InventoryMenu inventoryMenu;

    protected Player() {
        this.inventoryMenu = new net.minecraft.world.inventory.InventoryMenu(inventory, true, this);
        this.containerMenu = inventoryMenu;
    }

    /** Not the game's: the menu they have open besides their inventory's; null for none. */
    public final AbstractContainerMenu horizonMenu() {
        return containerMenu == inventoryMenu ? null : containerMenu;
    }

    /** How far they reach a block: the attribute's value. */
    public double blockInteractionRange() {
        return getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE);
    }

    /** Who they are (HorizonPlayer's). */
    public com.mojang.authlib.GameProfile getGameProfile() {
        throw new UnsupportedOperationException("a player's profile isn't modelled (horizon-port-neoforge)");
    }

    /** Not modelled: a player's name (its profile's). */
    @Override
    public Component getName() {
        throw new UnsupportedOperationException("a player's name isn't modelled (horizon-port-neoforge)");
    }

    public boolean isLocalPlayer() {
        return false;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public Abilities getAbilities() {
        return abilities;
    }

    public OptionalInt openMenu(MenuProvider menu) {
        return OptionalInt.empty();
    }

    public void closeContainer() {
        this.containerMenu = inventoryMenu;
    }

    public void displayClientMessage(Component chatComponent, boolean actionBar) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Player.displayClientMessage");
    }

    /** Where their inventory has what they wear or hold (observed: probe/InventoryProbe.java); -1: nowhere (a body's). */
    private int place(net.minecraft.world.entity.EquipmentSlot slot) {
        if (slot == net.minecraft.world.entity.EquipmentSlot.MAINHAND) return inventory.selected;
        if (slot == net.minecraft.world.entity.EquipmentSlot.OFFHAND) return Inventory.SLOT_OFFHAND;
        return slot.getType() == net.minecraft.world.entity.EquipmentSlot.Type.HUMANOID_ARMOR ? Inventory.INVENTORY_SIZE + slot.getIndex() : -1;
    }

    @Override
    public ItemStack getItemBySlot(net.minecraft.world.entity.EquipmentSlot slot) {
        int place = place(slot);
        return place < 0 ? ItemStack.EMPTY : inventory.getItem(place);
    }

    @Override
    public void setItemSlot(net.minecraft.world.entity.EquipmentSlot slot, ItemStack stack) {
        int place = place(slot);
        if (place >= 0) inventory.setItem(place, stack);
    }

    public boolean addItem(ItemStack stack) {
        return inventory.add(stack);
    }

    /** What their creative mode lets them do: nothing they use is used up. */
    @Override
    public boolean hasInfiniteMaterials() {
        return abilities.instabuild;
    }

    public boolean isSecondaryUseActive() {
        return isShiftKeyDown();
    }

    public net.minecraft.world.entity.item.ItemEntity drop(ItemStack droppedItem, boolean includeThrowerName) {
        return drop(droppedItem, false, includeThrowerName);
    }

    public net.minecraft.world.entity.item.ItemEntity drop(ItemStack droppedItem, boolean dropAround, boolean includeThrowerName) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Player.drop");
    }

    @Override
    public abstract boolean isSpectator();

    public abstract boolean isCreative();

    /** A statistic of theirs goes up, by one when no number is given (observed: essais' explore StatAwards); how is their own (HorizonPlayer). */
    public void awardStat(net.minecraft.resources.ResourceLocation stat) {
        awardStat(net.minecraft.stats.Stats.CUSTOM.get(stat));
    }

    public void awardStat(net.minecraft.resources.ResourceLocation stat, int increment) {
        awardStat(net.minecraft.stats.Stats.CUSTOM.get(stat), increment);
    }

    public void awardStat(net.minecraft.stats.Stat<?> stat) {
        awardStat(stat, 1);
    }

    public void awardStat(net.minecraft.stats.Stat<?> stat, int increment) {}
}
