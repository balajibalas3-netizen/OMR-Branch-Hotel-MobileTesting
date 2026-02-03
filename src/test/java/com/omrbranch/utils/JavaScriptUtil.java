package com.omrbranch.utils;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * JavaScriptUtil (Enterprise)
 * ==========================
 * Responsibility:
 * - JavaScript based actions (click, scroll)
 * - Scrolling to top / bottom
 *
 * Works for:
 * - Mobile Browser (Local)
 * - BrowserStack Browser
 *
 * NOTE:
 * - JavaScript execution is meaningful mainly for WEB contexts.
 * - For Native App, prefer Appium gestures / native locators.
 */
public class JavaScriptUtil extends WaitUtil {

  private JavascriptExecutor js;

  // ==========================================================
  // INTERNAL: JS EXECUTOR
  // ==========================================================

  private JavascriptExecutor getJsExecutor() {
    if (js == null) {
      WebDriver driver = getDriver(); // from WaitUtil (app->browser fallback)
      if (!(driver instanceof JavascriptExecutor)) {
        throw new IllegalStateException("Current driver does not support JavascriptExecutor");
      }
      js = (JavascriptExecutor) driver;
    }
    return js;
  }

  // ==========================================================
  // JAVASCRIPT ACTIONS
  // ==========================================================

  /** Scrolls element into view */
  public void scrollIntoView(WebElement element) {
    validateElementForInteraction(element, "scrollIntoView");
    getJsExecutor().executeScript("arguments[0].scrollIntoView(true);", element);
  }

  /** Clicks element using JavaScript */
  public void clickUsingJs(WebElement element) {
    validateElementForInteraction(element, "clickUsingJs");
    getJsExecutor().executeScript("arguments[0].click();", element);
  }

  /** Returns element text using JavaScript (WEB only) */
  public String getInnerText(WebElement element) {
    validateElementForInteraction(element, "getInnerText");
    Object value = getJsExecutor().executeScript("return arguments[0].innerText;", element);
    return value == null ? null : value.toString();
  }

  /** Scrolls to bottom of page */
  public void scrollToBottom() {
    getJsExecutor().executeScript("window.scrollTo(0, document.body.scrollHeight);");
  }

  /** Scrolls to top of page */
  public void scrollToTop() {
    getJsExecutor().executeScript("window.scrollTo(0, 0);");
  }

  /** Scroll by pixels (positive -> down, negative -> up) */
  public void scrollBy(int x, int y) {
    getJsExecutor().executeScript("window.scrollBy(arguments[0], arguments[1]);", x, y);
  }
}

