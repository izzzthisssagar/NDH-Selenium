package com.ndh.base;

import com.ndh.utils.DriverManager;
import com.ndh.utils.ScreenshotUtils;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * BaseTest — the parent class that every test class extends.
 *
 * WHY: Every test needs a browser opened before it runs and closed after.
 * Instead of writing that code in EVERY test class, we write it once here.
 * All test classes extend BaseTest and automatically get this behavior.
 *
 * LIFECYCLE:
 *   @BeforeMethod  → runs before EACH test method  → opens browser
 *   @AfterMethod   → runs after  EACH test method  → takes screenshot if fail, closes browser
 */
public class BaseTest {

    protected WebDriver driver;

    @BeforeMethod
    public void setUp() {
        DriverManager.initDriver();
        driver = DriverManager.getDriver();
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        // If test FAILED, capture a screenshot automatically
        if (result.getStatus() == ITestResult.FAILURE) {
            ScreenshotUtils.capture(driver, result.getName());
            System.out.println("Test FAILED: " + result.getName());
        }
        DriverManager.quitDriver();
    }
}
