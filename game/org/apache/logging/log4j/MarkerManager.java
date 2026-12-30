package org.apache.logging.log4j;

import java.util.concurrent.ConcurrentHashMap;

/** The stand-in for log4j's MarkerManager: one marker for each name. */
public final class MarkerManager {
    private static final ConcurrentHashMap<String, Marker> MARKERS = new ConcurrentHashMap<>();

    private MarkerManager() {}

    public static void clear() {
        MARKERS.clear();
    }

    public static boolean exists(String key) {
        return MARKERS.containsKey(key);
    }

    public static Marker getMarker(String name) {
        return MARKERS.computeIfAbsent(name, HorizonMarker::new);
    }
}
