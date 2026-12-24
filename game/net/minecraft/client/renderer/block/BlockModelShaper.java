package net.minecraft.client.renderer.block;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's BlockModelShaper: each block's model, which is Horizon's (HorizonBlockModel). */
public class BlockModelShaper {
    private final ModelManager modelManager;

    public BlockModelShaper(ModelManager modelManager) {
        this.modelManager = modelManager;
    }

    public BakedModel getBlockModel(BlockState state) {
        return new HorizonBlockModel(state);
    }

    public ModelManager getModelManager() {
        return modelManager;
    }
}
