package com.trafficsim.controller;

import com.trafficsim.model.Lane;
import com.trafficsim.model.TrafficLight;
import com.trafficsim.model.Vehicle;

import java.util.List;

/**
 * Controls a single traffic signal with ADAPTIVE TIMING.
 *
 * <p>Standard traffic signals use fixed durations. This controller
 * dynamically adjusts GREEN phase length based on real-time queue length:
 * <ul>
 *   <li>Queue &gt; HIGH_THRESHOLD → extend GREEN (up to MAX_GREEN)</li>
 *   <li>Queue &lt; LOW_THRESHOLD  → shorten GREEN (down to MIN_GREEN)</li>
 *   <li>Otherwise                → use default GREEN duration</li>
 * </ul>
 *
 * This mimics real-world adaptive systems like SCATS and SCOOT.
 */
public class AdaptiveSignalController {

    // Adaptive timing constants
    private static final int MIN_GREEN  = 10;
    private static final int MAX_GREEN  = 45;
    private static final int HIGH_THRESHOLD = 8;
    private static final int LOW_THRESHOLD  = 2;
    private static final int BASE_SLOTS = 5;

    private final String name;
    private final Lane lane;

    private TrafficLight currentSignal;
    private int timeInState;
    private int currentDuration;
    private int cycleCount;
    private long totalTicks;

    public AdaptiveSignalController(String name, String direction, TrafficLight initialState) {
        this.name = name;
        this.lane = new Lane(direction);
        this.currentSignal = initialState;
        this.currentDuration = computeDuration(initialState);
        this.timeInState = 0;
        this.cycleCount = 0;
        this.totalTicks = 0;
    }

    public String getName()                { return name; }
    public TrafficLight getCurrentSignal() { return currentSignal; }
    public Lane getLane()                  { return lane; }
    public int getCycleCount()             { return cycleCount; }
    public long getTotalTicks()            { return totalTicks; }
    public int getTimeInState()            { return timeInState; }
    public int getCurrentDuration()        { return currentDuration; }
    public int getTimeRemaining()          { return Math.max(0, currentDuration - timeInState); }

    /**
     * Advances the simulation by one tick.
     * Checks if a state transition is due; if so, transitions.
     *
     * @param tick current simulation tick
     */
    public void tick(long tick) {
        totalTicks++;
        timeInState++;
        if (timeInState >= currentDuration) {
            transition(tick);
        }
    }

    /**
     * Transitions to the next signal state and applies adaptive logic.
     */
    private void transition(long tick) {
        TrafficLight next = currentSignal.next();

        System.out.printf("  [%s] %s → %s%n", name, currentSignal, next);

        currentSignal = next;
        timeInState = 0;
        currentDuration = computeDuration(next);

        if (next == TrafficLight.GREEN) {
            cycleCount++;
            int slots = computeSlots();
            List<Vehicle> released = lane.releaseVehicles(slots, tick);
            if (!released.isEmpty()) {
                System.out.printf("  [%s] GREEN: released %d vehicle(s) | queue now: %d%n",
                        name, released.size(), lane.getQueueSize());
            }
        }
    }

    /**
     * Computes the adaptive duration for the given signal state.
     * Only GREEN is adjusted; RED and YELLOW use fixed defaults.
     */
    private int computeDuration(TrafficLight signal) {
        if (signal != TrafficLight.GREEN) return signal.getDefaultDuration();

        int queueSize = lane.getQueueSize();
        if (queueSize >= HIGH_THRESHOLD) {
            int extended = TrafficLight.GREEN.getDefaultDuration() + (queueSize - HIGH_THRESHOLD) * 2;
            return Math.min(extended, MAX_GREEN);
        }
        if (queueSize <= LOW_THRESHOLD) {
            return MIN_GREEN;
        }
        return TrafficLight.GREEN.getDefaultDuration();
    }

    /**
     * Computes how many vehicle slots are available this GREEN phase.
     * Larger queues get more capacity.
     */
    private int computeSlots() {
        int q = lane.getQueueSize();
        if (q >= HIGH_THRESHOLD) return BASE_SLOTS + 3;
        if (q >= 5)              return BASE_SLOTS + 1;
        return BASE_SLOTS;
    }

    public void printStatus() {
        System.out.printf("  %-18s | %-7s | %2ds / %-2ds | Queue: %2d | Passed: %3d | Cycles: %d%n",
                name,
                currentSignal,
                timeInState, currentDuration,
                lane.getQueueSize(),
                lane.getTotalPassed(),
                cycleCount);
    }
}
