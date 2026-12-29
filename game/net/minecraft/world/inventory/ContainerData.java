package net.minecraft.world.inventory;

/** The stand-in for the game's ContainerData: numbers a block entity shows in its menu. */
public interface ContainerData {
    int get(int index);

    void set(int index, int value);

    int getCount();
}
