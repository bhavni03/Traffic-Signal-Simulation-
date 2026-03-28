#!/bin/bash
# ================================================
# build.sh — Compile & run Traffic Signal Simulation
# ================================================

set -e

SRC="src"
TEST="test"
OUT="out"
LIB="lib"

echo "======================================"
echo "  Traffic Signal Simulation — Build"
echo "======================================"

# 1. Create output directories
mkdir -p "$OUT/main" "$OUT/test"

# 2. Compile main sources
echo "[1/3] Compiling source files..."
find "$SRC" -name "*.java" | xargs javac -d "$OUT/main"
echo "      Done."

# 3. Compile tests (requires junit.jar in lib/)
if [ -d "$LIB" ] && ls "$LIB"/*.jar 1>/dev/null 2>&1; then
    echo "[2/3] Compiling test files..."
    find "$TEST" -name "*.java" | xargs javac -cp "$OUT/main:$LIB/*" -d "$OUT/test"
    echo "      Done."
    echo "[3/3] Running tests..."
    java -cp "$OUT/main:$OUT/test:$LIB/*" org.junit.runner.JUnitCore \
        com.trafficsim.TrafficLightTest \
        com.trafficsim.LaneTest \
        com.trafficsim.AdaptiveSignalControllerTest
else
    echo "[2/3] Skipping tests (no JUnit jar in lib/). See README for setup."
    echo "[3/3] Skipping."
fi

echo ""
echo "Build complete. Run with:"
echo "  java -cp out/main Main            (default 120 ticks)"
echo "  java -cp out/main Main 60         (custom tick count)"
