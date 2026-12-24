package net.minecraft.client.model.geom.builders;

import net.minecraft.client.model.geom.PartPose;

/** The stand-in for the game's MeshDefinition: a model's parts, from a root part with no box. */
public class MeshDefinition {
    private final PartDefinition root = new PartDefinition(java.util.List.of(), PartPose.ZERO);

    public MeshDefinition() {}

    public PartDefinition getRoot() {
        return root;
    }
}
