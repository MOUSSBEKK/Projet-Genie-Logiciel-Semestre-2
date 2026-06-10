package modele;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class SimulationSaver {

    public static final String SAVE_DIR = "sauvegardes";

    public static File getSaveDirectory() {
        File dir = new File(SAVE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static boolean saveSimulation(Grid grid, String filename) {
        // Force l'extension .save si l'utilisateur ne l'a pas écrite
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
     * Scanne le dossier de sauvegarde et retourne la liste des noms de fichiers .save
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