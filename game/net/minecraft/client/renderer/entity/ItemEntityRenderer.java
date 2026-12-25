package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;

/**
 * The stand-in for the game's ItemEntityRenderer: a stack on the ground, for what draws one of its own (Horizon draws those of its world). Observed (essais' explore Dropped): it turns and bobs as it
 * ages, higher the larger its model is there; of 2, 17, 33 and 49 or more there is a copy more, by its item's own chance: a block's lie anywhere around, a flat one's one behind the other.
 */
public class ItemEntityRenderer extends EntityRenderer<ItemEntity> {
    private static final float ITEM_BUNDLE_OFFSET_SCALE = 0.15F;
    private static final float FLAT_ITEM_BUNDLE_OFFSET_X = 0.0F;
    private static final float FLAT_ITEM_BUNDLE_OFFSET_Y = 0.0F;
    private static final float FLAT_ITEM_BUNDLE_OFFSET_Z = 0.09375F;
    private final ItemRenderer itemRenderer;
    private final RandomSource random = RandomSource.create();

    public ItemEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
        this.shadowRadius = 0.15F;
        this.shadowStrength = 0.75F;
    }

    @Override
    public ResourceLocation getTextureLocation(ItemEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }

    @Override
    public void render(ItemEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        ItemStack stack = entity.getItem();
        random.setSeed(getSeedForItemStack(stack));
        BakedModel model = itemRenderer.getModel(stack, entity.level(), null, entity.getId());
        poseStack.pushPose();
        float bob = Mth.sin((entity.getAge() + partialTicks) / 10.0F + entity.bobOffs) * 0.1F + 0.1F;
        poseStack.translate(0.0F, bob + 0.25F * model.getTransforms().getTransform(ItemDisplayContext.GROUND).scale.y(), 0.0F);
        poseStack.mulPose(Axis.YP.rotation(entity.getSpin(partialTicks)));
        renderMultipleFromCount(itemRenderer, poseStack, buffer, packedLight, stack, model, model.isGui3d(), random);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    /** Observed: its item's number and its damage; 187 for none. */
    public static int getSeedForItemStack(ItemStack stack) {
        return stack.isEmpty() ? 187 : NUMBERS.computeIfAbsent(stack.getItem(), Item::getId) + stack.getDamageValue();
    }

    private static final java.util.Map<Item, Integer> NUMBERS = new java.util.HashMap<>();

    static int getRenderedAmount(int count) {
        return count <= 1 ? 1 : count <= 16 ? 2 : count <= 32 ? 3 : count <= 48 ? 4 : 5;
    }

    public static void renderMultipleFromCount(ItemRenderer itemRenderer, PoseStack poseStack, MultiBufferSource buffer, int packedLight, ItemStack item, BakedModel model, boolean isGui3d,
            RandomSource random) {
        int copies = getRenderedAmount(item.getCount());
        Vector3f size = model.getTransforms().ground.scale;
        if (!isGui3d) {
            float middle = -0.5F * (copies - 1);
            poseStack.translate(FLAT_ITEM_BUNDLE_OFFSET_X * middle * size.x(), FLAT_ITEM_BUNDLE_OFFSET_Y * middle * size.y(), FLAT_ITEM_BUNDLE_OFFSET_Z * middle * size.z());
        }
        for (int i = 0; i < copies; i++) {
            poseStack.pushPose();
            if (i > 0) {
                float x = aside(random), y = aside(random);
                if (isGui3d) poseStack.translate(x, y, aside(random));
                else poseStack.translate(x * 0.5F, y * 0.5F, 0.0F);
            }
            itemRenderer.render(item, ItemDisplayContext.GROUND, false, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY, model);
            poseStack.popPose();
            if (!isGui3d) poseStack.translate(FLAT_ITEM_BUNDLE_OFFSET_X * size.x(), FLAT_ITEM_BUNDLE_OFFSET_Y * size.y(), FLAT_ITEM_BUNDLE_OFFSET_Z * size.z());
        }
    }

    private static float aside(RandomSource random) {
        return (random.nextFloat() * 2.0F - 1.0F) * ITEM_BUNDLE_OFFSET_SCALE;
    }
}
