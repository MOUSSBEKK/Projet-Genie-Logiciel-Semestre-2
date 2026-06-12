package vue;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class MainMenuView {

    public static Scene createScene(MainApp app) {
        VBox menuRoot = new VBox(25);
        menuRoot.setAlignment(Pos.CENTER);
        menuRoot.setStyle("-fx-background-color: #2C3E50;");

        Label titleLabel = new Label("TRAFFIC SIMULATOR");
        titleLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #ECF0F1; -fx-padding: 0 0 20px 0;");

        Button btnNewSim = createMenuButton("New Simulation (Empty)", "#16A085");
        btnNewSim.setOnAction(e -> GridGeometryHandler.handleCreateNewPrompt(app));

        Button btnLoadSim = createMenuButton("Load Simulation", "#3498DB");
        btnLoadSim.setOnAction(e -> SimulationPersistenceHandler.handleLoad(app));

        menuRoot.getChildren().addAll(titleLabel, btnNewSim, btnLoadSim);

        return new Scene(menuRoot, 1024, 768);
    }

    private static Button createMenuButton(String text, String colorHex) {
        Button btn = new Button(text);
        btn.setStyle("-fx-font-size: 22px; -fx-padding: 15px; -fx-min-width: 320px; -fx-base: " + colorHex + "; -fx-text-fill: white; -fx-cursor: hand;");
        return btn;
    }
}