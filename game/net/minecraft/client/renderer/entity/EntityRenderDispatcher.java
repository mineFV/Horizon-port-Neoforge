package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.HorizonPainter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.joml.Quaternionf;

/** The stand-in for the game's EntityRenderDispatcher: the renderers of the mod's own entity types; the game's entities are drawn by Horizon. */
public class EntityRenderDispatcher implements net.minecraft.server.packs.resources.ResourceManagerReloadListener {
    /** Not the game's: the client's own (Minecraft.getEntityRenderDispatcher). */
    public static final EntityRenderDispatcher HORIZON = new EntityRenderDispatcher();

    private final Map<EntityType<?>, EntityRenderer<?>> renderers = new HashMap<>();
    public Camera camera = net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher.HORIZON.camera;

    /** The renderer of a stack on the ground, for one the mod has drawn itself. */
    private ItemEntityRenderer items;

    private EntityRenderDispatcher() {}

    public EntityRenderDispatcher(net.minecraft.client.Minecraft minecraft, net.minecraft.client.renderer.texture.TextureManager textureManager, ItemRenderer itemRenderer,
            net.minecraft.client.renderer.block.BlockRenderDispatcher blockRenderDispatcher, net.minecraft.client.gui.Font font, net.minecraft.client.Options options,
            net.minecraft.client.model.geom.EntityModelSet entityModels) {}

    @SuppressWarnings("unchecked")
    public <T extends Entity> EntityRenderer<? super T> getRenderer(T entity) {
        EntityRenderer<?> found = entity instanceof net.minecraft.client.player.AbstractClientPlayer ? net.minecraft.client.HorizonWorn.renderer() : renderers.get(entity.getType());
        if (found == null && entity instanceof net.minecraft.world.entity.LivingEntity mob) found = net.minecraft.client.HorizonWorn.renderer(mob);
        if (found == null && entity instanceof net.minecraft.world.entity.item.ItemEntity) found = items == null ? items = new ItemEntityRenderer(new EntityRendererProvider.Context()) : items;
        if (found == null) throw net.minecraft.HorizonRefused.of("the renderer of an entity of the game's");
        return (EntityRenderer<? super T>) found;
    }

    /** Not the game's: the renderers, to be made anew. */
    public Map<EntityType<?>, EntityRenderer<?>> horizonRenderers() {
        return renderers;
    }

    /** Not the game's: one of the mod's drawn from its feet, `yRot` where it looks to; false when nothing draws it. */
    /** Not the game's: one Horizon knows nothing of (HorizonEntities.alone), `at` from the eye, unless its renderer says it isn't seen from there. */
    public void horizonRender(Entity entity, net.minecraft.world.phys.Vec3 at, net.minecraft.world.phys.Vec3 eye, float partialTick, int light) {
        EntityRenderer<? super Entity> renderer = getRenderer(entity);
        if (!renderer.shouldRender(entity, null, eye.x(), eye.y(), eye.z())) return;
        PoseStack pose = new PoseStack();
        net.minecraft.world.phys.Vec3 offset = renderer.getRenderOffset(entity, partialTick);
        pose.translate(at.x() + offset.x(), at.y() + offset.y(), at.z() + offset.z());
        HorizonPainter.CLIENT.forget();
        renderer.render(entity, entity.getViewYRot(partialTick), partialTick, pose, HorizonPainter.CLIENT, light);
        HorizonPainter.CLIENT.endBatch();
    }

    public boolean horizonRender(Entity entity, float yRot, float partialTick, int light) {
        if (!renderers.containsKey(entity.getType())) return false;
        EntityRenderer<? super Entity> renderer = getRenderer(entity);
        PoseStack pose = new PoseStack();
        net.minecraft.world.phys.Vec3 offset = renderer.getRenderOffset(entity, partialTick);
        pose.translate(offset.x(), offset.y(), offset.z());
        HorizonPainter.CLIENT.forget();
        renderer.render(entity, yRot, partialTick, pose, HorizonPainter.CLIENT, light);
        HorizonPainter.CLIENT.endBatch();
        return true;
    }

    public double distanceToSqr(Entity entity) {
        return camera.getPosition().distanceToSqr(entity.position());
    }

    public double distanceToSqr(double x, double y, double z) {
        return camera.getPosition().distanceToSqr(x, y, z);
    }

    /** How it is lit where it is: at its eyes. */
    public final <E extends Entity> int getPackedLightCoords(E entity, float partialTicks) {
        net.minecraft.core.BlockPos at = net.minecraft.core.BlockPos.containing(entity.getLightProbePosition(partialTicks));
        int block = entity.isOnFire() ? 15 : entity.level().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, at);
        return net.minecraft.client.renderer.LightTexture.pack(block, entity.level().getBrightness(net.minecraft.world.level.LightLayer.SKY, at));
    }

    public Quaternionf cameraOrientation() {
        return camera.rotation();
    }

    @Override
    public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager resourceManager) {}
}
