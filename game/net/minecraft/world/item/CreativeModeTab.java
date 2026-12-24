package net.minecraft.world.item;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class CreativeModeTab {
    protected CreativeModeTab(net.minecraft.world.item.CreativeModeTab.Builder p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CreativeModeTab.<init>");
    }
    public static net.minecraft.world.item.CreativeModeTab.Builder builder() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CreativeModeTab.builder");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static class Builder {
        protected Builder() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CreativeModeTab$Builder.<init>");
        }
        public net.minecraft.world.item.CreativeModeTab build() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CreativeModeTab$Builder.build");
        }
        public net.minecraft.world.item.CreativeModeTab.Builder displayItems(net.minecraft.world.item.CreativeModeTab.DisplayItemsGenerator p0) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CreativeModeTab$Builder.displayItems");
        }
        public net.minecraft.world.item.CreativeModeTab.Builder icon(java.util.function.Supplier p0) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CreativeModeTab$Builder.icon");
        }
        public net.minecraft.world.item.CreativeModeTab.Builder title(net.minecraft.network.chat.Component p0) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CreativeModeTab$Builder.title");
        }
        public net.minecraft.world.item.CreativeModeTab.Builder withSearchBar() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CreativeModeTab$Builder.withSearchBar");
        }
        public net.minecraft.world.item.CreativeModeTab.Builder withTabFactory(java.util.function.Function p0) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CreativeModeTab$Builder.withTabFactory");
        }
    }

    /** What a tab's stacks are given to: one of an item, or a stack, in the tab and the search's unless it says where (observed: TabsProbe). */
    public static interface Output {
        void accept(ItemStack stack, TabVisibility visibility);

        default void accept(ItemStack stack) {
            accept(stack, TabVisibility.PARENT_AND_SEARCH_TABS);
        }

        default void accept(net.minecraft.world.level.ItemLike item, TabVisibility visibility) {
            accept(new ItemStack(item), visibility);
        }

        default void accept(net.minecraft.world.level.ItemLike item) {
            accept(new ItemStack(item), TabVisibility.PARENT_AND_SEARCH_TABS);
        }

        default void acceptAll(java.util.Collection<ItemStack> stacks, TabVisibility visibility) {
            stacks.forEach(stack -> accept(stack, visibility));
        }

        default void acceptAll(java.util.Collection<ItemStack> stacks) {
            acceptAll(stacks, TabVisibility.PARENT_AND_SEARCH_TABS);
        }
    }

    /** Where a stack is listed. */
    public static enum TabVisibility {
        PARENT_AND_SEARCH_TABS, PARENT_TAB_ONLY, SEARCH_TAB_ONLY;

    }

    /** What a tab's stacks are chosen by: the game's features that are on, whether the player may use the operators' items, the registries. */
    public static record ItemDisplayParameters(net.minecraft.world.flag.FeatureFlagSet enabledFeatures, boolean hasPermissions, net.minecraft.core.HolderLookup.Provider holders) {}

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static interface DisplayItemsGenerator {
    }
}
