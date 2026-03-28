package com.trafficsim.model;

/**
 * Types of vehicles that can appear in the simulation.
 * Each type has a weight factor affecting how many "slots"
 * it occupies when passing through a GREEN phase.
 */
public enum VehicleType {
    CAR("Car", 1),
    MOTORCYCLE("Motorcycle", 1),
    AUTO("Auto-Rickshaw", 1),
    BUS("Bus", 2),
    TRUCK("Truck", 2),
    EMERGENCY("Emergency", 0); // Emergency vehicles bypass the queue

    private final String displayName;
    private final int slotWeight;

    VehicleType(String displayName, int slotWeight) {
        this.displayName = displayName;
        this.slotWeight = slotWeight;
    }

    public String getDisplayName() { return displayName; }
    public int getSlotWeight() { return slotWeight; }

    @Override
    public String toString() { return displayName; }
}
