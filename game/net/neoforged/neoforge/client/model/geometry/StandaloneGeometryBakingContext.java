package net.neoforged.neoforge.client.model.geometry;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class StandaloneGeometryBakingContext implements net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext {
    public StandaloneGeometryBakingContext(net.minecraft.resources.ResourceLocation p0, java.util.function.Predicate p1, java.util.function.Function p2, boolean p3, boolean p4, boolean p5, net.minecraft.client.renderer.block.model.ItemTransforms p6, com.mojang.math.Transformation p7, net.minecraft.resources.ResourceLocation p8, java.util.function.BiPredicate p9) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext.<init>");
    }
    public static net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext.Builder builder() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext.builder");
    }
    public net.minecraft.client.resources.model.Material getMaterial(java.lang.String p0) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext.getMaterial");
    }
    public java.lang.String getModelName() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext.getModelName");
    }
    public net.minecraft.resources.ResourceLocation getRenderTypeHint() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext.getRenderTypeHint");
    }
    public com.mojang.math.Transformation getRootTransform() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext.getRootTransform");
    }
    public net.minecraft.client.renderer.block.model.ItemTransforms getTransforms() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext.getTransforms");
    }
    public boolean hasMaterial(java.lang.String p0) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext.hasMaterial");
    }
    public boolean isComponentVisible(java.lang.String p0, boolean p1) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext.isComponentVisible");
    }
    public boolean isGui3d() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext.isGui3d");
    }
    public boolean useAmbientOcclusion() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext.useAmbientOcclusion");
    }
    public boolean useBlockLight() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext.useBlockLight");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static final class Builder {
        public Builder() {
            throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext$Builder.<init>");
        }
        public net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext build(net.minecraft.resources.ResourceLocation p0) {
            throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext$Builder.build");
        }
        public net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext.Builder withGui3d(boolean p0) {
            throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext$Builder.withGui3d");
        }
        public net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext.Builder withUseAmbientOcclusion(boolean p0) {
            throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext$Builder.withUseAmbientOcclusion");
        }
        public net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext.Builder withUseBlockLight(boolean p0) {
            throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.model.geometry.StandaloneGeometryBakingContext$Builder.withUseBlockLight");
        }
    }
}
