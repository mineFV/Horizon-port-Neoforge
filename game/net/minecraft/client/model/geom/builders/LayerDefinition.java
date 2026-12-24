package net.minecraft.client.model.geom.builders;

import net.minecraft.client.model.geom.ModelPart;

/** The stand-in for the game's LayerDefinition: a mesh, and the size of the texture its boxes are on. */
public class LayerDefinition {
    private final MeshDefinition mesh;
    private final MaterialDefinition material;

    private LayerDefinition(MeshDefinition mesh, MaterialDefinition material) {
        this.mesh = mesh;
        this.material = material;
    }

    public ModelPart bakeRoot() {
        return mesh.getRoot().bake(material.xTexSize, material.yTexSize);
    }

    public static LayerDefinition create(MeshDefinition mesh, int texWidth, int texHeight) {
        return new LayerDefinition(mesh, new MaterialDefinition(texWidth, texHeight));
    }
}
