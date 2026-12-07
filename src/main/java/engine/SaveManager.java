package engine;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.GameState;
import model.Player;

/**
 * Persists and restores a {@link GameState} as JSON using Gson.
 *
 * <p>This class owns all save logic: it knows where files live, how to
 * serialize and deserialize, and how to start a fresh game. It is used by the
 * engine for auto-saving after each turn and by the UI for manual save/load.</p>
 *
 * <p>Serialization builds plain JSON objects instead of letting Gson reflect
 * over JavaFX properties, so the saved files are stable and human-readable.
 * Save files are written under a {@code saves} directory in the working
 * directory by default.</p>
 */
public final class SaveManager {

    private static final String DEFAULT_FILE = "save.json";

    private final GameState state;
    private final Path saveDirectory;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Creates a save manager for the given game state that stores files under
     * {@code <working dir>/saves}.
     *
     * @param state the current game state to persist
     */
    public SaveManager(GameState state) {
        this(state, Path.of(System.getProperty("user.dir"), "saves"));
    }

    /**
     * Creates a save manager for the given game state that stores files in the
     * given directory.
     *
     * @param state         the current game state to persist
     * @param saveDirectory the directory to store save files in
     */
    public SaveManager(GameState state, Path saveDirectory) {
        this.state = state;
        this.saveDirectory = saveDirectory;
    }

    /**
     * Saves the current game state to the default save file.
     *
     * @throws IOException if the file cannot be written
     */
    public void saveCurrent() throws IOException {
        Files.createDirectories(saveDirectory);
        Files.writeString(getSaveFile(), toJson(state), StandardCharsets.UTF_8);
    }

    /**
     * Loads the game state from the default save file.
     *
     * @return the loaded game state
     * @throws IOException if the file cannot be read
     */
    public GameState loadCurrent() throws IOException {
        String json = Files.readString(getSaveFile(), StandardCharsets.UTF_8);
        return fromJson(json);
    }

    /**
     * Creates a fresh game state for starting a new game.
     *
     * @return a brand-new game state
     */
    public GameState createNewGame() {
        return new GameState();
    }

    /**
     * Returns the path of the default save file.
     *
     * @return the default save file path
     */
    public Path getSaveFile() {
        return saveDirectory.resolve(DEFAULT_FILE);
    }

    private String toJson(GameState state) {
        Player player = state.getPlayer();

        JsonObject playerJson = new JsonObject();
        playerJson.addProperty("name", player.getName());
        playerJson.addProperty("health", player.getHealth());
        playerJson.addProperty("maxHealth", player.getMaxHealth());
        playerJson.addProperty("gold", player.getGold());
        playerJson.addProperty("location", player.getLocation());
        playerJson.add("inventory", toJsonArray(player.getInventory()));
        playerJson.add("quests", toJsonArray(player.getQuests()));

        JsonObject root = new JsonObject();
        root.add("player", playerJson);
        root.add("storyLog", toJsonArray(state.getStoryLog()));
        return gson.toJson(root);
    }

    private GameState fromJson(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        JsonObject playerJson = root.getAsJsonObject("player");

        Player player = new Player(getString(playerJson, "name", "Adventurer"));
        player.setHealth(getInt(playerJson, "health", 100));
        player.setMaxHealth(getInt(playerJson, "maxHealth", 100));
        player.setGold(getInt(playerJson, "gold", 0));
        player.setLocation(getString(playerJson, "location", "The Village Square"));
        player.getInventory().setAll(fromJsonArray(playerJson.getAsJsonArray("inventory")));
        player.getQuests().setAll(fromJsonArray(playerJson.getAsJsonArray("quests")));

        GameState state = new GameState(player);
        state.getStoryLog().setAll(fromJsonArray(root.getAsJsonArray("storyLog")));
        return state;
    }

    private static JsonArray toJsonArray(ObservableList<String> items) {
        JsonArray array = new JsonArray();
        items.forEach(array::add);
        return array;
    }

    private static ObservableList<String> fromJsonArray(JsonArray array) {
        ObservableList<String> items = FXCollections.observableArrayList();
        for (JsonElement element : array) {
            items.add(element.getAsString());
        }
        return items;
    }

    private static String getString(JsonObject object, String key, String defaultValue) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive()
                ? element.getAsString()
                : defaultValue;
    }

    private static int getInt(JsonObject object, String key, int defaultValue) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonPrimitive()
                ? element.getAsInt()
                : defaultValue;
    }
}
