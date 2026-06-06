package modele;

public enum CellType {
    ROAD,   // Route normale
    GRASS,  // Décoration, infranchissable
    WALL,   // Obstacle solide, infranchissable
    ENTRY,  // Point d'apparition des véhicules
    EXIT    // Point de destruction (Garbage Collector)
}