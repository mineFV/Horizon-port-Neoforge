package net.minecraft.client.renderer.block;

import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/** Not the game's: a block's model, which is Horizon's to draw: its faces aren't given, but drawn as a list they say which block and by what data (HorizonBlockQuads, ItemRenderer.renderQuadList). */
public final class HorizonBlockModel implements BakedModel {
    private final BlockState state;

    HorizonBlockModel(BlockState state) {
        this.state = state;
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
        return getQuads(state, side, random, ModelData.EMPTY, null);
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType renderType) {
        return side == null ? new HorizonBlockQuads(this.state, data) : List.of();
    }

    @Override
    public List<RenderType> getRenderTypes(ItemStack itemStack, boolean fabulous) {
        return List.of(Sheets.cutoutBlockSheet());
    }

    @Override
    public boolean useAmbientOcclusion() {
        throw net.minecraft.HorizonRefused.of("how a block's model of Horizon's is lit");
    }

    @Override
    public boolean isGui3d() {
        return true;
    }

    @Override
    public boolean usesBlockLight() {
        throw net.minecraft.HorizonRefused.of("how a block's model of Horizon's is lit");
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        throw net.minecraft.HorizonRefused.of("the sprite of a block's crumbs");
    }

    @Override
    public ItemOverrides getOverrides() {
        return ItemOverrides.EMPTY;
    }
}
