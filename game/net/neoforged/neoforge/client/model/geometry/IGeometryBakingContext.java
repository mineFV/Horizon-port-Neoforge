package net.neoforged.neoforge.client.model.geometry;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface IGeometryBakingContext {
    net.minecraft.client.resources.model.Material getMaterial(java.lang.String p0);
    java.lang.String getModelName();
    default net.neoforged.neoforge.client.RenderTypeGroup getRenderType(net.minecraft.resources.ResourceLocation p0) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext.getRenderType");
    }
    net.minecraft.resources.ResourceLocation getRenderTypeHint();
    com.mojang.math.Transformation getRootTransform();
    net.minecraft.client.renderer.block.model.ItemTransforms getTransforms();
    boolean hasMaterial(java.lang.String p0);
    boolean isComponentVisible(java.lang.String p0, boolean p1);
    boolean isGui3d();
    boolean useAmbientOcclusion();
    boolean useBlockLight();
}
