package engine;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;

import config.Config;

/**
 * Thin client for the NVIDIA NIM Chat Completions API.
 *
 * <p>All networking and API-specific JSON handling is isolated inside this
 * class; no other class knows anything about the NVIDIA API. Configuration
 * (model, temperature, max tokens, API key) comes from {@link Config}.</p>
 *
 * <p>Prompt construction lives in {@link PromptBuilder}: the caller passes the
 * complete prompt string to {@link #send(String)}.</p>
 */
public final class AIClient {

    private static final String ENDPOINT = "https://integrate.api.nvidia.com/v1/chat/completions";
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(15);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(60);

    private final HttpClient client;
    private final Gson gson = new GsonBuilder().create();
    private final String apiKey;
    private final String model;
    private final double temperature;
    private final int maxTokens;

    /**
     * Creates a client, reading all settings (API key, model, temperature,
     * max tokens) from {@link Config}.
     *
     * @throws IllegalStateException if no API key is configured
     */
    public AIClient() {
        Config config = Config.getInstance();
        this.apiKey = config.apiKey();
        this.model = config.model();
        this.temperature = config.temperature();
        this.maxTokens = config.maxTokens();
        this.client = newClient();
    }

    /**
     * Creates a client with an explicit API key; model, temperature, and max
     * tokens still come from {@link Config}.
     *
     * @param apiKey the NVIDIA API key
     */
    public AIClient(String apiKey) {
        this(apiKey, Config.getInstance().model());
    }

    /**
     * Creates a client with an explicit API key and model; temperature and max
     * tokens still come from {@link Config}.
     *
     * @param apiKey the NVIDIA API key
     * @param model  the model name to request
     */
    public AIClient(String apiKey, String model) {
        Config config = Config.getInstance();
        this.apiKey = Objects.requireNonNull(apiKey, "apiKey");
        this.model = Objects.requireNonNull(model, "model");
        this.temperature = config.temperature();
        this.maxTokens = config.maxTokens();
        this.client = newClient();
    }

    /**
     * Sends a single chat completion request containing the given complete
     * prompt (as built by {@link PromptBuilder}) and returns only the
     * assistant's reply.
     *
     * <p>Errors are reported by throwing {@link AIClientException}; the caller
     * decides how to surface them to the user.</p>
     *
     * @param prompt the complete prompt to send
     * @return the assistant's message content
     * @throws AIClientException if the request fails or the response is invalid
     */
    public String send(String prompt) throws AIClientException {
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("Prompt must not be blank.");
        }

        try {
            HttpResponse<String> response = client.send(buildRequest(prompt), HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 401) {
                throw new AIClientException("Invalid NVIDIA API key (HTTP 401).");
            }
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new AIClientException("NVIDIA NIM API error (HTTP " + response.statusCode()
                        + "): " + truncate(response.body(), 200));
            }

            return extractAssistantMessage(response.body());
        } catch (AIClientException e) {
            throw e;
        } catch (IOException e) {
            throw new AIClientException("Network error contacting NVIDIA NIM: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AIClientException("Request interrupted.", e);
        }
    }

    /**
     * Builds the chat completion HTTP request for the given prompt.
     *
     * <p>If a future prompt requests structured output, this request can opt
     * into it (for example with a {@code response_format} field) without
     * changing any other class.</p>
     */
    private HttpRequest buildRequest(String prompt) {
        JsonObject root = new JsonObject();
        root.addProperty("model", model);
        root.addProperty("temperature", temperature);
        root.addProperty("max_tokens", maxTokens);
        root.add("messages", userMessage(prompt));

        return HttpRequest.newBuilder(URI.create(ENDPOINT))
                .timeout(REQUEST_TIMEOUT)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(root)))
                .build();
    }

    private static JsonArray userMessage(String prompt) {
        JsonObject message = new JsonObject();
        message.addProperty("role", "user");
        message.addProperty("content", prompt);

        JsonArray messages = new JsonArray();
        messages.add(message);
        return messages;
    }

    /**
     * Extracts the assistant's reply text from a chat completion response.
     *
     * <p>Today the reply is plain text. When prompts are updated to request
     * structured JSON, this method is the single place where that JSON can be
     * parsed into game data instead of returning raw text.</p>
     */
    private String extractAssistantMessage(String responseBody) throws AIClientException {
        try {
            JsonObject root = JsonParser.parseString(responseBody).getAsJsonObject();

            JsonArray choices = root.getAsJsonArray("choices");
            if (choices == null || choices.isEmpty()) {
                throw new AIClientException("Unexpected response: no choices returned.");
            }

            JsonObject message = choices.get(0).getAsJsonObject().getAsJsonObject("message");
            if (message == null || message.get("content") == null) {
                throw new AIClientException("Unexpected response: missing assistant message.");
            }

            return message.get("content").getAsString();
        } catch (AIClientException e) {
            throw e;
        } catch (Exception e) {
            throw new AIClientException("Unexpected response: " + truncate(responseBody, 200), e);
        }
    }

    private static HttpClient newClient() {
        return HttpClient.newBuilder()
                .connectTimeout(CONNECT_TIMEOUT)
                .build();
    }

    private static String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }
}
