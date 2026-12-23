package net.minecraft.world.inventory;

/** The stand-in for the game's RecipeBookMenu, for a player's own menu to have its superclass; its recipe book isn't modelled. */
public abstract class RecipeBookMenu extends net.minecraft.world.inventory.AbstractContainerMenu {
    public RecipeBookMenu(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    public net.minecraft.world.item.ItemStack quickMoveStack(net.minecraft.world.entity.player.Player p0, int p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.RecipeBookMenu.quickMoveStack");
    }
    public boolean stillValid(net.minecraft.world.entity.player.Player p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.inventory.RecipeBookMenu.stillValid");
    }
}
