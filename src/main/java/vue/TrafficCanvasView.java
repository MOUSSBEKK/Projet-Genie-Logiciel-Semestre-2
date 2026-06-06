package vue;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import modele.Cell;
import modele.Grid;
import modele.Vehicle;

import java.util.HashSet;
import java.util.Set;

public class TrafficCanvasView extends Canvas {
    private final SimulationTheme theme;
    private final double cellSize;

    public TrafficCanvasView(int length, int laneCount, double cellSize, SimulationTheme theme) {
        super(length * cellSize, laneCount * cellSize);
        this.cellSize = cellSize;
        this.theme = theme;
    }

    public void render(Grid grid, double progress) {
        GraphicsContext gc = this.getGraphicsContext2D();
        int length = grid.getLength();
        Cell[][] cells = grid.getCells();
        int laneCount = cells.length;

        // 1. Peindre l'asphalte
        gc.setFill(theme.asphaltColor());
        gc.fillRect(0, 0, getWidth(), getHeight());

        // 2. Dessiner le décor
        for (int lane = 0; lane < laneCount; lane++) {
            for (int pos = 0; pos < length; pos++) {
                Cell cell = cells[lane][pos];
                switch (cell.getType()) {
                    case GRASS:
                        gc.setFill(Color.web("#27AE60"));
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case WALL:
                        gc.setFill(Color.web("#7F8C8D"));
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case ENTRY:
                        gc.setFill(Color.web("#2980B9"));
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case EXIT:
                        gc.setFill(Color.web("#D35400"));
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    default: break;
                }
                gc.setStroke(theme.emptyCellColor().deriveColor(0, 1, 1, 0.2));
                gc.setLineWidth(0.5);
                gc.strokeRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
            }
        }

        // 3. Lignes pointillées
        gc.setStroke(theme.laneLineColor());
        gc.setLineWidth(1.5);
        gc.setLineDashes(10, 15);
        for (int i = 1; i < laneCount; i++) {
            double y = i * cellSize;
            gc.strokeLine(0, y, getWidth(), y);
        }

        // 4. ⭐ DESSINER LES VÉHICULES POLYMORPHES ⭐
        Set<Vehicle> drawnVehicles = new HashSet<>();
        double gridPixelWidth = length * cellSize; // Largeur totale de la piste en pixels

        for (int lane = 0; lane < laneCount; lane++) {
            for (int pos = 0; pos < length; pos++) {
                Cell cell = cells[lane][pos];

                if (cell.isVehicule()) {
                    Vehicle v = cell.getVehicule();

                    // On s'assure de ne dessiner chaque véhicule long qu'une seule fois !
                    if (drawnVehicles.contains(v)) continue;
                    drawnVehicles.add(v);

                    int speed = v.getSpeed();

                    // Calcul de la fluidité de la TÊTE
                    double trueCellHeadX = v.getX() - (speed * (1.0 - progress));

                    // Sécurisation de la boucle infinie (Pac-Man effect)
                    while (trueCellHeadX < 0) trueCellHeadX += length;
                    while (trueCellHeadX >= length) trueCellHeadX -= length;

                    // On calcule la position ARRIÈRE du véhicule (c'est de là qu'on commence à dessiner)
                    double trueCellRearX = trueCellHeadX - v.getLength() + 1;

                    // Dimensions en pixels
                    double y = lane * cellSize;
                    double pixelWidth = v.getLength() * cellSize;

                    Color vehicleColor = speed > 0
                            ? theme.lowSpeedColor().interpolate(theme.highSpeedColor(), Math.min((double) speed / 5.0, 1.0))
                            : theme.lowSpeedColor();

                    // L'ASTUCE MAGIQUE POUR LE PAC-MAN EFFECT :
                    // On dessine le véhicule 3 fois (à gauche, au centre, à droite).
                    // JavaFX cachera tout seul ce qui dépasse de l'écran, ce qui crée une transition
                    // parfaite quand un long camion traverse le bord de l'écran.
                    for (int offset = -1; offset <= 1; offset++) {
                        double x = (trueCellRearX * cellSize) + (offset * gridPixelWidth);

                        // --- LA CARROSSERIE (S'adapte à la longueur) ---
                        gc.setFill(vehicleColor);
                        gc.fillRoundRect(x + 2, y + 2, pixelWidth - 4, cellSize - 4, 6, 6);

                        // --- DETAILS COMMUNS ---
                        // Pare-brise avant (vers la droite)
                        gc.setFill(Color.web("#1A252F"));
                        gc.fillRoundRect(x + pixelWidth - 10, y + 4, 4, cellSize - 8, 2, 2);

                        // Lunette arrière (vers la gauche)
                        gc.fillRect(x + 4, y + 4, 3, cellSize - 8);

                        // Phares avant (Jaunes)
                        gc.setFill(Color.LIGHTYELLOW);
                        gc.fillOval(x + pixelWidth - 5, y + 3, 3, 3);
                        gc.fillOval(x + pixelWidth - 5, y + cellSize - 6, 3, 3);

                        // --- ⭐ DÉTAILS VISUELS PAR TYPE (Polymorphisme) ⭐ ---
                        /* TODO: Truck and bus
                        if (v instanceof Truck) {
                            // On dessine la cassure entre la cabine et la remorque du camion
                            gc.setFill(Color.web("#2C3E50", 0.6));
                            gc.fillRect(x + pixelWidth - cellSize, y + 2, 3, cellSize - 4);
                        }
                        else if (v instanceof Bus) {
                            // On dessine un long bandeau noir/bleuté pour les fenêtres latérales du bus
                            gc.setFill(Color.web("#34495E", 0.7));
                            gc.fillRect(x + 12, y + 4, pixelWidth - 28, cellSize - 8);
                        }
                        */
                    }
                }
            }
        }
    }
}