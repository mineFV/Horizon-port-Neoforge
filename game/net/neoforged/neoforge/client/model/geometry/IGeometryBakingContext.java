package net.neoforged.neoforge.client.model.geometry;

import com.mojang.math.Transformation;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.NamedRenderTypeManager;
import net.neoforged.neoforge.client.RenderTypeGroup;

/** The stand-in for NeoForge's IGeometryBakingContext: what a model file says of itself to the geometry a loader made of it. */
public interface IGeometryBakingContext {
    String getModelName();

    boolean hasMaterial(String name);

    Material getMaterial(String name);

    boolean isGui3d();

    boolean useBlockLight();

    boolean useAmbientOcclusion();

    ItemTransforms getTransforms();

    Transformation getRootTransform();

    ResourceLocation getRenderTypeHint();

    boolean isComponentVisible(String component, boolean fallback);

    default RenderTypeGroup getRenderType(ResourceLocation name) {
        return name == null ? RenderTypeGroup.EMPTY : NamedRenderTypeManager.get(name);
    }
}
