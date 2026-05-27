package model;
import java.util.Scanner;

public class Main {
    public static void start(){
        System.out.println("Did you want :\n 0 : Start new simulation\n 1 : Load a simulation");
        Scanner sc = new Scanner(System.in);
        int choice = sc.nextInt();
        sc.nextLine(); // Consume the newline left by nextInt()
        
        Road road = null;
        switch (choice) {
            case 1:
                System.out.println("Enter the filename");
                String file = sc.nextLine();
                road = SimulationSaver.loadSimulation(file);
                break;
            case 0:
                road = new Road(2,50,9,0.1);
                break;
            default:
                System.exit(0);
                break;
        }
        road.fill(1,20);
        int steps = 100;
        System.out.println(road);
        for (int i=0; i<steps; i++){
            road.step();
            System.out.println(road);
        }
        sc.close();
    }
    public static void main(String[] args){
        start();
    }
}
