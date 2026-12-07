package app;

import java.io.IOException;

import engine.GameEngine;
import engine.GameView;
import engine.SaveManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.GameState;
import ui.StatusBar;
import ui.StoryArea;

/**
 * The main application window.
 *
 * <p>This class wires the model, the engine, and the view components together.
 * It is the "View" orchestration layer and deliberately contains no game logic
 * itself - all logic lives in {@link GameEngine}.</p>
 *
 * <p>All appearance comes from {@code /ui/style.css}; no inline styling.</p>
 */
public final class MainWindow implements GameView {

    private static final Insets SIDE_PADDING = new Insets(12);

    private final GameState state = new GameState();
    private final SaveManager saveManager = new SaveManager(state);
    private final GameEngine engine = new GameEngine(state, saveManager, this);
    private final StoryArea storyArea = new StoryArea();
    private final ListView<String> inventoryView = new ListView<>();
    private final ListView<String> questsView = new ListView<>();
    private final TextField inputField = new TextField();
    private final Button sendButton = new Button("Send");
    private final Button saveButton = new Button("Save");
    private final Button loadButton = new Button("Load");

    /**
     * Creates the main window with a fresh game state and engine.
     */
    public MainWindow() {
    }

    /**
     * Builds and displays the window on the given stage.
     *
     * @param stage the stage to show the window on
     */
    public void show(Stage stage) {
        stage.setTitle("AI RPG");
        stage.setScene(createScene());
        stage.setOnCloseRequest(e -> engine.shutdown());
        refreshStory();
        stage.show();
    }

    private Scene createScene() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root-pane");

        root.setTop(createBanner());
        root.setCenter(createStoryPanel());
        root.setLeft(createSidePanel());
        root.setBottom(createInputBar());

        Scene scene = new Scene(root, 1000, 640);
        scene.getStylesheets().add(getClass().getResource("/ui/style.css").toExternalForm());
        return scene;
    }

    /**
     * Builds the title banner at the top of the window.
     */
    private Node createBanner() {
        Label title = new Label("\u2694 AI RPG");
        title.getStyleClass().add("banner-title");

        Label subtitle = new Label("A fantasy text adventure");
        subtitle.getStyleClass().add("banner-subtitle");

        VBox titleBox = new VBox(title, subtitle);
        titleBox.setAlignment(Pos.CENTER);

        saveButton.getStyleClass().addAll("send-button", "banner-button");
        saveButton.setTooltip(new Tooltip("Save the current game"));
        saveButton.setOnAction(e -> saveGame());

        loadButton.getStyleClass().addAll("send-button", "banner-button");
        loadButton.setTooltip(new Tooltip("Load the saved game"));
        loadButton.setOnAction(e -> loadGame());

        HBox actions = new HBox(8, saveButton, loadButton);
        actions.getStyleClass().add("banner-actions");

        BorderPane banner = new BorderPane();
        banner.setCenter(titleBox);
        banner.setRight(actions);
        banner.getStyleClass().add("banner");
        return banner;
    }

    /**
     * Builds the central story panel.
     */
    private VBox createStoryPanel() {
        ScrollPane scrollPane = storyArea.asScrollPane();
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        VBox panel = titledPanel("\u2694 Story", scrollPane);
        VBox.setVgrow(panel, Priority.ALWAYS);
        panel.setPadding(SIDE_PADDING);
        return panel;
    }

    /**
     * Builds the left panel containing the character stats, inventory, and
     * quest lists.
     */
    private VBox createSidePanel() {
        inventoryView.setItems(engine.getState().getPlayer().getInventory());
        questsView.setItems(engine.getState().getPlayer().getQuests());
        inventoryView.getStyleClass().add("parchment-list");
        questsView.getStyleClass().add("parchment-list");

        VBox.setVgrow(inventoryView, Priority.ALWAYS);
        VBox.setVgrow(questsView, Priority.ALWAYS);

        VBox characterBox = titledPanel("\uD83D\uDEE1 Character",
                new StatusBar(engine.getState().getPlayer()).getNode());
        VBox inventoryBox = titledPanel("\uD83C\uDF92 Inventory", inventoryView);
        VBox questsBox = titledPanel("\uD83D\uDCDC Quests", questsView);

        VBox panel = new VBox(12, characterBox, inventoryBox, questsBox);
        panel.setPadding(SIDE_PADDING);
        panel.setPrefWidth(280);
        panel.getStyleClass().add("side-panel");
        return panel;
    }

    /**
     * Builds the bottom bar with the input field and send button, and wires the
     * handlers that forward player input to the engine.
     */
    private HBox createInputBar() {
        inputField.setPromptText("What do you do?");
        inputField.getStyleClass().add("story-input");
        inputField.setOnAction(e -> sendAction());

        sendButton.getStyleClass().add("send-button");
        sendButton.setOnAction(e -> sendAction());
        sendButton.setDefaultButton(true);

        HBox.setHgrow(inputField, Priority.ALWAYS);

        HBox bar = new HBox(10, inputField, sendButton);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("input-bar");
        return bar;
    }

    /**
     * Wraps content in a titled panel with a section header.
     *
     * @param title   the section title
     * @param content the section content
     * @return the titled panel
     */
    private static VBox titledPanel(String title, Node content) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("section-title");

        VBox box = new VBox(8, titleLabel, content);
        box.getStyleClass().add("panel");
        return box;
    }

    /**
     * Sends the current input to the engine. The engine refreshes the view
     * when the story changes.
     */
    private void sendAction() {
        String input = inputField.getText();
        inputField.clear();
        engine.processAction(input);
    }

    /**
     * Re-renders the story area from the model's story log.
     */
    private void refreshStory() {
        storyArea.clear();
        engine.getState().getStoryLog().forEach(storyArea::appendLine);
    }

    /**
     * Saves the current game state to disk via the save manager.
     */
    private void saveGame() {
        try {
            saveManager.saveCurrent();
            showAlert(Alert.AlertType.INFORMATION, "Game Saved",
                    "Game saved to " + saveManager.getSaveFile());
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Save Failed", e.getMessage());
        }
    }

    /**
     * Loads the saved game state from disk, applies it to the live model, and
     * refreshes the view.
     */
    private void loadGame() {
        try {
            GameState loaded = saveManager.loadCurrent();
            engine.loadState(loaded);
            refreshStory();
            showAlert(Alert.AlertType.INFORMATION, "Game Loaded",
                    "Your saved game has been loaded.");
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Load Failed", e.getMessage());
        }
    }

    @Override
    public void onStoryUpdated() {
        refreshStory();
    }

    @Override
    public void onError(String message) {
        showAlert(Alert.AlertType.ERROR, "Error", message);
    }

    private static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
