package net.neoforged.neoforge.client.extensions;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.common.util.TriState;

/** The stand-in for NeoForge's IBakedModelExtension: a model asked with its block's data; one that says nothing more answers as without. */
public interface IBakedModelExtension {
    private BakedModel self() {
        return (BakedModel) this;
    }

    default List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType renderType) {
        return self().getQuads(state, side, rand);
    }

    default TriState useAmbientOcclusion(BlockState state, ModelData data, RenderType renderType) {
        return self().useAmbientOcclusion() ? TriState.DEFAULT : TriState.FALSE;
    }

    default BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean applyLeftHandTransform) {
        self().getTransforms().getTransform(context).apply(applyLeftHandTransform, poseStack);
        return self();
    }

    default ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        return modelData;
    }

    default TextureAtlasSprite getParticleIcon(ModelData data) {
        return self().getParticleIcon();
    }

    /** How a block's model is drawn: what the game keeps by block isn't modelled. */
    default ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.extensions.IBakedModelExtension.getRenderTypes of a block");
    }

    default List<RenderType> getRenderTypes(ItemStack itemStack, boolean fabulous) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.extensions.IBakedModelExtension.getRenderTypes of an item");
    }

    default List<BakedModel> getRenderPasses(ItemStack itemStack, boolean fabulous) {
        return List.of(self());
    }
}
