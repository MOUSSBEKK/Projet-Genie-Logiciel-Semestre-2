package modele;

import java.io.*;

public class SimulationSaver {

    /**
     * Save the state of the simulation.
     * @param grid The grid to save.
     * @param filename Name of the save file.
     * @return true if the save is ok, false also.
     */
    public static boolean saveSimulation(Grid grid, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(grid);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Load the state of the simulation from a save file.
     * @param filename Name of the save file.
     * @return Grid loaded, or null in case of exception.
     */
    public static Grid loadSimulation(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (Grid) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
}