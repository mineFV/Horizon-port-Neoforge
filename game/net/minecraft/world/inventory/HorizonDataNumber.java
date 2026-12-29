package net.minecraft.world.inventory;

/** Not the game's by that name: DataSlot.forContainer's, one of a ContainerData's numbers. */
final class HorizonDataNumber extends DataSlot {
    private final ContainerData data;
    private final int index;

    HorizonDataNumber(ContainerData data, int index) {
        this.data = data;
        this.index = index;
    }

    @Override
    public int get() {
        return data.get(index);
    }

    @Override
    public void set(int value) {
        data.set(index, value);
    }
}
