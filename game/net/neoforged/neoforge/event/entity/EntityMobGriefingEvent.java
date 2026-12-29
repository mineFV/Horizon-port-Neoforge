package net.neoforged.neoforge.event.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

/** The stand-in for NeoForge's EntityMobGriefingEvent: whether one may change the world's blocks: as the game's rule says, else as a listener does. */
public class EntityMobGriefingEvent extends EntityEvent {
    private final boolean isMobGriefingEnabled;
    private boolean canGrief;

    public EntityMobGriefingEvent(Level level, Entity entity) {
        super(entity);
        this.isMobGriefingEnabled = this.canGrief = level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    public boolean isMobGriefingEnabled() {
        return isMobGriefingEnabled;
    }

    public void setCanGrief(boolean canGrief) {
        this.canGrief = canGrief;
    }

    public boolean canGrief() {
        return canGrief;
    }
}
