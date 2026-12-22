package net.minecraft.world;

/** The stand-in for the game's MenuProvider: a menu and its title. */
public interface MenuProvider extends net.minecraft.world.inventory.MenuConstructor, net.neoforged.neoforge.client.extensions.IMenuProviderExtension {
    net.minecraft.network.chat.Component getDisplayName();
}
