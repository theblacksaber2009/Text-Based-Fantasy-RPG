package model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Holds the complete, current state of the game world.
 *
 * <p>This is the "Model" in the MVC separation: it knows nothing about the
 * user interface. The {@link engine.GameEngine} mutates it and the UI observes
 * it.</p>
 */
public final class GameState {

    private final Player player;
    private final ObservableList<String> storyLog = FXCollections.observableArrayList();

    /**
     * Creates a new game state with a default starting player.
     */
    public GameState() {
        this(new Player("Adventurer"));
    }

    /**
     * Creates a new game state for the given player.
     *
     * @param player the player character
     */
    public GameState(Player player) {
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }

    /**
     * Returns the observable story log. Each element is one line of narrative.
     *
     * @return the story log
     */
    public ObservableList<String> getStoryLog() {
        return storyLog;
    }

    /**
     * Appends a single line to the story history.
     *
     * @param line the line of narrative to append
     */
    public void addStoryLine(String line) {
        storyLog.add(line);
    }
}
