package net.minecraft.world.inventory;

/** Not the game's by that name: DataSlot.shared's, one of an array's numbers. */
final class HorizonSharedNumber extends DataSlot {
    private final int[] numbers;
    private final int index;

    HorizonSharedNumber(int[] numbers, int index) {
        this.numbers = numbers;
        this.index = index;
    }

    @Override
    public int get() {
        return numbers[index];
    }

    @Override
    public void set(int value) {
        numbers[index] = value;
    }
}
