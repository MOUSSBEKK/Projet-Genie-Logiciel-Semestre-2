package modele;

/**
 * Enumeration of the different possible cell types in the grid.
 * Defines the physical and behavioral nature of each cell in the cellular automaton.
 */
public enum CellType {
    /** Normal road where vehicles can circulate. */
    ROAD,   
    /** Decorative element, considered impassable by vehicles. */
    GRASS,  
    /** Solid obstacle, impassable and abruptly stopping any progression. */
    WALL,   
    /** Automatic vehicle spawning/generation point. */
    ENTRY,  
    /** Simulation exit point, removing vehicles that reach it. */
    EXIT,
    
    ENTRY_AGRESSIVE,

    ENTRY_CALM,

    ENTRY_PANICKED,

    ENTRY_CRAZY
}