package net.minecraft.client.resources.model;

import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's BakedModel: the faces of a model, on each side of its block and beyond, and how an item of it is lit. */
public interface BakedModel extends net.neoforged.neoforge.client.extensions.IBakedModelExtension {
    List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random);

    boolean useAmbientOcclusion();

    boolean isGui3d();

    boolean usesBlockLight();

    boolean isCustomRenderer();

    TextureAtlasSprite getParticleIcon();

    default ItemTransforms getTransforms() {
        return ItemTransforms.NO_TRANSFORMS;
    }

    ItemOverrides getOverrides();
}
