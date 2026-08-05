package engine;

import java.util.List;

/**
 * Describes the state changes produced by one AI turn.
 *
 * <p>Maps directly to the {@code changes} object of the AI's JSON response.
 * Fields are never {@code null} in a validated response: string fields may be
 * empty and list fields may be empty, but they are always present.</p>
 *
 * <p>This is a pure data object; it is populated by {@link AIResponseParser}
 * and contains no logic.</p>
 *
 * @param healthDelta     change in health (positive or negative; 0 if unchanged)
 * @param goldDelta       change in gold (positive or negative; 0 if unchanged)
 * @param newLocation     the new location, or an empty string if unchanged
 * @param itemsAdded      items gained this turn
 * @param itemsRemoved    items lost this turn
 * @param questsAdded     quests newly accepted
 * @param questsCompleted quests completed
 */
public record GameChanges(
        int healthDelta,
        int goldDelta,
        String newLocation,
        List<String> itemsAdded,
        List<String> itemsRemoved,
        List<String> questsAdded,
        List<String> questsCompleted) {
}
