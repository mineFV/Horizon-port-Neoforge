package net.minecraft.world.inventory;

import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for the game's InventoryMenu: the pictures of its empty slots, which other menus' slots show too, and its slots'
 * numbers (observed, MenuProbe). The menu itself, the player's own, is Horizon's: making one refuses.
 */
public class InventoryMenu extends RecipeBookMenu {
    public static final int CONTAINER_ID = 0;
    public static final int RESULT_SLOT = 0;
    public static final int CRAFT_SLOT_START = 1;
    public static final int CRAFT_SLOT_COUNT = 4;
    public static final int CRAFT_SLOT_END = 5;
    public static final int ARMOR_SLOT_START = 5;
    public static final int ARMOR_SLOT_COUNT = 4;
    public static final int ARMOR_SLOT_END = 9;
    public static final int INV_SLOT_START = 9;
    public static final int INV_SLOT_END = 36;
    public static final int USE_ROW_SLOT_START = 36;
    public static final int USE_ROW_SLOT_END = 45;
    public static final int SHIELD_SLOT = 45;
    public static final ResourceLocation BLOCK_ATLAS = ResourceLocation.withDefaultNamespace("textures/atlas/blocks.png");
    public static final ResourceLocation EMPTY_ARMOR_SLOT_HELMET = ResourceLocation.withDefaultNamespace("item/empty_armor_slot_helmet");
    public static final ResourceLocation EMPTY_ARMOR_SLOT_CHESTPLATE = ResourceLocation.withDefaultNamespace("item/empty_armor_slot_chestplate");
    public static final ResourceLocation EMPTY_ARMOR_SLOT_LEGGINGS = ResourceLocation.withDefaultNamespace("item/empty_armor_slot_leggings");
    public static final ResourceLocation EMPTY_ARMOR_SLOT_BOOTS = ResourceLocation.withDefaultNamespace("item/empty_armor_slot_boots");
    public static final ResourceLocation EMPTY_ARMOR_SLOT_SHIELD = ResourceLocation.withDefaultNamespace("item/empty_armor_slot_shield");

    private InventoryMenu() {
        super();
    }

    public static boolean isHotbarSlot(int index) {
        return index >= USE_ROW_SLOT_START && index < USE_ROW_SLOT_END || index == SHIELD_SLOT;
    }

    @Override
    public boolean stillValid(net.minecraft.world.entity.player.Player player) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.InventoryMenu.stillValid");
    }

    @Override
    public void slotsChanged(net.minecraft.world.Container container) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.InventoryMenu.slotsChanged");
    }

    @Override
    public void removed(net.minecraft.world.entity.player.Player player) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.InventoryMenu.removed");
    }

    @Override
    public boolean canTakeItemForPickAll(net.minecraft.world.item.ItemStack stack, Slot slot) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.InventoryMenu.canTakeItemForPickAll");
    }

    @Override
    public net.minecraft.world.item.ItemStack quickMoveStack(net.minecraft.world.entity.player.Player player, int index) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.InventoryMenu.quickMoveStack");
    }
}
