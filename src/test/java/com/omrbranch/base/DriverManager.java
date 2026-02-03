package com.omrbranch.base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.remote.RemoteWebDriver;

/**
 * ============================================================
 * DriverManager (Non-ThreadLocal Version)
 * ============================================================
 *
 * <p>
 * Responsibility:
 * <ul>
 *   <li>Store and provide App and Browser driver instances</li>
 *   <li>Support both LOCAL Appium and BrowserStack Remote execution</li>
 *   <li>Centralize driver quit and cleanup logic</li>
 * </ul>
 *
 * <p>
 * IMPORTANT:
 * <ul>
 *   <li>This implementation uses <b>static shared variables</b></li>
 *   <li>It is <b>NOT thread-safe</b></li>
 *   <li>Use only for <b>single-thread / sequential execution</b></li>
 * </ul>
 *
 * <p>
 * For parallel execution (Maven Surefire / Cucumber parallel),
 * a ThreadLocal-based DriverManager is mandatory.
 */
public final class DriverManager {

  /** Logger instance for DriverManager */
  private static final Logger logger = LogManager.getLogger(DriverManager.class);

  /** Holds Native App driver (LOCAL Appium or BrowserStack App) */
  private static Object APP_DRIVER;

  /** Holds Browser driver (Mobile browser or BrowserStack browser) */
  private static Object BROWSER_DRIVER;

  /**
   * Private constructor to prevent object creation.
   * DriverManager is a utility class.
   */
  private DriverManager() {
  }

  // ==========================================================
  // SETTERS
  // ==========================================================

  /**
   * Sets the App driver instance.
   *
   * @param driver AppiumDriver or RemoteWebDriver instance
   */
  public static void setAppDriver(Object driver) {
    APP_DRIVER = driver;
  }

  /**
   * Sets the Browser driver instance.
   *
   * @param driver AppiumDriver or RemoteWebDriver instance
   */
  public static void setBrowserDriver(Object driver) {
    BROWSER_DRIVER = driver;
  }

  // ==========================================================
  // GETTERS
  // ==========================================================

  /**
   * Returns the LOCAL Native App driver.
   *
   * @return AppiumDriver instance for Native App
   */
  public static AppiumDriver getAppiumAppDriver() {
    return (AppiumDriver) APP_DRIVER;
  }

  /**
   * Returns the LOCAL Mobile Browser driver.
   *
   * @return AppiumDriver instance for Mobile Browser
   */
  public static AppiumDriver getAppiumBrowserDriver() {
    return (AppiumDriver) BROWSER_DRIVER;
  }

  /**
   * Returns the BrowserStack App driver.
   *
   * @return RemoteWebDriver instance for BrowserStack App
   */
  public static RemoteWebDriver getBsAppDriver() {
    return (RemoteWebDriver) APP_DRIVER;
  }

  /**
   * Returns the BrowserStack Browser driver.
   *
   * @return RemoteWebDriver instance for BrowserStack Browser
   */
  public static RemoteWebDriver getBsBrowserDriver() {
    return (RemoteWebDriver) BROWSER_DRIVER;
  }

  /**
   * Generic getter for App driver.
   *
   * @return App driver object
   */
  public static Object getAppDriver() {
    return APP_DRIVER;
  }

  /**
   * Generic getter for Browser driver.
   *
   * @return Browser driver object
   */
  public static Object getBrowserDriver() {
    return BROWSER_DRIVER;
  }

  // ==========================================================
  // QUIT METHODS
  // ==========================================================

  /**
   * Quits the App driver session and cleans up the reference.
   */
  public static void quitAppDriver() {
    if (APP_DRIVER == null) {
      return;
    }

    try {
      if (APP_DRIVER instanceof AppiumDriver) {
        logger.info("Quitting LOCAL APP driver");
        ((AppiumDriver) APP_DRIVER).quit();
      } else if (APP_DRIVER instanceof RemoteWebDriver) {
        logger.info("Quitting BrowserStack APP driver");
        ((RemoteWebDriver) APP_DRIVER).quit();
      }
    } catch (Exception e) {
      logger.warn("Exception while quitting APP driver: {}", e.getMessage());
    } finally {
      APP_DRIVER = null;
    }
  }

  /**
   * Quits the Browser driver session and cleans up the reference.
   */
  public static void quitBrowserDriver() {
    if (BROWSER_DRIVER == null) {
      return;
    }

    try {
      if (BROWSER_DRIVER instanceof AppiumDriver) {
        logger.info("Quitting LOCAL BROWSER driver");
        ((AppiumDriver) BROWSER_DRIVER).quit();
      } else if (BROWSER_DRIVER instanceof RemoteWebDriver) {
        logger.info("Quitting BrowserStack BROWSER driver");
        ((RemoteWebDriver) BROWSER_DRIVER).quit();
      }
    } catch (Exception e) {
      logger.warn("Exception while quitting BROWSER driver: {}", e.getMessage());
    } finally {
      BROWSER_DRIVER = null;
    }
  }

  // ==========================================================
  // HELPERS
  // ==========================================================

  /**
   * Checks whether App driver is initialized.
   *
   * @return true if App driver exists, false otherwise
   */
  public static boolean isAppDriverPresent() {
    return APP_DRIVER != null;
  }

  /**
   * Checks whether Browser driver is initialized.
   *
   * @return true if Browser driver exists, false otherwise
   */
  public static boolean isBrowserDriverPresent() {
    return BROWSER_DRIVER != null;
  }

  /**
   * Quits both Browser and App drivers safely.
   */
  public static void quitAllDrivers() {
    quitBrowserDriver();
    quitAppDriver();
  }
}
