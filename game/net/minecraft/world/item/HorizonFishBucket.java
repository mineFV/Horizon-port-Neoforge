package net.minecraft.world.item;

/** Not the game's: a bucket of water with an animal in it, whose class in the game is its own over BucketItem's (what it puts in the world isn't modelled). */
public final class HorizonFishBucket extends BucketItem {
    public HorizonFishBucket(net.minecraft.world.level.material.Fluid content) {
        super(content, new Item.Properties());
    }
}
