package net.neoforged.neoforge.client.event;

import java.util.function.Supplier;
import net.minecraft.client.HorizonClient;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.Event;

/** The stand-in for NeoForge's EntityRenderersEvent: the mod says what draws its entities and its block entities. */
public abstract class EntityRenderersEvent extends Event implements net.neoforged.fml.event.IModBusEvent {
    protected EntityRenderersEvent() {}

    /** The stand-in for EntityRenderersEvent.RegisterLayerDefinitions. */
    public static class RegisterLayerDefinitions extends EntityRenderersEvent {
        public RegisterLayerDefinitions() {}

        public void registerLayerDefinition(ModelLayerLocation layerLocation, Supplier<LayerDefinition> supplier) {
            net.minecraft.client.Minecraft.getInstance().getEntityModels().horizonLayer(layerLocation, supplier);
        }
    }

    /** The stand-in for EntityRenderersEvent.AddLayers: the renderers there are, to have more drawn by them. Horizon draws the game's own entities: it isn't sent. */
    public static class AddLayers extends EntityRenderersEvent {
        private final java.util.Map<EntityType<?>, net.minecraft.client.renderer.entity.EntityRenderer<?>> renderers;
        private final java.util.Map<net.minecraft.client.resources.PlayerSkin.Model, net.minecraft.client.renderer.entity.EntityRenderer<? extends net.minecraft.world.entity.player.Player>> skinMap;
        private final EntityRendererProvider.Context context;

        public AddLayers(java.util.Map<EntityType<?>, net.minecraft.client.renderer.entity.EntityRenderer<?>> renderers,
                java.util.Map<net.minecraft.client.resources.PlayerSkin.Model, net.minecraft.client.renderer.entity.EntityRenderer<? extends net.minecraft.world.entity.player.Player>> playerRenderers, EntityRendererProvider.Context context) {
            this.renderers = renderers;
            this.skinMap = playerRenderers;
            this.context = context;
        }

        public java.util.Set<net.minecraft.client.resources.PlayerSkin.Model> getSkins() {
            return skinMap.keySet();
        }

        @SuppressWarnings("unchecked")
        public <R extends net.minecraft.client.renderer.entity.EntityRenderer<? extends net.minecraft.world.entity.player.Player>> R getSkin(net.minecraft.client.resources.PlayerSkin.Model skinName) {
            return (R) skinMap.get(skinName);
        }

        public java.util.Set<EntityType<?>> getEntityTypes() {
            return renderers.keySet();
        }

        @SuppressWarnings("unchecked")
        public <T extends Entity, R extends net.minecraft.client.renderer.entity.EntityRenderer<T>> R getRenderer(EntityType<? extends T> entityType) {
            return (R) renderers.get(entityType);
        }

        public net.minecraft.client.model.geom.EntityModelSet getEntityModels() {
            return context.getModelSet();
        }

        public EntityRendererProvider.Context getContext() {
            return context;
        }
    }

    /** The stand-in for EntityRenderersEvent.RegisterRenderers. */
    public static class RegisterRenderers extends EntityRenderersEvent {
        public RegisterRenderers() {}

        public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> entityType, EntityRendererProvider<T> entityRendererProvider) {
            HorizonClient.ENTITY_RENDERERS.put(entityType, entityRendererProvider);
        }

        public <T extends BlockEntity> void registerBlockEntityRenderer(BlockEntityType<? extends T> blockEntityType, BlockEntityRendererProvider<T> blockEntityRendererProvider) {
            HorizonClient.BLOCK_ENTITY_RENDERERS.put(blockEntityType, blockEntityRendererProvider);
        }
    }
}
