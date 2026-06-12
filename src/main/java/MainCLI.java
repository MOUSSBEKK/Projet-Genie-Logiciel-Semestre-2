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
 * Interactive Command Line Interface (CLI) version of the simulation.
 */
public class MainCLI {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int length = 40;
        int lanes = 3;

        System.out.println("=== TRAFFIC SIMULATOR (INTERACTIVE CLI) ===");

        Grid grid = new Grid(length, lanes);
        Simulation simulation = new Simulation();

        // Build the basic road
        for (int l = 0; l < lanes; l++) {
            for (int p = 0; p < length; p++) {
                grid.getCells()[l][p].setType(CellType.ROAD);
            }
        }

        boolean running = true;

        while (running) {
            System.out.println("\n--- MENU ---");
            System.out.println("1. Print Grid");
            System.out.println("2. Next Tick (Step)");
            System.out.println("3. Add Car");
            System.out.println("4. Add Wall");
            System.out.println("5. Exit");
            System.out.print("Choose an action: ");

            // Security against wrong inputs
            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.next(); // consume the bad input
                continue;
            }

            int choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    printGrid(grid);
                    break;
                case 2:
                    simulation.update(grid);
                    System.out.println("Simulation advanced by 1 tick.");
                    printGrid(grid);
                    break;
                case 3:
                    System.out.print("Enter Lane (0 to " + (lanes - 1) + "): ");
                    int l = scanner.nextInt();
                    System.out.print("Enter Position (0 to " + (length - 1) + "): ");
                    int p = scanner.nextInt();
                    if (isValid(l, p, lanes, length)) {
                        grid.placeCar(l, p, 0);
                        System.out.println("Car added.");
                    } else {
                        System.out.println("Out of bounds!");
                    }
                    break;
                case 4:
                    System.out.print("Enter Lane (0 to " + (lanes - 1) + "): ");
                    int wl = scanner.nextInt();
                    System.out.print("Enter Position (0 to " + (length - 1) + "): ");
                    int wp = scanner.nextInt();
                    if (isValid(wl, wp, lanes, length)) {
                        grid.getCells()[wl][wp].setType(CellType.WALL);
                        System.out.println("Wall added.");
                    } else {
                        System.out.println("Out of bounds!");
                    }
                    break;
                case 5:
                    running = false;
                    System.out.println("Exiting CLI...");
                    break;
                default:
                    System.out.println("Unknown command.");
            }
        }
        scanner.close();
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
                    if (v instanceof Car) sb.append("c");
                    else if (v instanceof Truck) sb.append("T");
                    else if (v instanceof Bus) sb.append("B");
                    else sb.append("v");
                } else {
                    switch (cell.getType()) {
                        case ROAD: sb.append("."); break;
                        case GRASS: sb.append(" "); break;
                        case WALL: sb.append("X"); break;
                        case ENTRY: sb.append("E"); break;
                        case EXIT: sb.append("S"); break;
                        default: sb.append("?"); break;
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
        for (int i = 0; i < length; i++) {
            System.out.print("-");
        }
        System.out.println("+");
    }
}