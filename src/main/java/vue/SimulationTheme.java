package vue;

import javafx.scene.paint.Color;

/**
 * An immutable data record defining the color palette used for rendering the simulation workspace.
 * It contains color mappings for infrastructure elements (asphalt, lanes) and dynamic states
 * (empty cells, speeds, and driving styles).
 * * @param asphaltColor   the primary color used for drawing roads and asphalt zones
 * @param laneLineColor  the color allocated for dividing lane separation lines
 * @param emptyCellColor the default background cell color when no specific layout or vehicle is present
 * @param lowSpeedColor  the visual gradient anchor for stationary or slow-moving vehicles
 * @param highSpeedColor the visual gradient anchor for fluent, fast-moving vehicles
 * * @author YourName
 * @version 1.1
 */
public record SimulationTheme(
        Color asphaltColor,
        Color laneLineColor,
        Color emptyCellColor,
        Color lowSpeedColor,
        Color highSpeedColor
) {
    /**
     * Factory method that creates a pre-configured modern theme with a cohesive, professional dark palette.
     *
     * @return a default, modern instance of {@link SimulationTheme}
     */
    public static SimulationTheme createModernTheme() {
        return new SimulationTheme(
                Color.web("#2C3E50"),      // Asphalt: Dark slate gray
                Color.web("#7F8C8D"),      // Lane lines: Medium light gray
                Color.web("#34495E"),      // Empty cells: Discreet off-dark blue
                Color.web("#E74C3C"),      // Stopped / Slow vehicles: Flat red
                Color.web("#2ECC71")       // Fluid / Fast vehicles: Vibrant emerald green
        );
    }

    /**
     * Returns the color representation for an aggressive behavior profile.
     *
     * @return a striking neon orange-red color token
     */
    public Color aggressiveColor() {
        return Color.web("#FF3300");
    }

    /**
     * Returns the color representation for a panicked behavior profile.
     *
     * @return a bright cyan / electric blue color token
     */
    public Color panickedColor() {
        return Color.web("#00E5FF");
    }

    /**
     * Returns the color representation for a crazy behavior profile.
     *
     * @return an intense magenta / fuchsia color token
     */
    public Color crazyColor() {
        return Color.web("#FF00FF");
    }

    /**
     * Returns the color representation for a calm behavior profile.
     *
     * @return a transparent color token (indicating no specific profile accentuation needed)
     */
    public Color calmColor() {
        return Color.TRANSPARENT;
    }
}