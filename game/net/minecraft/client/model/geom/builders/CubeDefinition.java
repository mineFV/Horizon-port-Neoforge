package net.minecraft.client.model.geom.builders;

import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

/** The stand-in for the game's CubeDefinition: one box of a part, as a CubeListBuilder adds it (after Horizon's model_layers.rs, MIT). */
public final class CubeDefinition {
    private final Vector3f origin;
    private final Vector3f dimensions;
    private final CubeDeformation grow;
    private final boolean mirror;
    private final UVPair texCoord;
    private final UVPair texScale;
    private final Set<Direction> visibleFaces;

    protected CubeDefinition(String comment, float texCoordU, float texCoordV, float originX, float originY, float originZ, float dimensionX, float dimensionY, float dimensionZ,
            CubeDeformation grow, boolean mirror, float texScaleU, float texScaleV, Set<Direction> visibleFaces) {
        this.texCoord = new UVPair(texCoordU, texCoordV);
        this.origin = new Vector3f(originX, originY, originZ);
        this.dimensions = new Vector3f(dimensionX, dimensionY, dimensionZ);
        this.grow = grow;
        this.mirror = mirror;
        this.texScale = new UVPair(texScaleU, texScaleV);
        this.visibleFaces = visibleFaces;
    }

    public ModelPart.Cube bake(int texWidth, int texHeight) {
        return new ModelPart.Cube((int) texCoord.u(), (int) texCoord.v(), origin.x(), origin.y(), origin.z(), dimensions.x(), dimensions.y(), dimensions.z(), grow.growX, grow.growY, grow.growZ,
                mirror, texWidth * texScale.u(), texHeight * texScale.v(), visibleFaces);
    }
}
