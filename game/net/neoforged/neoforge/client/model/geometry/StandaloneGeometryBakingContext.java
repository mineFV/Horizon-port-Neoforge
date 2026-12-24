package net.neoforged.neoforge.client.model.geometry;

import com.mojang.math.Transformation;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for NeoForge's StandaloneGeometryBakingContext: a geometry baked with no model file: what it is told, by hand. */
public class StandaloneGeometryBakingContext implements IGeometryBakingContext {
    public static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath("neoforge", "standalone");
    public static final StandaloneGeometryBakingContext INSTANCE = create(LOCATION);

    private final ResourceLocation modelName;
    private final Builder told;

    private StandaloneGeometryBakingContext(ResourceLocation modelName, Builder told) {
        this.modelName = modelName;
        this.told = told;
    }

    public static StandaloneGeometryBakingContext create(ResourceLocation modelName) {
        return builder().build(modelName);
    }

    @Override
    public String getModelName() {
        return modelName.toString();
    }

    @Override
    public boolean hasMaterial(String name) {
        return told.materials.containsKey(name);
    }

    @Override
    public Material getMaterial(String name) {
        return told.materials.getOrDefault(name, told.missing);
    }

    @Override
    public boolean isGui3d() {
        return told.gui3d;
    }

    @Override
    public boolean useBlockLight() {
        return told.blockLight;
    }

    @Override
    public boolean useAmbientOcclusion() {
        return told.occlusion;
    }

    @Override
    public ItemTransforms getTransforms() {
        return told.transforms;
    }

    @Override
    public Transformation getRootTransform() {
        return told.root;
    }

    @Override
    public ResourceLocation getRenderTypeHint() {
        return told.drawn;
    }

    @Override
    public boolean isComponentVisible(String component, boolean fallback) {
        return fallback;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** The stand-in for StandaloneGeometryBakingContext.Builder. */
    public static final class Builder {
        private Map<String, Material> materials = Map.of();
        private Material missing = new Material(TextureAtlas.LOCATION_BLOCKS, MissingTextureAtlasSprite.getLocation());
        private boolean gui3d = true;
        private boolean blockLight = true;
        private boolean occlusion = true;
        private ItemTransforms transforms = ItemTransforms.NO_TRANSFORMS;
        private Transformation root = Transformation.identity();
        private ResourceLocation drawn;

        private Builder() {}

        public Builder withTextures(Map<String, ResourceLocation> textures, ResourceLocation missingTexture) {
            return withTextures(TextureAtlas.LOCATION_BLOCKS, textures, missingTexture);
        }

        public Builder withTextures(ResourceLocation atlasLocation, Map<String, ResourceLocation> textures, ResourceLocation missingTexture) {
            Map<String, Material> of = new HashMap<>();
            for (Map.Entry<String, ResourceLocation> e : textures.entrySet()) of.put(e.getKey(), new Material(atlasLocation, e.getValue()));
            return withMaterials(of, new Material(atlasLocation, missingTexture));
        }

        public Builder withMaterials(Map<String, Material> materials, Material missingMaterial) {
            this.materials = materials;
            this.missing = missingMaterial;
            return this;
        }

        public Builder withGui3d(boolean isGui3d) {
            this.gui3d = isGui3d;
            return this;
        }

        public Builder withUseBlockLight(boolean useBlockLight) {
            this.blockLight = useBlockLight;
            return this;
        }

        public Builder withUseAmbientOcclusion(boolean useAmbientOcclusion) {
            this.occlusion = useAmbientOcclusion;
            return this;
        }

        public Builder withTransforms(ItemTransforms transforms) {
            this.transforms = transforms;
            return this;
        }

        public Builder withRootTransform(Transformation rootTransform) {
            this.root = rootTransform;
            return this;
        }

        public Builder withRenderTypeHint(ResourceLocation renderTypeHint) {
            this.drawn = renderTypeHint;
            return this;
        }

        public StandaloneGeometryBakingContext build(ResourceLocation modelName) {
            Builder told = new Builder();
            told.materials = materials;
            told.missing = missing;
            told.gui3d = gui3d;
            told.blockLight = blockLight;
            told.occlusion = occlusion;
            told.transforms = transforms;
            told.root = root;
            told.drawn = drawn;
            return new StandaloneGeometryBakingContext(modelName, told);
        }
    }
}
