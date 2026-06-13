package controler;

import modele.Cell;
import modele.CellType;
import modele.Grid;

/**
 * Service class exclusively responsible for handling interactive editing (brush tools) on the simulation grid.
 * <p>
 * This class translates raw pixel coordinates from mouse events into grid matrix indices and applies
 * the currently selected tool (vehicles, infrastructure, or entry/exit modifiers) while preventing
 * redundant "painting" strokes on the same cell.
 * </p>
 * * @author YourName
 * @version 1.0
 */
public class GridEditor {
    private final Grid grid;
    private final double cellSize;

    private String currentTool = "CAR";

    // Safety trackers to prevent spamming the same cell during a continuous mouse drag
    private int lastPaintedLane = -1;
    private int lastPaintedPos = -1;

    /**
     * Constructs the grid editor with spatial awareness of the board.
     *
     * @param grid     the target simulation data grid to mutate
     * @param cellSize the visual pixel dimension of a single matrix cell
     */
    public GridEditor(Grid grid, double cellSize) {
        this.grid = grid;
        this.cellSize = cellSize;
    }

    /**
     * Applies the currently active tool to the specified pixel coordinates.
     * Maps the screen pixels to the logical array indices and executes placement rules.
     *
     * @param x the horizontal pixel coordinate from the mouse event
     * @param y the vertical pixel coordinate from the mouse event
     * @return {@code true} if the grid was successfully modified; {@code false} if out of bounds or redundant
     */
    public boolean applyTool(double x, double y) {
        // Convert screen pixel coordinates into logical matrix grid indices
        int pos = (int) (x / cellSize);
        int lane = (int) (y / cellSize);

        // 1. Boundary Guard & Redundancy Check (Brush stroke safety)
        if (lane < 0 || lane >= grid.getCells().length || pos < 0 || pos >= grid.getLength()) return false;
        if (lane == lastPaintedLane && pos == lastPaintedPos) return false;

        // Record current cell as the latest painted coordinate
        lastPaintedLane = lane;
        lastPaintedPos = pos;

        CellType currentType = grid.getCells()[lane][pos].getType();

        // 2. Execute placement logic based on the active tool selector
        switch (currentTool) {
            // --- VEHICLE ENTITIES ---
            case "CAR":
                if (currentType == CellType.ROAD) grid.placeCar(lane, pos, 0);
                break;
            case "TRUCK":
                if (currentType == CellType.ROAD) grid.placeTruck(lane, pos, 0);
                break;
            case "BUS":
                if (currentType == CellType.ROAD) grid.placeBus(lane, pos, 0);
                break;
            // --- ENVIRONMENTAL INFRASTRUCTURE ---
            case "ERASE":
            case "ROAD":
                grid.removeCar(lane, pos);
                grid.getCells()[lane][pos].setType(CellType.ROAD);
                break;
            case "GRASS":
                grid.removeCar(lane, pos);
                grid.getCells()[lane][pos].setType(CellType.GRASS);
                break;
            case "WALL":
                grid.removeCar(lane, pos);
                grid.getCells()[lane][pos].setType(CellType.WALL);
                break;

            // --- SPAWN GENERATORS & SINKS ---
            case "ENTRY":
                grid.getCells()[lane][pos].setType(CellType.ENTRY);
                break;
            case "EXIT":
                grid.getCells()[lane][pos].setType(CellType.EXIT);
                break;
            case "ENTRY_AGRESSIVE":
                grid.getCells()[lane][pos].setType(CellType.ENTRY_AGRESSIVE);
                break;
            case "ENTRY_CALM":
                grid.getCells()[lane][pos].setType(CellType.ENTRY_CALM);
                break;
            case "ENTRY_PANICKED":
                grid.getCells()[lane][pos].setType(CellType.ENTRY_PANICKED);
                break;
            case "ENTRY_CRAZY":
                grid.getCells()[lane][pos].setType(CellType.ENTRY_CRAZY);
                break;
        }

        return true; // Indicates a state mutation occurred
    }

    /**
     * Updates the active drawing tool identifier.
     *
     * @param tool the string identifier of the newly selected tool
     */
    public void setCurrentTool(String tool) {
        this.currentTool = tool;
    }

    /**
     * Clears the brush safety cache. Should be called upon initial mouse clicks
     * to allow modifying the same cell after releasing the drag.
     */
    public void resetBrushSafety() {
        this.lastPaintedLane = -1;
        this.lastPaintedPos = -1;
    }
}