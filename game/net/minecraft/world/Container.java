package net.minecraft.world;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface Container extends net.minecraft.world.Clearable {
    int getContainerSize();
    net.minecraft.world.item.ItemStack getItem(int p0);
    void setItem(int p0, net.minecraft.world.item.ItemStack p1);
}
