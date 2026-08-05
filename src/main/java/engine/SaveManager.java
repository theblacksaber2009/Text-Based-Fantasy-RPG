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
 * <p>Serialization builds plain JSON objects instead of letting Gson reflect
 * over JavaFX properties, so the saved files are stable and human-readable.
 * Save files are written under a {@code saves} directory in the working
 * directory by default.</p>
 */
public final class SaveManager {

    private static final String DEFAULT_FILE = "save.json";

    private final Path saveDirectory;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Creates a save manager that stores files under {@code <working dir>/saves}.
     */
    public SaveManager() {
        this(Path.of(System.getProperty("user.dir"), "saves"));
    }

    /**
     * Creates a save manager that stores files in the given directory.
     *
     * @param saveDirectory the directory to store save files in
     */
    public SaveManager(Path saveDirectory) {
        this.saveDirectory = saveDirectory;
    }

    /**
     * Returns the path of the default save file.
     *
     * @return the default save file path
     */
    public Path getSaveFile() {
        return getSaveFile(DEFAULT_FILE);
    }

    /**
     * Returns the path of the named save file.
     *
     * @param fileName the file name
     * @return the save file path
     */
    public Path getSaveFile(String fileName) {
        return saveDirectory.resolve(fileName);
    }

    /**
     * Writes the given game state to a JSON save file.
     *
     * @param state    the game state to save
     * @param fileName the file name to write to
     * @throws IOException if the file cannot be written
     */
    public void saveGame(GameState state, String fileName) throws IOException {
        Files.createDirectories(saveDirectory);
        Files.writeString(getSaveFile(fileName), toJson(state), StandardCharsets.UTF_8);
    }

    /**
     * Reads a game state from a JSON save file.
     *
     * @param fileName the file name to read from
     * @return the loaded game state
     * @throws IOException if the file cannot be read
     */
    public GameState loadGame(String fileName) throws IOException {
        String json = Files.readString(getSaveFile(fileName), StandardCharsets.UTF_8);
        return fromJson(json);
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
