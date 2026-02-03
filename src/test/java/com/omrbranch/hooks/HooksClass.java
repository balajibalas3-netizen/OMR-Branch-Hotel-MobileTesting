package com.omrbranch.hooks;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.omrbranch.base.BaseClass;
import com.omrbranch.base.DriverManager;
import com.omrbranch.utils.ScreenshotUtil;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class HooksClass {

  private static final Logger logger = LogManager.getLogger(HooksClass.class);
  private final ScreenshotUtil screenshotUtil = new ScreenshotUtil();

  @Before(order = 1)
  public void beforeScenario(Scenario scenario) {

    logger.info("========== BEFORE SCENARIO ==========");
    logger.info("Scenario: {}", scenario.getName());

    if (scenario.getSourceTagNames().contains("@browser")) {
      BaseClass.startBrowserOnly();
    } else {
      BaseClass.startAppOnly();
    }

    logger.info("APP_DRIVER     : {}", DriverManager.getAppDriver());
    logger.info("BROWSER_DRIVER : {}", DriverManager.getBrowserDriver());

    if (DriverManager.getAppDriver() == null && DriverManager.getBrowserDriver() == null) {
      throw new IllegalStateException(
          "Driver not started in @Before. Check DriverFactory + ConfigManager.");
    }

    logger.info("========== BEFORE DONE ==========");
  }

  @After(order = 1)
  public void afterScenario(Scenario scenario) {

    logger.info("========== AFTER SCENARIO ==========");
    logger.info("Scenario Status: {}", scenario.getStatus());

    // ---------- SCREENSHOT + JVM ATTACHMENT ----------
    String safeName = scenario.getName().replaceAll("[^a-zA-Z0-9-]", "");

    byte[] screenshotBytes = screenshotUtil.captureScreenshotBytes();

    scenario.attach(
        screenshotBytes,
        "image/png",
        safeName + "_" + scenario.getStatus());

    logger.info("Screenshot attached to Cucumber JVM report");

    // ---------- STOP DRIVER ----------
    if (scenario.getSourceTagNames().contains("@browser")) {
      BaseClass.stopBrowserOnly();
    } else {
      BaseClass.stopAppOnly();
    }

    logger.info("========== AFTER DONE ==========");
  }
}