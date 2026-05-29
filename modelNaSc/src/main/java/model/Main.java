package model;
import java.util.Scanner;
import java.io.IOException;
import java.lang.Thread;

public class Main {
    public static void main(String[] args) throws InterruptedException, IOException{
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("Did you want :\n 0 : Start new simulation\n 1 : Load a simulation\n 2 : Quit");
            int choice = sc.nextInt();
            sc.nextLine(); // Consume the newline left by nextInt()

            Road road;
            switch (choice) {
                case 1:
                    System.out.println("Enter the filename");
                    String file = sc.nextLine();
                    road = SimulationSaver.loadSimulation(file);
                    if (road == null) {
                        System.out.println("Unable to load this file. Back to menu.");
                        continue;
                    }
                    break;
                case 0:
                    road = new Road(2,50,9,0.1);
                    road.fill(1,20);
                    break;
                case 2:
                    sc.close();
                    return;
                default:
                    System.out.println("Unknown choice. Back to menu.");
                    continue;
            }

            int steps = 100;
            System.out.println("Simulation started. Type 's' then Enter to save and return to menu.");
            System.out.println(road);

            boolean backToMenu = false;
            for (int i = 0; i < steps; i++) {
                road.step();
                Thread.sleep(4000);
                System.out.println(road);

                if (System.in.available() > 0) {
                    String command = sc.nextLine().trim();
                    if (command.equalsIgnoreCase("s")) {
                        System.out.println("Save filename:");
                        String saveFile = sc.nextLine().trim();
                        boolean saved = SimulationSaver.saveSimulation(road, saveFile);
                        if (saved) {
                            System.out.println("Simulation saved in " + saveFile + ". Returning to menu.");
                        } else {
                            System.out.println("Save failed. Returning to menu.");
                        }
                        backToMenu = true;
                        break;
                    }
                }
            }

            if (!backToMenu) {
                System.out.println("Simulation finished. Returning to menu.");
            }
        }
    }
}
