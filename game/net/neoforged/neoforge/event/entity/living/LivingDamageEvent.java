package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.damagesource.DamageContainer;

/** The stand-in for NeoForge's LivingDamageEvent: one is hurt: about to lose health (Pre), or done (Post). */
public abstract class LivingDamageEvent extends LivingEvent {
    private LivingDamageEvent(LivingEntity entity) {
        super(entity);
    }

    /** The stand-in for LivingDamageEvent.Pre: armor and the rest have taken from it, its health is next. */
    public static class Pre extends LivingDamageEvent {
        private final DamageContainer container;

        public Pre(LivingEntity entity, DamageContainer container) {
            super(entity);
            this.container = container;
        }

        public DamageContainer getContainer() {
            return container;
        }

        public DamageSource getSource() {
            return container.getSource();
        }

        public float getNewDamage() {
            return container.getNewDamage();
        }

        public float getOriginalDamage() {
            return container.getOriginalDamage();
        }

        public void setNewDamage(float newDamage) {
            container.setNewDamage(newDamage);
        }
    }

    /** The stand-in for LivingDamageEvent.Post: what it lost, and what lessened it. */
    public static class Post extends LivingDamageEvent {
        private final float originalDamage, newDamage, blockedDamage, shieldDamage;
        private final DamageSource source;
        private final int postAttackInvulnerabilityTicks;
        private final java.util.EnumMap<DamageContainer.Reduction, Float> reductions = new java.util.EnumMap<>(DamageContainer.Reduction.class);

        public Post(LivingEntity entity, DamageContainer container) {
            super(entity);
            originalDamage = container.getOriginalDamage();
            source = container.getSource();
            newDamage = container.getNewDamage();
            blockedDamage = container.getBlockedDamage();
            shieldDamage = container.getShieldDamage();
            postAttackInvulnerabilityTicks = container.getPostAttackInvulnerabilityTicks();
            for (DamageContainer.Reduction one : DamageContainer.Reduction.values()) reductions.put(one, container.getReduction(one));
        }

        public float getOriginalDamage() {
            return originalDamage;
        }

        public DamageSource getSource() {
            return source;
        }

        public float getNewDamage() {
            return newDamage;
        }

        public float getBlockedDamage() {
            return blockedDamage;
        }

        public float getShieldDamage() {
            return shieldDamage;
        }

        public int getPostAttackInvulnerabilityTicks() {
            return postAttackInvulnerabilityTicks;
        }

        public float getReduction(DamageContainer.Reduction reduction) {
            return reductions.getOrDefault(reduction, 0F);
        }
    }
}
