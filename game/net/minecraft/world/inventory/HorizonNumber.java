package net.minecraft.world.inventory;

/** Not the game's: a menu's number kept by itself (DataSlot.standalone). */
final class HorizonNumber extends DataSlot {
    private int value;

    @Override
    public int get() {
        return value;
    }

    @Override
    public void set(int value) {
        this.value = value;
    }
}
