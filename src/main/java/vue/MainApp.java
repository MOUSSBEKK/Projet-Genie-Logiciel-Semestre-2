package vue;

import javafx.application.Application;
import javafx.stage.Stage;
import modele.Grid;

public class MainApp extends Application {

    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.primaryStage.setTitle("Traffic Simulator");
        showMainMenu();
        this.primaryStage.setFullScreen(true);
        this.primaryStage.show();
    }

    public void showMainMenu() {
        primaryStage.setScene(MainMenuView.createScene(this));
        primaryStage.setFullScreen(true);
    }

    public void launchSimulation(Grid grid, int length, int lanes) {
        primaryStage.setScene(SimulationWorkspace.createScene(this, grid, length, lanes));
        primaryStage.setFullScreen(true);
    }

    public static void main(String[] args) {
        launch(args);
    }
}