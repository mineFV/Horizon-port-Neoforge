package net.minecraft.world.inventory;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.flag.FeatureFlagSet;

/** The stand-in for the game's MenuType: what makes a kind of menu, a mod's own (observed: MenuProbe). The game's own types aren't here. */
public class MenuType<T extends AbstractContainerMenu> implements net.minecraft.world.flag.FeatureElement, net.neoforged.neoforge.common.extensions.IMenuTypeExtension<T> {
    private final FeatureFlagSet requiredFeatures;
    private final MenuSupplier<T> constructor;

    public MenuType(MenuSupplier<T> constructor, FeatureFlagSet requiredFeatures) {
        this.constructor = constructor;
        this.requiredFeatures = requiredFeatures;
    }

    public T create(int containerId, Inventory playerInventory) {
        return constructor.create(containerId, playerInventory);
    }

    @Override
    public T create(int windowId, Inventory playerInv, RegistryFriendlyByteBuf extraData) {
        if (constructor instanceof net.neoforged.neoforge.network.IContainerFactory<T> factory) return factory.create(windowId, playerInv, extraData);
        return create(windowId, playerInv);
    }

    public FeatureFlagSet requiredFeatures() {
        return requiredFeatures;
    }

    /** The stand-in for MenuType.MenuSupplier. */
    public interface MenuSupplier<T extends AbstractContainerMenu> {
        T create(int containerId, Inventory playerInventory);
    }
}
