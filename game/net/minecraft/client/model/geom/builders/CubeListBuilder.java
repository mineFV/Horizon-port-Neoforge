package net.minecraft.client.model.geom.builders;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Direction;

/** The stand-in for the game's CubeListBuilder: the boxes of one part, each on the texture from the last texOffs, mirrored after mirror (after Horizon's model_layers.rs, MIT). */
public class CubeListBuilder {
    private static final Set<Direction> ALL_VISIBLE = EnumSet.allOf(Direction.class);
    private final List<CubeDefinition> cubes = new ArrayList<>();
    private int xTexOffs;
    private int yTexOffs;
    private boolean mirror;

    public CubeListBuilder() {}

    public static CubeListBuilder create() {
        return new CubeListBuilder();
    }

    public CubeListBuilder texOffs(int xTexOffs, int yTexOffs) {
        this.xTexOffs = xTexOffs;
        this.yTexOffs = yTexOffs;
        return this;
    }

    public CubeListBuilder mirror() {
        return mirror(true);
    }

    public CubeListBuilder mirror(boolean mirror) {
        this.mirror = mirror;
        return this;
    }

    private CubeListBuilder add(String comment, float originX, float originY, float originZ, float dimensionX, float dimensionY, float dimensionZ, CubeDeformation grow, boolean mirror,
            float texScaleU, float texScaleV, Set<Direction> visibleFaces) {
        cubes.add(new CubeDefinition(comment, xTexOffs, yTexOffs, originX, originY, originZ, dimensionX, dimensionY, dimensionZ, grow, mirror, texScaleU, texScaleV, visibleFaces));
        return this;
    }

    public CubeListBuilder addBox(String comment, float originX, float originY, float originZ, int dimensionX, int dimensionY, int dimensionZ, CubeDeformation cubeDeformation, int xTexOffs, int yTexOffs) {
        texOffs(xTexOffs, yTexOffs);
        return add(comment, originX, originY, originZ, dimensionX, dimensionY, dimensionZ, cubeDeformation, mirror, 1.0F, 1.0F, ALL_VISIBLE);
    }

    public CubeListBuilder addBox(String comment, float originX, float originY, float originZ, int dimensionX, int dimensionY, int dimensionZ, int xTexOffs, int yTexOffs) {
        return addBox(comment, originX, originY, originZ, dimensionX, dimensionY, dimensionZ, CubeDeformation.NONE, xTexOffs, yTexOffs);
    }

    public CubeListBuilder addBox(float originX, float originY, float originZ, float dimensionX, float dimensionY, float dimensionZ) {
        return addBox(null, originX, originY, originZ, dimensionX, dimensionY, dimensionZ);
    }

    public CubeListBuilder addBox(float originX, float originY, float originZ, float dimensionX, float dimensionY, float dimensionZ, Set<Direction> visibleFaces) {
        return add(null, originX, originY, originZ, dimensionX, dimensionY, dimensionZ, CubeDeformation.NONE, mirror, 1.0F, 1.0F, visibleFaces);
    }

    public CubeListBuilder addBox(String comment, float originX, float originY, float originZ, float dimensionX, float dimensionY, float dimensionZ) {
        return addBox(comment, originX, originY, originZ, dimensionX, dimensionY, dimensionZ, CubeDeformation.NONE);
    }

    public CubeListBuilder addBox(String comment, float originX, float originY, float originZ, float dimensionX, float dimensionY, float dimensionZ, CubeDeformation cubeDeformation) {
        return add(comment, originX, originY, originZ, dimensionX, dimensionY, dimensionZ, cubeDeformation, mirror, 1.0F, 1.0F, ALL_VISIBLE);
    }

    public CubeListBuilder addBox(float originX, float originY, float originZ, float dimensionX, float dimensionY, float dimensionZ, boolean mirror) {
        return add(null, originX, originY, originZ, dimensionX, dimensionY, dimensionZ, CubeDeformation.NONE, mirror, 1.0F, 1.0F, ALL_VISIBLE);
    }

    public CubeListBuilder addBox(float originX, float originY, float originZ, float dimensionX, float dimensionY, float dimensionZ, CubeDeformation cubeDeformation, float texScaleU, float texScaleV) {
        return add(null, originX, originY, originZ, dimensionX, dimensionY, dimensionZ, cubeDeformation, mirror, texScaleU, texScaleV, ALL_VISIBLE);
    }

    public CubeListBuilder addBox(float originX, float originY, float originZ, float dimensionX, float dimensionY, float dimensionZ, CubeDeformation cubeDeformation) {
        return addBox(null, originX, originY, originZ, dimensionX, dimensionY, dimensionZ, cubeDeformation);
    }

    public List<CubeDefinition> getCubes() {
        return List.copyOf(cubes);
    }
}
