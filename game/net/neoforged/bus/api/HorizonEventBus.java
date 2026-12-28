package net.neoforged.bus.api;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Not NeoForge's: horizon-port-neoforge's event bus, the mod's and NeoForge.EVENT_BUS, which posts as NeoForge's bus
 * 8.0.5 does (observed with a trace mod in the maintainer's NeoForge server, essais/mekanism/trace-v116: game/README.md,
 * "The game's events"). It keeps, in the order given, the listeners given to addListener and the @SubscribeEvent
 * methods of what is registered (a class: its static ones; an object: its class's instance ones), each with its
 * priority, its event class and whether it takes cancelled events. A listener given without its event's class has its
 * lambda's: the class its site instantiates its parameter to, as NeoForge reads it. A class's @SubscribeEvent methods
 * are the translation's table of the jar's (the natives below): outside a translation, registering finds none.
 */
public final class HorizonEventBus implements IEventBus {
    /** A listener as given. type: its event class, null when the mod didn't say (its lambda's, found when posting). */
    public record Listener(EventPriority priority, boolean receiveCanceled, Class<?> type, Consumer<?> consumer) {}

    /**
     * A listener and what it came with: the target registered (null for addListener's) and its group, one for each
     * registration: the methods of one have no order among themselves (NeoForge calls them in the order
     * getDeclaredMethods gives). type: its event class once known.
     */
    private static final class Entry {
        final Listener listener;
        final Object target;
        final int group;
        Class<?> type;

        Entry(Listener listener, Object target, int group) {
            this.listener = listener;
            this.target = target;
            this.group = group;
            this.type = listener.type();
        }
    }

    private final List<Entry> entries = new ArrayList<>();
    private static final EventPriority[] PRIORITIES = EventPriority.values();

    /** The listeners to one class of an event's at a priority, in the order given; `unknown`: the groups of theirs whose order isn't known (post). */
    private record Step(Class<?> level, List<Entry> here, java.util.Set<Integer> unknown) {}

    /**
     * What an event of a class goes to at each priority, worked out as one is first posted there and forgotten as a listener comes or goes. A game posts some twenty events a tick and a dozen a
     * frame, most to one listener or none: looked for each time among all the mod's, they took a third of what its Java did (2026-12-28). Never changed in place: another thread may read it.
     */
    private volatile Map<Class<?>, Step[][]> steps = Map.of();

    private Step[] steps(Class<?> event, EventPriority priority) {
        Map<Class<?>, Step[][]> known = steps;
        Step[][] all = known.get(event);
        Step[] found = all == null ? null : all[priority.ordinal()];
        if (found != null) return found;
        List<Step> now = new ArrayList<>();
        for (Class<?> level = event; level != null; level = level.getSuperclass()) {
            List<Entry> here = new ArrayList<>();
            for (Entry e : entries) if (e.listener.priority() == priority && typeOf(e) == level) here.add(e);
            if (!here.isEmpty()) now.add(new Step(level, here, unordered(here)));
            if (level == Event.class) break;
        }
        found = now.toArray(new Step[0]);
        Step[][] next = new Step[PRIORITIES.length][];
        if (all != null) System.arraycopy(all, 0, next, 0, next.length);
        next[priority.ordinal()] = found;
        Map<Class<?>, Step[][]> more = new HashMap<>(known);
        more.put(event, next);
        steps = more;
        return found;
    }

    /** The targets registered, each with its group: one equal to a target registered is the same (observed). */
    private final Map<Object, Integer> targets = new HashMap<>();
    private int groups;

    /** Whether an event of that class, or of one below it, would be heard by any. */
    public boolean heard(Class<? extends Event> event) {
        for (Entry e : entries) if (typeOf(e).isAssignableFrom(event)) return true;
        return false;
    }

    /** The listeners, in the order given. */
    public List<Listener> listeners() {
        List<Listener> out = new ArrayList<>();
        for (Entry e : entries) out.add(e.listener);
        return out;
    }

    /**
     * A class's static @SubscribeEvent methods, or an object's class's instance ones (private ones too), as listeners.
     * A target registered again, or one equal to one registered, counts once (observed). What NeoForge refuses with an
     * IllegalArgumentException (a class with instance @SubscribeEvent methods; an object with static ones, or whose
     * superclass has some; either with none) is refused here, its message not modelled; and so is what wasn't
     * observed: a class registered whose superclass has some, a method that doesn't take one event.
     */
    @Override
    public void register(Object target) {
        if (!targets.containsKey(target)) add(target, methods(target));
    }

    /**
     * Not the bus's: what FML does with an @EventBusSubscriber class (HorizonSubscribers): each of its methods listens on the bus of
     * its event, the mod's for a mod's event (IModBusEvent), the game's for any other, whichever bus the annotation names
     * (observed: essais' explore SubscriberBuses, classes naming none, the game's and the mod's, with an event of each).
     */
    public static void subscribe(Class<?> c, IEventBus mod, IEventBus game) {
        List<Listener> mods = new ArrayList<>(), games = new ArrayList<>();
        for (Listener l : methods(c)) (net.neoforged.fml.event.IModBusEvent.class.isAssignableFrom(l.type()) ? mods : games).add(l);
        if (!mods.isEmpty()) ((HorizonEventBus) mod).add(c, mods);
        if (!games.isEmpty()) ((HorizonEventBus) game).add(c, games);
    }

    private void add(Object target, List<Listener> found) {
        int group = ++groups;
        targets.put(target, group);
        for (Listener l : found) entries.add(new Entry(l, target, group));
        steps = Map.of();
    }

    /** The listeners a registration of that target gives (register). */
    private static List<Listener> methods(Object target) {
        boolean isClass = target instanceof Class<?>;
        Class<?> c = isClass ? (Class<?>) target : target.getClass();
        List<Listener> found = new ArrayList<>();
        String wrong = null;
        for (int i = 0; ; i++) {
            int id = subscriber(c, i);
            if (id < 0) break;
            int flags = subscriberFlags(id);
            if (((flags & 1) != 0) != isClass) {
                if (wrong == null) wrong = subscriberName(id);
                continue;
            }
            Class<?> type = subscriberEvent(id);
            if (type == null || !Event.class.isAssignableFrom(type)) {
                throw refused(c, "its @SubscribeEvent method " + subscriberName(id) + " doesn't take one event, which isn't observed");
            }
            found.add(new Listener(PRIORITIES[(flags >> 2) & 7], (flags & 2) != 0, type, new Subscriber(id, isClass ? null : target)));
        }
        if (wrong != null) {
            throw refused(c, "NeoForge refuses it (an IllegalArgumentException), its @SubscribeEvent method " + wrong
                    + (isClass ? " being an instance method and the class registered" : " being static and an object registered"));
        }
        for (Class<?> up = c.getSuperclass(); up != null; up = up.getSuperclass()) {
            if (subscriber(up, 0) < 0) continue;
            throw refused(c, isClass ? "its superclass " + up.getName() + " has @SubscribeEvent methods, which isn't observed"
                    : "NeoForge refuses it (an IllegalArgumentException), its superclass " + up.getName() + " having @SubscribeEvent methods");
        }
        if (found.isEmpty()) throw refused(c, "NeoForge refuses it (an IllegalArgumentException), as it has no @SubscribeEvent methods");
        return found;
    }

    /**
     * Not the bus's: the static @SubscribeEvent methods of that class for that very event, called with it (HorizonSubscribers.client:
     * a class for the client alone, which the bus doesn't have).
     */
    public static void call(Class<?> c, Event event) {
        for (int i = 0;; i++) {
            int id = subscriber(c, i);
            if (id < 0) return;
            if ((subscriberFlags(id) & 1) != 0 && subscriberEvent(id) == event.getClass()) subscriberCall(id, null, event);
        }
    }

    private static UnsupportedOperationException refused(Class<?> c, String why) {
        return new UnsupportedOperationException("registering " + c.getName() + " on a bus: " + why + " (horizon-port-neoforge)");
    }

    /** A @SubscribeEvent method of the translation's table, called on its target (none when it is static). */
    private record Subscriber(int id, Object target) implements Consumer<Object> {
        @Override
        public void accept(Object event) {
            subscriberCall(id, target, event);
        }
    }

    @Override
    public <T extends Event> void addListener(Consumer<T> listener) {
        addListener(EventPriority.NORMAL, false, null, listener);
    }

    @Override
    public <T extends Event> void addListener(Class<T> type, Consumer<T> listener) {
        addListener(EventPriority.NORMAL, false, type, listener);
    }

    @Override
    public <T extends Event> void addListener(EventPriority priority, Consumer<T> listener) {
        addListener(priority, false, null, listener);
    }

    @Override
    public <T extends Event> void addListener(EventPriority priority, Class<T> type, Consumer<T> listener) {
        addListener(priority, false, type, listener);
    }

    @Override
    public <T extends Event> void addListener(EventPriority priority, boolean receiveCanceled, Consumer<T> listener) {
        addListener(priority, receiveCanceled, null, listener);
    }

    @Override
    public <T extends Event> void addListener(EventPriority priority, boolean receiveCanceled, Class<T> type, Consumer<T> listener) {
        entries.add(new Entry(new Listener(priority, receiveCanceled, type, listener), null, ++groups));
        steps = Map.of();
    }

    @Override
    public <T extends Event> void addListener(boolean receiveCanceled, Consumer<T> listener) {
        addListener(EventPriority.NORMAL, receiveCanceled, null, listener);
    }

    @Override
    public <T extends Event> void addListener(boolean receiveCanceled, Class<T> type, Consumer<T> listener) {
        addListener(EventPriority.NORMAL, receiveCanceled, type, listener);
    }

    /**
     * A target registered loses its listeners (observed); nothing was registered as it: nothing. Not modelled, and
     * refused: a listener given to addListener taken away by unregistering it.
     */
    @Override
    public void unregister(Object target) {
        Integer group = targets.remove(target);
        if (group != null) {
            entries.removeIf(e -> e.group == group);
            steps = Map.of();
            return;
        }
        for (Entry e : entries) {
            if (e.target == null && e.listener.consumer() == target) {
                throw new UnsupportedOperationException("unregistering a listener given to addListener isn't modelled (horizon-port-neoforge)");
            }
        }
    }

    /**
     * The event to its listeners as NeoForge's bus gives it (observed): by priority, HIGHEST first; at each, the
     * listeners of the event's own class, then of its superclass, and so on up to Event's, each in the order given; once
     * one cancelled it (ICancellableEvent), only those that take cancelled events. Two methods of one registration
     * listening to the same class at the same priority have no order to know (NeoForge's is getDeclaredMethods'): the
     * post refuses there.
     */
    @Override
    public <T extends Event> T post(T event) {
        for (EventPriority priority : PRIORITIES) post(priority, event, null);
        return event;
    }

    @Override
    public <T extends Event> T post(EventPriority priority, T event) {
        return post(priority, event, null);
    }

    /**
     * Not NeoForge's: post, except that a listener which throws an UnsupportedOperationException (what the translation
     * throws where it lacks a part of the game, a library or Java) is passed by and given to `refused`, and the next
     * listeners still run (one registered by its class or object named); two of one registration whose order isn't known
     * are both passed by, said once. NeoForge would stop on any listener that throws (the game's loading, its tick); here
     * such a listener stands for code that can't run yet, and stopping on it would keep the rest from running for its
     * sake (the bridge's ModifyDefaultComponentsEvent: Mekanism adds one listener per item).
     */
    public <T extends Event> T postPassingRefusals(T event, Consumer<UnsupportedOperationException> refused) {
        for (EventPriority priority : PRIORITIES) post(priority, event, refused);
        return event;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private <T extends Event> T post(EventPriority priority, T event, Consumer<UnsupportedOperationException> refused) {
        for (Step step : steps(event.getClass(), priority)) {
            Class<?> level = step.level();
            List<Entry> here = step.here();
            java.util.Set<Integer> unknown = step.unknown();
            java.util.Set<Integer> told = unknown.isEmpty() ? unknown : new java.util.HashSet<>();
            for (Entry e : here) {
                if (!unknown.contains(e.group) || !told.add(e.group)) continue;
                UnsupportedOperationException x = new UnsupportedOperationException("two @SubscribeEvent methods of " + registered(e.target) + " listen to "
                        + level.getName() + " at " + priority + ": NeoForge calls them in the order getDeclaredMethods gives, which isn't known (horizon-port-neoforge)");
                if (refused == null) throw x;
                refused.accept(x);
            }
            for (Entry e : here) {
                if (unknown.contains(e.group)) continue;
                if (event.isCanceled && !e.listener.receiveCanceled()) continue;
                if (refused == null) {
                    ((Consumer) e.listener.consumer()).accept(event);
                    continue;
                }
                try {
                    ((Consumer) e.listener.consumer()).accept(event);
                } catch (UnsupportedOperationException | LinkageError thrown) {
                    // What refuses in the initializer of a class the listener uses stops it alone too.
                    UnsupportedOperationException x = net.minecraft.HorizonRefused.behind(thrown);
                    if (x == null) throw thrown;
                    // A method registered by its class or object is named; a listener given alone says what it can.
                    refused.accept(e.listener.consumer() instanceof Subscriber s
                            ? new UnsupportedOperationException("the listener " + subscriberName(s.id()) + " refused: " + x.getMessage(), x) : x);
                }
            }
        }
        return event;
    }

    /** What a registration registered, for a message: a class, or an object of one. */
    private static String registered(Object target) {
        return target instanceof Class<?> c ? c.getName() : "an object of " + target.getClass().getName();
    }

    /** The groups with two listeners or more among these. */
    private static java.util.Set<Integer> unordered(List<Entry> here) {
        java.util.Set<Integer> seen = new java.util.HashSet<>(), twice = new java.util.HashSet<>();
        for (Entry e : here) if (!seen.add(e.group)) twice.add(e.group);
        return twice;
    }

    /** A listener's event class: given, or its lambda's (refused when that isn't known). */
    private static Class<?> typeOf(Entry e) {
        if (e.type == null) {
            e.type = eventType(e.listener.consumer());
            if (e.type == null) throw new IllegalStateException("the event class of a listener given without it isn't known (horizon-port-neoforge)");
        }
        return e.type;
    }

    /** A lambda's first parameter's class, as its site instantiates it; null for any other object (the translation's). */
    static native Class<?> eventType(Object listener);

    /**
     * The translation's table of the jar's @SubscribeEvent methods (JarRust.subscriberTables): the id of the i-th one
     * the class declares, in its class file's order; -1 past the last, and for a class that isn't the jar's.
     */
    static native int subscriber(Class<?> c, int i);

    /** Its one parameter's class; null when it hasn't one parameter of a class. */
    static native Class<?> subscriberEvent(int id);

    /** 1: static; 2: it takes cancelled events (receiveCanceled); 4 times its priority's ordinal (EventPriority). */
    static native int subscriberFlags(int id);

    /** Its class's binary name, a dot and its name. */
    static native String subscriberName(int id);

    /** The method called with the event: on target, unless it is static. */
    static native void subscriberCall(int id, Object target, Object event);

    @Override
    public void start() {}
}
