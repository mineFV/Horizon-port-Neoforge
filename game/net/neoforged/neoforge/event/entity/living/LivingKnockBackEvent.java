package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.ICancellableEvent;

/** The stand-in for NeoForge's LivingKnockBackEvent: how hard a blow pushes one back, and which way. */
public class LivingKnockBackEvent extends LivingEvent implements ICancellableEvent {
    protected float strength;
    protected double ratioX;
    protected double ratioZ;
    protected final float originalStrength;
    protected final double originalRatioX;
    protected final double originalRatioZ;

    public LivingKnockBackEvent(LivingEntity target, float strength, double ratioX, double ratioZ) {
        super(target);
        this.strength = originalStrength = strength;
        this.ratioX = originalRatioX = ratioX;
        this.ratioZ = originalRatioZ = ratioZ;
    }

    public float getStrength() {
        return strength;
    }

    public double getRatioX() {
        return ratioX;
    }

    public double getRatioZ() {
        return ratioZ;
    }

    public float getOriginalStrength() {
        return originalStrength;
    }

    public double getOriginalRatioX() {
        return originalRatioX;
    }

    public double getOriginalRatioZ() {
        return originalRatioZ;
    }

    public void setStrength(float strength) {
        this.strength = strength;
    }

    public void setRatioX(double ratioX) {
        this.ratioX = ratioX;
    }

    public void setRatioZ(double ratioZ) {
        this.ratioZ = ratioZ;
    }
}
