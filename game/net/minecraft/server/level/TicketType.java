package net.minecraft.server.level;

import java.util.Comparator;

/** The stand-in for the game's TicketType: why a chunk is kept loaded, by its name, and for how many ticks (0: until it is let go). */
public class TicketType<T> {
    private final String name;
    private final Comparator<T> comparator;
    private final long timeout;

    protected TicketType(String name, Comparator<T> comparator, long timeout) {
        this.name = name;
        this.comparator = comparator;
        this.timeout = timeout;
    }

    public static <T> TicketType<T> create(String name, Comparator<T> comparator) {
        return new TicketType<>(name, comparator, 0L);
    }

    public static <T> TicketType<T> create(String name, Comparator<T> comparator, int lifespan) {
        return new TicketType<>(name, comparator, lifespan);
    }

    @Override
    public String toString() {
        return name;
    }

    public Comparator<T> getComparator() {
        return comparator;
    }

    public long timeout() {
        return timeout;
    }
}
