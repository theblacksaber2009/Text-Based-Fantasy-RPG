package engine;

/**
 * Callback interface implemented by the GUI so it can communicate with
 * {@link GameEngine} in both directions.
 *
 * <p>The view never contains business logic: it simply renders what the engine
 * produces and surfaces errors reported by the engine. All methods are invoked
 * on the JavaFX Application Thread.</p>
 */
public interface GameView {

    /**
     * Called whenever the story history changes and should be re-rendered.
     */
    void onStoryUpdated();

    /**
     * Called when the engine wants the user to see an error message.
     *
     * @param message a human-readable description of the problem
     */
    void onError(String message);
}
