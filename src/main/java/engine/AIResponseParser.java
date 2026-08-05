package engine;

import java.util.Optional;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Parses and validates structured JSON responses from the AI.
 *
 * <p>This is the JSON parsing layer only: it converts a JSON string into an
 * {@link AIResponse} and never touches the game state or the network. Business
 * logic that decides how to {@code apply} the response belongs elsewhere.</p>
 */
public final class AIResponseParser {

    private static final Gson GSON = new Gson();

    /**
     * A valid sample response used for independent verification of the parser
     * (see {@link #main(String[])}).
     */
    public static final String SAMPLE_JSON = """
            {
              "story": "The player enters the cave and discovers a rusty sword.",
              "changes": {
                "healthDelta": 0,
                "goldDelta": 15,
                "newLocation": "Abandoned Cave",
                "itemsAdded": ["Rusty Sword"],
                "itemsRemoved": [],
                "questsAdded": ["Explore the Cave"],
                "questsCompleted": []
              }
            }
            """;

    private AIResponseParser() {
    }

    /**
     * Parses a JSON string into an {@link AIResponse}.
     *
     * <p>Returns {@link Optional#empty()} instead of throwing when the input is
     * malformed JSON or when any required field is missing or has the wrong
     * type, so callers can handle bad responses without crashing.</p>
     *
     * @param json the AI's raw JSON response
     * @return the parsed response, or empty if the JSON is invalid
     */
    public static Optional<AIResponse> parse(String json) {
        if (json == null || json.isBlank()) {
            return Optional.empty();
        }

        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            if (!isValid(root)) {
                return Optional.empty();
            }
            return Optional.of(GSON.fromJson(root, AIResponse.class));
        } catch (Exception e) {
            // Malformed JSON or unexpected types - treat as an invalid response.
            return Optional.empty();
        }
    }

    /**
     * Validates that the response object contains every required field with an
     * acceptable type, matching the schema the AI is instructed to return.
     */
    private static boolean isValid(JsonObject root) {
        if (!isNonBlankString(root, "story")) {
            return false;
        }

        JsonElement changesElement = root.get("changes");
        if (changesElement == null || !changesElement.isJsonObject()) {
            return false;
        }
        JsonObject changes = changesElement.getAsJsonObject();

        return isNumber(changes, "healthDelta")
                && isNumber(changes, "goldDelta")
                && isString(changes, "newLocation")
                && isArray(changes, "itemsAdded")
                && isArray(changes, "itemsRemoved")
                && isArray(changes, "questsAdded")
                && isArray(changes, "questsCompleted");
    }

    private static boolean isNonBlankString(JsonObject object, String key) {
        JsonElement element = object.get(key);
        return element != null
                && element.isJsonPrimitive()
                && element.getAsJsonPrimitive().isString()
                && !element.getAsString().isBlank();
    }

    private static boolean isString(JsonObject object, String key) {
        JsonElement element = object.get(key);
        return element != null
                && element.isJsonPrimitive()
                && element.getAsJsonPrimitive().isString();
    }

    private static boolean isNumber(JsonObject object, String key) {
        JsonElement element = object.get(key);
        return element != null
                && element.isJsonPrimitive()
                && element.getAsJsonPrimitive().isNumber();
    }

    private static boolean isArray(JsonObject object, String key) {
        JsonElement element = object.get(key);
        return element != null && element.isJsonArray();
    }

    /**
     * Independent verification of the parser using the embedded sample JSON.
     * Run with: {@code java engine.AIResponseParser}
     *
     * @param args unused
     */
    public static void main(String[] args) {
        Optional<AIResponse> sample = parse(SAMPLE_JSON);
        if (sample.isEmpty()) {
            System.out.println("FAIL: sample JSON did not parse.");
            return;
        }

        AIResponse response = sample.get();
        GameChanges changes = response.changes();
        System.out.println("story        = " + response.story());
        System.out.println("healthDelta  = " + changes.healthDelta());
        System.out.println("goldDelta    = " + changes.goldDelta());
        System.out.println("newLocation  = " + changes.newLocation());
        System.out.println("itemsAdded   = " + changes.itemsAdded());
        System.out.println("itemsRemoved = " + changes.itemsRemoved());
        System.out.println("questsAdded  = " + changes.questsAdded());
        System.out.println("questsDone   = " + changes.questsCompleted());

        System.out.println("malformed json            -> " + parse("not json at all"));
        System.out.println("blank input               -> " + parse(""));
        System.out.println("missing story             -> " + parse("{\"changes\":{}}"));
        System.out.println("missing goldDelta         -> "
                + parse(SAMPLE_JSON.replace("\"goldDelta\": 15,", "")));
        System.out.println("wrong type for health     -> "
                + parse(SAMPLE_JSON.replace("\"healthDelta\": 0,", "\"healthDelta\": \"zero\",")));
    }
}
