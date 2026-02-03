package com.omrbranch.base;

import java.net.URI;
import java.net.URL;
import java.time.Duration;

import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.omrbranch.constants.ConfigKeys;
import com.omrbranch.constants.PlatformType;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;

/**
 * DriverFactory (Java 21)
 * =======================
 * Responsibility:
 * -> Create driver instances ONLY
 * -> Apply driver-level defaults (like implicit wait) once per session
 *
 * Supported:
 * - LOCAL       : Android / iOS (App + Mobile Browser)
 * - BROWSERSTACK: Android / iOS (App or Browser – separate sessions)
 *
 * NOTE (Appium Java Client 8+):
 * - AppiumDriver is NOT generic. So we use AppiumDriver (no <WebElement>)
 */
public final class DriverFactory {

  private DriverFactory() {
  }

  // ==========================================================
  // COMMON: APPLY IMPLICIT WAIT (ONE TIME PER DRIVER)
  // ==========================================================

  private static Duration getImplicitWaitDuration() {
    int seconds = ConfigManager.getInt(ConfigKeys.TIMEOUT); // timeout=15
    if (seconds < 0) {
      seconds = 0;
    }
    return Duration.ofSeconds(seconds);
  }

  private static void applyImplicitWait(RemoteWebDriver driver) {
    driver.manage().timeouts().implicitlyWait(getImplicitWaitDuration());
  }

  // ==========================================================
  // LOCAL - APP DRIVERS
  // ==========================================================

  public static AppiumDriver createLocalAppDriver(String platform) {

    try {
      URL serverUrl = URI.create(ConfigManager.get(ConfigKeys.APPIUM_SERVER_URL)).toURL();
      PlatformType platformType = PlatformType.fromConfig(platform);

      switch (platformType) {

        case ANDROID: {
          UiAutomator2Options opt = new UiAutomator2Options();
          opt.setPlatformName("Android");
          opt.setAutomationName(ConfigManager.get(ConfigKeys.ANDROID_AUTOMATION_NAME));
          opt.setDeviceName(ConfigManager.get(ConfigKeys.ANDROID_DEVICE_NAME));
          opt.setUdid(ConfigManager.get(ConfigKeys.ANDROID_UDID));

          opt.setNoReset(ConfigManager.getBool(ConfigKeys.NO_RESET));
          opt.setFullReset(ConfigManager.getBool(ConfigKeys.FULL_RESET));
          opt.setNewCommandTimeout(Duration.ofSeconds(ConfigManager.getInt(ConfigKeys.NEW_COMMAND_TIMEOUT)));

          opt.setAppPackage(ConfigManager.get(ConfigKeys.ANDROID_APP_PACKAGE));
          opt.setAppActivity(ConfigManager.get(ConfigKeys.ANDROID_APP_ACTIVITY));

          AppiumDriver driver = new AndroidDriver(serverUrl, opt);
          applyImplicitWait(driver);
          return driver;
        }

        case IOS: {
          XCUITestOptions opt = new XCUITestOptions();
          opt.setPlatformName("iOS");
          opt.setAutomationName(ConfigManager.get(ConfigKeys.IOS_AUTOMATION_NAME));
          opt.setDeviceName(ConfigManager.get(ConfigKeys.IOS_DEVICE_NAME));
          opt.setUdid(ConfigManager.get(ConfigKeys.IOS_UDID));

          opt.setNoReset(ConfigManager.getBool(ConfigKeys.NO_RESET));
          opt.setFullReset(ConfigManager.getBool(ConfigKeys.FULL_RESET));
          opt.setNewCommandTimeout(Duration.ofSeconds(ConfigManager.getInt(ConfigKeys.NEW_COMMAND_TIMEOUT)));

          opt.setBundleId(ConfigManager.get(ConfigKeys.IOS_BUNDLE_ID));
          opt.setWdaLocalPort(ConfigManager.getInt(ConfigKeys.IOS_WDA_LOCAL_PORT));
          opt.setUseNewWDA(ConfigManager.getBool(ConfigKeys.IOS_USE_NEW_WDA));

          AppiumDriver driver = new IOSDriver(serverUrl, opt);
          applyImplicitWait(driver);
          return driver;
        }

        default:
          throw new IllegalArgumentException("Unsupported platform for LOCAL APP: " + platform);
      }

    } catch (Exception e) {
      throw new RuntimeException("Failed to create LOCAL APP driver for platform: " + platform, e);
    }
  }

  // ==========================================================
  // LOCAL - MOBILE BROWSER DRIVERS
  // ==========================================================

  public static AppiumDriver createLocalBrowserDriver(String platform) {

    try {
      URL serverUrl = URI.create(ConfigManager.get(ConfigKeys.APPIUM_SERVER_URL)).toURL();
      PlatformType platformType = PlatformType.fromConfig(platform);

      switch (platformType) {

        case ANDROID: {
          UiAutomator2Options opt = new UiAutomator2Options();
          opt.setPlatformName("Android");
          opt.setAutomationName(ConfigManager.get(ConfigKeys.ANDROID_AUTOMATION_NAME));
          opt.setDeviceName(ConfigManager.get(ConfigKeys.ANDROID_DEVICE_NAME));
          opt.setUdid(ConfigManager.get(ConfigKeys.ANDROID_UDID));

          opt.setNoReset(ConfigManager.getBool(ConfigKeys.NO_RESET));
          opt.setFullReset(ConfigManager.getBool(ConfigKeys.FULL_RESET));
          opt.setNewCommandTimeout(Duration.ofSeconds(ConfigManager.getInt(ConfigKeys.NEW_COMMAND_TIMEOUT)));

          // Mobile Chrome
          opt.withBrowserName(ConfigManager.get(ConfigKeys.ANDROID_BROWSER_NAME));

          AppiumDriver driver = new AndroidDriver(serverUrl, opt);
          applyImplicitWait(driver);
          return driver;
        }

        case IOS: {
          XCUITestOptions opt = new XCUITestOptions();
          opt.setPlatformName("iOS");
          opt.setAutomationName(ConfigManager.get(ConfigKeys.IOS_AUTOMATION_NAME));
          opt.setDeviceName(ConfigManager.get(ConfigKeys.IOS_DEVICE_NAME));
          opt.setUdid(ConfigManager.get(ConfigKeys.IOS_UDID));

          opt.setNoReset(ConfigManager.getBool(ConfigKeys.NO_RESET));
          opt.setFullReset(ConfigManager.getBool(ConfigKeys.FULL_RESET));
          opt.setNewCommandTimeout(Duration.ofSeconds(ConfigManager.getInt(ConfigKeys.NEW_COMMAND_TIMEOUT)));

          // Mobile Safari
          opt.withBrowserName(ConfigManager.get(ConfigKeys.IOS_BROWSER_NAME));

          AppiumDriver driver = new IOSDriver(serverUrl, opt);
          applyImplicitWait(driver);
          return driver;
        }

        default:
          throw new IllegalArgumentException("Unsupported platform for LOCAL BROWSER: " + platform);
      }

    } catch (Exception e) {
      throw new RuntimeException("Failed to create LOCAL BROWSER driver for platform: " + platform, e);
    }
  }

  // ==========================================================
  // BROWSERSTACK - APP DRIVERS
  // ==========================================================

  public static RemoteWebDriver createBrowserStackAppDriver(String platform) {

    try {
      URL bsUrl = URI.create(ConfigManager.get(ConfigKeys.BS_SERVER_URL)).toURL();
      PlatformType platformType = PlatformType.fromConfig(platform);

      MutableCapabilities caps = new MutableCapabilities();
      MutableCapabilities bstack = buildBrowserStackOptions();

      switch (platformType) {

        case ANDROID:
          caps.setCapability("platformName", "Android");
          caps.setCapability("appium:deviceName", ConfigManager.get(ConfigKeys.BS_ANDROID_DEVICE));
          caps.setCapability("appium:platformVersion", ConfigManager.get(ConfigKeys.BS_ANDROID_OS_VERSION));
          caps.setCapability("appium:app", ConfigManager.get(ConfigKeys.BS_ANDROID_APP_URL));
          break;

        case IOS:
          caps.setCapability("platformName", "iOS");
          caps.setCapability("appium:deviceName", ConfigManager.get(ConfigKeys.BS_IOS_DEVICE));
          caps.setCapability("appium:platformVersion", ConfigManager.get(ConfigKeys.BS_IOS_OS_VERSION));
          caps.setCapability("appium:app", ConfigManager.get(ConfigKeys.BS_IOS_APP_URL));
          break;

        default:
          throw new IllegalArgumentException("Unsupported platform for BROWSERSTACK APP: " + platform);
      }

      caps.setCapability("bstack:options", bstack);

      RemoteWebDriver driver = new RemoteWebDriver(bsUrl, caps);
      applyImplicitWait(driver);
      return driver;

    } catch (Exception e) {
      throw new RuntimeException("Failed to create BrowserStack APP driver for platform: " + platform, e);
    }
  }

  // ==========================================================
  // BROWSERSTACK - MOBILE BROWSER DRIVERS
  // ==========================================================

  public static RemoteWebDriver createBrowserStackBrowserDriver(String platform) {

    try {
      URL bsUrl = URI.create(ConfigManager.get(ConfigKeys.BS_SERVER_URL)).toURL();
      PlatformType platformType = PlatformType.fromConfig(platform);

      MutableCapabilities caps = new MutableCapabilities();
      MutableCapabilities bstack = buildBrowserStackOptions();

      switch (platformType) {

        case ANDROID:
          caps.setCapability("platformName", "Android");
          caps.setCapability("appium:deviceName", ConfigManager.get(ConfigKeys.BS_ANDROID_DEVICE));
          caps.setCapability("appium:platformVersion", ConfigManager.get(ConfigKeys.BS_ANDROID_OS_VERSION));
          caps.setCapability("browserName", ConfigManager.get(ConfigKeys.BS_ANDROID_BROWSER_NAME));
          break;

        case IOS:
          caps.setCapability("platformName", "iOS");
          caps.setCapability("appium:deviceName", ConfigManager.get(ConfigKeys.BS_IOS_DEVICE));
          caps.setCapability("appium:platformVersion", ConfigManager.get(ConfigKeys.BS_IOS_OS_VERSION));
          caps.setCapability("browserName", ConfigManager.get(ConfigKeys.BS_IOS_BROWSER_NAME));
          break;

        default:
          throw new IllegalArgumentException("Unsupported platform for BROWSERSTACK BROWSER: " + platform);
      }

      caps.setCapability("bstack:options", bstack);

      RemoteWebDriver driver = new RemoteWebDriver(bsUrl, caps);
      applyImplicitWait(driver);
      return driver;

    } catch (Exception e) {
      throw new RuntimeException("Failed to create BrowserStack BROWSER driver for platform: " + platform, e);
    }
  }

  // ==========================================================
  // INTERNAL: BROWSERSTACK OPTIONS (COMMON)
  // ==========================================================

  private static MutableCapabilities buildBrowserStackOptions() {

    MutableCapabilities bstack = new MutableCapabilities();

    bstack.setCapability("userName", ConfigManager.get(ConfigKeys.BS_USER));
    bstack.setCapability("accessKey", ConfigManager.get(ConfigKeys.BS_KEY));
    bstack.setCapability("projectName", ConfigManager.get(ConfigKeys.BS_PROJECT));
    bstack.setCapability("buildName", ConfigManager.get(ConfigKeys.BS_BUILD));
    bstack.setCapability("sessionName", ConfigManager.get(ConfigKeys.BS_SESSION_NAME));

    // Common flags
    bstack.setCapability("realMobile", ConfigManager.getBool(ConfigKeys.BS_REAL_MOBILE));
    bstack.setCapability("debug", ConfigManager.getBool(ConfigKeys.BS_DEBUG));
    bstack.setCapability("networkLogs", ConfigManager.getBool(ConfigKeys.BS_NETWORK_LOGS));
    bstack.setCapability("deviceLogs", ConfigManager.getBool(ConfigKeys.BS_DEVICE_LOGS));
    bstack.setCapability("consoleLogs", ConfigManager.get(ConfigKeys.BS_CONSOLE_LOGS));

    return bstack;
  }
}
