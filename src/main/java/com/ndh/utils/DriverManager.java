package com.ndh.utils;

import com.ndh.config.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;

import java.time.Duration;

/**
 * DriverManager — creates and manages the WebDriver instance.
 *
 * WHY: We use a ThreadLocal so that if you ever run tests in parallel,
 * each test thread gets its OWN browser — they don't interfere with each other.
 *
 * HOW TO USE:
 *   DriverManager.initDriver();      // opens the browser
 *   DriverManager.getDriver();       // gets the browser to interact with
 *   DriverManager.quitDriver();      // closes the browser
 */
public class DriverManager {

    // ThreadLocal means each thread (parallel test) gets its own copy
    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    public static void initDriver() {
        String browser = ConfigReader.getBrowser().toLowerCase();
        WebDriver webDriver;

        switch (browser) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                webDriver = new FirefoxDriver();
                break;
            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                ChromeOptions options = new ChromeOptions();

                // Uncomment below line to run Chrome hidden (no window) — useful for CI
                // options.addArguments("--headless=new");

                options.addArguments("--start-maximized");
                options.addArguments("--disable-notifications");
                webDriver = new ChromeDriver(options);
                break;
        }

        // Set timeouts
        webDriver.manage().timeouts()
            .implicitlyWait(Duration.ofSeconds(ConfigReader.getImplicitWait()))
            .pageLoadTimeout(Duration.ofSeconds(30));

        driver.set(webDriver);
    }

    public static WebDriver getDriver() {
        return driver.get();
    }

    public static void quitDriver() {
        if (driver.get() != null) {
            driver.get().quit();
            driver.remove(); // clean up ThreadLocal to avoid memory leaks
        }
    }
}
