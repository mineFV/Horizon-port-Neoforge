package net.neoforged.neoforge.common.damagesource;

import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;

/** The stand-in for NeoForge's DamageContainer: what harms one as it goes through what lessens it (observed, EntityEventProbe). */
public class DamageContainer {
    /** What lessens it, in the game's order. */
    public enum Reduction {
        INVULNERABILITY,
        ARMOR,
        ENCHANTMENTS,
        MOB_EFFECTS,
        ABSORPTION,
        INNATE_RESISTANCE
    }

    private final java.util.EnumMap<Reduction, java.util.List<IReductionFunction>> reductionFunctions = new java.util.EnumMap<>(Reduction.class);
    private final float originalDamage;
    private final DamageSource source;
    private float newDamage;
    private final java.util.EnumMap<Reduction, Float> reductions = new java.util.EnumMap<>(Reduction.class);
    private float blockedDamage = 0F;
    private float shieldDamage = 0;
    private int invulnerabilityTicksAfterAttack = 20;

    public DamageContainer(DamageSource source, float originalDamage) {
        this.source = source;
        this.originalDamage = originalDamage;
        this.newDamage = originalDamage;
    }

    public float getOriginalDamage() {
        return originalDamage;
    }

    public DamageSource getSource() {
        return source;
    }

    public void setNewDamage(float damage) {
        this.newDamage = damage;
    }

    public float getNewDamage() {
        return newDamage;
    }

    public void addModifier(Reduction type, IReductionFunction reductionFunction) {
        reductionFunctions.computeIfAbsent(type, a -> new java.util.ArrayList<>()).add(reductionFunction);
    }

    public float getBlockedDamage() {
        return blockedDamage;
    }

    public float getShieldDamage() {
        return shieldDamage;
    }

    public void setPostAttackInvulnerabilityTicks(int ticks) {
        this.invulnerabilityTicksAfterAttack = ticks;
    }

    public int getPostAttackInvulnerabilityTicks() {
        return invulnerabilityTicksAfterAttack;
    }

    public float getReduction(Reduction type) {
        return reductions.getOrDefault(type, 0F);
    }

    public void setBlockedDamage(LivingShieldBlockEvent event) {
        if (event.getBlocked()) {
            this.blockedDamage = event.getBlockedDamage();
            this.shieldDamage = event.shieldDamage();
            this.newDamage -= this.blockedDamage;
        }
    }

    public void setReduction(Reduction reduction, float amount) {
        for (IReductionFunction function : reductionFunctions.getOrDefault(reduction, new java.util.ArrayList<>())) amount = function.modify(this, amount);
        this.reductions.put(reduction, amount);
        this.newDamage -= amount;
    }

    /** Not NeoForge's: what a shield and the rest took of it, as Horizon says once it is over. */
    public void horizonTook(float blocked, float shield, java.util.function.ToDoubleFunction<Reduction> by) {
        blockedDamage = blocked;
        shieldDamage = shield;
        for (Reduction one : Reduction.values()) reductions.put(one, (float) by.applyAsDouble(one));
    }
}
