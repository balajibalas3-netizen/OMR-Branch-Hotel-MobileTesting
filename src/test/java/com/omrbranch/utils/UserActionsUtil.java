package com.omrbranch.utils;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.KeyEvent;

import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

/**
 * UserActionsUtil (Enterprise)
 * ===========================
 * Responsibility:
 * - Mouse actions (move, click, double click, right click)  -> WEB ONLY
 * - Drag and drop                                          -> WEB ONLY
 * - Keyboard actions (ENTER via Actions, ENTER via Robot)
 *
 * Works best for:
 * - Desktop Web (Selenium)
 * - Mobile Browser (limited support)
 *
 * NOTE (Mobile):
 * - Native App: Actions class is NOT reliable. Use Appium gestures instead.
 * - Mobile Browser: Some actions may work, but right click / hover is limited.
 * - Robot works only on local machine (not on BrowserStack cloud).
 */
public class UserActionsUtil extends WaitUtil {

  private Actions actions;
  private Robot robot;

  // ==========================================================
  // INTERNAL: ACTIONS / ROBOT INIT
  // ==========================================================

  private Actions getActions() {
    if (actions == null) {
      WebDriver driver = getDriver();
      actions = new Actions(driver);
    }
    return actions;
  }

  private Robot getRobot() throws AWTException {
    if (robot == null) {
      robot = new Robot();
    }
    return robot;
  }

  // ==========================================================
  // MOUSE ACTIONS (WEB ONLY)
  // ==========================================================

  public void dragAndDrop(WebElement src, WebElement dest) {
    validateElementForInteraction(src, "dragAndDrop - source");
    validateElementForInteraction(dest, "dragAndDrop - destination");
    getActions().dragAndDrop(src, dest).perform();
  }

  public void moveToElement(WebElement element) {
    validateElementForInteraction(element, "moveToElement");
    getActions().moveToElement(element).perform();
  }

  public void actionClick(WebElement element) {
    validateElementForInteraction(element, "actionClick");
    getActions().click(element).perform();
  }

  public void doubleClick(WebElement element) {
    validateElementForInteraction(element, "doubleClick");
    getActions().doubleClick(element).perform();
  }

  public void rightClick(WebElement element) {
    validateElementForInteraction(element, "rightClick");
    getActions().contextClick(element).perform();
  }

  // ==========================================================
  // KEYBOARD ACTIONS
  // ==========================================================

  /** Press ENTER using Selenium Actions */
  public void actionEnterKey() {
    getActions().sendKeys(Keys.ENTER).perform();
  }

  /**
   * Press ENTER using Robot (LOCAL ONLY)
   * Not usable on BrowserStack / remote machines.
   */
  public void enterKeyUsingRobot() throws AWTException {
    getRobot().keyPress(KeyEvent.VK_ENTER);
    getRobot().keyRelease(KeyEvent.VK_ENTER);
  }
}

