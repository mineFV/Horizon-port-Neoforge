package net.neoforged.neoforge.client.model;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.HorizonModels;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.SimpleUnbakedGeometry;
import net.neoforged.neoforge.client.model.geometry.UnbakedGeometryHelper;

/** The stand-in for NeoForge's ElementsModel: a model file's boxes, as a geometry of a loader's. */
public class ElementsModel extends SimpleUnbakedGeometry<ElementsModel> {
    private final List<BlockElement> elements;

    public ElementsModel(List<BlockElement> elements) {
        this.elements = elements;
    }

    @Override
    protected void addQuads(IGeometryBakingContext context, IModelBuilder<?> modelBuilder, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState) {
        ModelState state = UnbakedGeometryHelper.composeRootTransformIntoModelState(modelState, context.getRootTransform());
        for (BlockElement element : elements) {
            for (Map.Entry<Direction, BlockElementFace> face : element.faces.entrySet()) {
                BlockElementFace f = face.getValue();
                BakedQuad quad = BlockModel.bakeFace(element, f, spriteGetter.apply(context.getMaterial(f.texture())), face.getKey(), state);
                if (f.cullForDirection() == null) modelBuilder.addUnculledFace(quad);
                else modelBuilder.addCulledFace(HorizonModels.turned(state.getRotation().getMatrix(), f.cullForDirection()), quad);
            }
        }
    }
}
