package console;

import modele.Cell;
import modele.CellType;
import modele.Grid;
import modele.Simulation;
import modele.Vehicle;
import modele.Car;
import modele.Truck;
import modele.Bus;
import modele.rules.EntryRule;

import java.util.Locale;
import java.util.Scanner;

/**
 * An interactive Command Line Interface (CLI) application runner for the traffic simulation.
 * Fully equipped with Crash-Proof Input Validation, Rule Diagnostics, and ANSI Animations.
 */
public class MainCLI {

    // ANSI Color Codes for terminal visual clarity
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_CYAN = "\u001B[36m";   // Default / Distracted
    public static final String ANSI_RED = "\u001B[31m";    // Agressive
    public static final String ANSI_YELLOW = "\u001B[33m";
    public static final String ANSI_GREEN = "\u001B[32m";  // Calm
    public static final String ANSI_BLUE = "\u001B[34m";   // Panicked
    public static final String ANSI_PURPLE = "\u001B[35m"; // Crazy

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // CRASH FIX 1: Force standard format (dot instead of comma for decimals)
        scanner.useLocale(Locale.US);

        int length = 200;
        int lanes = 10;

        System.out.println("=== TRAFFIC SIMULATOR (CRASH-PROOF CLI) ===");

        Grid grid = new Grid(length, lanes);
        Simulation simulation = new Simulation();

        // Populate the simulation matrix with basic road cells by default
        grid.fillWithCellType(CellType.ROAD);

        boolean running = true;

        while (running) {
            System.out.println("\n--- MENU (Tick: " + simulation.getCurrentTick() + ") ---");
            System.out.println("1. Print Grid");
            System.out.println("2. Next Tick (Step forward)");
            System.out.println("3. Run Continuous (Simulate N ticks with Animation)");
            System.out.println("4. Add Vehicle (Car/Truck/Bus)");
            System.out.println("5. Place Obstacle / Entry / Exit");
            System.out.println("6. Show Vehicle Diagnostics (Rule Visibility)");
            System.out.println("7. Simulation Settings (Entry Rate / Braking Proba)");
            System.out.println("8. Exit");

            // CRASH FIX 2: Secure integer input
            int choice = getSafeInt(scanner, "Choose an action: ");

            switch (choice) {
                case 1:
                    printGrid(grid);
                    break;
                case 2:
                    simulation.update(grid);
                    printGrid(grid);
                    break;
                case 3:
                    int ticksToRun = getSafeInt(scanner, "How many ticks would you like to simulate? : ");
                    runContinuous(simulation, grid, Math.max(1, ticksToRun)); // Prevent negative ticks
                    break;
                case 4:
                    addVehicleInteractive(scanner, grid, lanes, length);
                    break;
                case 5:
                    modifyCellInteractive(scanner, grid, lanes, length);
                    break;
                case 6:
                    printVehicleDiagnostics(grid);
                    break;
                case 7:
                    changeSettingsInteractive(scanner, simulation);
                    break;
                case 8:
                    running = false;
                    System.out.println("Closing simulator...");
                    break;
                default:
                    System.out.println("Unknown option. Please select a number between 1 and 8.");
            }
        }
        scanner.close();
    }

    // =========================================================================
    // ANSI ANIMATION / CLEAR SCREEN
    // =========================================================================

    /**
     * Clears the terminal screen and resets the cursor position to top-left.
     * Works in most modern terminals supporting ANSI escape sequences.
     */
    private static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    // =========================================================================
    // ANTI-CRASH UTILITY METHODS
    // =========================================================================

    /**
     * Safely reads an integer from the console, preventing InputMismatchException crashes.
     */
    private static int getSafeInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                return scanner.nextInt();
            } else {
                System.out.println("Invalid input. Please enter a whole number.");
                scanner.next(); // Consume the bad input to avoid infinite loop
            }
        }
    }

    /**
     * Safely reads a double from the console, preventing InputMismatchException crashes.
     */
    private static double getSafeDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextDouble()) {
                return scanner.nextDouble();
            } else {
                System.out.println("Invalid input. Please enter a valid decimal number (use '.' e.g., 0.8).");
                scanner.next(); // Consume the bad input to avoid infinite loop
            }
        }
    }

    // =========================================================================
    // SIMULATION MENUS & LOGIC
    // =========================================================================

    private static void printVehicleDiagnostics(Grid grid) {
        System.out.println("\n--- VEHICLE DIAGNOSTICS & TELEMETRY ---");
        int vehicleCount = 0;

        for (int l = 0; l < grid.getLanes(); l++) {
            for (int p = 0; p < grid.getLength(); p++) {
                Cell cell = grid.getCells()[l][p];
                if (cell.isVehicle()) {
                    Vehicle v = cell.getVehicle();
                    // Head filter
                    if (v.getX() == p && v.getY() == l) {
                        vehicleCount++;
                        String type = v.getClass().getSimpleName();

                        System.out.printf("[%s] Pos:(%d, %d) | Speed: %d/%d | Behavior: %-10s | State: %s%n",
                                type, v.getY(), v.getX(), v.getSpeed(), v.getMaxSpeed(), v.getBehavior(), v.getState().toString());
                    }
                }
            }
        }

        if (vehicleCount == 0) {
            System.out.println("No vehicles currently on the grid.");
        } else {
            System.out.println("Total vehicles: " + vehicleCount);
        }
    }

    private static void changeSettingsInteractive(Scanner scanner, Simulation simulation) {
        System.out.println("\n--- SIMULATION SETTINGS ---");

        double spawnRate = -1;
        while (spawnRate < 0.0 || spawnRate > 1.0) {
            spawnRate = getSafeDouble(scanner, "Enter new Spawn Rate for EntryRule (0.0 to 1.0) [Current: dynamic]: ");
            if (spawnRate < 0.0 || spawnRate > 1.0) System.out.println("Value must be between 0.0 and 1.0.");
        }
        EntryRule.setTauxApparition(spawnRate);
        System.out.println("Spawn rate updated.");

        double brakeProba = -1;
        while (brakeProba < 0.0 || brakeProba > 1.0) {
            brakeProba = getSafeDouble(scanner, "Enter new Random Braking Probability (0.0 to 1.0): ");
            if (brakeProba < 0.0 || brakeProba > 1.0) System.out.println("Value must be between 0.0 and 1.0.");
        }
        simulation.setProbabiliteFreinage(brakeProba);
        System.out.println("Braking probability updated.");
    }

    private static void runContinuous(Simulation sim, Grid grid, int ticks) {
        for (int i = 0; i < ticks; i++) {
            sim.update(grid);
            clearScreen(); // <--- ANIMATION EFFECT: CLEAR BEFORE PRINTING
            System.out.println("=== TRAFFIC SIMULATOR (ANIMATION RUNNING) ===");
            System.out.println("\nTick : " + sim.getCurrentTick());
            printGrid(grid);
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Simulation interrupted.");
                break;
            }
        }
    }

    private static void addVehicleInteractive(Scanner scanner, Grid grid, int maxLanes, int maxLength) {
        System.out.println("Vehicle Type: 1=Car(c), 2=Truck(T), 3=Bus(B)");
        int type = getSafeInt(scanner, "Choose Type (1-3): ");
        int l = getSafeInt(scanner, "Enter Lane (0 to " + (maxLanes - 1) + "): ");
        int p = getSafeInt(scanner, "Enter Position (0 to " + (maxLength - 1) + "): ");

        if (isValid(l, p, maxLanes, maxLength)) {
            if (type == 1) grid.placeCar(l, p, 1);
            else if (type == 2) grid.placeTruck(l, p, 1);
            else if (type == 3) grid.placeBus(l, p, 1);
            else System.out.println("Invalid vehicle type.");
            System.out.println("Vehicle placement processed.");
        } else {
            System.out.println("Placement rejected: Target coordinates out of bounds!");
        }
    }

    private static void modifyCellInteractive(Scanner scanner, Grid grid, int maxLanes, int maxLength) {
        System.out.println("Cell Type: 1=Wall(X), 2=Exit(S), 3=Entry(E)");
        int type = getSafeInt(scanner, "Choose Type (1-3): ");
        int l = getSafeInt(scanner, "Enter Lane (0 to " + (maxLanes - 1) + "): ");
        int p = getSafeInt(scanner, "Enter Position (0 to " + (maxLength - 1) + "): ");

        if (isValid(l, p, maxLanes, maxLength)) {
            CellType ct = CellType.ROAD;
            if (type == 1) ct = CellType.WALL;
            else if (type == 2) ct = CellType.EXIT;
            else if (type == 3) ct = CellType.ENTRY;

            grid.getCells()[l][p].setType(ct);
            System.out.println("Cell infrastructure modified successfully.");
        } else {
            System.out.println("Placement rejected: Target coordinates out of bounds!");
        }
    }

    private static boolean isValid(int l, int p, int maxLanes, int maxLength) {
        return l >= 0 && l < maxLanes && p >= 0 && p < maxLength;
    }

    private static void printGrid(Grid grid) {
        int length = grid.getLength();
        int lanes = grid.getLanes();
        Cell[][] cells = grid.getCells();

        printBorder(length);
        for (int l = 0; l < lanes; l++) {
            StringBuilder sb = new StringBuilder();
            sb.append("|");

            for (int p = 0; p < length; p++) {
                Cell cell = cells[l][p];
                Vehicle v = cell.getVehicle();

                if (v != null) {
                    // 1. Determine color by behavior
                    String behaviorColor = ANSI_RESET;
                    switch (v.getBehavior()) {
                        case CALM:
                            behaviorColor = ANSI_GREEN;
                            break;
                        case PANICKED:
                            behaviorColor = ANSI_BLUE;
                            break;
                        case AGRESSIVE:
                            behaviorColor = ANSI_RED;
                            break;
                        case CRAZY:
                            behaviorColor = ANSI_PURPLE;
                            break;
                        default:
                            behaviorColor = ANSI_CYAN;
                            break;
                    }

                    // 2. Determine symbol by vehicle type
                    String vehicleSymbol = "v";
                    if (v instanceof Car) vehicleSymbol = "c";
                    else if (v instanceof Truck) vehicleSymbol = "T";
                    else if (v instanceof Bus) vehicleSymbol = "B";

                    // 3. Assemble and render
                    sb.append(behaviorColor).append(vehicleSymbol).append(ANSI_RESET);
                }
                else {
                    switch (cell.getType()) {
                        case ROAD:  sb.append("."); break;
                        case GRASS: sb.append(ANSI_GREEN + " " + ANSI_RESET); break;
                        case WALL:  sb.append("X"); break;
                        case ENTRY: sb.append("E"); break;
                        case EXIT:  sb.append("S"); break;
                        default:    sb.append("?"); break;
                    }
                }
            }
            sb.append("|");
            System.out.println(sb.toString());
        }
        printBorder(length);
    }

    private static void printBorder(int length) {
        System.out.print("+");
        for (int i = 0; i < length; i++) System.out.print("-");
        System.out.println("+");
    }
}