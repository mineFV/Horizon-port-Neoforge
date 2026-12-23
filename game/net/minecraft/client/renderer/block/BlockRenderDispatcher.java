package net.minecraft.client.renderer.block;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class BlockRenderDispatcher implements net.minecraft.server.packs.resources.ResourceManagerReloadListener {
    protected BlockRenderDispatcher() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.block.BlockRenderDispatcher.<init>");
    }
    public net.minecraft.client.resources.model.BakedModel getBlockModel(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.block.BlockRenderDispatcher.getBlockModel");
    }
    public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.block.BlockRenderDispatcher.onResourceManagerReload");
    }
}
