package com.trafficsim.util;

/**
 * Central configuration for the simulation.
 * Modify these constants to tune simulation behaviour without touching logic.
 */
public final class SimulationConfig {
    private SimulationConfig() {} // utility class, no instantiation

    // Simulation runtime
    public static final int DEFAULT_TICKS       = 120; // seconds to simulate
    public static final String INTERSECTION_NAME = "MG Road & Station Road";

    // Adaptive signal bounds
    public static final int MIN_GREEN_DURATION   = 10;
    public static final int MAX_GREEN_DURATION   = 45;
    public static final int DEFAULT_GREEN        = 25;
    public static final int DEFAULT_YELLOW       = 5;
    public static final int DEFAULT_RED          = 30;

    // Queue thresholds for adaptive timing
    public static final int HIGH_QUEUE_THRESHOLD = 8;
    public static final int LOW_QUEUE_THRESHOLD  = 2;

    // Vehicle flow
    public static final int BASE_VEHICLE_SLOTS   = 5;  // vehicles per GREEN phase
    public static final int VEHICLE_SPAWN_INTERVAL = 4; // ticks between spawn events
    public static final int EMERGENCY_INTERVAL   = 20;  // ticks between emergency spawns
}
