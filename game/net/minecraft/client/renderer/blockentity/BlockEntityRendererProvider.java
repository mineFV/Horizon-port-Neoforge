package net.minecraft.client.renderer.blockentity;

import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;

/** The stand-in for the game's BlockEntityRendererProvider: makes a type's renderer, once. */
@FunctionalInterface
public interface BlockEntityRendererProvider<T extends BlockEntity> {
    BlockEntityRenderer<T> create(Context context);

    /** The stand-in for BlockEntityRendererProvider.Context: what of the client's a renderer draws with. */
    class Context {
        private final BlockEntityRenderDispatcher blockEntityRenderDispatcher;
        private final BlockRenderDispatcher blockRenderDispatcher;
        private final ItemRenderer itemRenderer;
        private final EntityRenderDispatcher entityRenderer;
        private final EntityModelSet modelSet;
        private final Font font;

        public Context(BlockEntityRenderDispatcher blockEntityRenderDispatcher, BlockRenderDispatcher blockRenderDispatcher, ItemRenderer itemRenderer, EntityRenderDispatcher entityRenderer,
                EntityModelSet modelSet, Font font) {
            this.blockEntityRenderDispatcher = blockEntityRenderDispatcher;
            this.blockRenderDispatcher = blockRenderDispatcher;
            this.itemRenderer = itemRenderer;
            this.entityRenderer = entityRenderer;
            this.modelSet = modelSet;
            this.font = font;
        }

        public BlockEntityRenderDispatcher getBlockEntityRenderDispatcher() {
            return blockEntityRenderDispatcher;
        }

        public BlockRenderDispatcher getBlockRenderDispatcher() {
            return blockRenderDispatcher;
        }

        public EntityRenderDispatcher getEntityRenderer() {
            return entityRenderer;
        }

        public ItemRenderer getItemRenderer() {
            return itemRenderer;
        }

        public EntityModelSet getModelSet() {
            return modelSet;
        }

        public ModelPart bakeLayer(ModelLayerLocation location) {
            return modelSet.bakeLayer(location);
        }

        public Font getFont() {
            return font;
        }
    }
}
