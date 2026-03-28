package com.trafficsim;

import com.trafficsim.model.TrafficLight;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for the TrafficLight enum — signal cycle and duration.
 */
public class TrafficLightTest {

    @Test
    public void testGreenTransitionsToYellow() {
        assertEquals(TrafficLight.YELLOW, TrafficLight.GREEN.next());
    }

    @Test
    public void testYellowTransitionsToRed() {
        assertEquals(TrafficLight.RED, TrafficLight.YELLOW.next());
    }

    @Test
    public void testRedTransitionsToGreen() {
        assertEquals(TrafficLight.GREEN, TrafficLight.RED.next());
    }

    @Test
    public void testFullCycleReturnsToOriginal() {
        TrafficLight signal = TrafficLight.GREEN;
        signal = signal.next(); // YELLOW
        signal = signal.next(); // RED
        signal = signal.next(); // GREEN
        assertEquals(TrafficLight.GREEN, signal);
    }

    @Test
    public void testDefaultDurationsArePositive() {
        for (TrafficLight light : TrafficLight.values()) {
            assertTrue("Duration must be positive: " + light,
                    light.getDefaultDuration() > 0);
        }
    }

    @Test
    public void testRedDurationLongerThanYellow() {
        assertTrue(TrafficLight.RED.getDefaultDuration() > TrafficLight.YELLOW.getDefaultDuration());
    }

    @Test
    public void testToStringReturnsColor() {
        assertEquals("RED",    TrafficLight.RED.toString());
        assertEquals("YELLOW", TrafficLight.YELLOW.toString());
        assertEquals("GREEN",  TrafficLight.GREEN.toString());
    }
}
