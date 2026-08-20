package com.compression;

import java.io.*;
import java.util.Properties;

/**
 * Manages configuration settings for the compression utility.
 */

public class ConfigManager {
    private static final String CONFIG_FILE = "compression.properties";
    private Properties properties;

    public ConfigManager() {
        properties = new Properties();
        loadConfig();
    }

    /**
     * Loads configuration from properties file.
     */
    private void loadConfig() {
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            properties.load(fis);
        } catch (IOException e) {
            // Create default configuration
            setDefaultConfig();
            saveConfig();
        }
    }

    /**
     * Sets default configuration values.
     */
    private void setDefaultConfig() {
        properties.setProperty("compression.buffer.size", "8192");
        properties.setProperty("compression.level", "6");
        properties.setProperty("network.timeout", "30000");
        properties.setProperty("network.default.port", "8080");
        properties.setProperty("temp.directory", "temp");
        properties.setProperty("max.file.size", "1073741824"); // 1GB
    }

    /**
     * Saves configuration to file.
     */
    public void saveConfig() {
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            properties.store(fos, "File Compression Utility Configuration");
        } catch (IOException e) {
            System.err.println("Error saving configuration: " + e.getMessage());
        }
    }

    /**
     * Gets a configuration value as string.
     */
    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    /**
     * Gets a configuration value as integer.
     */
    public int getIntProperty(String key, int defaultValue) {
        try {
            return Integer.parseInt(properties.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Gets a configuration value as long.
     */
    public long getLongProperty(String key, long defaultValue) {
        try {
            return Long.parseLong(properties.getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Gets a configuration value as boolean.
     */
    public boolean getBooleanProperty(String key, boolean defaultValue) {
        return Boolean.parseBoolean(properties.getProperty(key, String.valueOf(defaultValue)));
    }

    /**
     * Sets a configuration value.
     */
    public void setProperty(String key, String value) {
        properties.setProperty(key, value);
    }

    /**
     * Gets buffer size from configuration.
     */
    public int getBufferSize() {
        return getIntProperty("compression.buffer.size", 8192);
    }

    /**
     * Gets compression level from configuration.
     */
    public int getCompressionLevel() {
        return getIntProperty("compression.level", 6);
    }

    /**
     * Gets network timeout from configuration.
     */
    public int getNetworkTimeout() {
        return getIntProperty("network.timeout", 30000);
    }

    /**
     * Gets default port from configuration.
     */
    public int getDefaultPort() {
        return getIntProperty("network.default.port", 8080);
    }

    /**
     * Gets temp directory from configuration.
     */
    public String getTempDirectory() {
        return getProperty("temp.directory");
    }

    /**
     * Gets max file size from configuration.
     */
    public long getMaxFileSize() {
        return getLongProperty("max.file.size", 1073741824L);
    }
}
