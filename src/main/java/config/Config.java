package config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Centralized application configuration.
 *
 * <p>Loads all configurable values from {@code /config.properties} once and
 * exposes them through typed getters. Environment variables may override
 * individual values (see {@link #apiKey()} and {@link #model()}).</p>
 *
 * <p>Adding new configuration later should mean adding a key to the properties
 * file and a getter here; no other class should read configuration files
 * directly.</p>
 */
public final class Config {

    private static final String CONFIG_FILE = "/config.properties";

    private static final String DEFAULT_MODEL = "nvidia/llama-3.1-nemotron-nano-8b-v1";
    private static final double DEFAULT_TEMPERATURE = 0.7;
    private static final int DEFAULT_MAX_TOKENS = 512;

    private static volatile Config instance;

    private final Properties properties;

    private Config() {
        this.properties = new Properties();
        try (InputStream in = Config.class.getResourceAsStream(CONFIG_FILE)) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read configuration: " + CONFIG_FILE, e);
        }
    }

    /**
     * Returns the shared configuration instance, loading it on first use.
     *
     * @return the configuration
     */
    public static Config getInstance() {
        Config local = instance;
        if (local == null) {
            synchronized (Config.class) {
                local = instance;
                if (local == null) {
                    local = new Config();
                    instance = local;
                }
            }
        }
        return local;
    }

    /**
     * Returns the NVIDIA API key, preferring the {@code NVIDIA_API_KEY}
     * environment variable over the {@code nvidia.api.key} property.
     *
     * @return the API key
     * @throws IllegalStateException if no key is configured anywhere
     */
    public String apiKey() {
        String fromEnv = System.getenv("NVIDIA_API_KEY");
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv.trim();
        }

        String fromFile = value("nvidia.api.key");
        if (fromFile != null) {
            return fromFile;
        }

        throw new IllegalStateException(
                "No NVIDIA API key configured. Set the NVIDIA_API_KEY environment "
                        + "variable or add nvidia.api.key to config.properties.");
    }

    /**
     * Returns the model name, preferring the {@code NVIDIA_MODEL} environment
     * variable over the {@code nvidia.model} property.
     *
     * @return the model name
     */
    public String model() {
        String fromEnv = System.getenv("NVIDIA_MODEL");
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv.trim();
        }
        return value("nvidia.model", DEFAULT_MODEL);
    }

    /**
     * Returns the sampling temperature from the {@code nvidia.temperature}
     * property.
     *
     * @return the temperature
     */
    public double temperature() {
        return doubleValue("nvidia.temperature", DEFAULT_TEMPERATURE);
    }

    /**
     * Returns the maximum number of tokens from the {@code nvidia.maxTokens}
     * property.
     *
     * @return the max tokens value
     */
    public int maxTokens() {
        return intValue("nvidia.maxTokens", DEFAULT_MAX_TOKENS);
    }

    private String value(String key) {
        String raw = properties.getProperty(key);
        return (raw == null || raw.isBlank()) ? null : raw.trim();
    }

    private String value(String key, String defaultValue) {
        String v = value(key);
        return v != null ? v : defaultValue;
    }

    private double doubleValue(String key, double defaultValue) {
        try {
            return Double.parseDouble(value(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private int intValue(String key, int defaultValue) {
        try {
            return Integer.parseInt(value(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
