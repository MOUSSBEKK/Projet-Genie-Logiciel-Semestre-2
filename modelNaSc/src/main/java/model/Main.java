package model;

public class Main {
    public static void main(String[] args){
        Road road = new Road(50,9,0.1);
        road.fill(20);
        int steps = 100;
        System.out.println(road);
        for (int i=0; i<steps; i++){
            road.step();
            System.out.println(road);
        }

    }
}
