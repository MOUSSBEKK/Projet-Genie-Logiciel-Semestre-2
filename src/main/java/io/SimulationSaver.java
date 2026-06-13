package io;

import modele.Grid;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class responsible for saving and loading simulation states (Grid objects)
 * using Java Serialization, as well as managing the backup directory.
 */
public class SimulationSaver {

    public static final String SAVE_DIR = "sauvegardes";

    /**
     * Retrieves or creates the directory dedicated to saving simulations.
     *
     * @return A File object pointing to the save directory.
     */
    public static File getSaveDirectory() {
        File dir = new File(SAVE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    /**
     * Serializes and saves the current simulation grid to a file.
     *
     * @param grid     The simulation grid to save.
     * @param filename The desired target file name.
     * @return true if the save operation succeeded, false otherwise.
     */
    public static boolean saveSimulation(Grid grid, String filename) {
        // Enforce the .save extension if the user didn't write it
        if (!filename.endsWith(".save")) {
            filename += ".save";
        }
        File destFile = new File(getSaveDirectory(), filename);
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(destFile))) {
            oos.writeObject(grid);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Loads and deserializes a simulation grid from a file.
     *
     * @param filename The name of the file to load.
     * @return The restored Grid object, or null if an error occurred.
     */
    public static Grid loadSimulation(String filename) {
        File srcFile = new File(getSaveDirectory(), filename);
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(srcFile))) {
            return (Grid) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Scans the save directory and returns a list of all .save file names.
     *
     * @return A list containing the names of available save files.
     */
    public static List<String> getSavedFilesList() {
        List<String> fileNames = new ArrayList<>();
        File dir = getSaveDirectory();
        File[] files = dir.listFiles((directory, name) -> name.endsWith(".save"));
        
        if (files != null) {
            for (File file : files) {
                fileNames.add(file.getName());
            }
        }
        return fileNames;
    }
}