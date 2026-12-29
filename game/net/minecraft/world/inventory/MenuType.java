package net.minecraft.world.inventory;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.flag.FeatureFlagSet;

/** The stand-in for the game's MenuType: what makes a kind of menu, a mod's own (observed: MenuProbe). Of the game's own, those a mod's menus are made of. */
public class MenuType<T extends AbstractContainerMenu> implements net.minecraft.world.flag.FeatureElement, net.neoforged.neoforge.common.extensions.IMenuTypeExtension<T> {
    public static final MenuType<ChestMenu> GENERIC_9x1 = new MenuType<>(ChestMenu::oneRow, net.minecraft.world.flag.FeatureFlags.VANILLA_SET);
    public static final MenuType<ChestMenu> GENERIC_9x2 = new MenuType<>(ChestMenu::twoRows, net.minecraft.world.flag.FeatureFlags.VANILLA_SET);
    public static final MenuType<ChestMenu> GENERIC_9x3 = new MenuType<>(ChestMenu::threeRows, net.minecraft.world.flag.FeatureFlags.VANILLA_SET);
    public static final MenuType<ChestMenu> GENERIC_9x4 = new MenuType<>(ChestMenu::fourRows, net.minecraft.world.flag.FeatureFlags.VANILLA_SET);
    public static final MenuType<ChestMenu> GENERIC_9x5 = new MenuType<>(ChestMenu::fiveRows, net.minecraft.world.flag.FeatureFlags.VANILLA_SET);
    public static final MenuType<ChestMenu> GENERIC_9x6 = new MenuType<>(ChestMenu::sixRows, net.minecraft.world.flag.FeatureFlags.VANILLA_SET);
    public static final MenuType<AnvilMenu> ANVIL = new MenuType<>(AnvilMenu::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET);
    public static final MenuType<CraftingMenu> CRAFTING = new MenuType<>(CraftingMenu::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET);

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
