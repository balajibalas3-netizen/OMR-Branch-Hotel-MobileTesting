package com.omrbranch.utils;

import org.openqa.selenium.Alert;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.WebDriver;

import com.omrbranch.base.DriverManager;

/**
 * AlertUtil
 * =========
 * Responsibility:
 * - Accept alert
 * - Dismiss alert
 * - Get alert text
 *
 * Works for:
 * - Mobile Browser (Local)
 * - BrowserStack Browser
 *
 * NOTE:
 * - Native mobile apps usually do NOT use JS alerts.
 * - This utility is mainly for mobile browser automation.
 */
public class AlertUtil {

  // ----------------------------------------------------------
  // INTERNAL: GET WEB DRIVER
  // ----------------------------------------------------------

  private WebDriver getDriver() {
    Object driverObj = DriverManager.getBrowserDriver();
    if (driverObj == null) {
      throw new IllegalStateException("Browser driver is NULL. Alert actions require a browser session.");
    }
    return (WebDriver) driverObj;
  }

  // ----------------------------------------------------------
  // ALERT ACTIONS
  // ----------------------------------------------------------

  /** Accepts the active alert */
  public void acceptAlert() {
    try {
      Alert alert = getDriver().switchTo().alert();
      alert.accept();
    } catch (NoAlertPresentException e) {
      throw new NoAlertPresentException("No alert present to accept.");
    }
  }

  /** Dismisses the active alert */
  public void dismissAlert() {
    try {
      Alert alert = getDriver().switchTo().alert();
      alert.dismiss();
    } catch (NoAlertPresentException e) {
      throw new NoAlertPresentException("No alert present to dismiss.");
    }
  }

  /** Returns alert text */
  public String getAlertText() {
    try {
      Alert alert = getDriver().switchTo().alert();
      return alert.getText();
    } catch (NoAlertPresentException e) {
      throw new NoAlertPresentException("No alert present to get text.");
    }
  }
}

