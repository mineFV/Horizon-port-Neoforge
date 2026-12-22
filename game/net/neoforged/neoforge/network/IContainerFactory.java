package net.neoforged.neoforge.network;

/** The stand-in for NeoForge's IContainerFactory: a menu made with what the server wrote for it, none when it wrote nothing (observed: MenuProbe). */
public interface IContainerFactory<T extends net.minecraft.world.inventory.AbstractContainerMenu> extends net.minecraft.world.inventory.MenuType.MenuSupplier<T> {
    T create(int windowId, net.minecraft.world.entity.player.Inventory inv, net.minecraft.network.RegistryFriendlyByteBuf data);

    @Override
    default T create(int containerId, net.minecraft.world.entity.player.Inventory playerInventory) {
        return create(containerId, playerInventory, null);
    }
}
