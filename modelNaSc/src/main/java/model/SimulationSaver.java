package model;

import java.io.*;

public class SimulationSaver {

    /**
     * Save the state of the simulation.
     * @param road The road at save.
     * @param filename Name of the save file.
     * @return true if the save is ok, false also.
     */
    public static boolean saveSimulation(Road road, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(road);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Load the state of the simulation from a save file.
     * @param filename Name of the save file.
     * @return Road loaded, or null in case of exception.
     */
    public static Road loadSimulation(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (Road) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
}
