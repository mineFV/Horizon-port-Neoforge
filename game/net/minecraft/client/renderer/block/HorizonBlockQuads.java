package net.minecraft.client.renderer.block;

import java.util.AbstractList;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/** Not the game's: the faces of a block's model, which Horizon has: none to look at, all of them to draw (HorizonPainter.block). */
public final class HorizonBlockQuads extends AbstractList<BakedQuad> {
    public final BlockState state;
    public final ModelData data;

    HorizonBlockQuads(BlockState state, ModelData data) {
        this.state = state;
        this.data = data;
    }

    @Override
    public BakedQuad get(int index) {
        throw new IndexOutOfBoundsException(index);
    }

    @Override
    public int size() {
        return 0;
    }
}
