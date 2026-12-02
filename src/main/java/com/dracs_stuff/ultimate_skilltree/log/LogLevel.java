package com.dracs_stuff.ultimate_skilltree.log;

import java.util.Optional;

public enum LogLevel {
    DEBUG,
    INFO,
    WARN,
    ERROR;

    public boolean isAtLeast(LogLevel other) {return ordinal() >= other.ordinal();}

    public static Optional<LogLevel> byName(String name) {
        for (LogLevel level : values()) {
            if (level.name().equalsIgnoreCase(name)) {return Optional.of(level);}
        }
        return Optional.empty();
    }
}
