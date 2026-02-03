package com.omrbranch.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import com.omrbranch.base.DriverManager;

/**
 * ElementActionsUtil ================== Responsibility: -> Provide reusable
 * element actions (click, type, getText, etc.) -> Hide driver selection (App vs
 * Mobile Browser)
 *
 * Driver Resolution Rule: -> Prefer Browser driver if available -> Else
 * fallback to App driver
 *
 * Usage: -> ElementActionsUtil actions = new ElementActionsUtil(); ->
 * actions.type(By.id("email"), "vel@omr.com");
 */
public class ElementActionsUtil {

  private static final Logger logger = LogManager.getLogger(ElementActionsUtil.class);

  /**
   * Returns active WebDriver (Browser preferred, otherwise App).
   *
   * @return WebDriver
   * @throws IllegalStateException if both drivers are null
   */
  private WebDriver getDriver() {
    Object driver = DriverManager.getBrowserDriver();

    if (driver == null) {
      driver = DriverManager.getAppDriver();
    }

    if (driver == null) {
      throw new IllegalStateException("No active driver found.");
    }
    return (WebDriver) driver;
  }

  /**
   * Finds and returns the WebElement for the given locator.
   *
   * @param locator By locator
   * @return WebElement
   */
  public WebElement find(By locator) {
    logger.debug("Finding element: {}", locator);
    return getDriver().findElement(locator);
  }

  /**
   * Clicks an element.
   *
   * @param locator By locator
   */
  public void click(By locator) {
    logger.debug("Clicking element: {}", locator);
    find(locator).click();
  }

  /**
   * Clears and types value into an element.
   *
   * @param locator By locator
   * @param value   text to enter
   */
  public void type(By locator, String value) {
    logger.debug("Typing into element: {} | value={}", locator, value);
    WebElement el = find(locator);
    el.clear();
    el.sendKeys(value);
  }

  /**
   * Types value without clearing existing text.
   *
   * @param locator By locator
   * @param value   text to append
   */
  public void typeWithoutClear(By locator, String value) {
    logger.debug("Typing (no clear) into element: {} | value={}", locator, value);
    find(locator).sendKeys(value);
  }

  /**
   * Returns visible text from element.
   *
   * @param locator By locator
   * @return text
   */
  public String getText(By locator) {
    String text = find(locator).getText();
    logger.debug("Text from element: {} | text={}", locator, text);
    return text;
  }

  /**
   * Returns attribute value from element.
   *
   * @param locator       By locator
   * @param attributeName attribute name
   * @return attribute value
   */
  public String getAttribute(By locator, String attributeName) {
    String val = find(locator).getAttribute(attributeName);
    logger.debug("Attribute from element: {} | {}={}", locator, attributeName, val);
    return val;
  }

  /**
   * Checks whether element is displayed.
   *
   * @param locator By locator
   * @return true if displayed else false
   */
  public boolean isDisplayed(By locator) {
    try {
      boolean displayed = find(locator).isDisplayed();
      logger.debug("isDisplayed: {} -> {}", locator, displayed);
      return displayed;
    } catch (Exception e) {
      logger.debug("isDisplayed failed for {} -> {}", locator, e.getMessage());
      return false;
    }
  }

  /**
   * Checks whether element is enabled.
   *
   * @param locator By locator
   * @return true if enabled else false
   */
  public boolean isEnabled(By locator) {
    try {
      boolean enabled = find(locator).isEnabled();
      logger.debug("isEnabled: {} -> {}", locator, enabled);
      return enabled;
    } catch (Exception e) {
      logger.debug("isEnabled failed for {} -> {}", locator, e.getMessage());
      return false;
    }
  }

  /**
   * Clicks an element using JavaScript (works for Web only). Use only when normal
   * click fails.
   *
   * @param locator By locator
   */
  public void jsClick(By locator) {
    WebDriver driver = getDriver();
    if (!(driver instanceof JavascriptExecutor)) {
      throw new UnsupportedOperationException("Current driver does not support JavascriptExecutor.");
    }
    logger.debug("JS Click: {}", locator);
    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", find(locator));
  }

  /**
   * Scrolls element into view (works for Web only).
   *
   * @param locator By locator
   */
  public void scrollIntoView(By locator) {
    WebDriver driver = getDriver();
    if (!(driver instanceof JavascriptExecutor)) {
      throw new UnsupportedOperationException("Current driver does not support JavascriptExecutor.");
    }
    logger.debug("Scroll into view: {}", locator);
    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", find(locator));
  }
}
