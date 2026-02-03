package com.omrbranch.utils;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import com.omrbranch.base.ConfigManager;
import com.omrbranch.base.DriverManager;

/**
 * ScreenshotUtil (Enterprise)
 * ==========================
 * Responsibility:
 * - Capture screenshots with timestamp and save to /images/ (from config)
 * - Provide screenshot bytes (optional - if needed later)
 *
 * Works for:
 * - Local App (AppiumDriver implements TakesScreenshot)
 * - Local Mobile Browser
 * - BrowserStack (RemoteWebDriver supports TakesScreenshot)
 */
public class ScreenshotUtil {

  // ==========================================================
  // INTERNAL: DRIVER PICKER
  // Priority: Browser -> App (because most failures happen in browser steps)
  // ==========================================================

  private WebDriver getDriver() {
    Object browserObj = DriverManager.getBrowserDriver();
    if (browserObj != null) {
      return (WebDriver) browserObj;
    }

    Object appObj = DriverManager.getAppDriver();
    if (appObj != null) {
      return (WebDriver) appObj;
    }

    throw new IllegalStateException("No active driver found (App or Browser) for screenshot");
  }

  // ==========================================================
  // SCREENSHOT: FILE SAVE (TIMESTAMP)
  // ==========================================================

  /**
   * Captures screenshot and saves as PNG with timestamp.
   *
   * @param fileName base name without extension
   * @return absolute path of saved screenshot
   */
  public String captureScreenshot(String fileName) {

    try {
      WebDriver driver = getDriver();

      String folder = System.getProperty("user.dir") + ConfigManager.get("screenshotPath");
      File dir = new File(folder);
      if (!dir.exists()) {
        dir.mkdirs();
      }

      String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
      String finalName = fileName + "_" + timeStamp + ".png";

      File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
      File dest = new File(dir, finalName);

      FileUtils.copyFile(src, dest);

      return dest.getAbsolutePath();

    } catch (IOException e) {
      throw new RuntimeException("Failed to save screenshot", e);
    }
  }

  // ==========================================================
  // SCREENSHOT: BYTES (OPTIONAL)
  // ==========================================================

  /** Returns screenshot bytes (useful for future report attachment) */
  public byte[] captureScreenshotBytes() {
    WebDriver driver = getDriver();
    return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
  }
}

