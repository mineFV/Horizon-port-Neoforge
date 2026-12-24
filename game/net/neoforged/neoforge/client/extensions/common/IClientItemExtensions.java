package net.neoforged.neoforge.client.extensions.common;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** The stand-in for NeoForge's IClientItemExtensions: how a mod's items look, by its own code: the renderer that draws them (HorizonItemLooks). Of an item without any, as NeoForge's own. */
public interface IClientItemExtensions {
    IClientItemExtensions DEFAULT = new IClientItemExtensions() {};

    static IClientItemExtensions of(ItemStack stack) {
        return of(stack.getItem());
    }

    static IClientItemExtensions of(Item item) {
        IClientItemExtensions found = HorizonItemExtensions.find(item);
        return found == null ? DEFAULT : found;
    }

    /** The game's own, by default: Horizon's to draw with. */
    default BlockEntityWithoutLevelRenderer getCustomRenderer() {
        throw net.minecraft.HorizonRefused.of("the game's own renderer of items");
    }
}
