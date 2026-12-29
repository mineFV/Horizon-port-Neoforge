package net.minecraft.world.inventory;

/** The stand-in for the game's DataSlot: a number of a menu's, and whether it changed since that was last asked (observed: probe/StationProbe). */
public abstract class DataSlot {
    private int before;

    public static DataSlot forContainer(ContainerData data, int index) {
        return new HorizonDataNumber(data, index);
    }

    public static DataSlot shared(int[] data, int index) {
        return new HorizonSharedNumber(data, index);
    }

    public static DataSlot standalone() {
        return new HorizonNumber();
    }

    public abstract int get();

    public abstract void set(int value);

    public boolean checkAndClearUpdateFlag() {
        int now = get();
        boolean changed = now != before;
        before = now;
        return changed;
    }
}
