package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.HorizonPainter;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The stand-in for the game's BlockEntityRenderDispatcher: the mod's renderers, each for its types (HorizonClient has them made). */
public class BlockEntityRenderDispatcher implements net.minecraft.server.packs.resources.ResourceManagerReloadListener {
    /** Not the game's: the client's own (Minecraft.getBlockEntityRenderDispatcher). */
    public static final BlockEntityRenderDispatcher HORIZON = new BlockEntityRenderDispatcher();

    private final Map<BlockEntityType<?>, BlockEntityRenderer<?>> renderers = new HashMap<>();
    public net.minecraft.world.level.Level level;
    public Camera camera = new Camera();

    private BlockEntityRenderDispatcher() {}

    public BlockEntityRenderDispatcher(net.minecraft.client.gui.Font font, net.minecraft.client.model.geom.EntityModelSet entityModelSet,
            java.util.function.Supplier<net.minecraft.client.renderer.block.BlockRenderDispatcher> blockRenderDispatcher, java.util.function.Supplier<net.minecraft.client.renderer.entity.ItemRenderer> itemRenderer,
            java.util.function.Supplier<net.minecraft.client.renderer.entity.EntityRenderDispatcher> entityRenderer) {}

    @SuppressWarnings("unchecked")
    public <E extends BlockEntity> BlockEntityRenderer<E> getRenderer(E blockEntity) {
        return (BlockEntityRenderer<E>) renderers.get(blockEntity.getType());
    }

    /** Not the game's: the renderers, to be made anew. */
    public Map<BlockEntityType<?>, BlockEntityRenderer<?>> horizonRenderers() {
        return renderers;
    }

    /** Not the game's: a block entity drawn from its block's corner, in the light there; false when nothing draws it, or from too far. */
    public boolean horizonRender(BlockEntity blockEntity, float partialTick, int light) {
        BlockEntityRenderer<BlockEntity> renderer = getRenderer(blockEntity);
        if (renderer == null || !blockEntity.getType().isValid(blockEntity.getBlockState()) || !renderer.shouldRender(blockEntity, camera.getPosition())) return false;
        HorizonPainter.CLIENT.forget();
        renderer.render(blockEntity, partialTick, new PoseStack(), HorizonPainter.CLIENT, light, OverlayTexture.NO_OVERLAY);
        HorizonPainter.CLIENT.endBatch();
        net.minecraft.world.phys.AABB box = renderer.getRenderBoundingBox(blockEntity);
        net.minecraft.core.BlockPos at = blockEntity.getBlockPos();
        net.minecraft.client.gui.HorizonDrawing.world(net.minecraft.client.gui.HorizonDrawing.BOUNDS, null, null, null, new float[] {(float) (box.minX - at.getX()), (float) (box.minY - at.getY()), (float) (box.minZ - at.getZ()),
                (float) (box.maxX - at.getX()), (float) (box.maxY - at.getY()), (float) (box.maxZ - at.getZ())}, null);
        return true;
    }

    @Override
    public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager resourceManager) {}
}
