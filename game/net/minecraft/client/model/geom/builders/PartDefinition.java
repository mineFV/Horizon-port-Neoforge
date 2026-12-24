package net.minecraft.client.model.geom.builders;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;

/** The stand-in for the game's PartDefinition: a part, its boxes and its children, baked for a texture's size (after Horizon's model_layers.rs, MIT; its children's order observed: probe/client's DrawProbe). */
public class PartDefinition {
    private final List<CubeDefinition> cubes;
    private final PartPose partPose;
    private final Map<String, PartDefinition> children = new HashMap<>();

    PartDefinition(List<CubeDefinition> cubes, PartPose partPose) {
        this.cubes = cubes;
        this.partPose = partPose;
    }

    /** One of that name there already is replaced, its children kept. */
    public PartDefinition addOrReplaceChild(String name, CubeListBuilder cubes, PartPose partPose) {
        PartDefinition part = new PartDefinition(cubes.getCubes(), partPose);
        PartDefinition before = children.put(name, part);
        if (before != null) part.children.putAll(before.children);
        return part;
    }

    public ModelPart bake(int texWidth, int texHeight) {
        Map<String, ModelPart> parts = new Object2ObjectArrayMap<>();
        for (Map.Entry<String, PartDefinition> child : children.entrySet()) parts.put(child.getKey(), child.getValue().bake(texWidth, texHeight));
        List<ModelPart.Cube> boxes = new ArrayList<>();
        for (CubeDefinition cube : cubes) boxes.add(cube.bake(texWidth, texHeight));
        ModelPart made = new ModelPart(boxes, parts);
        made.setInitialPose(partPose);
        made.loadPose(partPose);
        return made;
    }

    public PartDefinition getChild(String name) {
        return children.get(name);
    }
}
