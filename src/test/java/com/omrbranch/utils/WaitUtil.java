package com.omrbranch.utils;

import java.time.Duration;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.omrbranch.base.DriverManager;

/**
 * WaitUtil (Enterprise)
 * ====================
 * Responsibility:
 * - Explicit waits
 * - Implicit waits
 * - Element validation before interaction
 *
 * Works for:
 * - Native App
 * - Mobile Browser
 * - BrowserStack
 *
 * Used by:
 * - ElementActionsUtil
 * - JavaScriptUtil
 * - UserActionsUtil
 */
public class WaitUtil {

  private static final Logger logger = LogManager.getLogger(WaitUtil.class);

  // ==========================================================
  // INTERNAL: GET ACTIVE DRIVER
  // ==========================================================

  protected WebDriver getDriver() {
    Object driverObj = DriverManager.getAppDriver();

    // If App driver is null, fallback to Browser driver
    if (driverObj == null) {
      driverObj = DriverManager.getBrowserDriver();
    }

    if (driverObj == null) {
      throw new IllegalStateException("No active driver found (App or Browser)");
    }

    return (WebDriver) driverObj;
  }

  // ==========================================================
  // IMPLICIT WAIT
  // ==========================================================

  public void implicitWait(int seconds) {
    getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(seconds));
  }

  // ==========================================================
  // EXPLICIT WAITS
  // ==========================================================

  public WebElement waitForVisible(WebElement element) {
    try {
      return new WebDriverWait(getDriver(), Duration.ofSeconds(15))
          .until(ExpectedConditions.visibilityOf(element));
    } catch (TimeoutException e) {
      throw new TimeoutException("Element not visible within timeout", e);
    }
  }

  public WebElement waitForClickable(WebElement element) {
    try {
      return new WebDriverWait(getDriver(), Duration.ofSeconds(15))
          .until(ExpectedConditions.elementToBeClickable(element));
    } catch (TimeoutException e) {
      throw new TimeoutException("Element not clickable within timeout", e);
    }
  }

  // ==========================================================
  // ELEMENT VALIDATION (CORE STABILITY)
  // ==========================================================

  protected void validateElementForInteraction(WebElement element, String actionName) {

    if (element == null) {
      throw new IllegalArgumentException(actionName + " FAILED → WebElement is NULL");
    }

    try {
      waitForVisible(element);

      if (!element.isDisplayed()) {
        throw new IllegalStateException(actionName + " FAILED → Element not displayed");
      }

      if (!element.isEnabled()) {
        throw new IllegalStateException(actionName + " FAILED → Element not enabled");
      }

    } catch (StaleElementReferenceException e) {

      logger.warn("StaleElementReferenceException during {} → Retrying once", actionName);

      waitForVisible(element);

      if (!element.isDisplayed() || !element.isEnabled()) {
        throw new IllegalStateException(
            actionName + " FAILED → Element stale or not interactable after retry");
      }
    }
  }
}
