package net.minecraft.world;

/**
 * The stand-in for the game's SimpleContainer: made with its size, which it gives, and its text with nothing in it
 * (observed: `standins`, MenuSlotProbe); what it holds isn't modelled, so what would put or read something in it
 * refuses when run, and it stays empty. Mekanism makes its menu slots with an empty one.
 */
public class SimpleContainer implements Container, net.minecraft.world.inventory.StackedContentsCompatible {
    private final int size;

    public SimpleContainer(int size) {
        if (size < 0) throw net.minecraft.HorizonRefused.of("net.minecraft.world.SimpleContainer.<init> with a negative size");
        this.size = size;
    }

    @Override
    public int getContainerSize() {
        return size;
    }

    @Override
    public net.minecraft.world.item.ItemStack getItem(int slot) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.SimpleContainer.getItem");
    }

    @Override
    public void setItem(int slot, net.minecraft.world.item.ItemStack stack) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.SimpleContainer.setItem");
    }

    /** Observed: an empty one's text is its empty list of stacks. */
    @Override
    public String toString() {
        return "[]";
    }

    @Override
    public void fillStackedContents(net.minecraft.world.entity.player.StackedContents contents) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.SimpleContainer.fillStackedContents");
    }
}
