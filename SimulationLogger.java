package com.trafficsim.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Lightweight logger for simulation events.
 * Stores events in memory and can print a filtered summary.
 */
public class SimulationLogger {
    public enum Level { INFO, WARN, EVENT, ERROR }

    public static class LogEntry {
        public final long tick;
        public final Level level;
        public final String message;
        public final LocalDateTime timestamp;

        public LogEntry(long tick, Level level, String message) {
            this.tick = tick;
            this.level = level;
            this.message = message;
            this.timestamp = LocalDateTime.now();
        }

        @Override
        public String toString() {
            return String.format("[%s][Tick %3d][%-5s] %s",
                    timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                    tick, level, message);
        }
    }

    private final List<LogEntry> entries = new ArrayList<>();

    public void log(long tick, Level level, String message) {
        entries.add(new LogEntry(tick, level, message));
    }

    public void info(long tick, String message)  { log(tick, Level.INFO, message); }
    public void warn(long tick, String message)  { log(tick, Level.WARN, message); }
    public void event(long tick, String message) { log(tick, Level.EVENT, message); }

    public List<LogEntry> getEntries() { return entries; }

    public void printAll() {
        entries.forEach(System.out::println);
    }

    public void printByLevel(Level level) {
        entries.stream()
               .filter(e -> e.level == level)
               .forEach(System.out::println);
    }
}
