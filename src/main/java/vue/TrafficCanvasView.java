package vue;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import modele.Cell;
import modele.Grid;
import modele.Vehicle;
import modele.Car;
import modele.Bus;
import modele.Truck;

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

                    case ENTRY_AGRESSIVE:
                        gc.setFill(Color.web("#E74C3C")); // Rouge (Agressif)
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case ENTRY_PANICKED:
                        gc.setFill(Color.web("#00BCD4")); // Cyan (Paniqué)
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case ENTRY_CRAZY:
                        gc.setFill(Color.web("#9B59B6")); // Violet/Magenta (Fou)
                        gc.fillRect(pos * cellSize, lane * cellSize, cellSize, cellSize);
                        break;
                    case ENTRY_CALM:
                        gc.setFill(Color.web("#2ECC71")); // Vert clair (Calme)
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

                if (cell.isVehicle()) {
                    Vehicle v = cell.getVehicle();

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
                    // L'ASTUCE MAGIQUE POUR LE PAC-MAN EFFECT
                    for (int offset = -1; offset <= 1; offset++) {
                        double x = (trueCellRearX * cellSize) + (offset * gridPixelWidth);

                        // --- 1. IDENTIFICATION DU COMPORTEMENT ---
                        Color behaviorColor = null;
                        switch (v.getBehavior()) {
                            case AGRESSIVE:
                                behaviorColor = Color.web("#FF3300");
                                break; // Rouge/Orange vif
                            case PANICKED:
                                behaviorColor = Color.web("#00E5FF");
                                break; // Cyan fluo
                            case CRAZY:
                                behaviorColor = Color.web("#FF00FF");
                                break; // Magenta pur
                            default:
                                break; // CALM ou normal
                        }

                        // --- 2. L'AURA (Dessinée EN DESSOUS de la carrosserie) ---
                        if (behaviorColor != null) {
                            // On crée un halo semi-transparent (40% d'opacité) qui déborde de la voiture
                            gc.setFill(behaviorColor.deriveColor(0, 1, 1, 0.4));
                            gc.fillRoundRect(x, y, pixelWidth, cellSize, 8, 8);
                        }

                        // --- 3. LA CARROSSERIE (S'adapte à la longueur et à la vitesse) ---
                        gc.setFill(vehicleColor);
                        gc.fillRoundRect(x + 2, y + 2, pixelWidth - 4, cellSize - 4, 6, 6);

                        // --- 4. LE MARQUAGE SUR LE TOIT (Très visible même de loin) ---
                        if (behaviorColor != null) {
                            gc.setFill(behaviorColor);
                            // Une bande centrale verticale sur le toit (façon voiture de course ou gyrophare)
                            gc.fillRect(x + (pixelWidth / 2) - 3, y + 2, 6, cellSize - 4);
                        }

                        // --- 5. DETAILS COMMUNS ---
                        // Pare-brise avant (vers la droite)
                        gc.setFill(Color.web("#1A252F"));
                        gc.fillRoundRect(x + pixelWidth - 10, y + 4, 4, cellSize - 8, 2, 2);

                        // Lunette arrière (vers la gauche)
                        gc.fillRect(x + 4, y + 4, 3, cellSize - 8);

                        // Phares avant (Jaunes)
                        gc.setFill(Color.LIGHTYELLOW);
                        gc.fillOval(x + pixelWidth - 5, y + 3, 3, 3);
                        gc.fillOval(x + pixelWidth - 5, y + cellSize - 6, 3, 3);

                        // --- 6. DÉTAILS VISUELS PAR TYPE (Polymorphisme) ---
                        if (v instanceof Truck) {
                            gc.setFill(Color.web("#2C3E50", 0.6));
                            gc.fillRect(x + pixelWidth - cellSize, y + 2, 3, cellSize - 4);
                        } else if (v instanceof Bus) {
                            gc.setFill(Color.web("#34495E", 0.7));
                            gc.fillRect(x + 12, y + 4, pixelWidth - 28, cellSize - 8);
                        }
                    }
                }
            }
        }
    }
}

