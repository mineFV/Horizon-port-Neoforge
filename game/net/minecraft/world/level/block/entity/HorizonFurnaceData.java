package net.minecraft.world.level.block.entity;

import net.minecraft.world.inventory.ContainerData;

/** Not the game's: a furnace's four numbers, as its menu reads them. */
final class HorizonFurnaceData implements ContainerData {
    private final AbstractFurnaceBlockEntity furnace;

    HorizonFurnaceData(AbstractFurnaceBlockEntity furnace) {
        this.furnace = furnace;
    }

    @Override
    public int get(int index) {
        furnace.horizonLook();
        return switch (index) {
            case 0 -> furnace.litTime;
            case 1 -> furnace.litDuration;
            case 2 -> furnace.cookingProgress;
            case 3 -> furnace.cookingTotalTime;
            default -> 0;
        };
    }

    @Override
    public void set(int index, int value) {
        switch (index) {
            case 0 -> furnace.litTime = value;
            case 1 -> furnace.litDuration = value;
            case 2 -> furnace.cookingProgress = value;
            case 3 -> furnace.cookingTotalTime = value;
            default -> {}
        }
    }

    @Override
    public int getCount() {
        return 4;
    }
}
