package com.omrbranch.base;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import com.omrbranch.constants.ConfigKeys;

/**
 * ConfigManager (Enterprise)
 * =========================
 * Responsibility:
 * - Load Config.properties ONCE
 * - Provide safe, validated access to config values
 * - Central place for configuration handling
 *
 * Rules:
 * - No other class should load properties directly
 * - No hard-coded config keys elsewhere
 */
public final class ConfigManager {

  private static final Properties PROPERTIES = new Properties();

  private static final String CONFIG_PATH =
      System.getProperty("user.dir")
          + File.separator + "src"
          + File.separator + "test"
          + File.separator + "resources"
          + File.separator + "config"
          + File.separator + "Config.properties";

  // ----------------------------------------------------------
  // STATIC LOAD (Executed once)
  // ----------------------------------------------------------
  static {
    loadConfig();
  }

  private ConfigManager() {
    // prevent object creation
  }

  // ----------------------------------------------------------
  // LOAD CONFIG
  // ----------------------------------------------------------
  private static void loadConfig() {
    try (FileInputStream fis = new FileInputStream(CONFIG_PATH)) {
      PROPERTIES.load(fis);
    } catch (IOException e) {
      throw new RuntimeException(
          "❌ Unable to load Config.properties from path: " + CONFIG_PATH, e);
    }
  }

  // ----------------------------------------------------------
  // GENERIC GETTERS
  // ----------------------------------------------------------

  /**
   * Returns config value as String.
   *
   * @param key property key (use ConfigKeys)
   * @return trimmed value
   */
  public static String get(String key) {

    if (key == null || key.trim().isEmpty()) {
      throw new IllegalArgumentException("Config key must not be null or empty");
    }

    String value = PROPERTIES.getProperty(key);

    if (value == null || value.trim().isEmpty()) {
      throw new RuntimeException("❌ Missing or empty config key: " + key);
    }
    return value.trim();
  }

  /**
   * Returns config value as boolean.
   */
  public static boolean getBool(String key) {
    return Boolean.parseBoolean(get(key));
  }

  /**
   * Returns config value as int.
   */
  public static int getInt(String key) {
    try {
      return Integer.parseInt(get(key));
    } catch (NumberFormatException e) {
      throw new RuntimeException("❌ Invalid integer value for key: " + key, e);
    }
  }

  // ----------------------------------------------------------
  // ENVIRONMENT URL RESOLVER (COMMON USE)
  // ----------------------------------------------------------

  /**
   * Resolves base URL based on environment (QA/UAT/PROD).
   *
   * @return environment base URL
   */
  public static String getBaseUrlByEnvironment() {

    String env = get(ConfigKeys.ENVIRONMENT).toUpperCase();

    switch (env) {
      case "QA":
        return get(ConfigKeys.QA_URL);
      case "UAT":
        return get(ConfigKeys.UAT_URL);
      case "PROD":
        return get(ConfigKeys.PROD_URL);
      default:
        throw new IllegalArgumentException(
            "Invalid environment: " + env + " (Allowed: QA, UAT, PROD)");
    }
  }

  // ----------------------------------------------------------
  // OPTIONAL: RELOAD (RARELY USED)
  // ----------------------------------------------------------

  /**
   * Reloads Config.properties at runtime.
   * Use only if config changes without restarting JVM.
   */
  public static synchronized void reload() {
    PROPERTIES.clear();
    loadConfig();
  }
}

