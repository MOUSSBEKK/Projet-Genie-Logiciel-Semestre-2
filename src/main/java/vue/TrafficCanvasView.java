package vue;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import modele.Cell;
import modele.Grid;
import modele.Vehicle;

public class TrafficCanvasView extends Canvas {
    private final SimulationTheme theme;
    private final double cellSize;

    public TrafficCanvasView(int length, int laneCount, double cellSize, SimulationTheme theme) {
        super(length * cellSize, laneCount * cellSize);
        this.cellSize = cellSize;
        this.theme = theme;
    }

    // ⭐ Ajout du paramètre 'progress' (de 0.0 à 1.0)
    public void render(Grid grid, double progress) {
        GraphicsContext gc = this.getGraphicsContext2D();
        int length = grid.getLength();
        Cell[][] cells = grid.getCells();
        int laneCount = cells.length;

        // 1. Peindre l'asphalte (Fond)
        gc.setFill(theme.asphaltColor());
        gc.fillRect(0, 0, getWidth(), getHeight());

        // 2. Dessiner les contours des cellules (Grille)
        gc.setStroke(theme.emptyCellColor().deriveColor(0, 1, 1, 0.4));
        gc.setLineWidth(0.5);
        for (int lane = 0; lane < laneCount; lane++) {
            for (int pos = 0; pos < length; pos++) {
                gc.strokeRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
            }
        }

        // 3. Dessiner les lignes pointillées entre les voies
        gc.setStroke(theme.laneLineColor());
        gc.setLineWidth(1.5);
        gc.setLineDashes(10, 15);
        for (int i = 1; i < laneCount; i++) {
            double y = i * cellSize;
            gc.strokeLine(0, y, getWidth(), y);
        }

        // 4. ⭐ DESSINER LES VOITURES (Avec interpolation fluide) ⭐
        for (int lane = 0; lane < laneCount; lane++) {
            for (int pos = 0; pos < length; pos++) {
                Cell cell = cells[lane][pos];

                if (cell.isVehicule()) {
                    Vehicle v = cell.getVehicule();
                    int speed = v.getSpeed();

                    // --- LA MAGIE DE LA FLUIDITÉ ---
                    // On calcule où était la voiture au tour précédent, et on la fait glisser vers sa nouvelle position
                    double trueCellX = v.getX() - (speed * (1.0 - progress));

                    // Gestion du "bouclage" si la voiture traverse le bord de l'écran
                    if (trueCellX < 0) {
                        trueCellX += length;
                    }

                    // Position finale en pixels sur l'écran
                    double x = trueCellX * cellSize;
                    double y = lane * cellSize;

                    // --- LE DESIGN DE LA VOITURE ---
                    // A. Carrosserie (Couleur dynamique selon la vitesse)
                    Color vehicleColor = speed > 0
                            ? theme.lowSpeedColor().interpolate(theme.highSpeedColor(), Math.min((double) speed / 5.0, 1.0))
                            : theme.lowSpeedColor();
                    gc.setFill(vehicleColor);
                    gc.fillRoundRect(x + 2, y + 2, cellSize - 4, cellSize - 4, 6, 6);

                    // B. Pare-brise avant (vers la droite)
                    gc.setFill(Color.web("#1A252F"));
                    gc.fillRoundRect(x + cellSize - 8, y + 4, 4, cellSize - 8, 2, 2);

                    // C. Lunette arrière (vers la gauche)
                    gc.fillRect(x + 4, y + 4, 3, cellSize - 8);

                    // D. Phares avant (Jaunes)
                    gc.setFill(Color.LIGHTYELLOW);
                    gc.fillOval(x + cellSize - 3, y + 3, 3, 3); // Haut
                    gc.fillOval(x + cellSize - 3, y + cellSize - 6, 3, 3); // Bas
                }
            }
        }
    }
}