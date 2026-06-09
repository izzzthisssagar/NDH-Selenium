package com.ndh.utils;

import com.ndh.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * WaitUtils — helper methods for waiting on elements.
 *
 * WHY: Web pages load at different speeds. If Selenium tries to click
 * a button before the page has finished loading, the test fails with
 * "ElementNotFoundException". Waits solve this problem.
 *
 * TYPES OF WAITS:
 *   Implicit Wait  — set once; Selenium waits up to X seconds for ANY element
 *   Explicit Wait  — wait for a SPECIFIC condition on a SPECIFIC element
 *   Fluent Wait    — advanced explicit wait with polling interval
 *
 * RULE: Always prefer Explicit Wait over Thread.sleep() — never use Thread.sleep()
 * in production test code (it wastes time even when element loads fast).
 */
public class WaitUtils {

    private static WebDriverWait getWait(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getExplicitWait()));
    }

    // Wait until element is visible on screen
    public static WebElement waitForVisible(WebDriver driver, By locator) {
        return getWait(driver).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    // Wait until element is clickable (visible AND enabled)
    public static WebElement waitForClickable(WebDriver driver, By locator) {
        return getWait(driver).until(ExpectedConditions.elementToBeClickable(locator));
    }

    // Wait until element contains specific text
    public static boolean waitForText(WebDriver driver, By locator, String text) {
        return getWait(driver).until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    // Wait until URL contains a specific string (useful after login redirect)
    public static boolean waitForUrlContains(WebDriver driver, String urlFragment) {
        return getWait(driver).until(ExpectedConditions.urlContains(urlFragment));
    }

    // Wait until an element disappears (e.g. loading spinner)
    public static boolean waitForInvisible(WebDriver driver, By locator) {
        return getWait(driver).until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    // Wait until page title matches
    public static boolean waitForTitle(WebDriver driver, String title) {
        return getWait(driver).until(ExpectedConditions.titleContains(title));
    }
}
