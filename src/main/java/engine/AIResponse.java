package engine;

/**
 * A structured response from the game's AI.
 *
 * <p>Represents the JSON returned by the model: a {@code story} describing the
 * outcome of the player's action, plus a {@link GameChanges} object describing
 * how the game state should change.</p>
 *
 * <p>This is a pure data object; it is populated by
 * {@link AIResponseParser} and contains no logic.</p>
 *
 * @param story   the narrative text for the current turn
 * @param changes the state changes to apply, or {@code null} if absent
 */
public record AIResponse(String story, GameChanges changes) {
}
