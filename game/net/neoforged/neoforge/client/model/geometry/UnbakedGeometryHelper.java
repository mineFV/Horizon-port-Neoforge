package net.neoforged.neoforge.client.model.geometry;

import com.mojang.math.Transformation;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.HorizonModels;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.IModelBuilder;
import net.neoforged.neoforge.client.model.SimpleModelState;

/** The stand-in for NeoForge's UnbakedGeometryHelper: a model file baked, by its own loader where it has one. */
public class UnbakedGeometryHelper {
    /** A name as a loader's file gives it: one of the model's textures ("#name"), or a sprite's own. */
    public static Material resolveDirtyMaterial(String tex, IGeometryBakingContext owner) {
        if (tex == null) return new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.fromNamespaceAndPath("neoforge", "white"));
        if (tex.startsWith("#")) return owner.getMaterial(tex);
        return new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.parse(tex));
    }

    public static BakedModel bake(BlockModel blockModel, ModelBaker modelBaker, BlockModel owner, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, boolean guiLight3d) {
        IUnbakedGeometry<?> geometry = blockModel.customData.getCustomGeometry();
        if (geometry != null) return geometry.bake(blockModel.customData, modelBaker, spriteGetter, modelState, blockModel.getOverrides(modelBaker, owner, spriteGetter));
        if (blockModel.getRootModel() == net.minecraft.client.resources.model.ModelBakery.GENERATION_MARKER) {
            return new net.minecraft.client.renderer.block.model.ItemModelGenerator().generateBlockModel(spriteGetter, blockModel).bake(modelBaker, blockModel, spriteGetter, modelState, guiLight3d);
        }
        ModelState turned = composeRootTransformIntoModelState(modelState, blockModel.customData.getRootTransform());
        return blockModel.bakeVanilla(modelBaker, owner, spriteGetter, turned, guiLight3d);
    }

    public static void bakeElements(IModelBuilder<?> builder, List<BlockElement> elements, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState) {
        for (BlockElement element : elements) {
            for (Map.Entry<Direction, BlockElementFace> face : element.faces.entrySet()) {
                BlockElementFace f = face.getValue();
                TextureAtlasSprite sprite = spriteGetter.apply(new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.parse(f.texture())));
                BakedQuad quad = bakeElementFace(element, f, sprite, face.getKey(), modelState);
                if (f.cullForDirection() == null) builder.addUnculledFace(quad);
                else builder.addCulledFace(HorizonModels.turned(modelState.getRotation().getMatrix(), f.cullForDirection()), quad);
            }
        }
    }

    public static BakedQuad bakeElementFace(BlockElement element, BlockElementFace face, TextureAtlasSprite sprite, Direction direction, ModelState state) {
        return BlockModel.bakeFace(element, face, sprite, direction, state);
    }

    public static ModelState composeRootTransformIntoModelState(ModelState modelState, Transformation rootTransform) {
        if (rootTransform.isIdentity()) return modelState;
        rootTransform = rootTransform.applyOrigin(new org.joml.Vector3f(-0.5F, -0.5F, -0.5F));
        return new SimpleModelState(modelState.getRotation().compose(rootTransform), modelState.isUvLocked());
    }
}
