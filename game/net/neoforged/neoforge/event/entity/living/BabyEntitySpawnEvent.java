package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

/** The stand-in for NeoForge's BabyEntitySpawnEvent: two animals are about to have a young one. */
public class BabyEntitySpawnEvent extends Event implements ICancellableEvent {
    private final Mob parentA;
    private final Mob parentB;
    private final Player causedByPlayer;
    private AgeableMob child;

    public BabyEntitySpawnEvent(Mob parentA, Mob parentB, AgeableMob proposedChild) {
        Player player = parentA instanceof Animal animal ? animal.getLoveCause() : null;
        if (player == null && parentB instanceof Animal animal) player = animal.getLoveCause();
        this.parentA = parentA;
        this.parentB = parentB;
        this.causedByPlayer = player;
        this.child = proposedChild;
    }

    public Mob getParentA() {
        return parentA;
    }

    public Mob getParentB() {
        return parentB;
    }

    public Player getCausedByPlayer() {
        return causedByPlayer;
    }

    public AgeableMob getChild() {
        return child;
    }

    public void setChild(AgeableMob proposedChild) {
        child = proposedChild;
    }
}
