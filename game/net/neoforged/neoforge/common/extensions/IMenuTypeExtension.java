package net.neoforged.neoforge.common.extensions;

/** The stand-in for NeoForge's IMenuTypeExtension: a menu type whose menus are made with what the server wrote for them (observed: MenuProbe). */
public interface IMenuTypeExtension<T> {
    static <T extends net.minecraft.world.inventory.AbstractContainerMenu> net.minecraft.world.inventory.MenuType<T> create(net.neoforged.neoforge.network.IContainerFactory<T> factory) {
        return new net.minecraft.world.inventory.MenuType<>(factory, net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS);
    }

    T create(int windowId, net.minecraft.world.entity.player.Inventory playerInv, net.minecraft.network.RegistryFriendlyByteBuf extraData);
}
