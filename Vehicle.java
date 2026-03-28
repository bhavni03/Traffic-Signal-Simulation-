package com.trafficsim.model;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a single vehicle in the simulation.
 * Thread-safe ID generation via AtomicInteger.
 */
public class Vehicle {
    private static final AtomicInteger ID_COUNTER = new AtomicInteger(1);

    private final int id;
    private final VehicleType type;
    private final String direction;
    private final long arrivalTick;
    private long departureTick;
    private boolean passed;

    public Vehicle(VehicleType type, String direction, long arrivalTick) {
        this.id = ID_COUNTER.getAndIncrement();
        this.type = type;
        this.direction = direction;
        this.arrivalTick = arrivalTick;
        this.passed = false;
        this.departureTick = -1;
    }

    public int getId() { return id; }
    public VehicleType getType() { return type; }
    public String getDirection() { return direction; }
    public long getArrivalTick() { return arrivalTick; }
    public long getDepartureTick() { return departureTick; }
    public boolean hasPassed() { return passed; }

    public void markPassed(long departureTick) {
        this.passed = true;
        this.departureTick = departureTick;
    }

    /** Returns how long this vehicle waited in queue (ticks). */
    public long getWaitTime() {
        return passed ? departureTick - arrivalTick : -1;
    }

    @Override
    public String toString() {
        return String.format("Vehicle#%d[%s, %s]", id, type.getDisplayName(), direction);
    }
}
