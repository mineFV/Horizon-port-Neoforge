package net.neoforged.neoforge.event.entity.living;

import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.damagesource.DamageContainer;

/** The stand-in for NeoForge's LivingShieldBlockEvent: what a shield takes of what harms its bearer, and what that costs it. */
public class LivingShieldBlockEvent extends LivingEvent implements ICancellableEvent {
    private final DamageContainer container;
    private float dmgBlocked;
    private float shieldDamage;
    private final boolean originalBlocked;
    private boolean newBlocked;

    public LivingShieldBlockEvent(LivingEntity blocker, DamageContainer container, boolean originalBlockedState) {
        super(blocker);
        this.container = container;
        this.dmgBlocked = container.getNewDamage();
        this.shieldDamage = dmgBlocked;
        this.originalBlocked = originalBlockedState;
        this.newBlocked = originalBlockedState;
    }

    public DamageContainer getDamageContainer() {
        return container;
    }

    public DamageSource getDamageSource() {
        return container.getSource();
    }

    public float getOriginalBlockedDamage() {
        return container.getNewDamage();
    }

    public float getBlockedDamage() {
        return Math.min(dmgBlocked, container.getNewDamage());
    }

    /** What the shield takes of it, when it blocks (observed): all there was as this was made, unless a listener said; what it blocks, once one said less than nothing. */
    public float shieldDamage() {
        return !newBlocked ? 0 : shieldDamage >= 0 ? shieldDamage : getBlockedDamage();
    }

    public void setBlockedDamage(float blocked) {
        this.dmgBlocked = Mth.clamp(blocked, 0, getOriginalBlockedDamage());
    }

    public void setShieldDamage(float damage) {
        this.shieldDamage = damage;
    }

    public boolean getOriginalBlock() {
        return originalBlocked;
    }

    public boolean getBlocked() {
        return newBlocked;
    }

    public void setBlocked(boolean isBlocked) {
        this.newBlocked = isBlocked;
    }
}
