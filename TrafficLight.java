package com.trafficsim.model;

/**
 * Represents the three states of a traffic signal.
 * Each state has a default duration (in seconds) used as a baseline
 * before adaptive timing adjustments are applied.
 */
public enum TrafficLight {
    RED("RED", 30),
    YELLOW("YELLOW", 5),
    GREEN("GREEN", 25);

    private final String color;
    private final int defaultDuration;

    TrafficLight(String color, int defaultDuration) {
        this.color = color;
        this.defaultDuration = defaultDuration;
    }

    public String getColor() { return color; }
    public int getDefaultDuration() { return defaultDuration; }

    /** Returns the next signal in the standard cycle: GREEN → YELLOW → RED → GREEN */
    public TrafficLight next() {
        switch (this) {
            case RED:    return GREEN;
            case GREEN:  return YELLOW;
            case YELLOW: return RED;
            default:     return RED;
        }
    }

    @Override
    public String toString() {
        return color;
    }
}
