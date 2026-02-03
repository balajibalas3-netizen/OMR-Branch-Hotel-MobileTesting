package com.omrbranch.base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

import com.omrbranch.constants.ConfigKeys;
import com.omrbranch.constants.PlatformType;

/**
 * ============================================================
 * BaseClass (Enterprise)
 * ============================================================
 * Central execution orchestrator for Mobile Automation.
 *
 * Supports:
 * -> Run Targets: LOCAL / BROWSERSTACK
 * -> Platforms  : ANDROID / IOS
 * -> Execution  : App only, Browser only, or Hybrid
 *
 * Recommended:
 * -> Tag-based Hooks execution
 *    - BaseClass.startAppOnly()
 *    - BaseClass.startBrowserOnly()
 *    - BaseClass.stopAppOnly()
 *    - BaseClass.stopBrowserOnly()
 *
 * Legacy:
 * -> BaseClass.startExecution() / stopExecution() (config-driven)
 */
public class BaseClass {

  private static final Logger logger = LogManager.getLogger(BaseClass.class);

  // ==========================================================
  // TAG-BASED START / STOP (RECOMMENDED)
  // ==========================================================

  /** Starts only Native Mobile APP session. */
  public static void startAppOnly() {
    String runTarget = getRunTarget();
    String platform = getPlatform();

    logger.info("========== APP ONLY START ==========");
    startApp(runTarget, platform);

    validateDriverStarted("APP");
    logger.info("========== APP ONLY STARTED ==========");
  }

  /** Starts only Mobile BROWSER session and opens environment URL. */
  public static void startBrowserOnly() {
    String runTarget = getRunTarget();
    String platform = getPlatform();

    logger.info("========== BROWSER ONLY START ==========");
    startBrowser(runTarget, platform);

    validateDriverStarted("BROWSER");
    logger.info("========== BROWSER ONLY STARTED ==========");
  }

  /** Stops only Native Mobile APP session. */
  public static void stopAppOnly() {
    logger.info("========== APP ONLY STOP ==========");
    DriverManager.quitAppDriver();
    logger.info("========== APP ONLY STOPPED ==========");
  }

  /** Stops only Mobile BROWSER session. */
  public static void stopBrowserOnly() {
    logger.info("========== BROWSER ONLY STOP ==========");
    DriverManager.quitBrowserDriver();
    logger.info("========== BROWSER ONLY STOPPED ==========");
  }

  /** Stops both drivers (useful for hybrid cleanup). */
  public static void stopAll() {
    logger.info("========== STOP ALL ==========");
    DriverManager.quitAllDrivers();
    logger.info("========== STOP ALL DONE ==========");
  }

  // ==========================================================
  // LEGACY START / STOP (CONFIG-DRIVEN)
  // ==========================================================

  /**
   * Starts execution based on config.properties flags.
   *
   * runMobileApp=true/false
   * runMobileBrowser=true/false
   *
   * Hybrid:
   * -> hybridFlowOrder=APP_THEN_BROWSER or BROWSER_THEN_APP
   * -> closeAppBeforeBrowser=true/false
   */
  public static void startExecution() {

    String runTarget = getRunTarget();
    String platform = getPlatform();

    boolean runApp = ConfigManager.getBool(ConfigKeys.RUN_MOBILE_APP);
    boolean runBrowser = ConfigManager.getBool(ConfigKeys.RUN_MOBILE_BROWSER);

    String flowOrder = ConfigManager.get(ConfigKeys.HYBRID_FLOW_ORDER).toUpperCase();
    boolean closeAppBeforeBrowser = ConfigManager.getBool(ConfigKeys.CLOSE_APP_BEFORE_BROWSER);

    logger.info("========== EXECUTION START ==========");
    logger.info("runTarget={} | platform={} | runApp={} | runBrowser={} | flowOrder={}",
        runTarget, platform, runApp, runBrowser, flowOrder);

    if (runApp && runBrowser) {

      if ("APP_THEN_BROWSER".equals(flowOrder)) {

        startApp(runTarget, platform);
        validateDriverStarted("APP");

        if (closeAppBeforeBrowser) {
          logger.info("closeAppBeforeBrowser=true -> quitting APP session before starting BROWSER");
          DriverManager.quitAppDriver();
        }

        startBrowser(runTarget, platform);
        validateDriverStarted("BROWSER");

      } else if ("BROWSER_THEN_APP".equals(flowOrder)) {

        startBrowser(runTarget, platform);
        validateDriverStarted("BROWSER");

        startApp(runTarget, platform);
        validateDriverStarted("APP");

      } else {
        throw new IllegalArgumentException(
            "Invalid hybridFlowOrder: " + flowOrder + " (Allowed: APP_THEN_BROWSER, BROWSER_THEN_APP)");
      }

    } else {
      if (runApp) {
        startApp(runTarget, platform);
        validateDriverStarted("APP");
      }
      if (runBrowser) {
        startBrowser(runTarget, platform);
        validateDriverStarted("BROWSER");
      }
    }

    logger.info("========== EXECUTION STARTED ==========");
  }

  /**
   * Stops execution based on config flags.
   * closeBrowserAfterFlow=true/false
   */
  public static void stopExecution() {

    boolean closeBrowserAfterFlow = ConfigManager.getBool(ConfigKeys.CLOSE_BROWSER_AFTER_FLOW);

    logger.info("========== EXECUTION STOP ==========");

    if (closeBrowserAfterFlow) {
      logger.info("closeBrowserAfterFlow=true -> quitting BROWSER session");
      DriverManager.quitBrowserDriver();
    } else {
      logger.info("closeBrowserAfterFlow=false -> keeping BROWSER session (not recommended in CI)");
    }

    logger.info("Quitting APP session");
    DriverManager.quitAppDriver();

    logger.info("========== EXECUTION STOPPED ==========");
  }

  // ==========================================================
  // ENV URL RESOLVER
  // ==========================================================

  /** Resolves base URL based on environment (QA/UAT/PROD). */
  public static String getBaseUrlByEnvironment() {

    String env = ConfigManager.get(ConfigKeys.ENVIRONMENT).toUpperCase();

    switch (env) {
      case "QA":
        return ConfigManager.get(ConfigKeys.QA_URL);
      case "UAT":
        return ConfigManager.get(ConfigKeys.UAT_URL);
      case "PROD":
        return ConfigManager.get(ConfigKeys.PROD_URL);
      default:
        throw new IllegalArgumentException("Invalid environment: " + env + " (Allowed: QA, UAT, PROD)");
    }
  }

  // ==========================================================
  // INTERNAL: COMMON CONFIG READERS
  // ==========================================================

  private static String getRunTarget() {
    return ConfigManager.get(ConfigKeys.RUN_TARGET).toUpperCase();
  }

  private static String getPlatform() {
    PlatformType platformType =
        PlatformType.fromConfig(ConfigManager.get(ConfigKeys.MOBILE_PLATFORM));
    return platformType.name();
  }

  // ==========================================================
  // INTERNAL: START APP / START BROWSER
  // ==========================================================

  private static void startApp(String runTarget, String platform) {

    logger.info("Starting APP session -> runTarget={} | platform={}", runTarget, platform);

    if ("LOCAL".equals(runTarget)) {
      Object d = DriverFactory.createLocalAppDriver(platform);
      DriverManager.setAppDriver(d);
      logger.info("APP_DRIVER set -> {}", DriverManager.getAppDriver());
      return;
    }

    if ("BROWSERSTACK".equals(runTarget)) {
      Object d = DriverFactory.createBrowserStackAppDriver(platform);
      DriverManager.setAppDriver(d);
      logger.info("APP_DRIVER set -> {}", DriverManager.getAppDriver());
      return;
    }

    throw new IllegalArgumentException("Invalid runTarget: " + runTarget + " (Allowed: LOCAL, BROWSERSTACK)");
  }

  private static void startBrowser(String runTarget, String platform) {

    logger.info("Starting BROWSER session -> runTarget={} | platform={}", runTarget, platform);

    if ("LOCAL".equals(runTarget)) {
      Object d = DriverFactory.createLocalBrowserDriver(platform);
      DriverManager.setBrowserDriver(d);
      logger.info("BROWSER_DRIVER set -> {}", DriverManager.getBrowserDriver());
      openEnvUrlInBrowser();
      return;
    }

    if ("BROWSERSTACK".equals(runTarget)) {
      Object d = DriverFactory.createBrowserStackBrowserDriver(platform);
      DriverManager.setBrowserDriver(d);
      logger.info("BROWSER_DRIVER set -> {}", DriverManager.getBrowserDriver());
      openEnvUrlInBrowser();
      return;
    }

    throw new IllegalArgumentException("Invalid runTarget: " + runTarget + " (Allowed: LOCAL, BROWSERSTACK)");
  }

  // ==========================================================
  // INTERNAL: BROWSER NAVIGATION
  // ==========================================================

  private static void openEnvUrlInBrowser() {

    Object browserObj = DriverManager.getBrowserDriver();

    if (browserObj == null) {
      throw new IllegalStateException("Browser driver is NULL. Check driver creation or @browser tag.");
    }

    WebDriver browserDriver = (WebDriver) browserObj;
    String url = getBaseUrlByEnvironment();

    logger.info("Navigating to URL: {}", url);
    browserDriver.get(url);
  }

  // ==========================================================
  // INTERNAL: VALIDATION
  // ==========================================================

  /** Ensures at least one driver is available after start methods. */
  private static void validateDriverStarted(String mode) {

    Object app = DriverManager.getAppDriver();
    Object browser = DriverManager.getBrowserDriver();

    logger.info("Validation [{}] -> APP_DRIVER={} | BROWSER_DRIVER={}", mode, app, browser);

    if (app == null && browser == null) {
      throw new IllegalStateException(
          "Driver not started for mode=" + mode + ". DriverFactory returned null or start method not executed.");
    }
  }
}
