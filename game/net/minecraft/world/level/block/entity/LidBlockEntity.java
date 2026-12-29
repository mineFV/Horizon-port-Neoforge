package net.minecraft.world.level.block.entity;

/** The stand-in for the game's LidBlockEntity: one with a lid, how far it is open. */
public interface LidBlockEntity {
    float getOpenNess(float partialTicks);
}
