package com.ndh.tests;

import com.ndh.base.BaseTest;
import com.ndh.config.ConfigReader;
import com.ndh.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * LoginTest — automated tests for the NDH admin login page.
 *
 * HOW TESTNG WORKS:
 * ─────────────────
 * @Test          → marks a method as a test case
 * Assert.assertTrue(condition)  → PASS if condition is true,  FAIL if false
 * Assert.assertFalse(condition) → PASS if condition is false, FAIL if true
 * Assert.assertEquals(a, b)     → PASS if a equals b
 *
 * GROUPS: We tag tests with groups="smoke" or groups="regression"
 *   smoke     = quick critical tests, run before every deployment
 *   regression= full test suite, run after every change
 */
public class LoginTest extends BaseTest {

    // ─── SMOKE TESTS ─── (run first, always)

    @Test(groups = {"smoke", "login"},
          description = "SEC-TC001 | ECP - Valid: Login with correct credentials should redirect to dashboard")
    public void testValidLogin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginWithValidCredentials();

        Assert.assertTrue(loginPage.isDashboardDisplayed(),
            "Expected to be redirected to dashboard after valid login. Current URL: "
            + loginPage.getCurrentUrl());
    }

    // ─── REGRESSION TESTS ───

    @Test(groups = {"regression", "login"},
          description = "SEC-TC002 | ECP - Invalid: Wrong password should show error message")
    public void testInvalidPassword() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginWithCredentials(ConfigReader.getAdminUsername(), "wrongpassword123");

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
            "Expected an error message for wrong password. None was shown.");

        Assert.assertFalse(loginPage.isDashboardDisplayed(),
            "User should NOT be redirected to dashboard with wrong password.");
    }

    @Test(groups = {"regression", "login"},
          description = "SEC-TC003 | ECP - Invalid: Non-existent username should show error")
    public void testNonExistentUsername() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginWithCredentials("nonexistent@fake.com", "anyPassword");

        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
            "Expected error message for non-existent username.");
    }

    @Test(groups = {"regression", "login"},
          description = "SEC-TC004 | ECP - Empty: Submitting empty form should show validation errors")
    public void testEmptyCredentials() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.openLoginPage();
        loginPage.clickLoginButton();

        // Should stay on login page — not go to dashboard
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
            "Should remain on login page when credentials are empty.");
    }

    @Test(groups = {"regression", "login"},
          description = "SEC-TC005 | ECP - Empty Password: Username filled but password empty")
    public void testEmptyPassword() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.openLoginPage();
        loginPage.enterUsername(ConfigReader.getAdminUsername());
        loginPage.clickLoginButton();

        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
            "Should stay on login page when password is empty.");
    }

    @Test(groups = {"regression", "login"},
          description = "SEC-TC005 | ECP - Empty Username: Password filled but username empty")
    public void testEmptyUsername() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.openLoginPage();
        loginPage.enterPassword(ConfigReader.getAdminPassword());
        loginPage.clickLoginButton();

        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
            "Should stay on login page when username is empty.");
    }

    @Test(groups = {"regression", "security"},
          description = "SEC-TC013 | EG - Direct URL access to dashboard without login should redirect to login")
    public void testDirectUrlAccessWithoutLogin() {
        // Do NOT login — go directly to dashboard URL
        driver.get("https://www.ndhtechnologies.com/admin/dashboard");

        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
            "Accessing dashboard directly without login should redirect to login page.");
    }

    @Test(groups = {"regression", "security"},
          description = "SEC-TC010 | EG - SQL Injection: SQL injection in username should not bypass login")
    public void testSqlInjectionInUsername() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginWithCredentials("' OR '1'='1'--", "anything");

        Assert.assertFalse(loginPage.isDashboardDisplayed(),
            "SQL injection should NOT bypass authentication.");
    }
}
