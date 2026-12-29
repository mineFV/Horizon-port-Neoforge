package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.ICancellableEvent;

/** The stand-in for NeoForge's LivingChangeTargetEvent: a mob is about to be after another, or no one. */
public class LivingChangeTargetEvent extends LivingEvent implements ICancellableEvent {
    private final ILivingTargetType targetType;
    private final LivingEntity originalAboutToBeSetTarget;
    private LivingEntity newAboutToBeSetTarget;

    public LivingChangeTargetEvent(LivingEntity entity, LivingEntity originalAboutToBeSetTarget, ILivingTargetType targetType) {
        super(entity);
        this.originalAboutToBeSetTarget = originalAboutToBeSetTarget;
        this.newAboutToBeSetTarget = originalAboutToBeSetTarget;
        this.targetType = targetType;
    }

    public LivingEntity getNewAboutToBeSetTarget() {
        return newAboutToBeSetTarget;
    }

    public void setNewAboutToBeSetTarget(LivingEntity newAboutToBeSetTarget) {
        this.newAboutToBeSetTarget = newAboutToBeSetTarget;
    }

    public ILivingTargetType getTargetType() {
        return targetType;
    }

    public LivingEntity getOriginalAboutToBeSetTarget() {
        return originalAboutToBeSetTarget;
    }

    /** How it is after them. */
    public interface ILivingTargetType {}

    /** The two ways of the game's. */
    public enum LivingTargetType implements ILivingTargetType {
        MOB_TARGET, BEHAVIOR_TARGET
    }
}
