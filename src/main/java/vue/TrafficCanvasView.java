package vue;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import modele.Cell;
import modele.Grid;
import modele.Vehicle;
import modele.Car;
import modele.Bus;
import modele.Truck;

import java.util.HashSet;
import java.util.Set;

/**
 * Custom Canvas view component responsible for rendering the highway simulation grid.
 * Handles the graphical representation of environmental cells (road, grass, entry, exit, walls)
 * and animates smooth vehicle transitions, including specialized rendering for behavior halos
 * and polymorphic details based on vehicle sub-types.
 * <p>
 * This class acts as a dedicated graphics renderer layer inside the MVC architecture.
 * </p>
 * * @author YourName
 * @version 1.2
 */
public class TrafficCanvasView extends Canvas {

    /** The color palette configuration used for rendering the board assets. */
    private final SimulationTheme theme;

    /** The scale mapping factor defining the length of a single square cell side in pixels. */
    private final double cellSize;

    /**
     * Constructs a new TrafficCanvasView with appropriate pixel dimensions mapped from grid sizes.
     *
     * @param length    the longitudinal cell length count of the track
     * @param laneCount the vertical lane quantity of the track
     * @param cellSize  the pixel dimension scale of a single square cell
     * @param theme     the current active theme holding environmental color tokens
     */
    public TrafficCanvasView(int length, int laneCount, double cellSize, SimulationTheme theme) {
        super(length * cellSize, laneCount * cellSize);
        this.cellSize = cellSize;
        this.theme = theme;
    }

    /**
     * Renders the complete traffic state snapshot onto the active canvas drawing context.
     * Intercepts positions and blends data points dynamically to generate continuous, fluid
     * animations across step ticks based on a fractional progress marker.
     *
     * @param grid     the physical state model tracking lane records and current vehicle nodes
     * @param progress the current fractional engine tick delta ratio bounded from 0.0 to 1.0
     */
    public void render(Grid grid, double progress) {
        GraphicsContext gc = this.getGraphicsContext2D();
        int length = grid.getLength();
        Cell[][] cells = grid.getCells();
        int laneCount = cells.length;

        // --- 1. BASE LAYER: ASPHALT INFRASTRUCTURE ---
        gc.setFill(theme.asphaltColor());
        gc.fillRect(0, 0, getWidth(), getHeight());

        // --- 2. LAYOUT LAYER: ENVIRONMENTAL LANDSCAPE ELEMENTS ---
        for (int lane = 0; lane < laneCount; lane++) {
            for (int pos = 0; pos < length; pos++) {
                Cell cell = cells[lane][pos];
                switch (cell.getType()) {
                    case GRASS:
                        gc.setFill(Color.web("#27AE60")); // Eco green landscape
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case WALL:
                        gc.setFill(Color.web("#7F8C8D")); // Concrete divider barrier grey
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case ENTRY:
                        gc.setFill(Color.web("#2980B9")); // Standard entry ramp accent blue
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case ENTRY_AGRESSIVE:
                        gc.setFill(Color.web("#E74C3C")); // Aggressive profile zone flat red
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case ENTRY_PANICKED:
                        gc.setFill(Color.web("#00BCD4")); // Panicked profile zone flat cyan
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case ENTRY_CRAZY:
                        gc.setFill(Color.web("#9B59B6")); // Crazy profile zone flat purple
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case ENTRY_CALM:
                        gc.setFill(Color.web("#2ECC71")); // Calm profile zone light green
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case EXIT:
                        gc.setFill(Color.web("#D35400")); // Off-ramp exit point orange
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    default:
                        break;
                }

                // Overlay subtle grid lines to delineate coordinate boundaries clearly
                gc.setStroke(theme.emptyCellColor().deriveColor(0, 1, 1, 0.2));
                gc.setLineWidth(0.5);
                gc.strokeRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
            }
        }

        // --- 3. INFRASTRUCTURE LAYER: DASHED WHITE LANE SEPARATORS ---
        gc.setStroke(theme.laneLineColor());
        gc.setLineWidth(1.5);
        gc.setLineDashes(10, 15); // Patterns: 10px filled dash line followed by a 15px transparent space gap
        for (int i = 1; i < laneCount; i++) {
            double y = i * cellSize;
            gc.strokeLine(0, y, getWidth(), y);
        }

        // --- 4. MODEL LAYER: POLYMORPHIC VEHICLE ENTITIES RENDERING ---
        Set<Vehicle> drawnVehicles = new HashSet<>();
        double gridPixelWidth = length * cellSize; // Map the complete circuit scope to track wrapping parameters

        for (int lane = 0; lane < laneCount; lane++) {
            for (int pos = 0; pos < length; pos++) {
                Cell cell = cells[lane][pos];

                if (cell.isVehicle()) {
                    Vehicle v = cell.getVehicle();

                    // Guard mechanism ensuring multi-cell entities are computed and processed only once
                    if (drawnVehicles.contains(v)) continue;
                    drawnVehicles.add(v);

                    int speed = v.getSpeed();

                    // Reverse interpolate the actual cell index position based on animation tick velocity progress
                    double trueCellHeadX = v.getX() - (speed * (1.0 - progress));

                    // Bounds safety looping algorithm (Simulate a wrap-around topology loop)
                    while (trueCellHeadX < 0) trueCellHeadX += length;
                    while (trueCellHeadX >= length) trueCellHeadX -= length;

                    // Deduct the length footprint size metric to isolate the drawing anchor point coordinates (Rear)
                    double trueCellRearX = trueCellHeadX - v.getLength() + 1;

                    // Convert abstract matrix bounds to concrete pixel dimension offsets
                    double y = lane * cellSize;
                    double pixelWidth = v.getLength() * cellSize;

                    // Compute dynamic scalar heatmap color transition ranging from stagnant (Low) to fluent (High)
                    Color vehicleColor = speed > 0
                            ? theme.lowSpeedColor().interpolate(theme.highSpeedColor(), Math.min((double) speed / 5.0, 1.0))
                            : theme.lowSpeedColor();

                    // TRIPTIQUE RENDERING TECHNIQUE (Seamless Wrap-Around Boundary Trick):
                    // Renders the vehicle body profile three times (left projection offset, standard center, right projection offset).
                    // JavaFX viewport containers natively clip calculations resting outside of layout dimensions,
                    // providing a seamless visual bridge when multi-cell vehicles span the board boundaries.
                    for (int offset = -1; offset <= 1; offset++) {
                        double x = (trueCellRearX * cellSize) + (offset * gridPixelWidth);

                        // --- 4a. DRIVER BEHAVIOR STRATEGY PROFILE COLOR IDENTIFICATION ---
                        Color behaviorColor = null;
                        switch (v.getBehavior()) {
                            case AGRESSIVE: behaviorColor = theme.aggressiveColor(); break;
                            case PANICKED:  behaviorColor = theme.panickedColor(); break;
                            case CRAZY:     behaviorColor = theme.crazyColor(); break;
                            default:        behaviorColor = theme.calmColor(); break;
                        }

                        // --- 4b. VISUAL ACCENTUATIONS: BEHAVIOR AURA HALO (Under the Chassis layer) ---
                        if (behaviorColor != null) {
                            // Extract a subtle translucent 40% alpha glowing frame extending around base parameters
                            gc.setFill(behaviorColor.deriveColor(0, 1, 1, 0.4));
                            gc.fillRoundRect(x, y, pixelWidth, cellSize, 8, 8);
                        }

                        // --- 4c. PHYSICAL STRUCTURAL BODY LAYER: THE VEHICLE CHASSIS ---
                        gc.setFill(vehicleColor);
                        gc.fillRoundRect(x + 2, y + 2, pixelWidth - 4, cellSize - 4, 6, 6);

                        // --- 4d. STRUCTURAL ACCENTUATIONS: ROOF TOP MARKINGS ---
                        if (behaviorColor != null) {
                            gc.setFill(behaviorColor);
                            // Renders a high-visibility center racing-stripe or roof signal beacon block indicator
                            gc.fillRect(x + (pixelWidth / 2) - 3, y + 2, 6, cellSize - 4);
                        }

                        // --- 4e. GENERIC INFRASTRUCTURE UTILITY ASSEMBLIES ---
                        // Front cockpit windshield canopy profile (orienting velocity to the right)
                        gc.setFill(Color.web("#1A252F"));
                        gc.fillRoundRect(x + pixelWidth - 10, y + 4, 4, cellSize - 8, 2, 2);

                        // Back glass viewport partition (orienting tailing parameters to the left)
                        gc.fillRect(x + 4, y + 4, 3, cellSize - 8);

                        // Front headlamp illumination blocks (Bright yellow accents)
                        gc.setFill(Color.LIGHTYELLOW);
                        gc.fillOval(x + pixelWidth - 5, y + 3, 3, 3);
                        gc.fillOval(x + pixelWidth - 5, y + cellSize - 6, 3, 3);

                        // --- 4f. EXTENDED STRUCTURAL RUNTIME POLYMORPHIC ENHANCEMENTS ---
                        if (v instanceof Truck) {
                            // Truck specialized accentuation: Renders a distinctive cargo separation joint partition line
                            gc.setFill(Color.web("#2C3E50", 0.6));
                            gc.fillRect(x + pixelWidth - cellSize, y + 2, 3, cellSize - 4);
                        } else if (v instanceof Bus) {
                            // Bus specialized accentuation: Renders a widespread continuous rows layout window strip
                            gc.setFill(Color.web("#34495E", 0.7));
                            gc.fillRect(x + 12, y + 4, pixelWidth - 28, cellSize - 8);
                        }
                    }
                }
            }
        }
    }
}