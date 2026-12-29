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
    // The others (observed: essais' explore Constants2), those a mod reads alone going with its translation (Library.named).
    public static final MenuType<?> GENERIC_3x3 = named("generic_3x3");
    public static final MenuType<?> CRAFTER_3x3 = named("crafter_3x3");
    public static final MenuType<?> BEACON = named("beacon");
    public static final MenuType<?> BLAST_FURNACE = named("blast_furnace");
    public static final MenuType<?> BREWING_STAND = named("brewing_stand");
    public static final MenuType<?> ENCHANTMENT = named("enchantment");
    public static final MenuType<?> FURNACE = named("furnace");
    public static final MenuType<?> GRINDSTONE = named("grindstone");
    public static final MenuType<?> HOPPER = named("hopper");
    public static final MenuType<?> LECTERN = named("lectern");
    public static final MenuType<?> LOOM = named("loom");
    public static final MenuType<?> MERCHANT = named("merchant");
    public static final MenuType<?> SHULKER_BOX = named("shulker_box");
    public static final MenuType<?> SMITHING = named("smithing");
    public static final MenuType<?> SMOKER = named("smoker");
    public static final MenuType<?> CARTOGRAPHY_TABLE = named("cartography_table");
    public static final MenuType<?> STONECUTTER = named("stonecutter");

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

    /** One of the game's whose menu is Horizon's to make. */
    private static MenuType<?> named(String id) {
        return new MenuType<>((containerId, inventory) -> {
            throw new UnsupportedOperationException("the game's menu " + id + " isn't modelled (horizon-port-neoforge)");
        }, net.minecraft.world.flag.FeatureFlags.VANILLA_SET);
    }
}
