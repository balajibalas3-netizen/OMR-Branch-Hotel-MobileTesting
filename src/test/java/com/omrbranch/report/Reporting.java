package com.omrbranch.report;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.omrbranch.base.ConfigManager;

import net.masterthought.cucumber.Configuration;
import net.masterthought.cucumber.ReportBuilder;

/**
 * Reporting
 * =========
 * Generates Masterthought (cucumber-reporting) JVM HTML report from Cucumber JSON file(s).
 *
 * <p>Reads configuration from {@link ConfigManager}:
 * <pre>
 * jsonFilePath   = /target/output.json   (single or comma-separated multiple)
 * jvmFilePath    = /target
 * projectName    = OMR Branch Mobile Automation
 * reportAuthor   = Velmurugan
 * environment    = QA / UAT / PROD
 * browserType    = Chrome
 * </pre>
 *
 * <p>Important:
 * - If config path starts with "/" or "\" (example: /target/output.json),
 *   this class treats it as PROJECT-RELATIVE (user.dir + target/output.json),
 *   not OS root.
 */
public final class Reporting {

  private static final Logger logger = LogManager.getLogger(Reporting.class);

  private Reporting() {
    // Utility class
  }

  /**
   * Generates JVM report.
   *
   * @param jsonFileReport optional JSON path(s).
   *                       - If null/blank -> uses config key: jsonFilePath
   *                       - Supports comma-separated multiple JSON paths
   */
  public static void generateJvmReport(String jsonFileReport) {

    logger.info("========== JVM REPORT GENERATION START ==========");

    // 1) JSON input (param -> config)
    final String jsonInput = (jsonFileReport == null || jsonFileReport.trim().isEmpty())
        ? require("jsonFilePath")
        : jsonFileReport.trim();

    final List<String> jsonFiles = resolveJsonFiles(jsonInput);
    logger.info("JSON file(s) resolved: {}", jsonFiles);

    // 2) Output directory (timestamped)
    final String jvmBaseFromConfig = require("jvmFilePath");
    final Path jvmBaseDir = toProjectRelativePath(jvmBaseFromConfig);

    final String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
    final Path reportOutputDir = jvmBaseDir.resolve("JVM_Report_" + timeStamp).toAbsolutePath();

    createDirectories(reportOutputDir);

    // 3) Metadata
    final String projectName = getOrDefault("projectName", "OMR Branch Automation");
    final String author = getOrDefault("reportAuthor", "Velmurugan");
    final String environment = getOrDefault("environment", "QA");
    final String browser = getOrDefault("browserType", "Mobile");

    // 4) Masterthought configuration
    Configuration config = new Configuration(reportOutputDir.toFile(), projectName);

    config.addClassifications("Project", projectName);
    config.addClassifications("Author", author);
    config.addClassifications("Environment", environment);
    config.addClassifications("Browser", browser);

    config.addClassifications("OS", System.getProperty("os.name"));
    config.addClassifications("OS Version", System.getProperty("os.version"));
    config.addClassifications("Java Version", System.getProperty("java.version"));
    config.addClassifications("Execution Time", timeStamp);
    config.addClassifications("Run Target", safeGet("runTarget"));
    config.addClassifications("Mobile Platform", safeGet("mobilePlatform"));

    // 5) Generate report
    logger.info("Generating Masterthought JVM report...");
    ReportBuilder builder = new ReportBuilder(jsonFiles, config);
    builder.generateReports();

    // 6) Summary
    logger.info("------------------------------------------------------------");
    logger.info("JVM Report Generated Successfully!");
    logger.info("Location : {}", reportOutputDir);
    logger.info("Project  : {}", projectName);
    logger.info("Author   : {}", author);
    logger.info("Env      : {}", environment);
    logger.info("Browser  : {}", browser);
    logger.info("JSON(s)  : {}", jsonFiles);
    logger.info("------------------------------------------------------------");

    logger.info("========== JVM REPORT GENERATION END ==========");
  }

  // ----------------------------------------------------------
  // INTERNAL HELPERS
  // ----------------------------------------------------------

  private static String require(String key) {
    String value = ConfigManager.get(key);
    if (value == null || value.trim().isEmpty()) {
      throw new IllegalStateException("Missing/blank config key: " + key);
    }
    return value.trim();
  }

  private static String getOrDefault(String key, String defaultValue) {
    try {
      String value = ConfigManager.get(key);
      return (value == null || value.trim().isEmpty()) ? defaultValue : value.trim();
    } catch (Exception e) {
      return defaultValue;
    }
  }

  /**
   * Safe get (never throws). Useful for classifications.
   */
  private static String safeGet(String key) {
    try {
      return ConfigManager.get(key);
    } catch (Exception e) {
      return "NA";
    }
  }

  /**
   * Converts config paths into project-relative paths safely.
   *
   * Examples:
   * - "/target" -> {user.dir}/target
   * - "\target\output.json" -> {user.dir}/target/output.json
   * - "target/output.json" -> {user.dir}/target/output.json
   * - "C:\reports" (absolute) -> kept as-is
   */
  private static Path toProjectRelativePath(String rawPath) {

    String p = rawPath.trim();

    // Absolute Windows drive path (C:\...)
    if (p.matches("^[a-zA-Z]:\\\\.*")) {
      return Paths.get(p);
    }

    Path path = Paths.get(p);

    // If it begins with "/" or "\" treat as project-relative (strip leading separators)
    if (p.startsWith("/") || p.startsWith("\\")) {
      String cleaned = p.replaceFirst("^[\\\\/]+", "");
      return Paths.get(System.getProperty("user.dir"), cleaned);
    }

    // If already absolute in unix style (rare on Windows runners)
    if (path.isAbsolute()) {
      return path;
    }

    // Normal relative path -> project root
    return Paths.get(System.getProperty("user.dir"), p);
  }

  private static List<String> resolveJsonFiles(String jsonInput) {

    List<String> jsonFiles = new ArrayList<>();
    String[] parts = jsonInput.split(",");

    for (String part : parts) {
      String p = part.trim();
      if (!p.isEmpty()) {
        Path jsonPath = toProjectRelativePath(p);
        jsonFiles.add(jsonPath.toString());
      }
    }

    if (jsonFiles.isEmpty()) {
      throw new IllegalStateException("No JSON file paths resolved. Input: " + jsonInput);
    }

    return jsonFiles;
  }

  private static void createDirectories(Path dir) {
    try {
      if (!Files.exists(dir)) {
        Files.createDirectories(dir);
        logger.info("Created report directory: {}", dir);
      }
    } catch (Exception e) {
      throw new RuntimeException("Failed to create report directory: " + dir, e);
    }
  }
}

