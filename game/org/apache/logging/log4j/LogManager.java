package org.apache.logging.log4j;

/** The stand-in for log4j's LogManager: loggers by their names, all of which write to Horizon's output (HorizonLog4j). */
public class LogManager {
    public static final String ROOT_LOGGER_NAME = "";

    protected LogManager() {}

    /** Its caller's: which one isn't known here, nor written. */
    public static Logger getLogger() {
        return getLogger("");
    }

    public static Logger getLogger(Class<?> clazz) {
        return getLogger(clazz == null ? "" : clazz.getCanonicalName() != null ? clazz.getCanonicalName() : clazz.getName());
    }

    public static Logger getLogger(Object value) {
        return getLogger(value == null ? null : value.getClass());
    }

    public static Logger getLogger(String name) {
        return new HorizonLog4j(name == null ? "" : name);
    }

    public static Logger getRootLogger() {
        return getLogger(ROOT_LOGGER_NAME);
    }
}
