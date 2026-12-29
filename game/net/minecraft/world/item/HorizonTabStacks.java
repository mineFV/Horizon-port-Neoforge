package net.minecraft.world.item;

import net.minecraft.network.chat.Component;

/** Not the game's: what a tab's generator gives, checked as the game checks it (CreativeModeTab.buildContents; observed: LoadProbe). */
final class HorizonTabStacks implements CreativeModeTab.Output {
    final HorizonTabKinds tab = new HorizonTabKinds(), search = new HorizonTabKinds();
    private final Component name;

    HorizonTabStacks(Component name) {
        this.name = name;
    }

    /** One a listener of the mod's adds. */
    void add(ItemStack stack) {
        tab.add(stack);
        search.add(stack);
    }

    @Override
    public void accept(ItemStack stack, CreativeModeTab.TabVisibility visibility) {
        if (stack.getCount() != 1) throw new IllegalArgumentException("Stack size must be exactly 1");
        if (tab.has(stack) && visibility != CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY) {
            throw new IllegalStateException("Accidentally adding the same item stack twice " + stack.getDisplayName().getString() + " to a Creative Mode Tab: " + name.getString());
        }
        if (visibility != CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY) tab.add(stack);
        if (visibility != CreativeModeTab.TabVisibility.PARENT_TAB_ONLY) search.add(stack);
    }
}
