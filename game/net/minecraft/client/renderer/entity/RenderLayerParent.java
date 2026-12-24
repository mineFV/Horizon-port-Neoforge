package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.EntityModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** The stand-in for the game's RenderLayerParent: what a layer drawn over an entity is drawn over. */
public interface RenderLayerParent<T extends Entity, M extends EntityModel<T>> {
    M getModel();

    ResourceLocation getTextureLocation(T entity);
}
