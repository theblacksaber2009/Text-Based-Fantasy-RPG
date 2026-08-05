package engine;

import java.util.List;

import model.GameState;
import model.Player;

/**
 * The game logic controller.
 *
 * <p>In MVC terms this is the "Controller": it receives player input, updates
 * the {@link GameState} model, and has no direct knowledge of the UI.</p>
 *
 * <p>AI integration is intentionally not implemented yet; for now every action
 * is simply echoed into the story log.</p>
 */
public final class GameEngine {

    private static final List<String> OPENING_NARRATIVE = List.of(
            "You wake to the smell of woodsmoke. The innkeeper nods as you rise.",
            "Outside, the Village Square bustles with the morning market.",
            "Type an action below and press Send to begin your adventure."
    );

    private final GameState state;

    /**
     * Creates an engine that drives the given game state.
     *
     * @param state the game state to drive
     */
    public GameEngine(GameState state) {
        this.state = state;
        OPENING_NARRATIVE.forEach(state::addStoryLine);
    }

    /**
     * Processes a single player action: appends it to the story log.
     *
     * <p>Blank input is ignored. When AI is added, this method will become the
     * hook that sends the action to the model and appends the reply.</p>
     *
     * @param input the raw text typed by the player
     */
    public void processAction(String input) {
        if (input == null || input.isBlank()) {
            return;
        }

        String action = input.strip();
        state.addStoryLine("> " + action);

        placeholderReply(action);
    }

    /**
     * Temporary stand-in for a real AI reply. To be replaced once AI is wired up.
     *
     * @param action the player's action
     */
    private void placeholderReply(String action) {
        String who = state.getPlayer().getName();
        String location = state.getPlayer().getLocation();
        state.addStoryLine(who + " attempts: \"" + action + "\" in " + location + ".");
    }

    /**
     * Replaces the current game state contents with a loaded state.
     *
     * <p>The existing model objects are mutated in place rather than swapped
     * out, so any UI bound to their properties and lists updates automatically.</p>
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
}
