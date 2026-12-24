package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.EntityModel;
import net.minecraft.world.entity.Mob;

/** The stand-in for the game's MobRenderer. */
public abstract class MobRenderer<T extends Mob, M extends EntityModel<T>> extends LivingEntityRenderer<T, M> {
    public MobRenderer(EntityRendererProvider.Context context, M model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Override
    protected boolean shouldShowName(T entity) {
        throw new UnsupportedOperationException("the name over an entity isn't modelled (horizon-port-neoforge)");
    }

    @Override
    protected float getShadowRadius(T entity) {
        throw new UnsupportedOperationException("an entity's shadow isn't modelled (horizon-port-neoforge)");
    }
}
