package org.apache.logging.log4j;

import org.apache.logging.log4j.util.Supplier;

/**
 * The stand-in for log4j's Logger (its public API): a message at a level, with what goes in it, what was thrown, a marker, which nothing here reads. Each says it the same way (horizonSay). Those of log4j's own messages aren't
 * modelled.
 */
public interface Logger {
    /** Not log4j's: what all the others come to. */
    void horizonSay(Level level, Object message, Object[] args, Throwable thrown);

    String getName();

    Level getLevel();

    default boolean isEnabled(Level level) {
        return level.intLevel() <= getLevel().intLevel();
    }

    default boolean isEnabled(Level level, Marker marker) {
        return isEnabled(level);
    }

    default void catching(Throwable throwable) {
        catching(Level.ERROR, throwable);
    }

    default void catching(Level level, Throwable throwable) {
        horizonSay(level, "Catching", null, throwable);
    }

    default <T extends Throwable> T throwing(T throwable) {
        return throwing(Level.ERROR, throwable);
    }

    default <T extends Throwable> T throwing(Level level, T throwable) {
        horizonSay(level, "Throwing", null, throwable);
        return throwable;
    }

    default boolean isTraceEnabled() {
        return isEnabled(Level.TRACE);
    }

    default boolean isTraceEnabled(Marker marker) {
        return isEnabled(Level.TRACE);
    }

    default void trace(String message) {
        horizonSay(Level.TRACE, message, null, null);
    }

    default void trace(String message, Throwable throwable) {
        horizonSay(Level.TRACE, message, null, throwable);
    }

    default void trace(Object message) {
        horizonSay(Level.TRACE, message, null, null);
    }

    default void trace(Object message, Throwable throwable) {
        horizonSay(Level.TRACE, message, null, throwable);
    }

    default void trace(CharSequence message) {
        horizonSay(Level.TRACE, message, null, null);
    }

    default void trace(CharSequence message, Throwable throwable) {
        horizonSay(Level.TRACE, message, null, throwable);
    }

    default void trace(String message, Object... params) {
        horizonSay(Level.TRACE, message, params, null);
    }

    default void trace(String message, Object p0) {
        horizonSay(Level.TRACE, message, new Object[] {p0}, null);
    }

    default void trace(String message, Object p0, Object p1) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1}, null);
    }

    default void trace(String message, Object p0, Object p1, Object p2) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1, p2}, null);
    }

    default void trace(String message, Object p0, Object p1, Object p2, Object p3) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1, p2, p3}, null);
    }

    default void trace(String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1, p2, p3, p4}, null);
    }

    default void trace(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1, p2, p3, p4, p5}, null);
    }

    default void trace(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1, p2, p3, p4, p5, p6}, null);
    }

    default void trace(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7}, null);
    }

    default void trace(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8}, null);
    }

    default void trace(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8, p9}, null);
    }

    default void trace(Supplier<?> supplier) {
        horizonSay(Level.TRACE, isEnabled(Level.TRACE) ? supplier.get() : null, null, null);
    }

    default void trace(Supplier<?> supplier, Throwable throwable) {
        horizonSay(Level.TRACE, isEnabled(Level.TRACE) ? supplier.get() : null, null, throwable);
    }

    default void trace(String message, Supplier<?>... params) {
        horizonSay(Level.TRACE, message, isEnabled(Level.TRACE) ? HorizonLog4jTold.of(params) : null, null);
    }

    default void trace(Marker marker, String message) {
        horizonSay(Level.TRACE, message, null, null);
    }

    default void trace(Marker marker, String message, Throwable throwable) {
        horizonSay(Level.TRACE, message, null, throwable);
    }

    default void trace(Marker marker, Object message) {
        horizonSay(Level.TRACE, message, null, null);
    }

    default void trace(Marker marker, Object message, Throwable throwable) {
        horizonSay(Level.TRACE, message, null, throwable);
    }

    default void trace(Marker marker, CharSequence message) {
        horizonSay(Level.TRACE, message, null, null);
    }

    default void trace(Marker marker, CharSequence message, Throwable throwable) {
        horizonSay(Level.TRACE, message, null, throwable);
    }

    default void trace(Marker marker, String message, Object... params) {
        horizonSay(Level.TRACE, message, params, null);
    }

    default void trace(Marker marker, String message, Object p0) {
        horizonSay(Level.TRACE, message, new Object[] {p0}, null);
    }

    default void trace(Marker marker, String message, Object p0, Object p1) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1}, null);
    }

    default void trace(Marker marker, String message, Object p0, Object p1, Object p2) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1, p2}, null);
    }

    default void trace(Marker marker, String message, Object p0, Object p1, Object p2, Object p3) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1, p2, p3}, null);
    }

    default void trace(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1, p2, p3, p4}, null);
    }

    default void trace(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1, p2, p3, p4, p5}, null);
    }

    default void trace(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1, p2, p3, p4, p5, p6}, null);
    }

    default void trace(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7}, null);
    }

    default void trace(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8}, null);
    }

    default void trace(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        horizonSay(Level.TRACE, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8, p9}, null);
    }

    default void trace(Marker marker, Supplier<?> supplier) {
        horizonSay(Level.TRACE, isEnabled(Level.TRACE) ? supplier.get() : null, null, null);
    }

    default void trace(Marker marker, Supplier<?> supplier, Throwable throwable) {
        horizonSay(Level.TRACE, isEnabled(Level.TRACE) ? supplier.get() : null, null, throwable);
    }

    default void trace(Marker marker, String message, Supplier<?>... params) {
        horizonSay(Level.TRACE, message, isEnabled(Level.TRACE) ? HorizonLog4jTold.of(params) : null, null);
    }

    default boolean isDebugEnabled() {
        return isEnabled(Level.DEBUG);
    }

    default boolean isDebugEnabled(Marker marker) {
        return isEnabled(Level.DEBUG);
    }

    default void debug(String message) {
        horizonSay(Level.DEBUG, message, null, null);
    }

    default void debug(String message, Throwable throwable) {
        horizonSay(Level.DEBUG, message, null, throwable);
    }

    default void debug(Object message) {
        horizonSay(Level.DEBUG, message, null, null);
    }

    default void debug(Object message, Throwable throwable) {
        horizonSay(Level.DEBUG, message, null, throwable);
    }

    default void debug(CharSequence message) {
        horizonSay(Level.DEBUG, message, null, null);
    }

    default void debug(CharSequence message, Throwable throwable) {
        horizonSay(Level.DEBUG, message, null, throwable);
    }

    default void debug(String message, Object... params) {
        horizonSay(Level.DEBUG, message, params, null);
    }

    default void debug(String message, Object p0) {
        horizonSay(Level.DEBUG, message, new Object[] {p0}, null);
    }

    default void debug(String message, Object p0, Object p1) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1}, null);
    }

    default void debug(String message, Object p0, Object p1, Object p2) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1, p2}, null);
    }

    default void debug(String message, Object p0, Object p1, Object p2, Object p3) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1, p2, p3}, null);
    }

    default void debug(String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1, p2, p3, p4}, null);
    }

    default void debug(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1, p2, p3, p4, p5}, null);
    }

    default void debug(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1, p2, p3, p4, p5, p6}, null);
    }

    default void debug(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7}, null);
    }

    default void debug(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8}, null);
    }

    default void debug(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8, p9}, null);
    }

    default void debug(Supplier<?> supplier) {
        horizonSay(Level.DEBUG, isEnabled(Level.DEBUG) ? supplier.get() : null, null, null);
    }

    default void debug(Supplier<?> supplier, Throwable throwable) {
        horizonSay(Level.DEBUG, isEnabled(Level.DEBUG) ? supplier.get() : null, null, throwable);
    }

    default void debug(String message, Supplier<?>... params) {
        horizonSay(Level.DEBUG, message, isEnabled(Level.DEBUG) ? HorizonLog4jTold.of(params) : null, null);
    }

    default void debug(Marker marker, String message) {
        horizonSay(Level.DEBUG, message, null, null);
    }

    default void debug(Marker marker, String message, Throwable throwable) {
        horizonSay(Level.DEBUG, message, null, throwable);
    }

    default void debug(Marker marker, Object message) {
        horizonSay(Level.DEBUG, message, null, null);
    }

    default void debug(Marker marker, Object message, Throwable throwable) {
        horizonSay(Level.DEBUG, message, null, throwable);
    }

    default void debug(Marker marker, CharSequence message) {
        horizonSay(Level.DEBUG, message, null, null);
    }

    default void debug(Marker marker, CharSequence message, Throwable throwable) {
        horizonSay(Level.DEBUG, message, null, throwable);
    }

    default void debug(Marker marker, String message, Object... params) {
        horizonSay(Level.DEBUG, message, params, null);
    }

    default void debug(Marker marker, String message, Object p0) {
        horizonSay(Level.DEBUG, message, new Object[] {p0}, null);
    }

    default void debug(Marker marker, String message, Object p0, Object p1) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1}, null);
    }

    default void debug(Marker marker, String message, Object p0, Object p1, Object p2) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1, p2}, null);
    }

    default void debug(Marker marker, String message, Object p0, Object p1, Object p2, Object p3) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1, p2, p3}, null);
    }

    default void debug(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1, p2, p3, p4}, null);
    }

    default void debug(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1, p2, p3, p4, p5}, null);
    }

    default void debug(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1, p2, p3, p4, p5, p6}, null);
    }

    default void debug(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7}, null);
    }

    default void debug(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8}, null);
    }

    default void debug(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        horizonSay(Level.DEBUG, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8, p9}, null);
    }

    default void debug(Marker marker, Supplier<?> supplier) {
        horizonSay(Level.DEBUG, isEnabled(Level.DEBUG) ? supplier.get() : null, null, null);
    }

    default void debug(Marker marker, Supplier<?> supplier, Throwable throwable) {
        horizonSay(Level.DEBUG, isEnabled(Level.DEBUG) ? supplier.get() : null, null, throwable);
    }

    default void debug(Marker marker, String message, Supplier<?>... params) {
        horizonSay(Level.DEBUG, message, isEnabled(Level.DEBUG) ? HorizonLog4jTold.of(params) : null, null);
    }

    default boolean isInfoEnabled() {
        return isEnabled(Level.INFO);
    }

    default boolean isInfoEnabled(Marker marker) {
        return isEnabled(Level.INFO);
    }

    default void info(String message) {
        horizonSay(Level.INFO, message, null, null);
    }

    default void info(String message, Throwable throwable) {
        horizonSay(Level.INFO, message, null, throwable);
    }

    default void info(Object message) {
        horizonSay(Level.INFO, message, null, null);
    }

    default void info(Object message, Throwable throwable) {
        horizonSay(Level.INFO, message, null, throwable);
    }

    default void info(CharSequence message) {
        horizonSay(Level.INFO, message, null, null);
    }

    default void info(CharSequence message, Throwable throwable) {
        horizonSay(Level.INFO, message, null, throwable);
    }

    default void info(String message, Object... params) {
        horizonSay(Level.INFO, message, params, null);
    }

    default void info(String message, Object p0) {
        horizonSay(Level.INFO, message, new Object[] {p0}, null);
    }

    default void info(String message, Object p0, Object p1) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1}, null);
    }

    default void info(String message, Object p0, Object p1, Object p2) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1, p2}, null);
    }

    default void info(String message, Object p0, Object p1, Object p2, Object p3) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1, p2, p3}, null);
    }

    default void info(String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1, p2, p3, p4}, null);
    }

    default void info(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1, p2, p3, p4, p5}, null);
    }

    default void info(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1, p2, p3, p4, p5, p6}, null);
    }

    default void info(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7}, null);
    }

    default void info(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8}, null);
    }

    default void info(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8, p9}, null);
    }

    default void info(Supplier<?> supplier) {
        horizonSay(Level.INFO, isEnabled(Level.INFO) ? supplier.get() : null, null, null);
    }

    default void info(Supplier<?> supplier, Throwable throwable) {
        horizonSay(Level.INFO, isEnabled(Level.INFO) ? supplier.get() : null, null, throwable);
    }

    default void info(String message, Supplier<?>... params) {
        horizonSay(Level.INFO, message, isEnabled(Level.INFO) ? HorizonLog4jTold.of(params) : null, null);
    }

    default void info(Marker marker, String message) {
        horizonSay(Level.INFO, message, null, null);
    }

    default void info(Marker marker, String message, Throwable throwable) {
        horizonSay(Level.INFO, message, null, throwable);
    }

    default void info(Marker marker, Object message) {
        horizonSay(Level.INFO, message, null, null);
    }

    default void info(Marker marker, Object message, Throwable throwable) {
        horizonSay(Level.INFO, message, null, throwable);
    }

    default void info(Marker marker, CharSequence message) {
        horizonSay(Level.INFO, message, null, null);
    }

    default void info(Marker marker, CharSequence message, Throwable throwable) {
        horizonSay(Level.INFO, message, null, throwable);
    }

    default void info(Marker marker, String message, Object... params) {
        horizonSay(Level.INFO, message, params, null);
    }

    default void info(Marker marker, String message, Object p0) {
        horizonSay(Level.INFO, message, new Object[] {p0}, null);
    }

    default void info(Marker marker, String message, Object p0, Object p1) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1}, null);
    }

    default void info(Marker marker, String message, Object p0, Object p1, Object p2) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1, p2}, null);
    }

    default void info(Marker marker, String message, Object p0, Object p1, Object p2, Object p3) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1, p2, p3}, null);
    }

    default void info(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1, p2, p3, p4}, null);
    }

    default void info(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1, p2, p3, p4, p5}, null);
    }

    default void info(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1, p2, p3, p4, p5, p6}, null);
    }

    default void info(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7}, null);
    }

    default void info(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8}, null);
    }

    default void info(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        horizonSay(Level.INFO, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8, p9}, null);
    }

    default void info(Marker marker, Supplier<?> supplier) {
        horizonSay(Level.INFO, isEnabled(Level.INFO) ? supplier.get() : null, null, null);
    }

    default void info(Marker marker, Supplier<?> supplier, Throwable throwable) {
        horizonSay(Level.INFO, isEnabled(Level.INFO) ? supplier.get() : null, null, throwable);
    }

    default void info(Marker marker, String message, Supplier<?>... params) {
        horizonSay(Level.INFO, message, isEnabled(Level.INFO) ? HorizonLog4jTold.of(params) : null, null);
    }

    default boolean isWarnEnabled() {
        return isEnabled(Level.WARN);
    }

    default boolean isWarnEnabled(Marker marker) {
        return isEnabled(Level.WARN);
    }

    default void warn(String message) {
        horizonSay(Level.WARN, message, null, null);
    }

    default void warn(String message, Throwable throwable) {
        horizonSay(Level.WARN, message, null, throwable);
    }

    default void warn(Object message) {
        horizonSay(Level.WARN, message, null, null);
    }

    default void warn(Object message, Throwable throwable) {
        horizonSay(Level.WARN, message, null, throwable);
    }

    default void warn(CharSequence message) {
        horizonSay(Level.WARN, message, null, null);
    }

    default void warn(CharSequence message, Throwable throwable) {
        horizonSay(Level.WARN, message, null, throwable);
    }

    default void warn(String message, Object... params) {
        horizonSay(Level.WARN, message, params, null);
    }

    default void warn(String message, Object p0) {
        horizonSay(Level.WARN, message, new Object[] {p0}, null);
    }

    default void warn(String message, Object p0, Object p1) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1}, null);
    }

    default void warn(String message, Object p0, Object p1, Object p2) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1, p2}, null);
    }

    default void warn(String message, Object p0, Object p1, Object p2, Object p3) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1, p2, p3}, null);
    }

    default void warn(String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1, p2, p3, p4}, null);
    }

    default void warn(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1, p2, p3, p4, p5}, null);
    }

    default void warn(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1, p2, p3, p4, p5, p6}, null);
    }

    default void warn(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7}, null);
    }

    default void warn(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8}, null);
    }

    default void warn(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8, p9}, null);
    }

    default void warn(Supplier<?> supplier) {
        horizonSay(Level.WARN, isEnabled(Level.WARN) ? supplier.get() : null, null, null);
    }

    default void warn(Supplier<?> supplier, Throwable throwable) {
        horizonSay(Level.WARN, isEnabled(Level.WARN) ? supplier.get() : null, null, throwable);
    }

    default void warn(String message, Supplier<?>... params) {
        horizonSay(Level.WARN, message, isEnabled(Level.WARN) ? HorizonLog4jTold.of(params) : null, null);
    }

    default void warn(Marker marker, String message) {
        horizonSay(Level.WARN, message, null, null);
    }

    default void warn(Marker marker, String message, Throwable throwable) {
        horizonSay(Level.WARN, message, null, throwable);
    }

    default void warn(Marker marker, Object message) {
        horizonSay(Level.WARN, message, null, null);
    }

    default void warn(Marker marker, Object message, Throwable throwable) {
        horizonSay(Level.WARN, message, null, throwable);
    }

    default void warn(Marker marker, CharSequence message) {
        horizonSay(Level.WARN, message, null, null);
    }

    default void warn(Marker marker, CharSequence message, Throwable throwable) {
        horizonSay(Level.WARN, message, null, throwable);
    }

    default void warn(Marker marker, String message, Object... params) {
        horizonSay(Level.WARN, message, params, null);
    }

    default void warn(Marker marker, String message, Object p0) {
        horizonSay(Level.WARN, message, new Object[] {p0}, null);
    }

    default void warn(Marker marker, String message, Object p0, Object p1) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1}, null);
    }

    default void warn(Marker marker, String message, Object p0, Object p1, Object p2) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1, p2}, null);
    }

    default void warn(Marker marker, String message, Object p0, Object p1, Object p2, Object p3) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1, p2, p3}, null);
    }

    default void warn(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1, p2, p3, p4}, null);
    }

    default void warn(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1, p2, p3, p4, p5}, null);
    }

    default void warn(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1, p2, p3, p4, p5, p6}, null);
    }

    default void warn(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7}, null);
    }

    default void warn(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8}, null);
    }

    default void warn(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        horizonSay(Level.WARN, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8, p9}, null);
    }

    default void warn(Marker marker, Supplier<?> supplier) {
        horizonSay(Level.WARN, isEnabled(Level.WARN) ? supplier.get() : null, null, null);
    }

    default void warn(Marker marker, Supplier<?> supplier, Throwable throwable) {
        horizonSay(Level.WARN, isEnabled(Level.WARN) ? supplier.get() : null, null, throwable);
    }

    default void warn(Marker marker, String message, Supplier<?>... params) {
        horizonSay(Level.WARN, message, isEnabled(Level.WARN) ? HorizonLog4jTold.of(params) : null, null);
    }

    default boolean isErrorEnabled() {
        return isEnabled(Level.ERROR);
    }

    default boolean isErrorEnabled(Marker marker) {
        return isEnabled(Level.ERROR);
    }

    default void error(String message) {
        horizonSay(Level.ERROR, message, null, null);
    }

    default void error(String message, Throwable throwable) {
        horizonSay(Level.ERROR, message, null, throwable);
    }

    default void error(Object message) {
        horizonSay(Level.ERROR, message, null, null);
    }

    default void error(Object message, Throwable throwable) {
        horizonSay(Level.ERROR, message, null, throwable);
    }

    default void error(CharSequence message) {
        horizonSay(Level.ERROR, message, null, null);
    }

    default void error(CharSequence message, Throwable throwable) {
        horizonSay(Level.ERROR, message, null, throwable);
    }

    default void error(String message, Object... params) {
        horizonSay(Level.ERROR, message, params, null);
    }

    default void error(String message, Object p0) {
        horizonSay(Level.ERROR, message, new Object[] {p0}, null);
    }

    default void error(String message, Object p0, Object p1) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1}, null);
    }

    default void error(String message, Object p0, Object p1, Object p2) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1, p2}, null);
    }

    default void error(String message, Object p0, Object p1, Object p2, Object p3) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1, p2, p3}, null);
    }

    default void error(String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1, p2, p3, p4}, null);
    }

    default void error(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1, p2, p3, p4, p5}, null);
    }

    default void error(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1, p2, p3, p4, p5, p6}, null);
    }

    default void error(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7}, null);
    }

    default void error(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8}, null);
    }

    default void error(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8, p9}, null);
    }

    default void error(Supplier<?> supplier) {
        horizonSay(Level.ERROR, isEnabled(Level.ERROR) ? supplier.get() : null, null, null);
    }

    default void error(Supplier<?> supplier, Throwable throwable) {
        horizonSay(Level.ERROR, isEnabled(Level.ERROR) ? supplier.get() : null, null, throwable);
    }

    default void error(String message, Supplier<?>... params) {
        horizonSay(Level.ERROR, message, isEnabled(Level.ERROR) ? HorizonLog4jTold.of(params) : null, null);
    }

    default void error(Marker marker, String message) {
        horizonSay(Level.ERROR, message, null, null);
    }

    default void error(Marker marker, String message, Throwable throwable) {
        horizonSay(Level.ERROR, message, null, throwable);
    }

    default void error(Marker marker, Object message) {
        horizonSay(Level.ERROR, message, null, null);
    }

    default void error(Marker marker, Object message, Throwable throwable) {
        horizonSay(Level.ERROR, message, null, throwable);
    }

    default void error(Marker marker, CharSequence message) {
        horizonSay(Level.ERROR, message, null, null);
    }

    default void error(Marker marker, CharSequence message, Throwable throwable) {
        horizonSay(Level.ERROR, message, null, throwable);
    }

    default void error(Marker marker, String message, Object... params) {
        horizonSay(Level.ERROR, message, params, null);
    }

    default void error(Marker marker, String message, Object p0) {
        horizonSay(Level.ERROR, message, new Object[] {p0}, null);
    }

    default void error(Marker marker, String message, Object p0, Object p1) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1}, null);
    }

    default void error(Marker marker, String message, Object p0, Object p1, Object p2) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1, p2}, null);
    }

    default void error(Marker marker, String message, Object p0, Object p1, Object p2, Object p3) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1, p2, p3}, null);
    }

    default void error(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1, p2, p3, p4}, null);
    }

    default void error(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1, p2, p3, p4, p5}, null);
    }

    default void error(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1, p2, p3, p4, p5, p6}, null);
    }

    default void error(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7}, null);
    }

    default void error(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8}, null);
    }

    default void error(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        horizonSay(Level.ERROR, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8, p9}, null);
    }

    default void error(Marker marker, Supplier<?> supplier) {
        horizonSay(Level.ERROR, isEnabled(Level.ERROR) ? supplier.get() : null, null, null);
    }

    default void error(Marker marker, Supplier<?> supplier, Throwable throwable) {
        horizonSay(Level.ERROR, isEnabled(Level.ERROR) ? supplier.get() : null, null, throwable);
    }

    default void error(Marker marker, String message, Supplier<?>... params) {
        horizonSay(Level.ERROR, message, isEnabled(Level.ERROR) ? HorizonLog4jTold.of(params) : null, null);
    }

    default boolean isFatalEnabled() {
        return isEnabled(Level.FATAL);
    }

    default boolean isFatalEnabled(Marker marker) {
        return isEnabled(Level.FATAL);
    }

    default void fatal(String message) {
        horizonSay(Level.FATAL, message, null, null);
    }

    default void fatal(String message, Throwable throwable) {
        horizonSay(Level.FATAL, message, null, throwable);
    }

    default void fatal(Object message) {
        horizonSay(Level.FATAL, message, null, null);
    }

    default void fatal(Object message, Throwable throwable) {
        horizonSay(Level.FATAL, message, null, throwable);
    }

    default void fatal(CharSequence message) {
        horizonSay(Level.FATAL, message, null, null);
    }

    default void fatal(CharSequence message, Throwable throwable) {
        horizonSay(Level.FATAL, message, null, throwable);
    }

    default void fatal(String message, Object... params) {
        horizonSay(Level.FATAL, message, params, null);
    }

    default void fatal(String message, Object p0) {
        horizonSay(Level.FATAL, message, new Object[] {p0}, null);
    }

    default void fatal(String message, Object p0, Object p1) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1}, null);
    }

    default void fatal(String message, Object p0, Object p1, Object p2) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1, p2}, null);
    }

    default void fatal(String message, Object p0, Object p1, Object p2, Object p3) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1, p2, p3}, null);
    }

    default void fatal(String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1, p2, p3, p4}, null);
    }

    default void fatal(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1, p2, p3, p4, p5}, null);
    }

    default void fatal(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1, p2, p3, p4, p5, p6}, null);
    }

    default void fatal(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7}, null);
    }

    default void fatal(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8}, null);
    }

    default void fatal(String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8, p9}, null);
    }

    default void fatal(Supplier<?> supplier) {
        horizonSay(Level.FATAL, isEnabled(Level.FATAL) ? supplier.get() : null, null, null);
    }

    default void fatal(Supplier<?> supplier, Throwable throwable) {
        horizonSay(Level.FATAL, isEnabled(Level.FATAL) ? supplier.get() : null, null, throwable);
    }

    default void fatal(String message, Supplier<?>... params) {
        horizonSay(Level.FATAL, message, isEnabled(Level.FATAL) ? HorizonLog4jTold.of(params) : null, null);
    }

    default void fatal(Marker marker, String message) {
        horizonSay(Level.FATAL, message, null, null);
    }

    default void fatal(Marker marker, String message, Throwable throwable) {
        horizonSay(Level.FATAL, message, null, throwable);
    }

    default void fatal(Marker marker, Object message) {
        horizonSay(Level.FATAL, message, null, null);
    }

    default void fatal(Marker marker, Object message, Throwable throwable) {
        horizonSay(Level.FATAL, message, null, throwable);
    }

    default void fatal(Marker marker, CharSequence message) {
        horizonSay(Level.FATAL, message, null, null);
    }

    default void fatal(Marker marker, CharSequence message, Throwable throwable) {
        horizonSay(Level.FATAL, message, null, throwable);
    }

    default void fatal(Marker marker, String message, Object... params) {
        horizonSay(Level.FATAL, message, params, null);
    }

    default void fatal(Marker marker, String message, Object p0) {
        horizonSay(Level.FATAL, message, new Object[] {p0}, null);
    }

    default void fatal(Marker marker, String message, Object p0, Object p1) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1}, null);
    }

    default void fatal(Marker marker, String message, Object p0, Object p1, Object p2) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1, p2}, null);
    }

    default void fatal(Marker marker, String message, Object p0, Object p1, Object p2, Object p3) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1, p2, p3}, null);
    }

    default void fatal(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1, p2, p3, p4}, null);
    }

    default void fatal(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1, p2, p3, p4, p5}, null);
    }

    default void fatal(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1, p2, p3, p4, p5, p6}, null);
    }

    default void fatal(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7}, null);
    }

    default void fatal(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8}, null);
    }

    default void fatal(Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        horizonSay(Level.FATAL, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8, p9}, null);
    }

    default void fatal(Marker marker, Supplier<?> supplier) {
        horizonSay(Level.FATAL, isEnabled(Level.FATAL) ? supplier.get() : null, null, null);
    }

    default void fatal(Marker marker, Supplier<?> supplier, Throwable throwable) {
        horizonSay(Level.FATAL, isEnabled(Level.FATAL) ? supplier.get() : null, null, throwable);
    }

    default void fatal(Marker marker, String message, Supplier<?>... params) {
        horizonSay(Level.FATAL, message, isEnabled(Level.FATAL) ? HorizonLog4jTold.of(params) : null, null);
    }

    default void log(Level level, String message) {
        horizonSay(level, message, null, null);
    }

    default void log(Level level, String message, Throwable throwable) {
        horizonSay(level, message, null, throwable);
    }

    default void log(Level level, Object message) {
        horizonSay(level, message, null, null);
    }

    default void log(Level level, Object message, Throwable throwable) {
        horizonSay(level, message, null, throwable);
    }

    default void log(Level level, CharSequence message) {
        horizonSay(level, message, null, null);
    }

    default void log(Level level, CharSequence message, Throwable throwable) {
        horizonSay(level, message, null, throwable);
    }

    default void log(Level level, String message, Object... params) {
        horizonSay(level, message, params, null);
    }

    default void log(Level level, String message, Object p0) {
        horizonSay(level, message, new Object[] {p0}, null);
    }

    default void log(Level level, String message, Object p0, Object p1) {
        horizonSay(level, message, new Object[] {p0, p1}, null);
    }

    default void log(Level level, String message, Object p0, Object p1, Object p2) {
        horizonSay(level, message, new Object[] {p0, p1, p2}, null);
    }

    default void log(Level level, String message, Object p0, Object p1, Object p2, Object p3) {
        horizonSay(level, message, new Object[] {p0, p1, p2, p3}, null);
    }

    default void log(Level level, String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        horizonSay(level, message, new Object[] {p0, p1, p2, p3, p4}, null);
    }

    default void log(Level level, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        horizonSay(level, message, new Object[] {p0, p1, p2, p3, p4, p5}, null);
    }

    default void log(Level level, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        horizonSay(level, message, new Object[] {p0, p1, p2, p3, p4, p5, p6}, null);
    }

    default void log(Level level, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        horizonSay(level, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7}, null);
    }

    default void log(Level level, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        horizonSay(level, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8}, null);
    }

    default void log(Level level, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        horizonSay(level, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8, p9}, null);
    }

    default void log(Level level, Supplier<?> supplier) {
        horizonSay(level, isEnabled(level) ? supplier.get() : null, null, null);
    }

    default void log(Level level, Supplier<?> supplier, Throwable throwable) {
        horizonSay(level, isEnabled(level) ? supplier.get() : null, null, throwable);
    }

    default void log(Level level, String message, Supplier<?>... params) {
        horizonSay(level, message, isEnabled(level) ? HorizonLog4jTold.of(params) : null, null);
    }

    default void log(Level level, Marker marker, String message) {
        horizonSay(level, message, null, null);
    }

    default void log(Level level, Marker marker, String message, Throwable throwable) {
        horizonSay(level, message, null, throwable);
    }

    default void log(Level level, Marker marker, Object message) {
        horizonSay(level, message, null, null);
    }

    default void log(Level level, Marker marker, Object message, Throwable throwable) {
        horizonSay(level, message, null, throwable);
    }

    default void log(Level level, Marker marker, CharSequence message) {
        horizonSay(level, message, null, null);
    }

    default void log(Level level, Marker marker, CharSequence message, Throwable throwable) {
        horizonSay(level, message, null, throwable);
    }

    default void log(Level level, Marker marker, String message, Object... params) {
        horizonSay(level, message, params, null);
    }

    default void log(Level level, Marker marker, String message, Object p0) {
        horizonSay(level, message, new Object[] {p0}, null);
    }

    default void log(Level level, Marker marker, String message, Object p0, Object p1) {
        horizonSay(level, message, new Object[] {p0, p1}, null);
    }

    default void log(Level level, Marker marker, String message, Object p0, Object p1, Object p2) {
        horizonSay(level, message, new Object[] {p0, p1, p2}, null);
    }

    default void log(Level level, Marker marker, String message, Object p0, Object p1, Object p2, Object p3) {
        horizonSay(level, message, new Object[] {p0, p1, p2, p3}, null);
    }

    default void log(Level level, Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4) {
        horizonSay(level, message, new Object[] {p0, p1, p2, p3, p4}, null);
    }

    default void log(Level level, Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5) {
        horizonSay(level, message, new Object[] {p0, p1, p2, p3, p4, p5}, null);
    }

    default void log(Level level, Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6) {
        horizonSay(level, message, new Object[] {p0, p1, p2, p3, p4, p5, p6}, null);
    }

    default void log(Level level, Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7) {
        horizonSay(level, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7}, null);
    }

    default void log(Level level, Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8) {
        horizonSay(level, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8}, null);
    }

    default void log(Level level, Marker marker, String message, Object p0, Object p1, Object p2, Object p3, Object p4, Object p5, Object p6, Object p7, Object p8, Object p9) {
        horizonSay(level, message, new Object[] {p0, p1, p2, p3, p4, p5, p6, p7, p8, p9}, null);
    }

    default void log(Level level, Marker marker, Supplier<?> supplier) {
        horizonSay(level, isEnabled(level) ? supplier.get() : null, null, null);
    }

    default void log(Level level, Marker marker, Supplier<?> supplier, Throwable throwable) {
        horizonSay(level, isEnabled(level) ? supplier.get() : null, null, throwable);
    }

    default void log(Level level, Marker marker, String message, Supplier<?>... params) {
        horizonSay(level, message, isEnabled(level) ? HorizonLog4jTold.of(params) : null, null);
    }
}
