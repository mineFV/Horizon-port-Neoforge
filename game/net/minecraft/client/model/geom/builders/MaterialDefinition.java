package net.minecraft.client.model.geom.builders;

/** The stand-in for the game's MaterialDefinition: a texture's size, in texels. */
public class MaterialDefinition {
    final int xTexSize;
    final int yTexSize;

    public MaterialDefinition(int xTexSize, int yTexSize) {
        this.xTexSize = xTexSize;
        this.yTexSize = yTexSize;
    }
}
