package engine;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javafx.application.Platform;

import model.GameState;
import model.Player;

/**
 * The game logic controller.
 *
 * <p>In MVC terms this is the "Controller": it receives player input, builds
 * and sends prompts, parses and applies AI responses, saves the game, and
 * notifies the view. The GUI communicates only with this class.</p>
 *
 * <p>The potentially slow network work runs on a background thread; all changes
 * to the {@link GameState} model and all view callbacks happen on the JavaFX
 * Application Thread.</p>
 */
public final class GameEngine {

    private static final String SAVE_FILE = "save.json";

    private static final List<String> OPENING_NARRATIVE = List.of(
            "You wake to the smell of woodsmoke. The innkeeper nods as you rise.",
            "Outside, the Village Square bustles with the morning market.",
            "Type an action below and press Send to begin your adventure."
    );

    private final GameState state;
    private final GameView view;
    private final PromptBuilder promptBuilder = new PromptBuilder();
    private final SaveManager saveManager = new SaveManager();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private AIClient aiClient;

    /**
     * Creates an engine for the given state without a view (headless use).
     *
     * @param state the game state to drive
     */
    public GameEngine(GameState state) {
        this(state, null);
    }

    /**
     * Creates an engine for the given state and view.
     *
     * @param state the game state to drive
     * @param view  the view to notify when the game changes, or {@code null}
     */
    public GameEngine(GameState state, GameView view) {
        this.state = state;
        this.view = view;
        OPENING_NARRATIVE.forEach(state::addStoryLine);
    }

    /**
     * Processes a single player action.
     *
     * <p>Builds the prompt, echoes the action into the story, and runs the AI
     * request on a background thread. When the reply arrives it is parsed,
     * applied to the game state, appended to the story, and auto-saved.</p>
     *
     * <p>Blank input is ignored. Must be called from the JavaFX Application
     * Thread.</p>
     *
     * @param input the raw text typed by the player
     */
    public void processAction(String input) {
        if (input == null || input.isBlank()) {
            return;
        }

        String action = input.strip();
        String prompt = promptBuilder.buildPrompt(state, action);

        state.addStoryLine("> " + action);
        notifyStoryUpdated();

        executor.execute(() -> processWithAi(prompt));
    }

    /**
     * Runs the network and parsing steps off the UI thread, then applies the
     * result back on the JavaFX Application Thread.
     */
    private void processWithAi(String prompt) {
        try {
            String raw = aiClient().send(prompt);
            Optional<AIResponse> parsed = AIResponseParser.parse(raw);

            if (parsed.isEmpty()) {
                runOnFx(() -> {
                    state.addStoryLine("The Dungeon Master falters... (invalid AI response)");
                    notifyStoryUpdated();
                });
                return;
            }

            AIResponse response = parsed.get();
            runOnFx(() -> {
                applyChanges(response.changes());
                state.addStoryLine(response.story());
                autoSave();
                notifyStoryUpdated();
            });
        } catch (AIClientException | IllegalStateException e) {
            runOnFx(() -> notifyError(e.getMessage()));
        }
    }

    /**
     * Lazily creates the AI client so the app can start without a configured
     * API key; the missing-key error surfaces on the first send instead.
     */
    private synchronized AIClient aiClient() {
        if (aiClient == null) {
            aiClient = new AIClient();
        }
        return aiClient;
    }

    /**
     * Applies the changes reported by the AI to the live game state.
     *
     * <p>Runs on the JavaFX Application Thread so bound views update safely.</p>
     */
    private void applyChanges(GameChanges changes) {
        Player player = state.getPlayer();

        player.setHealth(Math.max(0, player.getHealth() + changes.healthDelta()));
        player.setGold(Math.max(0, player.getGold() + changes.goldDelta()));

        if (changes.newLocation() != null && !changes.newLocation().isBlank()) {
            player.setLocation(changes.newLocation());
        }

        player.getInventory().addAll(changes.itemsAdded());
        player.getInventory().removeAll(changes.itemsRemoved());
        player.getQuests().addAll(changes.questsAdded());
        player.getQuests().removeAll(changes.questsCompleted());
    }

    /**
     * Saves the current game state to the default save file.
     *
     * @throws IOException if the file cannot be written
     */
    public void saveGame() throws IOException {
        saveManager.saveGame(state, SAVE_FILE);
    }

    private void autoSave() {
        try {
            saveGame();
        } catch (IOException e) {
            notifyError("Auto-save failed: " + e.getMessage());
        }
    }

    /**
     * Loads the default save file, applies it to the live model, and refreshes
     * the view.
     *
     * @throws IOException if the file cannot be read
     */
    public void loadGame() throws IOException {
        GameState loaded = saveManager.loadGame(SAVE_FILE);
        loadState(loaded);
        notifyStoryUpdated();
    }

    /**
     * Returns the path of the default save file (for display purposes).
     *
     * @return the save file path
     */
    public Path getSavePath() {
        return saveManager.getSaveFile();
    }

    /**
     * Releases the background worker thread. Call when the application exits.
     */
    public void shutdown() {
        executor.shutdownNow();
    }

    /**
     * Replaces the current game state contents with a loaded state.
     *
     * <p>The existing model objects are mutated in place rather than swapped
     * out, so any UI bound to their properties and lists updates automatically.
     * Must be called from the JavaFX Application Thread.</p>
     *
     * @param loaded the game state to apply
     */
    public void loadState(GameState loaded) {
        Player current = state.getPlayer();
        Player incoming = loaded.getPlayer();

        current.setHealth(incoming.getHealth());
        current.setMaxHealth(incoming.getMaxHealth());
        current.setGold(incoming.getGold());
        current.setLocation(incoming.getLocation());
        current.getInventory().setAll(incoming.getInventory());
        current.getQuests().setAll(incoming.getQuests());
        state.getStoryLog().setAll(loaded.getStoryLog());
    }

    /**
     * Returns the game state this engine drives.
     *
     * @return the game state
     */
    public GameState getState() {
        return state;
    }

    private static void runOnFx(Runnable task) {
        Platform.runLater(task);
    }

    private void notifyStoryUpdated() {
        if (view != null) {
            view.onStoryUpdated();
        }
    }

    private void notifyError(String message) {
        if (view != null) {
            view.onError(message);
        }
    }
}
