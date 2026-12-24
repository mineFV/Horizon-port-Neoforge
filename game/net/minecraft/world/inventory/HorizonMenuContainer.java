package net.minecraft.world.inventory;

import net.minecraft.world.SimpleContainer;

/** Not the game's: what a menu's own slots hold, the menu told each time that changes. */
final class HorizonMenuContainer extends SimpleContainer {
    private final AbstractContainerMenu menu;

    HorizonMenuContainer(AbstractContainerMenu menu, int size) {
        super(size);
        this.menu = menu;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        menu.slotsChanged(this);
    }
}
