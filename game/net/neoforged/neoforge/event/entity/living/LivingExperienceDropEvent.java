package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.ICancellableEvent;

/** The stand-in for NeoForge's LivingExperienceDropEvent: a dead one is about to leave so much experience. */
public class LivingExperienceDropEvent extends LivingEvent implements ICancellableEvent {
    private final Player attackingPlayer;
    private final int originalExperiencePoints;
    private int droppedExperiencePoints;

    public LivingExperienceDropEvent(LivingEntity entity, Player attackingPlayer, int originalExperience) {
        super(entity);
        this.attackingPlayer = attackingPlayer;
        this.originalExperiencePoints = this.droppedExperiencePoints = originalExperience;
    }

    public int getDroppedExperience() {
        return droppedExperiencePoints;
    }

    public void setDroppedExperience(int droppedExperience) {
        droppedExperiencePoints = droppedExperience;
    }

    public Player getAttackingPlayer() {
        return attackingPlayer;
    }

    public int getOriginalExperience() {
        return originalExperiencePoints;
    }
}
