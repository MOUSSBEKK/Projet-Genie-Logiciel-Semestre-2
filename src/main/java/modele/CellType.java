package modele;

/**
 * Énumération des différents types de cellules possibles dans la grille.
 * Définit la nature physique et comportementale de chaque case de l'automate cellulaire.
 */
public enum CellType {
    /** Route normale où les véhicules peuvent circuler. */
    ROAD,   
    /** Élément de décoration, considéré comme infranchissable par les véhicules. */
    GRASS,  
    /** Obstacle solide, infranchissable et arrêtant brutalement la progression. */
    WALL,   
    /** Point de génération/apparition automatique des véhicules. */
    ENTRY,  
    /** Point de sortie de la simulation, détruisant les véhicules qui l'atteignent. */
    EXIT,    
    /** Point de looping de la simulation */
    LOOPER
}