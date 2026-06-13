package console;

import modele.Cell;
import modele.CellType;
import modele.Grid;
import modele.Simulation;
import modele.Vehicle;
import modele.Car;
import modele.Truck;
import modele.Bus;
import java.util.Scanner;

/**
 * An interactive Command Line Interface (CLI) application runner for the traffic simulation.
 * This class serves as a text-based View and Controller orchestration module, allowing users
 * to manually step through the cellular automata engine framework and insert vehicles/structures
 * dynamically via standard input.
 * * @author YourName
 * @version 1.2
 */
public class MainCLI {

    /**
     * Standard main method serving as the entry point execution gateway for the terminal version.
     * Instantiates the core models and manages the interactive runtime evaluation menu loop.
     *
     * @param args command-line arguments passed to the system upon initialization
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int length = 40;
        int lanes = 3;

        System.out.println("=== TRAFFIC SIMULATOR (INTERACTIVE CLI) ===");

        // --- CORE MODEL INSTANTIATION ---
        Grid grid = new Grid(length, lanes);
        Simulation simulation = new Simulation();

        // Populate the abstract simulation matrix grid with basic road cells by default
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                grid.getCells()[l][p].setType(CellType.ROAD);
            }
        }

        boolean running = true;

        // --- INTERACTIVE SYSTEM CONTROLLER LOOP ---
        while (running) {
            System.out.println("\n--- MENU ---");
            System.out.println("1. Print Grid");
            System.out.println("2. Next Tick (Step)");
            System.out.println("3. Add Car");
            System.out.println("4. Add Wall");
            System.out.println("5. Exit");
            System.out.print("Choose an action: ");

            // Exception-guard mechanism validating user type compatibility before extraction
            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input. Please enter a valid numerical choice.");
                scanner.next(); // Consume and discard the mismatched bad token to prevent deadlocks
                continue;
            }

            int choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    // Render current layout matrix snapshot
                    printGrid(grid);
                    break;
                case 2:
                    // Command the underlying simulation model engine layer to transition state
                    simulation.update(grid);
                    System.out.println("Simulation advanced by 1 tick.");
                    printGrid(grid);
                    break;
                case 3:
                    // Interactive workflow prompts for manual vehicle coordinate configuration insertion
                    System.out.print("Enter Lane (0 to " + (lanes - 1) + "): ");
                    int l = scanner.nextInt();
                    System.out.print("Enter Position (0 to " + (length - 1) + "): ");
                    int p = scanner.nextInt();

                    if (isValid(l, p, lanes, length)) {
                        grid.placeCar(l, p, 0); // Inject a car into coordinates with a default velocity of 0
                        System.out.println("Car successfully added.");
                    } else {
                        System.out.println("Placement rejected: Target coordinates out of bounds!");
                    }
                    break;
                case 4:
                    // Interactive workflow prompts for structural modifier obstacle overrides
                    System.out.print("Enter Lane (0 to " + (lanes - 1) + "): ");
                    int wl = scanner.nextInt();
                    System.out.print("Enter Position (0 to " + (length - 1) + "): ");
                    int wp = scanner.nextInt();

                    if (isValid(wl, wp, lanes, length)) {
                        grid.getCells()[wl][wp].setType(CellType.WALL); // Mutate cell substrate type
                        System.out.println("Wall barrier successfully added.");
                    } else {
                        System.out.println("Placement rejected: Target coordinates out of bounds!");
                    }
                    break;
                case 5:
                    // Gracefully flag exit parameters and close core routine executions
                    running = false;
                    System.out.println("Exiting CLI...");
                    break;
                default:
                    System.out.println("Unknown option token. Please try again.");
            }
        }
        scanner.close();
    }

    /**
     * Validates whether given coordinates fall inside the boundaries of the grid layout parameters.
     *
     * @param l         the target lane coordinate index evaluated
     * @param p         the target longitudinal coordinate index evaluated
     * @param maxLanes  the vertical bounds tracking maximum allowed lane arrays
     * @param maxLength the horizontal bounds tracking maximum track cells length
     * @return true if the coordinates reside safely inside bounds; otherwise false
     */
    private static boolean isValid(int l, int p, int maxLanes, int maxLength) {
        return l >= 0 && l < maxLanes && p >= 0 && p < maxLength;
    }

    /**
     * Renders a matrix printout of the lane board states to the default standard output stream.
     * Maps dynamic objects and background substrates to specific ASCII character codes.
     *
     * @param grid the data model tracking spatial matrices and active items registry map records
     */
    private static void printGrid(Grid grid) {
        int length = grid.getLength();
        int lanes = grid.getLanes();
        Cell[][] cells = grid.getCells();

        printBorder(length);
        for (int l = 0; l < lanes; l++) {
            StringBuilder sb = new StringBuilder();
            sb.append("|"); // Lane boundary prefix divider

            for (int p = 0; p < length; p++) {
                Cell cell = cells[l][p];
                Vehicle v = cell.getVehicle();

                // --- CONDITION A: CELL OCCUPIED BY A VEHICLE INFRASTRUCTURE ---
                if (v != null) {
                    if (v instanceof Car) sb.append("c");
                    else if (v instanceof Truck) sb.append("T");
                    else if (v instanceof Bus) sb.append("B");
                    else sb.append("v"); // Fallback character tag for generic vehicle definitions
                }
                // --- CONDITION B: CELL EMPTY - EVALUATING BASE CELL LANDSCAPE SUBSTRATES ---
                else {
                    switch (cell.getType()) {
                        case ROAD:  sb.append("."); break; // Standard drivable track
                        case GRASS: sb.append(" "); break; // Off-road safety landscape
                        case WALL:  sb.append("X"); break; // Solid collision hazard barrier
                        case ENTRY: sb.append("E"); break; // Source generator entrance point
                        case EXIT:  sb.append("S"); break; // Sink exit point
                        default:    sb.append("?"); break; // Undefined edge cases safe fallbacks
                    }
                }
            }
            sb.append("|"); // Lane boundary suffix divider
            System.out.println(sb.toString());
        }
        printBorder(length);
    }

    /**
     * Renders a horizontal border outline header/footer line to structure grid prints clearly.
     *
     * @param length the target longitudinal track matrix count defining the spacing loop index limit
     */
    private static void printBorder(int length) {
        System.out.print("+");
        for (int i = 0; i < length; i++) {
            System.out.print("-");
        }
        System.out.println("+");
    }
}