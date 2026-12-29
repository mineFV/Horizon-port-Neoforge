package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.EntityEvent;

/** The stand-in for NeoForge's LivingEvent. */
public abstract class LivingEvent extends EntityEvent {
    private final LivingEntity livingEntity;

    public LivingEvent(LivingEntity entity) {
        super(entity);
        this.livingEntity = entity;
    }

    @Override
    public LivingEntity getEntity() {
        return livingEntity;
    }

    /** The stand-in for LivingEvent.LivingVisibilityEvent: how well another sees it. */
    public static class LivingVisibilityEvent extends LivingEvent {
        private double visibilityModifier;
        private final net.minecraft.world.entity.Entity lookingEntity;

        public LivingVisibilityEvent(LivingEntity livingEntity, net.minecraft.world.entity.Entity lookingEntity, double originalMultiplier) {
            super(livingEntity);
            this.visibilityModifier = originalMultiplier;
            this.lookingEntity = lookingEntity;
        }

        public void modifyVisibility(double mod) {
            visibilityModifier *= mod;
        }

        public double getVisibilityModifier() {
            return visibilityModifier;
        }

        public net.minecraft.world.entity.Entity getLookingEntity() {
            return lookingEntity;
        }
    }

    /** The stand-in for LivingEvent.LivingJumpEvent. */
    public static class LivingJumpEvent extends LivingEvent {
        public LivingJumpEvent(LivingEntity e) {
            super(e);
        }
    }
}
