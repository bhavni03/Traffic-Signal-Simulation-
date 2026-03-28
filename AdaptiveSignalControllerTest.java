package com.trafficsim;

import com.trafficsim.controller.AdaptiveSignalController;
import com.trafficsim.model.TrafficLight;
import com.trafficsim.model.Vehicle;
import com.trafficsim.model.VehicleType;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for AdaptiveSignalController — timing and state transitions.
 */
public class AdaptiveSignalControllerTest {

    @Test
    public void testInitialStateIsCorrect() {
        AdaptiveSignalController ctrl =
            new AdaptiveSignalController("Test-Signal", "North", TrafficLight.RED);
        assertEquals(TrafficLight.RED, ctrl.getCurrentSignal());
        assertEquals(0, ctrl.getCycleCount());
    }

    @Test
    public void testSignalTransitionsAfterDuration() {
        AdaptiveSignalController ctrl =
            new AdaptiveSignalController("Test-Signal", "North", TrafficLight.GREEN);

        int greenDuration = ctrl.getCurrentDuration();
        for (int i = 0; i < greenDuration; i++) {
            ctrl.tick(i);
        }
        // After GREEN duration, should be YELLOW
        assertEquals(TrafficLight.YELLOW, ctrl.getCurrentSignal());
    }

    @Test
    public void testCycleCountIncreasesOnGreen() {
        AdaptiveSignalController ctrl =
            new AdaptiveSignalController("Test-Signal", "North", TrafficLight.RED);

        // Advance through RED → GREEN
        int redDur = ctrl.getCurrentDuration();
        for (int i = 0; i <= redDur; i++) ctrl.tick(i);

        // Should now be GREEN, cycle count = 1
        assertEquals(TrafficLight.GREEN, ctrl.getCurrentSignal());
        assertEquals(1, ctrl.getCycleCount());
    }

    @Test
    public void testVehiclesReleasedOnGreenTransition() {
        AdaptiveSignalController ctrl =
            new AdaptiveSignalController("Test-Signal", "North", TrafficLight.RED);

        // Add vehicles to queue
        for (int i = 0; i < 5; i++) {
            ctrl.getLane().enqueue(new Vehicle(VehicleType.CAR, "North", 0));
        }
        assertEquals(5, ctrl.getLane().getQueueSize());

        // Advance through RED → GREEN
        int redDur = ctrl.getCurrentDuration();
        for (int i = 0; i <= redDur; i++) ctrl.tick(i);

        // Vehicles should have been released
        assertTrue(ctrl.getLane().getTotalPassed() > 0);
    }

    @Test
    public void testTimeRemainingDecreasesEachTick() {
        AdaptiveSignalController ctrl =
            new AdaptiveSignalController("Test-Signal", "North", TrafficLight.RED);

        int r1 = ctrl.getTimeRemaining();
        ctrl.tick(1);
        int r2 = ctrl.getTimeRemaining();
        assertEquals(r1 - 1, r2);
    }

    @Test
    public void testGetterReturnSensibleValues() {
        AdaptiveSignalController ctrl =
            new AdaptiveSignalController("N-Signal", "North", TrafficLight.GREEN);
        assertEquals("N-Signal", ctrl.getName());
        assertTrue(ctrl.getCurrentDuration() >= 10);
        assertEquals(0, ctrl.getTimeInState());
    }
}
