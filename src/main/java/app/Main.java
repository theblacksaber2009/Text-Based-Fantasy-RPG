package app;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Application entry point.
 *
 * <p>Launches the JavaFX runtime and hands control to {@link MainWindow}.
 * No game or UI logic lives here.</p>
 */
public final class Main extends Application {

    /**
     * Builds and shows the main window.
     *
     * @param stage the primary stage provided by the JavaFX runtime
     */
    @Override
    public void start(Stage stage) {
        new MainWindow().show(stage);
    }

    /**
     * Application entry point.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        launch(args);
    }
}
