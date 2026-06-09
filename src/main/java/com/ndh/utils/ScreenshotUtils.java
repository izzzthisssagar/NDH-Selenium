package com.ndh.utils;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ScreenshotUtils — captures and saves screenshots.
 *
 * WHY: When a test FAILS, you want to see a screenshot of what the browser
 * looked like at the moment of failure. This is called a "failure screenshot"
 * and is standard in real QA automation.
 */
public class ScreenshotUtils {

    private static final String SCREENSHOT_DIR = "screenshots/";

    public static String capture(WebDriver driver, String testName) {
        // Generate filename with timestamp so files don't overwrite each other
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String fileName = testName + "_" + timestamp + ".png";
        String filePath = SCREENSHOT_DIR + fileName;

        try {
            File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            File destination = new File(filePath);
            FileUtils.copyFile(source, destination);
            System.out.println("Screenshot saved: " + filePath);
        } catch (IOException e) {
            System.err.println("Could not save screenshot: " + e.getMessage());
        }

        return filePath;
    }
}
