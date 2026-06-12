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
 * and animates vehicle smooth transitions, including specialized rendering for behavior halos 
 * and polymorphic details based on vehicle sub-types.
 */
public class TrafficCanvasView extends Canvas {
    private final SimulationTheme theme;
    private final double cellSize;

    /**
     * Constructs a new TrafficCanvasView with appropriate physical dimensions.
     *
     * @param length    The longitudinal cell length of the grid.
     * @param laneCount The total number of lanes (vertical count).
     * @param cellSize  The size of a single square cell in screen pixels.
     * @param theme     The visual color scheme definitions.
     */
    public TrafficCanvasView(int length, int laneCount, double cellSize, SimulationTheme theme) {
        super(length * cellSize, laneCount * cellSize);
        this.cellSize = cellSize;
        this.theme = theme;
    }

    /**
     * Renders the complete traffic situation on the canvas graphics context.
     * Supports continuous smooth transition animation between time steps via sub-tick progression.
     *
     * @param grid     The physical state data model containing lanes and vehicle configurations.
     * @param progress Animation progress fraction ranging from 0.0 (previous step) to 1.0 (completed step).
     */
    public void render(Grid grid, double progress) {
        GraphicsContext gc = this.getGraphicsContext2D();
        int length = grid.getLength();
        Cell[][] cells = grid.getCells();
        int laneCount = cells.length;

        // 1. Paint the asphalt base
        gc.setFill(theme.asphaltColor());
        gc.fillRect(0, 0, getWidth(), getHeight());

        // 2. Draw the environment background cells
        for (int lane = 0; lane < laneCount; lane++) {
            for (int pos = 0; pos < length; pos++) {
                Cell cell = cells[lane][pos];
                switch (cell.getType()) {
                    case GRASS:
                        gc.setFill(Color.web("#27AE60"));
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case WALL:
                        gc.setFill(Color.web("#7F8C8D"));
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case ENTRY:
                        gc.setFill(Color.web("#2980B9"));
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;

                    case ENTRY_AGRESSIVE:
                        gc.setFill(Color.web("#E74C3C")); // Red (Aggressive)
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case ENTRY_PANICKED:
                        gc.setFill(Color.web("#00BCD4")); // Cyan (Panicked)
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case ENTRY_CRAZY:
                        gc.setFill(Color.web("#9B59B6")); // Purple/Magenta (Crazy)
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case ENTRY_CALM:
                        gc.setFill(Color.web("#2ECC71")); // Light Green (Calm)
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case EXIT:
                        gc.setFill(Color.web("#D35400"));
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    default: break;
                }
                gc.setStroke(theme.emptyCellColor().deriveColor(0, 1, 1, 0.2));
                gc.setLineWidth(0.5);
                gc.strokeRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
            }
        }

        // 3. Draw dashed lane separators
        gc.setStroke(theme.laneLineColor());
        gc.setLineWidth(1.5);
        gc.setLineDashes(10, 15);
        for (int i = 1; i < laneCount; i++) {
            double y = i * cellSize;
            gc.strokeLine(0, y, getWidth(), y);
        }

        // 4. ⭐ DRAW POLYMORPHIC VEHICLES ⭐
        Set<Vehicle> drawnVehicles = new HashSet<>();
        double gridPixelWidth = length * cellSize; // Total width of the track in pixels

        for (int lane = 0; lane < laneCount; lane++) {
            for (int pos = 0; pos < length; pos++) {
                Cell cell = cells[lane][pos];

                if (cell.isVehicle()) {
                    Vehicle v = cell.getVehicle();

                    // Ensure that each multi-cell long vehicle is drawn only once!
                    if (drawnVehicles.contains(v)) continue;
                    drawnVehicles.add(v);

                    int speed = v.getSpeed();

                    // Calculate smooth fluidity for the HEAD
                    double trueCellHeadX = v.getX() - (speed * (1.0 - progress));

                    // Infinite loop safety wrapper (Pac-Man wrapping logic)
                    while (trueCellHeadX < 0) trueCellHeadX += length;
                    while (trueCellHeadX >= length) trueCellHeadX -= length;

                    // Calculate the REAR position of the vehicle (where drawing begins)
                    double trueCellRearX = trueCellHeadX - v.getLength() + 1;

                    // Target pixel measurements
                    double y = lane * cellSize;
                    double pixelWidth = v.getLength() * cellSize;

                    Color vehicleColor = speed > 0
                            ? theme.lowSpeedColor().interpolate(theme.highSpeedColor(), Math.min((double) speed / 5.0, 1.0))
                            : theme.lowSpeedColor();

                    // THE MAGIC TRICK FOR THE PAC-MAN EFFECT:
                    // We draw the vehicle 3 times (left offset, center default, right offset).
                    // JavaFX natively clips anything outside the window bounds, producing a seamless 
                    // wrapping transition when a long vehicle crosses the screen boundaries.
                    for (int offset = -1; offset <= 1; offset++) {
                        double x = (trueCellRearX * cellSize) + (offset * gridPixelWidth);

                        // --- 1. DRIVER BEHAVIOR IDENTIFICATION ---
                        Color behaviorColor = null;
                        switch (v.getBehavior()) {
                            case AGRESSIVE: behaviorColor = theme.aggressiveColor(); break;
                            case PANICKED:  behaviorColor = theme.panickedColor(); break;
                            case CRAZY:     behaviorColor = theme.crazyColor(); break;
                            default:        behaviorColor = theme.calmColor(); break; 
                        }

                        // --- 2. BEHAVIOR AURA HALO (Rendered UNDER the vehicle chassis) ---
                        if (behaviorColor != null) {
                            // Create a semi-transparent halo (40% opacity) overflowing around the car boundaries
                            gc.setFill(behaviorColor.deriveColor(0, 1, 1, 0.4));
                            gc.fillRoundRect(x, y, pixelWidth, cellSize, 8, 8);
                        }

                        // --- 3. VEHICLE CHASSIS BODY (Adapts to size length and current speed) ---
                        gc.setFill(vehicleColor);
                        gc.fillRoundRect(x + 2, y + 2, pixelWidth - 4, cellSize - 4, 6, 6);

                        // --- 4. ROOF TOP MARKING (Highly visible indicator even from a distance) ---
                        if (behaviorColor != null) {
                            gc.setFill(behaviorColor);
                            // A vertical central strip on the roof (racing stripes style or flashing light mimic)
                            gc.fillRect(x + (pixelWidth / 2) - 3, y + 2, 6, cellSize - 4);
                        }

                        // --- 5. SHARED VISUAL DETAILS ---
                        // Front windshield glass window (facing right)
                        gc.setFill(Color.web("#1A252F"));
                        gc.fillRoundRect(x + pixelWidth - 10, y + 4, 4, cellSize - 8, 2, 2);

                        // Rear window glass (facing left)
                        gc.fillRect(x + 4, y + 4, 3, cellSize - 8);

                        // Front headlamps (Yellow)
                        gc.setFill(Color.LIGHTYELLOW);
                        gc.fillOval(x + pixelWidth - 5, y + 3, 3, 3);
                        gc.fillOval(x + pixelWidth - 5, y + cellSize - 6, 3, 3);

                        // --- 6. SPECIFIC DETAILS VIA VISUAL POLYMORPHISM ---
                        if (v instanceof Truck) {
                            gc.setFill(Color.web("#2C3E50", 0.6));
                            gc.fillRect(x + pixelWidth - cellSize, y + 2, 3, cellSize - 4);
                        } else if (v instanceof Bus) {
                            gc.setFill(Color.web("#34495E", 0.7));
                            gc.fillRect(x + 12, y + 4, pixelWidth - 28, cellSize - 8);
                        }
                    }
                }
            }
        }
    }
}