package com.example.counter;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

/** The dial drawn in the world by its own code: a needle turned by its number, a glass one sees through, what its cell holds, its number written; and a shade the mod draws by itself. */
@EventBusSubscriber(modid = Counter.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class DialRenderer implements BlockEntityRenderer<DialBlockEntity> {
    private static final ResourceLocation NEEDLE = ResourceLocation.fromNamespaceAndPath(Counter.MODID, "textures/entity/needle.png"), GLASS = ResourceLocation.fromNamespaceAndPath(Counter.MODID, "render/glass.png");

    private final Font font;

    private DialRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.DIAL.get(), DialRenderer::new);
        event.registerEntityRenderer(Beings.SPARK.get(), SparkRenderer::new);
        NeoForge.EVENT_BUS.addListener(DialRenderer::shade);
    }

    /** Drawn once the world's translucent blocks are, from the eye. */
    private static void shade(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        face(buffers.getBuffer(RenderType.entityTranslucent(GLASS)), event.getPoseStack(), -1.0F, 5.0F, 0x40FF0000, 0xF000F0);
        buffers.endBatch();
    }

    private static void face(VertexConsumer to, PoseStack pose, float y, float size, int color, int light) {
        float[][] corners = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
        for (float[] c : corners) {
            to.addVertex(pose.last(), c[0] * size, y, c[1] * size).setColor(color).setUv(c[0], c[1]).setOverlay(0).setLight(light).setNormal(pose.last(), 0, 1, 0);
        }
    }

    @Override
    public void render(DialBlockEntity dial, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 1.0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(dial.number * 30));
        face(buffers.getBuffer(RenderType.entityCutout(NEEDLE)), pose, 0.25F, 0.5F, 0xFFFFFFFF, light);
        face(buffers.getBuffer(RenderType.entityTranslucent(GLASS)), pose, 0.5F, 0.5F, 0x80FFFFFF, light);
        if (!dial.cell.getItem(0).isEmpty()) {
            Minecraft.getInstance().getItemRenderer().renderStatic(dial.cell.getItem(0), ItemDisplayContext.FIXED, light, overlay, pose, buffers, dial.getLevel(), 0);
        }
        pose.scale(0.0625F, -0.0625F, 0.0625F);
        font.drawInBatch(Integer.toString(dial.number), 0.0F, 0.0F, 0xFF00FF00, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, light);
        pose.popPose();
        if (dial.number == 0) Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F));
    }

    @Override
    public int getViewDistance() {
        return 48;
    }

    @Override
    public AABB getRenderBoundingBox(DialBlockEntity dial) {
        return new AABB(dial.getBlockPos()).expandTowards(0, 1, 0);
    }
}
