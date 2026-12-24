package net.neoforged.neoforge.event;

import net.minecraft.core.HorizonAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for NeoForge's BuildCreativeModeTabContentsEvent: a tab of the creative inventory is filled, the mod adds to it. What it held isn't known here (Horizon's
 * own), and what the mod adds is kept for Horizon, which lists it after that (HorizonBridge.tabContents).
 */
public final class BuildCreativeModeTabContentsEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent, CreativeModeTab.Output {
    private final ResourceKey<CreativeModeTab> tab;
    private final CreativeModeTab.ItemDisplayParameters parameters;
    private final java.util.List<ItemStack> added = new java.util.ArrayList<>();

    private BuildCreativeModeTabContentsEvent(ResourceKey<CreativeModeTab> tab, CreativeModeTab.ItemDisplayParameters parameters) {
        this.tab = tab;
        this.parameters = parameters;
    }

    /** That of a tab by its id. */
    public static BuildCreativeModeTabContentsEvent horizonOf(String tab, boolean permissions) {
        return new BuildCreativeModeTabContentsEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.parse(tab)),
                new CreativeModeTab.ItemDisplayParameters(FeatureFlags.DEFAULT_FLAGS, permissions, HorizonAccess.INSTANCE));
    }

    public ResourceKey<CreativeModeTab> getTabKey() {
        return tab;
    }

    public CreativeModeTab.ItemDisplayParameters getParameters() {
        return parameters;
    }

    public net.minecraft.world.flag.FeatureFlagSet getFlags() {
        return parameters.enabledFeatures();
    }

    public boolean hasPermissions() {
        return parameters.hasPermissions();
    }

    /** One for the search's tab alone has no place in Horizon's: it is left out. */
    @Override
    public void accept(ItemStack stack, CreativeModeTab.TabVisibility visibility) {
        if (visibility != CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY) added.add(stack);
    }

    /** What was added to the tab, in its order. */
    public java.util.List<ItemStack> horizonAdded() {
        return added;
    }
}
