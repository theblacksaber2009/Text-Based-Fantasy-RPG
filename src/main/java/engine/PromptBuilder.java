package engine;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import javafx.collections.ObservableList;
import model.GameState;
import model.Player;

/**
 * Builds the complete prompt sent to the game's AI.
 *
 * <p>This is the single place where prompts are constructed. It combines the
 * Dungeon Master system prompt (loaded from {@code /prompts/system_prompt.txt}
 * so it can be edited without changing Java code) with the current game state
 * and the player's latest action.</p>
 *
 * <p>PromptBuilder never talks to the network and never modifies the
 * {@link GameState} it reads.</p>
 */
public final class PromptBuilder {

    private static final String SYSTEM_PROMPT_FILE = "/prompts/system_prompt.txt";
    private static final int RECENT_STORY_LINES = 10;

    private static final String SYSTEM_PROMPT = loadSystemPrompt();

    /**
     * Creates a prompt builder.
     */
    public PromptBuilder() {
    }

    /**
     * Generates a single prompt string for the given game state and action.
     *
     * <p>The prompt contains the Dungeon Master system prompt, a summary of the
     * player's current state (health, gold, location, inventory, quests), the
     * most recent story lines, the player's latest action, and an instruction
     * to stay consistent with prior events.</p>
     *
     * @param state  the current game state
     * @param action the player's latest action
     * @return the complete prompt to send to the AI
     */
    public String buildPrompt(GameState state, String action) {
        Player player = state.getPlayer();

        StringBuilder prompt = new StringBuilder();

        // The Dungeon Master persona and rules.
        prompt.append(SYSTEM_PROMPT).append("\n\n");

        // A snapshot of the player's current state.
        prompt.append("=== CURRENT STATE ===\n");
        prompt.append("Health: ").append(player.getHealth()).append('/').append(player.getMaxHealth()).append('\n');
        prompt.append("Gold: ").append(player.getGold()).append('\n');
        prompt.append("Location: ").append(player.getLocation()).append('\n');
        prompt.append("Inventory: ").append(String.join(", ", player.getInventory())).append('\n');
        prompt.append("Active quests: ").append(String.join(", ", player.getQuests())).append("\n\n");

        // The tail of the story so far, so the AI remembers what happened.
        prompt.append("=== RECENT STORY ===\n");
        for (String line : recentStoryLines(state)) {
            prompt.append(line).append('\n');
        }

        // What the player just did.
        prompt.append("\n=== PLAYER ACTION ===\n");
        prompt.append(action).append('\n');

        // Instruction to keep continuity with the events above.
        prompt.append("\nRemain consistent with the events in the story above and continue the adventure.\n");

        return prompt.toString();
    }

    /**
     * Returns the most recent story lines, capped at {@link #RECENT_STORY_LINES}.
     */
    private static List<String> recentStoryLines(GameState state) {
        ObservableList<String> log = state.getStoryLog();
        int size = log.size();
        int fromIndex = Math.max(0, size - RECENT_STORY_LINES);
        return log.subList(fromIndex, size);
    }

    /**
     * Loads the Dungeon Master system prompt from the classpath.
     *
     * @return the system prompt text
     * @throws IllegalStateException if the resource is missing or unreadable
     */
    private static String loadSystemPrompt() {
        try (InputStream in = PromptBuilder.class.getResourceAsStream(SYSTEM_PROMPT_FILE)) {
            if (in == null) {
                throw new IllegalStateException("Missing system prompt resource: " + SYSTEM_PROMPT_FILE);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read system prompt: " + SYSTEM_PROMPT_FILE, e);
        }
    }
}
