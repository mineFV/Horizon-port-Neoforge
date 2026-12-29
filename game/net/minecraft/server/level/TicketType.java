package net.minecraft.server.level;

import java.util.Comparator;

/** The stand-in for the game's TicketType: why a chunk is kept loaded, by its name, and for how many ticks (0: until it is let go). */
public class TicketType<T> {
    // The others (observed: essais' explore Constants2), those a mod reads alone going with its translation (Library.named).
    public static final TicketType<?> START = named("start 0");
    public static final TicketType<?> DRAGON = named("dragon 0");
    public static final TicketType<?> PLAYER = named("player 0");
    public static final TicketType<?> FORCED = named("forced 0");
    public static final TicketType<?> PORTAL = named("portal 300");
    public static final TicketType<?> POST_TELEPORT = named("post_teleport 5");
    public static final TicketType<?> UNKNOWN = named("unknown 1");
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

    private static TicketType<?> named(String nameAndTicks) {
        String[] of = nameAndTicks.split(" ");
        return new TicketType<>(of[0], null, Long.parseLong(of[1]));
    }
}
