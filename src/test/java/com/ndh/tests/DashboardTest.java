package com.ndh.tests;

import com.ndh.base.BaseTest;
import com.ndh.pages.DashboardPage;
import com.ndh.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * DashboardTest — automated tests for the admin dashboard.
 *
 * NOTE on @BeforeMethod here:
 * Every dashboard test needs to be logged in first.
 * So we override setUp to: open browser → login → THEN run the test.
 */
public class DashboardTest extends BaseTest {

    private DashboardPage dashboardPage;

    @BeforeMethod
    @Override
    public void setUp() {
        super.setUp(); // opens browser

        // Login before every dashboard test
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginWithValidCredentials();

        dashboardPage = new DashboardPage(driver);
    }

    @Test(groups = {"smoke", "dashboard"},
          description = "ST - Verify dashboard loads successfully after login")
    public void testDashboardLoads() {
        Assert.assertTrue(dashboardPage.isDashboardLoaded(),
            "Dashboard should load after successful login. Current URL: "
            + dashboardPage.getCurrentUrl());
    }

    @Test(groups = {"smoke", "dashboard"},
          description = "Verify the page has a title")
    public void testDashboardHasTitle() {
        String title = dashboardPage.getPageTitle();
        Assert.assertFalse(title.isEmpty(),
            "Dashboard page should have a title — was empty.");
    }

    @Test(groups = {"regression", "dashboard"},
          description = "BVA - Verify stat cards are present on dashboard")
    public void testStatCardsPresent() {
        int cardCount = dashboardPage.getNumberOfStatCards();
        Assert.assertTrue(cardCount > 0,
            "Dashboard should show at least 1 stat card. Found: " + cardCount);
    }

    @Test(groups = {"regression", "dashboard"},
          description = "ECP - Verify blog count stat is visible and not empty")
    public void testBlogCountVisible() {
        String blogCount = dashboardPage.getBlogCount();
        Assert.assertFalse(blogCount.equals("Element not found"),
            "Blog count stat card not found on dashboard — check locator.");
        System.out.println("Blog count on dashboard: " + blogCount);
    }

    @Test(groups = {"regression", "dashboard"},
          description = "ECP - Verify team count stat is visible and not empty")
    public void testTeamCountVisible() {
        String teamCount = dashboardPage.getTeamCount();
        Assert.assertFalse(teamCount.equals("Element not found"),
            "Team count stat card not found on dashboard — check locator.");
        System.out.println("Team count on dashboard: " + teamCount);
    }

    @Test(groups = {"regression", "dashboard"},
          description = "ST - Logout from dashboard should redirect to login page")
    public void testLogoutFromDashboard() {
        dashboardPage.clickLogout();

        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
            "After logout, should be on login page. Current URL: "
            + driver.getCurrentUrl());
    }

    @Test(groups = {"regression", "security"},
          description = "ST - After logout, back button should not re-enter dashboard")
    public void testBackButtonAfterLogout() {
        dashboardPage.clickLogout();
        driver.navigate().back();

        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
            "After logout, back button should not allow re-entry to dashboard.");
    }
}
