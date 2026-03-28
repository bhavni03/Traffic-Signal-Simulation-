import com.trafficsim.simulation.Intersection;
import com.trafficsim.util.SimulationConfig;

/**
 * Entry point for the Adaptive Traffic Signal Simulation.
 *
 * <p>Run with: {@code java -cp out/ Main}
 * <p>Or pass ticks as argument: {@code java -cp out/ Main 180}
 */
public class Main {
    public static void main(String[] args) {
        int ticks = SimulationConfig.DEFAULT_TICKS;

        if (args.length > 0) {
            try {
                ticks = Integer.parseInt(args[0]);
                if (ticks <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                System.err.println("Invalid argument. Usage: java Main <ticks>");
                System.err.println("Using default: " + SimulationConfig.DEFAULT_TICKS + " ticks");
                ticks = SimulationConfig.DEFAULT_TICKS;
            }
        }

        Intersection intersection = new Intersection(SimulationConfig.INTERSECTION_NAME);
        intersection.run(ticks);
    }
}
