package org.apache.logging.log4j;

import com.mojang.logging.HorizonLogger;
import org.slf4j.helpers.MessageFormatter;

/** Not log4j's: the logger LogManager gives, which writes as slf4j's does here (HorizonLogger): info, warn, error and fatal to Horizon's output, the rest nowhere. */
final class HorizonLog4j implements Logger {
    private static final HorizonLogger OUT = new HorizonLogger();
    private final String name;

    HorizonLog4j(String name) {
        this.name = name;
    }

    @Override
    public void horizonSay(Level level, Object message, Object[] args, Throwable thrown) {
        if (level.intLevel() > Level.INFO.intLevel() || level == Level.OFF) return;
        org.slf4j.helpers.FormattingTuple told = MessageFormatter.arrayFormat(String.valueOf(message), args);
        Throwable why = thrown != null ? thrown : told.getThrowable();
        if (level == Level.INFO) OUT.info(told.getMessage(), why);
        else if (level == Level.WARN) OUT.warn(told.getMessage(), why);
        else OUT.error(told.getMessage(), why);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public Level getLevel() {
        return Level.INFO;
    }
}
