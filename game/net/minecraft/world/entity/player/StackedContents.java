package net.minecraft.world.entity.player;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class StackedContents {
    public StackedContents() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.StackedContents.<init>");
    }

    /** Not modelled: the recipe book's own count of what a grid holds. */
    public void accountStack(net.minecraft.world.item.ItemStack stack) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.StackedContents.accountStack");
    }
}
