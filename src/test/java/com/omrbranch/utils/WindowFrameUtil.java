package com.omrbranch.utils;

import java.util.Set;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * WindowFrameUtil (Enterprise)
 * ===========================
 * Responsibility:
 * - Window handling (parent / child)
 * - Frame handling (index, name/id, WebElement)
 *
 * Works for:
 * - Mobile Browser (Local)
 * - BrowserStack Browser
 *
 * NOTE:
 * - Native mobile apps do NOT support window/frame concepts.
 * - Use this utility ONLY for browser-based flows.
 */
public class WindowFrameUtil extends WaitUtil {

  // ==========================================================
  // INTERNAL: GET WEB DRIVER
  // ==========================================================

  private WebDriver getWebDriver() {
    WebDriver driver = (WebDriver) getDriver();
    return driver;
  }

  // ==========================================================
  // WINDOW HANDLING
  // ==========================================================

  /** Switches from parent window to first available child window */
  public void switchToChildWindow() {

    String parentWindow = getWebDriver().getWindowHandle();
    Set<String> allWindows = getWebDriver().getWindowHandles();

    for (String window : allWindows) {
      if (!window.equals(parentWindow)) {
        getWebDriver().switchTo().window(window);
        return;
      }
    }
    throw new IllegalStateException("No child window found to switch");
  }

  /** Switches to a window using exact title match */
  public void switchToWindowByTitle(String expectedTitle) {

    Set<String> allWindows = getWebDriver().getWindowHandles();

    for (String window : allWindows) {
      getWebDriver().switchTo().window(window);
      if (getWebDriver().getTitle().equals(expectedTitle)) {
        return;
      }
    }
    throw new IllegalStateException("No window found with title: " + expectedTitle);
  }

  /** Closes all child windows and switches back to parent */
  public void closeAllChildWindows() {

    String parentWindow = getWebDriver().getWindowHandle();
    Set<String> allWindows = getWebDriver().getWindowHandles();

    for (String window : allWindows) {
      if (!window.equals(parentWindow)) {
        getWebDriver().switchTo().window(window).close();
      }
    }
    getWebDriver().switchTo().window(parentWindow);
  }

  // ==========================================================
  // FRAME HANDLING
  // ==========================================================

  /** Switch to frame by index */
  public void switchToFrameByIndex(int index) {
    getWebDriver().switchTo().frame(index);
  }

  /** Switch to frame by name or id */
  public void switchToFrameByNameOrId(String nameOrId) {
    getWebDriver().switchTo().frame(nameOrId);
  }

  /** Switch to frame using WebElement */
  public void switchToFrameByElement(WebElement frameElement) {
    validateElementForInteraction(frameElement, "switchToFrameByElement");
    getWebDriver().switchTo().frame(frameElement);
  }

  /** Switch back to default content */
  public void switchToDefaultContent() {
    getWebDriver().switchTo().defaultContent();
  }
}

