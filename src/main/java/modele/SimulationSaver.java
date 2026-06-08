package modele;

import java.io.*;

/**
 * Classe utilitaire de sauvegarde et chargement de l'état de la simulation.
 * Permet de sérialiser et désérialiser la matrice représentant la grille dans un fichier binaire.
 */
public class SimulationSaver {

    /**
     * Sauvegarde l'état courant de la grille de simulation dans un fichier.
     * Effectue une sérialisation complète de l'objet {@link Grid}.
     *
     * @param grid La grille contenant l'état du système à sauvegarder.
     * @param filename Le nom ou chemin du fichier dans lequel persister la grille (ex: "sauvegarde.save").
     * @return true si la sérialisation s'est déroulée avec succès, false en cas d'erreur E/S.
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
     * Charge une route/grille préalablement sauvegardée depuis un fichier.
     * Restaure l'Automate Cellulaire (grille de cellules) par désérialisation.
     *
     * @param filename Le nom ou chemin du fichier contenant la sauvegarde.
     * @return L'instance restaurée de l'objet {@link Grid}, ou null en cas d'erreur IO / ClassNotFound.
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