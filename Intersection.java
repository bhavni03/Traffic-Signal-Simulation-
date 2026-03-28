package com.trafficsim.simulation;

import com.trafficsim.controller.AdaptiveSignalController;
import com.trafficsim.model.TrafficLight;
import com.trafficsim.model.Vehicle;
import com.trafficsim.model.VehicleType;
import com.trafficsim.util.SimulationLogger;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Models a 4-way intersection with adaptive traffic signal control.
 *
 * <p>Phase design:
 * <ul>
 *   <li>North + South: GREEN together (N-S axis)</li>
 *   <li>East  + West:  GREEN together (E-W axis), offset by half a cycle</li>
 * </ul>
 *
 * This prevents conflicting movements and mirrors real intersection phasing.
 */
public class Intersection {
    private static final String[] DIRECTIONS = {"North", "South", "East", "West"};
    private static final VehicleType[] VEHICLE_TYPES = VehicleType.values();

    private final String name;
    private final List<AdaptiveSignalController> controllers;
    private final SimulationLogger logger;
    private final Random random;

    private long tick;

    public Intersection(String name) {
        this.name = name;
        this.random = new Random();
        this.logger = new SimulationLogger();
        this.tick = 0;

        // N+S start GREEN; E+W start RED (opposing phase offset)
        controllers = Arrays.asList(
            new AdaptiveSignalController("North-Signal", "North", TrafficLight.GREEN),
            new AdaptiveSignalController("South-Signal", "South", TrafficLight.GREEN),
            new AdaptiveSignalController("East-Signal",  "East",  TrafficLight.RED),
            new AdaptiveSignalController("West-Signal",  "West",  TrafficLight.RED)
        );

        // Seed initial vehicles
        for (AdaptiveSignalController ctrl : controllers) {
            int count = 2 + random.nextInt(5);
            for (int i = 0; i < count; i++) {
                spawnVehicle(ctrl);
            }
        }
    }

    /**
     * Runs the simulation for the given number of ticks (seconds).
     */
    public void run(int ticks) {
        printBanner();

        for (int i = 0; i < ticks; i++) {
            tick++;

            // Randomly spawn vehicles every few ticks
            if (tick % 4 == 0) spawnRandomVehicles();

            // Occasionally inject an emergency vehicle
            if (tick % 20 == 0) spawnEmergencyVehicle();

            System.out.printf("%n--- Tick %3d ---%n", tick);
            for (AdaptiveSignalController ctrl : controllers) {
                ctrl.tick(tick);
            }

            // Print intersection summary every 15 ticks
            if (tick % 15 == 0) printSnapshot();
        }

        printFinalReport();
    }

    private void spawnVehicle(AdaptiveSignalController ctrl) {
        VehicleType type = VEHICLE_TYPES[random.nextInt(VEHICLE_TYPES.length - 1)]; // exclude EMERGENCY
        Vehicle v = new Vehicle(type, ctrl.getLane().getDirection(), tick);
        ctrl.getLane().enqueue(v);
    }

    private void spawnRandomVehicles() {
        int count = 1 + random.nextInt(3);
        for (int i = 0; i < count; i++) {
            AdaptiveSignalController ctrl = controllers.get(random.nextInt(controllers.size()));
            spawnVehicle(ctrl);
        }
    }

    private void spawnEmergencyVehicle() {
        AdaptiveSignalController ctrl = controllers.get(random.nextInt(controllers.size()));
        Vehicle v = new Vehicle(VehicleType.EMERGENCY, ctrl.getLane().getDirection(), tick);
        ctrl.getLane().enqueue(v);
        System.out.printf("  *** EMERGENCY vehicle #%d dispatched to %s lane!%n",
                v.getId(), ctrl.getLane().getDirection());
    }

    private void printSnapshot() {
        System.out.println("\n┌─── Intersection Snapshot: " + name + " ───┐");
        for (AdaptiveSignalController ctrl : controllers) {
            ctrl.printStatus();
        }
        System.out.println("└" + "─".repeat(55) + "┘");
    }

    private void printBanner() {
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║      ADAPTIVE TRAFFIC SIGNAL SIMULATION v2.0     ║");
        System.out.printf( "║  Intersection: %-34s║%n", name);
        System.out.println("╚══════════════════════════════════════════════════╝");
    }

    private void printFinalReport() {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║                   FINAL REPORT                  ║");
        System.out.printf( "║  Intersection : %-33s║%n", name);
        System.out.printf( "║  Duration     : %-3d seconds%-25s║%n", tick, "");
        System.out.println("╠══════════════════════════════════════════════════╣");
        System.out.printf("║  %-18s %-7s %6s %7s %8s  ║%n",
                "Controller", "Signal", "Passed", "Waiting", "AvgWait");
        System.out.println("╠══════════════════════════════════════════════════╣");

        int grandTotal = 0;
        for (AdaptiveSignalController ctrl : controllers) {
            int passed  = ctrl.getLane().getTotalPassed();
            int waiting = ctrl.getLane().getQueueSize();
            double avg  = ctrl.getLane().getAverageWaitTime();
            grandTotal += passed;
            System.out.printf("║  %-18s %-7s %6d %7d %7.1fs  ║%n",
                    ctrl.getName(), ctrl.getCurrentSignal(), passed, waiting, avg);
        }
        System.out.println("╠══════════════════════════════════════════════════╣");
        System.out.printf( "║  Total vehicles passed: %-26d║%n", grandTotal);
        System.out.println("╚══════════════════════════════════════════════════╝");
    }

    public List<AdaptiveSignalController> getControllers() { return controllers; }
    public long getTick() { return tick; }
}
