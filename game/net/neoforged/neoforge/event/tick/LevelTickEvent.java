package net.neoforged.neoforge.event.tick;

import java.util.function.BooleanSupplier;
import net.minecraft.world.level.Level;

/**
 * The stand-in for NeoForge's LevelTickEvent (its API): fired on NeoForge.EVENT_BUS before a level ticks (Pre) and after
 * it (Post), with whether the server's tick still has time (asked when read) and the level. The bridge fires both from
 * Horizon's level_tick_pre and level_tick_post (HorizonBridge.levelTick).
 */
public abstract class LevelTickEvent extends net.neoforged.bus.api.Event {
    private final BooleanSupplier hasTime;
    private final Level level;

    protected LevelTickEvent(BooleanSupplier hasTime, Level level) {
        this.hasTime = hasTime;
        this.level = level;
    }

    /** Whether the server's tick still has time before the next is due: its supplier's answer, asked now. */
    public boolean hasTime() {
        return hasTime.getAsBoolean();
    }

    public Level getLevel() {
        return level;
    }

    /** Before the level ticks. */
    public static class Pre extends LevelTickEvent {
        public Pre(BooleanSupplier hasTime, Level level) {
            super(hasTime, level);
        }
    }

    /** After the level ticked. */
    public static class Post extends LevelTickEvent {
        public Post(BooleanSupplier hasTime, Level level) {
            super(hasTime, level);
        }
    }
}
