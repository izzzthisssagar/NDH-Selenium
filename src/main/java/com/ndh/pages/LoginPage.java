package com.ndh.pages;

import com.ndh.config.ConfigReader;
import com.ndh.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * LoginPage — Page Object for the admin login screen.
 *
 * PAGE OBJECT MODEL (POM) CONCEPT:
 * ─────────────────────────────────
 * Think of each web page as a class.
 * - The class holds all the LOCATORS (how to find buttons, fields)
 * - The class holds all the ACTIONS (what you can do on that page: type, click)
 * - Test files just CALL actions — they don't know about HTML or locators
 *
 * WHY: If the login button's ID changes in the HTML, you fix it in ONE place
 * (this file), not in 20 different test files. This is called "maintainability".
 *
 * LOCATOR STRATEGY (how to find elements):
 *   By.id("elementId")         — fastest, most reliable if IDs exist
 *   By.name("fieldName")       — good for form inputs
 *   By.cssSelector(".class")   — flexible, widely used
 *   By.xpath("//tag[@attr]")   — powerful but slower, use as last resort
 */
public class LoginPage {

    private WebDriver driver;

    // ─── LOCATORS ─── (what elements are on this page)
    // TO FIND THESE: Open admin login page → Right-click element → Inspect → look for id/name/class
    private final By usernameField  = By.name("email");       // update after inspecting actual HTML
    private final By passwordField  = By.name("password");    // update after inspecting actual HTML
    private final By loginButton    = By.cssSelector("button[type='submit']");
    private final By errorMessage   = By.cssSelector(".error, .alert-danger, [class*='error']");
    private final By dashboardTitle = By.cssSelector("h1, .dashboard-title, [class*='dashboard']");

    // ─── CONSTRUCTOR ─── (receives driver from the test)
    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    // ─── ACTIONS ─── (what you can do on this page)

    public void openLoginPage() {
        driver.get(ConfigReader.getAdminUrl());
    }

    public void enterUsername(String username) {
        WaitUtils.waitForVisible(driver, usernameField).clear();
        driver.findElement(usernameField).sendKeys(username);
    }

    public void enterPassword(String password) {
        driver.findElement(passwordField).clear();
        driver.findElement(passwordField).sendKeys(password);
    }

    public void clickLoginButton() {
        WaitUtils.waitForClickable(driver, loginButton).click();
    }

    // ─── COMBINED ACTIONS ─── (common flows used in multiple tests)

    public void loginWithCredentials(String username, String password) {
        openLoginPage();
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
    }

    public void loginWithValidCredentials() {
        loginWithCredentials(
            ConfigReader.getAdminUsername(),
            ConfigReader.getAdminPassword()
        );
    }

    // ─── VERIFICATION METHODS ─── (check what happened after action)

    public boolean isLoginPageDisplayed() {
        return driver.getCurrentUrl().contains("login");
    }

    public boolean isDashboardDisplayed() {
        // After successful login, URL changes to /dashboard
        return WaitUtils.waitForUrlContains(driver, "dashboard");
    }

    public boolean isErrorMessageDisplayed() {
        try {
            return driver.findElement(errorMessage).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getErrorMessageText() {
        try {
            return WaitUtils.waitForVisible(driver, errorMessage).getText();
        } catch (Exception e) {
            return "";
        }
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
