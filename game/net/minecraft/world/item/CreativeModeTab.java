package net.minecraft.world.item;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for the game's CreativeModeTab: a tab of the creative inventory as a mod makes it, and what it holds once it is filled (observed: LoadProbe). In the game itself Horizon draws the tabs, from what `dump` read of
 * them; this is for the mod's own code, which makes them and may ask one what it has.
 */
public class CreativeModeTab {
    private final Component displayName;
    private final ResourceLocation backgroundTexture, scrollerSprite, tabsImage;
    private final boolean canScroll, showTitle, alignedRight, hasSearchBar;
    private final Row row;
    private final int column, searchBarWidth, labelColor, slotColor;
    private final Type type;
    private final Supplier<ItemStack> iconGenerator;
    private final DisplayItemsGenerator displayItemsGenerator;
    private ItemStack icon;
    private HorizonTabKinds displayItems = new HorizonTabKinds(), searchItems = new HorizonTabKinds();
    public final List<ResourceLocation> tabsBefore, tabsAfter;

    protected CreativeModeTab(Builder builder) {
        displayName = builder.displayName;
        backgroundTexture = builder.backgroundTexture;
        scrollerSprite = builder.scrollerSprite;
        tabsImage = builder.tabsImage;
        canScroll = builder.canScroll;
        showTitle = builder.showTitle;
        alignedRight = builder.alignedRight;
        hasSearchBar = builder.hasSearchBar;
        row = builder.row;
        column = builder.column;
        searchBarWidth = builder.searchBarWidth;
        labelColor = builder.labelColor;
        slotColor = builder.slotColor;
        type = builder.type;
        iconGenerator = builder.iconGenerator;
        displayItemsGenerator = builder.displayItemsGenerator;
        tabsBefore = List.copyOf(builder.tabsBefore);
        tabsAfter = List.copyOf(builder.tabsAfter);
    }

    public static Builder builder() {
        return new Builder(Row.TOP, 0);
    }

    public static Builder builder(Row row, int column) {
        return new Builder(row, column);
    }

    public static ResourceLocation createTextureLocation(String name) {
        return ResourceLocation.withDefaultNamespace("textures/gui/container/creative_inventory/tab_" + name + ".png");
    }

    public Component getDisplayName() {
        return displayName;
    }

    /** Made the first time. */
    public ItemStack getIconItem() {
        if (icon == null) icon = iconGenerator.get();
        return icon;
    }

    public ResourceLocation getBackgroundTexture() {
        return backgroundTexture;
    }

    public boolean showTitle() {
        return showTitle;
    }

    public boolean canScroll() {
        return canScroll;
    }

    public int column() {
        return column;
    }

    public Row row() {
        return row;
    }

    public boolean hasAnyItems() {
        return !displayItems.all().isEmpty();
    }

    public boolean shouldDisplay() {
        return type != Type.CATEGORY || hasAnyItems();
    }

    public boolean isAlignedRight() {
        return alignedRight;
    }

    public Type getType() {
        return type;
    }

    /** Its generator's stacks, then those the mod's listeners add to it. */
    public void buildContents(ItemDisplayParameters parameters) {
        ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(horizonAny()).map(key -> ((net.minecraft.resources.ResourceKey<?>) key).location())
                .orElseThrow(() -> new IllegalStateException("Unregistered creative tab: " + this));
        HorizonTabStacks given = new HorizonTabStacks(displayName);
        displayItemsGenerator.accept(parameters, given);
        net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent event = net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent.horizonOf(id.toString(), parameters.hasPermissions());
        net.neoforged.fml.ModContainer mod = net.neoforged.fml.ModList.get().horizonOwn();
        if (mod != null) mod.getEventBus().post(event);
        for (ItemStack stack : event.horizonAdded()) given.add(stack);
        displayItems = given.tab;
        searchItems = given.search;
    }

    @SuppressWarnings("unchecked")
    private <T> T horizonAny() {
        return (T) this;
    }

    public Collection<ItemStack> getDisplayItems() {
        return displayItems.all();
    }

    public Collection<ItemStack> getSearchTabDisplayItems() {
        return searchItems.all();
    }

    public boolean contains(ItemStack stack) {
        return searchItems.has(stack);
    }

    public boolean hasSearchBar() {
        return hasSearchBar;
    }

    public int getSearchBarWidth() {
        return searchBarWidth;
    }

    public ResourceLocation getTabsImage() {
        return tabsImage;
    }

    public int getLabelColor() {
        return labelColor;
    }

    public int getSlotColor() {
        return slotColor;
    }

    public ResourceLocation getScrollerSprite() {
        return scrollerSprite != null ? scrollerSprite : ResourceLocation.withDefaultNamespace(canScroll ? "container/creative_inventory/scroller" : "container/creative_inventory/scroller_disabled");
    }

    /** What a tab is made from. */
    public static class Builder {
        private final Row row;
        private final int column;
        private Component displayName = Component.empty();
        private Supplier<ItemStack> iconGenerator = () -> ItemStack.EMPTY;
        private DisplayItemsGenerator displayItemsGenerator = (parameters, output) -> {};
        private boolean canScroll = true, showTitle = true, alignedRight, hasSearchBar;
        private Type type = Type.CATEGORY;
        private ResourceLocation backgroundTexture = createTextureLocation("items"), scrollerSprite, tabsImage = ResourceLocation.withDefaultNamespace("textures/gui/container/creative_inventory/tabs.png");
        private int searchBarWidth = 89, labelColor = 4210752, slotColor = -2130706433;
        private Function<Builder, CreativeModeTab> tabFactory = CreativeModeTab::new;
        private final List<ResourceLocation> tabsBefore = new ArrayList<>(), tabsAfter = new ArrayList<>();

        public Builder(Row row, int column) {
            this.row = row;
            this.column = column;
        }

        public Builder title(Component title) {
            displayName = title;
            return this;
        }

        public Builder icon(Supplier<ItemStack> icon) {
            iconGenerator = icon;
            return this;
        }

        public Builder displayItems(DisplayItemsGenerator generator) {
            displayItemsGenerator = generator;
            return this;
        }

        /** Those of a register's, one of each. */
        public Builder displayItems(Collection<? extends net.minecraft.core.Holder<? extends net.minecraft.world.level.ItemLike>> items) {
            return displayItems((parameters, output) -> {
                for (net.minecraft.core.Holder<? extends net.minecraft.world.level.ItemLike> one : items) {
                    Item item = one.value().asItem();
                    if (item != Items.AIR && item.isEnabled(parameters.enabledFeatures())) output.accept(new ItemStack(item));
                }
            });
        }

        public Builder alignedRight() {
            alignedRight = true;
            return this;
        }

        public Builder hideTitle() {
            showTitle = false;
            return this;
        }

        public Builder noScrollBar() {
            canScroll = false;
            return this;
        }

        protected Builder type(Type type) {
            this.type = type;
            return this;
        }

        public Builder backgroundTexture(ResourceLocation texture) {
            backgroundTexture = texture;
            return this;
        }

        public Builder withSearchBar() {
            hasSearchBar = true;
            return backgroundTexture(createTextureLocation("item_search"));
        }

        public Builder withSearchBar(int searchBarWidth) {
            this.searchBarWidth = searchBarWidth;
            return withSearchBar();
        }

        public Builder withScrollBarSpriteLocation(ResourceLocation sprite) {
            scrollerSprite = sprite;
            return this;
        }

        public Builder withTabsImage(ResourceLocation tabsImage) {
            this.tabsImage = tabsImage;
            return this;
        }

        public Builder withLabelColor(int labelColor) {
            this.labelColor = labelColor;
            return this;
        }

        public Builder withSlotColor(int slotColor) {
            this.slotColor = slotColor;
            return this;
        }

        public Builder withTabFactory(Function<Builder, CreativeModeTab> tabFactory) {
            this.tabFactory = tabFactory;
            return this;
        }

        public Builder withTabsBefore(ResourceLocation... tabs) {
            tabsBefore.addAll(List.of(tabs));
            return this;
        }

        public Builder withTabsAfter(ResourceLocation... tabs) {
            tabsAfter.addAll(List.of(tabs));
            return this;
        }

        @SafeVarargs
        public final Builder withTabsBefore(net.minecraft.resources.ResourceKey<CreativeModeTab>... tabs) {
            for (net.minecraft.resources.ResourceKey<CreativeModeTab> tab : tabs) tabsBefore.add(tab.location());
            return this;
        }

        @SafeVarargs
        public final Builder withTabsAfter(net.minecraft.resources.ResourceKey<CreativeModeTab>... tabs) {
            for (net.minecraft.resources.ResourceKey<CreativeModeTab> tab : tabs) tabsAfter.add(tab.location());
            return this;
        }

        public CreativeModeTab build() {
            return tabFactory.apply(this);
        }
    }

    /** What fills a tab. */
    @FunctionalInterface
    public static interface DisplayItemsGenerator {
        void accept(ItemDisplayParameters parameters, Output output);
    }

    /** Where a tab stands. */
    public static enum Row {
        TOP, BOTTOM;
    }

    /** What a tab is for. */
    public static enum Type {
        CATEGORY, INVENTORY, HOTBAR, SEARCH;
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
    public static record ItemDisplayParameters(net.minecraft.world.flag.FeatureFlagSet enabledFeatures, boolean hasPermissions, net.minecraft.core.HolderLookup.Provider holders) {
        /** Whether others would give another tab. */
        public boolean needsUpdate(net.minecraft.world.flag.FeatureFlagSet enabledFeatures, boolean hasPermissions, net.minecraft.core.HolderLookup.Provider holders) {
            return !this.enabledFeatures.equals(enabledFeatures) || this.hasPermissions != hasPermissions || this.holders != holders;
        }
    }
}
