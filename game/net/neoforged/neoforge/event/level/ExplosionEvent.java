package net.neoforged.neoforge.event.level;

import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;

/** The stand-in for NeoForge's ExplosionEvent: one that is about to go off, that chose what it reaches (these two are sent by nothing here yet), or that pushes someone. */
public abstract class ExplosionEvent extends Event {
    private final Level level;
    private final Explosion explosion;

    public ExplosionEvent(Level level, Explosion explosion) {
        this.level = level;
        this.explosion = explosion;
    }

    public Level getLevel() {
        return level;
    }

    public Explosion getExplosion() {
        return explosion;
    }
}
