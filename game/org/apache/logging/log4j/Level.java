package org.apache.logging.log4j;

import java.io.Serializable;
import java.util.Locale;

/** The stand-in for log4j's Level: how grave a message is, the gravest first (its public documentation; observed: LoadProbe). A level of a mod's own isn't modelled. */
public final class Level implements Comparable<Level>, Serializable {
    public static final Level OFF = new Level("OFF", 0);
    public static final Level FATAL = new Level("FATAL", 100);
    public static final Level ERROR = new Level("ERROR", 200);
    public static final Level WARN = new Level("WARN", 300);
    public static final Level INFO = new Level("INFO", 400);
    public static final Level DEBUG = new Level("DEBUG", 500);
    public static final Level TRACE = new Level("TRACE", 600);
    public static final Level ALL = new Level("ALL", Integer.MAX_VALUE);

    private final String name;
    private final int intLevel;

    private Level(String name, int intLevel) {
        this.name = name;
        this.intLevel = intLevel;
    }

    public int intLevel() {
        return intLevel;
    }

    public String name() {
        return name;
    }

    public boolean isInRange(Level minLevel, Level maxLevel) {
        return intLevel >= minLevel.intLevel && intLevel <= maxLevel.intLevel;
    }

    public boolean isLessSpecificThan(Level level) {
        return intLevel >= level.intLevel;
    }

    public boolean isMoreSpecificThan(Level level) {
        return intLevel <= level.intLevel;
    }

    public Class<Level> getDeclaringClass() {
        return Level.class;
    }

    public static Level getLevel(String name) {
        String upper = name.toUpperCase(Locale.ROOT);
        for (Level level : values()) if (level.name.equals(upper)) return level;
        return null;
    }

    public static Level toLevel(String level) {
        return toLevel(level, DEBUG);
    }

    public static Level toLevel(String name, Level defaultLevel) {
        Level level = name == null ? null : getLevel(name.trim().toUpperCase(Locale.ROOT));
        return level == null ? defaultLevel : level;
    }

    public static Level valueOf(String name) {
        Level level = getLevel(name.trim().toUpperCase(Locale.ROOT));
        if (level == null) throw new IllegalArgumentException("Unknown level constant [" + name.trim().toUpperCase(Locale.ROOT) + "].");
        return level;
    }

    public static Level[] values() {
        return new Level[] {OFF, FATAL, ERROR, WARN, INFO, DEBUG, TRACE, ALL};
    }

    @Override
    public int compareTo(Level other) {
        return intLevel < other.intLevel ? -1 : intLevel > other.intLevel ? 1 : 0;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Level level && level == this;
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String toString() {
        return name;
    }
}
