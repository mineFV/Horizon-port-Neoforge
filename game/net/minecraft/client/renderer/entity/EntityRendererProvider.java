package net.minecraft.client.renderer.entity;

import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.world.entity.Entity;

/** The stand-in for the game's EntityRendererProvider: makes an entity type's renderer, once. */
@FunctionalInterface
public interface EntityRendererProvider<T extends Entity> {
    EntityRenderer<T> create(Context context);

    /** The stand-in for EntityRendererProvider.Context: what of the client's a renderer draws with. */
    class Context {
        /** Not the game's, which is given each of them: the client's own. */
        public Context() {}

        public EntityRenderDispatcher getEntityRenderDispatcher() {
            return net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher();
        }

        public ItemRenderer getItemRenderer() {
            return net.minecraft.client.Minecraft.getInstance().getItemRenderer();
        }

        public BlockRenderDispatcher getBlockRenderDispatcher() {
            return net.minecraft.client.Minecraft.getInstance().getBlockRenderer();
        }

        public EntityModelSet getModelSet() {
            return net.minecraft.client.Minecraft.getInstance().getEntityModels();
        }

        public ModelManager getModelManager() {
            return net.minecraft.client.Minecraft.getInstance().getModelManager();
        }

        public ModelPart bakeLayer(ModelLayerLocation layer) {
            return getModelSet().bakeLayer(layer);
        }

        public Font getFont() {
            return net.minecraft.client.Minecraft.getInstance().font;
        }
    }
}
