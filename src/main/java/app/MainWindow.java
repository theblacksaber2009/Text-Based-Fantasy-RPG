package app;

import engine.GameEngine;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.GameState;
import model.Player;
import ui.StatusBar;
import ui.StoryArea;

/**
 * The main application window.
 *
 * <p>This class wires the model, the engine, and the view components together.
 * It is the "View" orchestration layer and deliberately contains no game logic
 * itself - all logic lives in {@link GameEngine}.</p>
 */
public final class MainWindow {

    private final GameEngine engine;
    private final StoryArea storyArea = new StoryArea();
    private final ListView<String> inventoryView = new ListView<>();
    private final ListView<String> questsView = new ListView<>();
    private final TextField inputField = new TextField();
    private final Button sendButton = new Button("Send");

    /**
     * Creates the main window with a fresh player and game state.
     */
    public MainWindow() {
        Player player = new Player("Adventurer");
        engine = new GameEngine(new GameState(player));
    }

    /**
     * Builds and displays the window on the given stage.
     *
     * @param stage the stage to show the window on
     */
    public void show(Stage stage) {
        stage.setTitle("AI Dungeon");
        stage.setScene(createScene());
        refreshStory();
        stage.show();
    }

    private Scene createScene() {
        BorderPane root = new BorderPane();

        root.setTop(new StatusBar(engine.getState().getPlayer()).getNode());
        root.setCenter(createStoryCenter());
        root.setLeft(createSidePanel());
        root.setBottom(createInputBar());

        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(getClass().getResource("/ui/dark.css").toExternalForm());
        return scene;
    }

    /**
     * Wraps the story area so it fills the center of the window.
     */
    private VBox createStoryCenter() {
        ScrollPane scrollPane = storyArea.asScrollPane();
        VBox box = new VBox(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        box.setPadding(new Insets(10));
        return box;
    }

    /**
     * Builds the left panel containing the inventory and quest lists.
     */
    private VBox createSidePanel() {
        inventoryView.setItems(engine.getState().getPlayer().getInventory());
        questsView.setItems(engine.getState().getPlayer().getQuests());

        VBox inventoryBox = new VBox(new Label("Inventory"), inventoryView);
        VBox questsBox = new VBox(new Label("Quests"), questsView);

        VBox.setVgrow(inventoryView, Priority.ALWAYS);
        VBox.setVgrow(questsView, Priority.ALWAYS);

        VBox panel = new VBox(10, inventoryBox, questsBox);
        panel.setPadding(new Insets(10));
        panel.setPrefWidth(200);
        return panel;
    }

    /**
     * Builds the bottom bar with the input field and send button, and wires the
     * handlers that forward player input to the engine.
     */
    private HBox createInputBar() {
        inputField.setPromptText("What do you do?");
        inputField.setOnAction(e -> sendAction());

        sendButton.setOnAction(e -> sendAction());
        sendButton.setDefaultButton(true);

        HBox.setHgrow(inputField, Priority.ALWAYS);

        HBox bar = new HBox(8, inputField, sendButton);
        bar.setPadding(new Insets(10));
        return bar;
    }

    /**
     * Sends the current input to the engine and refreshes the story area.
     */
    private void sendAction() {
        String input = inputField.getText();
        inputField.clear();

        engine.processAction(input);
        refreshStory();
    }

    /**
     * Re-renders the story area from the model's story log.
     */
    private void refreshStory() {
        storyArea.clear();
        engine.getState().getStoryLog().forEach(storyArea::appendLine);
    }
}
