# 🚦 Adaptive Traffic Signal Simulation

A Java simulation of a **4-way adaptive traffic signal controller** that dynamically adjusts GREEN phase duration based on real-time vehicle queue length — inspired by real-world systems like SCATS and SCOOT.

---

## Features

- **Adaptive timing** — GREEN phases extend automatically when queues are long, shorten when traffic is light
- **4-way intersection** with phase-offset N/S and E/W signal groups (no conflicting movements)
- **Vehicle slot weighting** — Buses and Trucks consume 2 slots per GREEN phase; Cars/Motorcycles consume 1
- **Emergency vehicle support** — spawned periodically, bypass normal queue priority
- **Statistics tracking** — average wait time, total throughput, cycles per controller
- **JUnit test suite** — 18 tests covering signal transitions, lane logic, and controller behaviour

---

## Project Structure

```
src/
└── com/trafficsim/
    ├── model/
    │   ├── TrafficLight.java          # Enum: RED / YELLOW / GREEN with durations
    │   ├── VehicleType.java           # Enum: Car, Bus, Truck, Motorcycle, Emergency
    │   ├── Vehicle.java               # Vehicle with arrival/departure tracking
    │   └── Lane.java                  # Queue with slot-weighted vehicle release
    ├── controller/
    │   └── AdaptiveSignalController.java  # Core adaptive timing logic
    ├── simulation/
    │   └── Intersection.java          # 4-way intersection orchestrator
    └── util/
        ├── SimulationLogger.java      # In-memory event logger
        └── SimulationConfig.java      # Central configuration constants

test/
└── com/trafficsim/
    ├── TrafficLightTest.java          # 7 tests
    ├── LaneTest.java                  # 9 tests
    └── AdaptiveSignalControllerTest.java  # 6 tests

Main.java                              # Entry point (accepts tick count as argument)
build.sh                               # Build + test script
```

---

## How It Works

### Signal Phasing
```
  North ──┐         East ──┐
           ├── GREEN        ├── RED
  South ──┘         West ──┘

  (after N/S cycle completes, E/W go GREEN — no conflicts)
```

### Adaptive Timing Logic

| Queue size | GREEN duration |
|------------|----------------|
| ≤ 2        | 10s (minimum)  |
| 3–7        | 25s (default)  |
| ≥ 8        | up to 45s      |

Each additional vehicle above the high threshold adds 2 seconds to GREEN, capped at 45s.

### Vehicle Slot Weights

| Vehicle | Slots |
|---------|-------|
| Car / Motorcycle / Auto | 1 |
| Bus / Truck             | 2 |
| Emergency               | 0 (bypasses queue) |

---

## Getting Started

### Prerequisites
- Java 8 or higher
- (Optional) JUnit 4 jar for running tests

### Compile & Run

```bash
# Create output directory
mkdir -p out/main

# Compile all source files
find src -name "*.java" | xargs javac -d out/main

# Run with default 120 ticks
java -cp out/main Main

# Run with custom duration (e.g., 60 seconds)
java -cp out/main Main 60
```

### Using the build script (Linux / macOS)

```bash
chmod +x build.sh
./build.sh
```

### Running Tests

1. Download [junit-4.13.2.jar](https://search.maven.org/artifact/junit/junit/4.13.2/jar) and [hamcrest-core-1.3.jar](https://search.maven.org/artifact/org.hamcrest/hamcrest-core/1.3/jar) into `lib/`
2. Run `./build.sh` — it will automatically compile and run all tests

---

## Sample Output

```
╔══════════════════════════════════════════════════╗
║      ADAPTIVE TRAFFIC SIGNAL SIMULATION v2.0     ║
║  Intersection: MG Road & Station Road            ║
╚══════════════════════════════════════════════════╝

--- Tick  25 ---
  [North-Signal] GREEN → YELLOW
  [South-Signal] GREEN → YELLOW

┌─── Intersection Snapshot: MG Road & Station Road ───┐
  North-Signal       | GREEN   | 18s / 25s | Queue:  3 | Passed:  10 | Cycles: 1
  South-Signal       | GREEN   | 18s / 25s | Queue:  5 | Passed:   8 | Cycles: 1
  East-Signal        | RED     | 18s / 30s | Queue:  7 | Passed:   0 | Cycles: 0
  West-Signal        | RED     | 18s / 30s | Queue:  4 | Passed:   0 | Cycles: 0
└───────────────────────────────────────────────────────┘

╔══════════════════════════════════════════════════╗
║                   FINAL REPORT                  ║
║  Duration     : 120 seconds                     ║
╠══════════════════════════════════════════════════╣
║  Controller        Signal  Passed  Waiting  AvgWait  ║
╠══════════════════════════════════════════════════╣
║  North-Signal      RED         22        3    18.4s  ║
║  South-Signal      RED         19        5    20.1s  ║
║  East-Signal       GREEN       21        2    17.8s  ║
║  West-Signal       GREEN       18        4    19.3s  ║
╠══════════════════════════════════════════════════╣
║  Total vehicles passed:  80                     ║
╚══════════════════════════════════════════════════╝
```

---

## OOP Concepts Demonstrated

| Concept | Where |
|---------|-------|
| Enum with behaviour | `TrafficLight.next()`, `VehicleType.slotWeight` |
| Encapsulation | All fields private with getters |
| Composition | `Intersection` → `AdaptiveSignalController` → `Lane` |
| Single Responsibility | Each class has one clear job |
| AtomicInteger | Thread-safe ID generation in `Vehicle` |
| Stream API | Average wait time in `Lane.getAverageWaitTime()` |

---

## Possible Extensions

- JavaFX / Swing GUI with live signal animation
- Multi-intersection network with vehicle routing
- CSV export of simulation statistics
- Priority queue for emergency vehicles
- Web-based dashboard using Spring Boot

---

## Author

**Your Name**  
B.Tech Computer Science | [LinkedIn](#) | [GitHub](#)

---

## License

MIT License — free to use and modify.
