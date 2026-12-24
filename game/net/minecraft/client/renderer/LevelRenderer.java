package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.HorizonAsk;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's LevelRenderer: the world is drawn by Horizon; the light in it, asked of it. */
public class LevelRenderer implements net.minecraft.server.packs.resources.ResourceManagerReloadListener, AutoCloseable {
    /** Not the game's: the client's own (Minecraft.levelRenderer). */
    public static final LevelRenderer HORIZON = new LevelRenderer();

    private LevelRenderer() {}

    public LevelRenderer(net.minecraft.client.Minecraft minecraft, net.minecraft.client.renderer.entity.EntityRenderDispatcher entityRenderDispatcher,
            net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher blockEntityRenderDispatcher, RenderBuffers renderBuffers) {}

    /** The light at a block's place ("light x y z"): the blocks' and the sky's, each sixteen times itself. */
    public static int getLightColor(BlockAndTintGetter level, BlockPos pos) {
        String answer = HorizonAsk.ask("light " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
        if (answer == null) throw new UnsupportedOperationException("no client says the light at a place (horizon-port-neoforge)");
        return Integer.parseInt(answer);
    }

    public int getTicks() {
        return net.minecraft.client.HorizonClient.ticks();
    }

    /** The edges of a block's shape, black, seen through a little (observed: essais' explore Outline). What the player looks at itself Horizon outlines. */
    public void renderHitOutline(PoseStack poseStack, VertexConsumer consumer, Entity entity, double camX, double camY, double camZ, BlockPos pos, BlockState state) {
        PoseStack.Pose pose = poseStack.last();
        double x = pos.getX() - camX, y = pos.getY() - camY, z = pos.getZ() - camZ;
        state.getShape(entity.level(), pos, net.minecraft.world.phys.shapes.CollisionContext.of(entity)).forAllEdges((x1, y1, z1, x2, y2, z2) -> {
            float nx = (float) (x2 - x1), ny = (float) (y2 - y1), nz = (float) (z2 - z1), length = net.minecraft.util.Mth.sqrt(nx * nx + ny * ny + nz * nz);
            consumer.addVertex(pose, (float) (x1 + x), (float) (y1 + y), (float) (z1 + z)).setColor(0.0F, 0.0F, 0.0F, 0.4F).setNormal(pose, nx / length, ny / length, nz / length);
            consumer.addVertex(pose, (float) (x2 + x), (float) (y2 + y), (float) (z2 + z)).setColor(0.0F, 0.0F, 0.0F, 0.4F).setNormal(pose, nx / length, ny / length, nz / length);
        });
    }

    @Override
    public void close() {}

    @Override
    public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager resourceManager) {}
}
