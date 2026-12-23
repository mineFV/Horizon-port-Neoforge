package net.minecraft.client.renderer.blockentity;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run, but the client's own made (its renderers of items keep it). */
public class BlockEntityRenderDispatcher implements net.minecraft.server.packs.resources.ResourceManagerReloadListener {
    public net.minecraft.client.Camera camera;

    /** Not the game's: the client's own (Minecraft.getBlockEntityRenderDispatcher). */
    public static final BlockEntityRenderDispatcher HORIZON = new BlockEntityRenderDispatcher();

    private BlockEntityRenderDispatcher() {}

    public BlockEntityRenderDispatcher(net.minecraft.client.gui.Font p0, net.minecraft.client.model.geom.EntityModelSet p1, java.util.function.Supplier p2, java.util.function.Supplier p3, java.util.function.Supplier p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher.<init>");
    }
    public net.minecraft.client.renderer.blockentity.BlockEntityRenderer getRenderer(net.minecraft.world.level.block.entity.BlockEntity p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher.getRenderer");
    }
    public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher.onResourceManagerReload");
    }
}
