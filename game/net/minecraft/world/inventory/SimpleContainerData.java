package net.minecraft.world.inventory;

/** The stand-in for the game's SimpleContainerData: so many numbers, 0 at first. */
public class SimpleContainerData implements ContainerData {
    private final int[] ints;

    public SimpleContainerData(int size) {
        ints = new int[size];
    }

    @Override
    public int get(int index) {
        return ints[index];
    }

    @Override
    public void set(int index, int value) {
        ints[index] = value;
    }

    @Override
    public int getCount() {
        return ints.length;
    }
}
