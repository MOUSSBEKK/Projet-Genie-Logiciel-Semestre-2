package vue;

import javafx.scene.paint.Color;

public record SimulationTheme(
        Color asphaltColor,
        Color laneLineColor,
        Color emptyCellColor,
        Color lowSpeedColor,
        Color highSpeedColor
) {
    public static SimulationTheme createModernTheme() {
        return new SimulationTheme(
                Color.web("#2C3E50"),      //  Gris foncé bleuté
                Color.web("#7F8C8D"),      //  Gris clair
                Color.web("#34495E"),      // cellue vide : Discrètes
                Color.web("#E74C3C"),      // Véhicules à l'arrêt/lents : Rouge
                Color.web("#2ECC71")       // Véhicules fluides : Vert
        );
    }
}