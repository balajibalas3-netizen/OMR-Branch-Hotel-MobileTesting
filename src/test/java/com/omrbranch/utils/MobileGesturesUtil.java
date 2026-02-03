package com.omrbranch.utils;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Rectangle;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.PointerInput.Kind;
import org.openqa.selenium.interactions.Sequence;

import io.appium.java_client.AppiumDriver;

/**
 * MobileGesturesUtil
 * ==================
 * Utility class to handle common mobile swipe gestures using
 * W3C Pointer Actions (Appium compatible).
 *
 * <p>
 * Supported Gestures:
 * <ul>
 *   <li>Bottom to Top swipe</li>
 *   <li>Top to Bottom swipe</li>
 *   <li>Left to Right swipe</li>
 *   <li>Right to Left swipe</li>
 *   <li>Swipe until an element is found</li>
 *   <li>Swipe inside a scrollable container (dropdown/list)</li>
 * </ul>
 *
 * <p>
 * Design Notes:
 * <ul>
 *   <li>Uses W3C Actions → works on Android & iOS</li>
 *   <li>Avoids implicit wait manipulation</li>
 *   <li>Includes max swipe protection to prevent infinite loops</li>
 * </ul>
 */
public class MobileGesturesUtil {

  /**
   * Appium driver instance used to perform gestures.
   */
  private final AppiumDriver driver;

  /**
   * Recommended duration for swipe animation.
   */
  private static final Duration SWIPE_DURATION = Duration.ofMillis(700);

  /**
   * Constructor to initialize MobileGesturesUtil with AppiumDriver.
   *
   * @param driver AppiumDriver instance (AndroidDriver / IOSDriver)
   */
  public MobileGesturesUtil(AppiumDriver driver) {
    this.driver = driver;
  }

  // ==========================================================
  // 1. Bottom to Top Swipe
  // ==========================================================

  /**
   * Performs a vertical swipe from the bottom of the screen
   * to the top of the screen.
   *
   * <p>Commonly used to scroll down a mobile page.</p>
   */
  public void swipeBottomToTop() {
    Dimension size = driver.manage().window().getSize();

    int centerX = size.getWidth() / 2;
    int startY  = (int) (size.getHeight() * 0.80);
    int endY    = (int) (size.getHeight() * 0.20);

    performSwipe(centerX, startY, centerX, endY);
  }

  // ==========================================================
  // 2. Top to Bottom Swipe
  // ==========================================================

  /**
   * Performs a vertical swipe from the top of the screen
   * to the bottom of the screen.
   *
   * <p>Commonly used to scroll up or refresh content.</p>
   */
  public void swipeTopToBottom() {
    Dimension size = driver.manage().window().getSize();

    int centerX = size.getWidth() / 2;
    int startY  = (int) (size.getHeight() * 0.20);
    int endY    = (int) (size.getHeight() * 0.80);

    performSwipe(centerX, startY, centerX, endY);
  }

  // ==========================================================
  // 3. Left to Right Swipe
  // ==========================================================

  /**
   * Performs a horizontal swipe from left to right.
   *
   * <p>Used for carousel navigation or menu expansion.</p>
   */
  public void swipeLeftToRight() {
    Dimension size = driver.manage().window().getSize();

    int centerY = size.getHeight() / 2;
    int startX  = (int) (size.getWidth() * 0.20);
    int endX    = (int) (size.getWidth() * 0.80);

    performSwipe(startX, centerY, endX, centerY);
  }

  // ==========================================================
  // 4. Right to Left Swipe
  // ==========================================================

  /**
   * Performs a horizontal swipe from right to left.
   *
   * <p>Commonly used for sliders and page transitions.</p>
   */
  public void swipeRightToLeft() {
    Dimension size = driver.manage().window().getSize();

    int centerY = size.getHeight() / 2;
    int startX  = (int) (size.getWidth() * 0.80);
    int endX    = (int) (size.getWidth() * 0.20);

    performSwipe(startX, centerY, endX, centerY);
  }

  // ==========================================================
  // 5. Swipe To Element
  // ==========================================================

  /**
   * Swipes the screen (bottom to top) until the specified element
   * is found or the maximum swipe count is reached.
   *
   * @param by        locator of the target element
   * @param maxSwipes maximum number of swipe attempts
   *
   * @throws RuntimeException if element is not found
   */
  public void swipeToElement(By by, int maxSwipes) {

    for (int i = 1; i <= maxSwipes; i++) {
      List<WebElement> elements = driver.findElements(by);

      if (!elements.isEmpty()) {
        return;
      }

      swipeBottomToTop();
      sleep(300);
    }

    throw new RuntimeException(
        "Element not found after " + maxSwipes + " swipes -> " + by.toString());
  }

  // ==========================================================
  // 6. Swipe in Dropdown / Scrollable Element
  // ==========================================================

  /**
   * Performs a vertical swipe inside a scrollable container
   * such as RecyclerView, ListView, or dropdown.
   *
   * @param dropdown scrollable WebElement
   */
  public void swipeInDropdown(WebElement dropdown) {
    Rectangle rect = dropdown.getRect();

    int centerX = rect.getX() + rect.getWidth() / 2;
    int startY  = rect.getY() + (int) (rect.getHeight() * 0.75);
    int endY    = rect.getY() + (int) (rect.getHeight() * 0.25);

    performSwipe(centerX, startY, centerX, endY);
  }

  // ==========================================================
  // INTERNAL COMMON SWIPE METHOD
  // ==========================================================

  /**
   * Internal method to perform swipe using W3C Pointer Actions.
   *
   * @param startX starting X coordinate
   * @param startY starting Y coordinate
   * @param endX   ending X coordinate
   * @param endY   ending Y coordinate
   */
  private void performSwipe(int startX, int startY, int endX, int endY) {

    PointerInput finger = new PointerInput(Kind.TOUCH, "finger1");
    Sequence sequence = new Sequence(finger, 1);

    sequence.addAction(
        finger.createPointerMove(Duration.ZERO,
            PointerInput.Origin.viewport(), startX, startY));

    sequence.addAction(
        finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));

    sequence.addAction(
        finger.createPointerMove(SWIPE_DURATION,
            PointerInput.Origin.viewport(), endX, endY));

    sequence.addAction(
        finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

    driver.perform(Arrays.asList(sequence));
  }

  /**
   * Utility sleep method for small stabilization waits.
   *
   * @param ms time in milliseconds
   */
  private void sleep(long ms) {
    try {
      Thread.sleep(ms);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}

