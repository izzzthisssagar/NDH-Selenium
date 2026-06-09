package com.ndh.tests;

import com.ndh.base.BaseTest;
import com.ndh.config.ConfigReader;
import com.ndh.pages.DashboardPage;
import com.ndh.pages.LoginPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SecurityTest extends BaseTest {

    @Test(groups = {"regression","security"}, description = "SEC-TC006 | BVA - 1-character password rejected")
    public void testPasswordMinLength() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginWithCredentials(ConfigReader.getAdminUsername(), "a");
        Assert.assertFalse(loginPage.isDashboardDisplayed(),
            "SEC-TC006: Single-character password should not grant access.");
    }

    @Test(groups = {"regression","security"}, description = "SEC-TC007 | BVA - 500-character password does not crash server")
    public void testPasswordMaxLength() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginWithCredentials(ConfigReader.getAdminUsername(), "a".repeat(500));
        Assert.assertFalse(loginPage.isDashboardDisplayed(),
            "SEC-TC007: 500-character password should not grant access.");
        Assert.assertFalse(
            driver.getPageSource().contains("500") || driver.getPageSource().contains("Exception"),
            "SEC-TC007: Server must not crash on a very long password input.");
    }

    @Test(groups = {"regression","security"}, description = "SEC-TC011 | EG - XSS in login username field is blocked")
    public void testXssInLoginField() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginWithCredentials("<script>alert('xss')</script>", "password");
        try {
            driver.switchTo().alert().dismiss();
            Assert.fail("SEC-TC011: XSS VULNERABILITY — alert executed from login username field!");
        } catch (Exception e) {
            System.out.println("SEC-TC011: XSS blocked correctly.");
        }
        Assert.assertFalse(loginPage.isDashboardDisplayed(),
            "SEC-TC011: XSS payload in username should not grant access.");
    }

    @Test(groups = {"regression","security"}, description = "SEC-TC012 | EG - 10 consecutive wrong passwords do not crash server")
    public void testBruteForceDoesNotCrash() {
        LoginPage loginPage = new LoginPage(driver);
        for (int i = 1; i <= 10; i++) {
            loginPage.loginWithCredentials(ConfigReader.getAdminUsername(), "wrongpassword" + i);
        }
        Assert.assertFalse(loginPage.isDashboardDisplayed(),
            "SEC-TC012: Should not be logged in after 10 wrong password attempts.");
        Assert.assertFalse(
            driver.getPageSource().contains("500") || driver.getPageSource().contains("Exception"),
            "SEC-TC012: Server must not crash during repeated failed login attempts.");
    }

    @Test(groups = {"regression","security"}, description = "SEC-TC014 | EG - Password input field masks characters (type=password)")
    public void testPasswordFieldMasked() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.openLoginPage();
        WebElement pwField = driver.findElement(By.name("password"));
        Assert.assertEquals(pwField.getAttribute("type"), "password",
            "SEC-TC014: Password input must have type='password' to hide characters. Got: "
            + pwField.getAttribute("type"));
    }

    @Test(groups = {"regression","security"}, description = "SEC-TC015 | EG - Back button after logout does not restore session")
    public void testBackButtonAfterLogout() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginWithValidCredentials();
        new DashboardPage(driver).clickLogout();
        driver.navigate().back();
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
            "SEC-TC015: Browser back button after logout must not restore the authenticated session.");
    }

    @Test(groups = {"regression","security"}, description = "SEC-TC018 | EG - Password is never exposed in the URL")
    public void testPasswordNotInUrl() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginWithValidCredentials();
        String url = driver.getCurrentUrl();
        Assert.assertFalse(url.toLowerCase().contains("password"),
            "SEC-TC018: The word 'password' must not appear in the URL after login. URL: " + url);
    }

    @Test(groups = {"regression","security"}, description = "SEC-TC019 | EG - Common admin sub-paths redirect to login without authentication")
    public void testAdminUrlEnumerationWithoutLogin() {
        String[] paths = {"/admin/users", "/admin/settings", "/admin/config", "/admin/api"};
        for (String path : paths) {
            driver.get("https://www.ndhtechnologies.com" + path);
            boolean safe = driver.getCurrentUrl().contains("login")
                        || driver.getPageSource().contains("403")
                        || driver.getPageSource().contains("404")
                        || driver.getPageSource().contains("Not Found");
            System.out.println("SEC-TC019: " + path + " → " + driver.getCurrentUrl());
            Assert.assertTrue(safe,
                "SEC-TC019: '" + path + "' must redirect to login or return 4xx without authentication.");
        }
    }
}
