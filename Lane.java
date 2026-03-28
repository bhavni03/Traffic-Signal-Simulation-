package com.trafficsim.model;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Represents a single lane at an intersection.
 * Maintains a queue of waiting vehicles and tracks statistics
 * such as total vehicles passed and average wait time.
 */
public class Lane {
    private final String direction;
    private final Queue<Vehicle> vehicleQueue;
    private final List<Vehicle> passedVehicles;

    public Lane(String direction) {
        this.direction = direction;
        this.vehicleQueue = new LinkedList<>();
        this.passedVehicles = new ArrayList<>();
    }

    public String getDirection() { return direction; }
    public int getQueueSize() { return vehicleQueue.size(); }
    public int getTotalPassed() { return passedVehicles.size(); }

    /** Adds a vehicle to this lane's waiting queue. */
    public void enqueue(Vehicle vehicle) {
        vehicleQueue.add(vehicle);
    }

    /**
     * Releases up to {@code slots} worth of vehicles (accounting for slot weight).
     * Heavy vehicles (Bus, Truck) consume 2 slots.
     *
     * @param slots   available capacity for this GREEN phase
     * @param tick    current simulation tick (for wait-time tracking)
     * @return        list of vehicles that passed
     */
    public List<Vehicle> releaseVehicles(int slots, long tick) {
        List<Vehicle> released = new ArrayList<>();
        int used = 0;
        while (!vehicleQueue.isEmpty()) {
            Vehicle next = vehicleQueue.peek();
            int weight = next.getType().getSlotWeight();
            if (used + weight > slots) break;
            vehicleQueue.poll();
            next.markPassed(tick);
            passedVehicles.add(next);
            released.add(next);
            used += weight;
        }
        return released;
    }

    /**
     * Computes the average wait time of all vehicles that have passed through.
     * @return average wait time in ticks, or 0 if none have passed
     */
    public double getAverageWaitTime() {
        if (passedVehicles.isEmpty()) return 0;
        return passedVehicles.stream()
                .mapToLong(Vehicle::getWaitTime)
                .average()
                .orElse(0);
    }

    public void printStatus(String prefix) {
        System.out.printf("%s[%s] Waiting: %d | Passed: %d | Avg wait: %.1f ticks%n",
                prefix, direction, getQueueSize(), getTotalPassed(), getAverageWaitTime());
    }
}
