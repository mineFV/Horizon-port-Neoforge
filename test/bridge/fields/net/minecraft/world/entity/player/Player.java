package net.minecraft.world.entity.player;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** What Counter's Turned is compiled against: the game's class with the fields it reads, which the stand-in has methods for (horizonField_...). */
public abstract class Player extends LivingEntity {
    public float yBodyRot;
    public float yHeadRot;

    protected Player(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }
}
