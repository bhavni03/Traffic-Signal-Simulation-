package com.trafficsim;

import com.trafficsim.model.Lane;
import com.trafficsim.model.Vehicle;
import com.trafficsim.model.VehicleType;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for Lane — vehicle queuing and release logic.
 */
public class LaneTest {
    private Lane lane;

    @Before
    public void setUp() {
        lane = new Lane("North");
    }

    @Test
    public void testNewLaneIsEmpty() {
        assertEquals(0, lane.getQueueSize());
        assertEquals(0, lane.getTotalPassed());
    }

    @Test
    public void testEnqueueIncreasesQueueSize() {
        lane.enqueue(new Vehicle(VehicleType.CAR, "North", 0));
        lane.enqueue(new Vehicle(VehicleType.BUS, "North", 0));
        assertEquals(2, lane.getQueueSize());
    }

    @Test
    public void testReleaseVehiclesDecreasesQueue() {
        for (int i = 0; i < 5; i++) {
            lane.enqueue(new Vehicle(VehicleType.CAR, "North", 0));
        }
        List<Vehicle> released = lane.releaseVehicles(3, 10);
        assertEquals(3, released.size());
        assertEquals(2, lane.getQueueSize());
    }

    @Test
    public void testReleaseDoesNotExceedQueueSize() {
        lane.enqueue(new Vehicle(VehicleType.CAR, "North", 0));
        List<Vehicle> released = lane.releaseVehicles(10, 5);
        assertEquals(1, released.size());
        assertEquals(0, lane.getQueueSize());
    }

    @Test
    public void testHeavyVehiclesConsumeMoreSlots() {
        // BUS has slot weight 2; with 3 slots, only 1 bus should pass
        lane.enqueue(new Vehicle(VehicleType.BUS, "North", 0));
        lane.enqueue(new Vehicle(VehicleType.BUS, "North", 0));
        List<Vehicle> released = lane.releaseVehicles(3, 1);
        assertEquals(1, released.size()); // only 1 bus fits in 3 slots (weight=2), next needs 2 more
        assertEquals(1, lane.getQueueSize());
    }

    @Test
    public void testReleasedVehiclesAreMarkedPassed() {
        Vehicle v = new Vehicle(VehicleType.CAR, "North", 0);
        lane.enqueue(v);
        lane.releaseVehicles(5, 10);
        assertTrue(v.hasPassed());
        assertEquals(10, v.getDepartureTick());
    }

    @Test
    public void testAverageWaitTimeCalculation() {
        // Vehicle arrives at tick 0, passes at tick 10 → wait = 10
        Vehicle v = new Vehicle(VehicleType.CAR, "North", 0);
        lane.enqueue(v);
        lane.releaseVehicles(5, 10);
        assertEquals(10.0, lane.getAverageWaitTime(), 0.001);
    }

    @Test
    public void testAverageWaitTimeIsZeroWhenNonePassed() {
        assertEquals(0.0, lane.getAverageWaitTime(), 0.001);
    }

    @Test
    public void testTotalPassedTrackedCorrectly() {
        for (int i = 0; i < 4; i++) {
            lane.enqueue(new Vehicle(VehicleType.CAR, "North", i));
        }
        lane.releaseVehicles(5, 20);
        assertEquals(4, lane.getTotalPassed());
    }
}
