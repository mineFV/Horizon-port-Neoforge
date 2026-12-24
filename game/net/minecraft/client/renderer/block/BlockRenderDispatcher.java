package net.minecraft.client.renderer.block;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's BlockRenderDispatcher: blocks are drawn by Horizon; a block's model as its files have it, for what looks at its faces (HorizonStateModels). */
public class BlockRenderDispatcher implements net.minecraft.server.packs.resources.ResourceManagerReloadListener {
    /** Not the game's: the client's own (Minecraft.getBlockRenderer). */
    public static final BlockRenderDispatcher HORIZON = new BlockRenderDispatcher();

    private BlockRenderDispatcher() {}

    public BlockModelShaper getBlockModelShaper() {
        return net.minecraft.client.Minecraft.getInstance().getModelManager().getBlockModelShaper();
    }

    public BakedModel getBlockModel(BlockState state) {
        return HorizonStateModels.of(state);
    }

    @Override
    public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager resourceManager) {
        HorizonStateModels.forget();
    }
}
