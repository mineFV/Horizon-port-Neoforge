package net.minecraft.client.renderer.block;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class BlockModelShaper {
    public BlockModelShaper(net.minecraft.client.resources.model.ModelManager p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.block.BlockModelShaper.<init>");
    }
    public net.minecraft.client.resources.model.BakedModel getBlockModel(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.block.BlockModelShaper.getBlockModel");
    }
}
