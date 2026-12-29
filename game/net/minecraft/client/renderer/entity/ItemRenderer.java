package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.renderer.HorizonPainter;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The stand-in for the game's ItemRenderer: a stack drawn in the world is Horizon's to draw (HorizonPainter); a model's faces, drawn here. */
public class ItemRenderer implements net.minecraft.server.packs.resources.ResourceManagerReloadListener {
    /** Not the game's: the client's own (Minecraft.getItemRenderer). */
    public static final ItemRenderer HORIZON = new ItemRenderer();

    protected ItemRenderer() {}

    /** The enchantments' shine over what is drawn isn't drawn. */
    public static VertexConsumer getFoilBuffer(MultiBufferSource bufferSource, RenderType renderType, boolean isItem, boolean glint) {
        return bufferSource.getBuffer(renderType);
    }

    public static VertexConsumer getFoilBufferDirect(MultiBufferSource bufferSource, RenderType renderType, boolean noEntity, boolean withGlint) {
        return bufferSource.getBuffer(renderType);
    }

    /** A model's faces, each in its item's colour where it has a tint: the colours the mod registered for its items. */
    public void renderQuadList(PoseStack poseStack, VertexConsumer buffer, List<BakedQuad> quads, ItemStack itemStack, int combinedLight, int combinedOverlay) {
        if (quads instanceof net.minecraft.client.renderer.block.HorizonBlockQuads block) {
            HorizonPainter.CLIENT.block(block.state, block.data, poseStack, combinedLight);
            return;
        }
        PoseStack.Pose pose = poseStack.last();
        for (BakedQuad quad : quads) {
            int color = !itemStack.isEmpty() && quad.isTinted() ? net.minecraft.client.HorizonClient.itemColor(itemStack, quad.getTintIndex()) : -1;
            float alpha = FastColor.ARGB32.alpha(color) / 255.0F, red = FastColor.ARGB32.red(color) / 255.0F, green = FastColor.ARGB32.green(color) / 255.0F, blue = FastColor.ARGB32.blue(color) / 255.0F;
            buffer.putBulkData(pose, quad, red, green, blue, alpha, combinedLight, combinedOverlay, true);
        }
    }

    /** Each side's faces, then those of none. */
    public void renderModelLists(BakedModel model, ItemStack stack, int combinedLight, int combinedOverlay, PoseStack poseStack, VertexConsumer buffer) {
        net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create();
        for (net.minecraft.core.Direction side : net.minecraft.core.Direction.values()) {
            random.setSeed(42L);
            renderQuadList(poseStack, buffer, model.getQuads(null, side, random), stack, combinedLight, combinedOverlay);
        }
        random.setSeed(42L);
        renderQuadList(poseStack, buffer, model.getQuads(null, null, random), stack, combinedLight, combinedOverlay);
    }

    /** An item's own model is Horizon's: what a mod asks of it, its icon's sprite. */
    public BakedModel getModel(ItemStack stack, Level level, LivingEntity entity, int seed) {
        return new HorizonItemModel(stack);
    }

    /** With its own model alone, which is Horizon's to draw. */
    public void render(ItemStack itemStack, ItemDisplayContext displayContext, boolean leftHand, PoseStack poseStack, MultiBufferSource bufferSource, int combinedLight, int combinedOverlay, BakedModel model) {
        if (leftHand || !(model instanceof HorizonItemModel)) throw net.minecraft.HorizonRefused.of("an item drawn with another model than its own, or in a left hand");
        renderStatic(itemStack, displayContext, combinedLight, combinedOverlay, poseStack, bufferSource, null, 0);
    }

    public void renderStatic(ItemStack stack, ItemDisplayContext displayContext, int combinedLight, int combinedOverlay, PoseStack poseStack, MultiBufferSource bufferSource, Level level, int seed) {
        if (!(bufferSource instanceof HorizonPainter to)) throw net.minecraft.HorizonRefused.of("an item drawn anywhere but in the world");
        to.item(stack, displayContext, combinedLight, poseStack, seed);
    }

    /** As one holds it. Its overlay isn't drawn, nor a left hand's turn of it. */
    public void renderStatic(LivingEntity entity, ItemStack itemStack, ItemDisplayContext diplayContext, boolean leftHand, PoseStack poseStack, MultiBufferSource bufferSource, Level level, int combinedLight, int combinedOverlay, int seed) {
        if (!itemStack.isEmpty()) renderStatic(itemStack, diplayContext, combinedLight, combinedOverlay, poseStack, bufferSource, level, seed);
    }

    @Override
    public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager resourceManager) {}
}
