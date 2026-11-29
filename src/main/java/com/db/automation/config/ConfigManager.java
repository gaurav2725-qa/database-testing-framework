package com.db.automation.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

public class ConfigManager {

    private static final Logger logger =
            LoggerFactory.getLogger(ConfigManager.class);

    private static final String CONFIG_FILE = "config.properties";
    private static ConfigManager instance;
    private final Properties properties;

    private ConfigManager() {
        properties = new Properties();
        loadConfig();
    }

    public static ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }

    private void loadConfig() {
        try (InputStream input = getClass()
                .getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {

            if (input == null) {
                throw new RuntimeException(
                        "Config file not found: " + CONFIG_FILE);
            }
            properties.load(input);
            logger.info("Configuration loaded from: {}", CONFIG_FILE);

        } catch (IOException e) {
            throw new RuntimeException("Failed to load config", e);
        }
    }

    public String get(String key) {
        String environmentValue = System.getenv(toEnvironmentVariable(key));
        String value = environmentValue == null || environmentValue.isBlank()
                ? properties.getProperty(key) : environmentValue;
        if (value == null) logger.warn("Config key not found: {}", key);
        return value;
    }

    public String getRequired(String key) {
        String value = get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Missing required configuration '" + key
                            + "'. Set environment variable "
                            + toEnvironmentVariable(key));
        }
        return value;
    }

    private String toEnvironmentVariable(String key) {
        return key.replaceAll("[^A-Za-z0-9]+", "_")
                .toUpperCase(Locale.ROOT);
    }

    public String get(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public int getInt(String key, int defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) return defaultValue;
        return Integer.parseInt(value.trim());
    }
}