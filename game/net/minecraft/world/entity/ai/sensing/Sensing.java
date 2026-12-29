package net.minecraft.world.entity.ai.sensing;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

/** The stand-in for the game's Sensing: whom a mob sees, worked out once a tick each. */
public class Sensing {
    private final Mob mob;
    private final IntSet seen = new IntOpenHashSet();
    private final IntSet unseen = new IntOpenHashSet();

    public Sensing(Mob mob) {
        this.mob = mob;
    }

    public void tick() {
        seen.clear();
        unseen.clear();
    }

    public boolean hasLineOfSight(Entity entity) {
        int id = entity.getId();
        if (seen.contains(id)) return true;
        if (unseen.contains(id)) return false;
        boolean sees = mob.hasLineOfSight(entity);
        (sees ? seen : unseen).add(id);
        return sees;
    }
}
