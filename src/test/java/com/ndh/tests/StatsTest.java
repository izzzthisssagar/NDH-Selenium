package com.ndh.tests;

import com.ndh.base.BaseTest;
import com.ndh.pages.LoginPage;
import com.ndh.pages.StatsPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class StatsTest extends BaseTest {

    private StatsPage statsPage;

    @BeforeMethod
    @Override
    public void setUp() {
        super.setUp();
        new LoginPage(driver).loginWithValidCredentials();
        driver.get("https://www.ndhtechnologies.com/admin/stats");
        statsPage = new StatsPage(driver);
    }

    @Test(groups = {"smoke","stats"}, description = "STA-TC001 | ECP - Stats page loads without blank screen")
    public void testStatsPageLoads() {
        Assert.assertTrue(statsPage.isStatsPageLoaded(),
            "Stats page URL should contain 'stats'. Current: " + driver.getCurrentUrl());
        Assert.assertFalse(statsPage.isPageBlank(),
            "Stats page should not be completely blank.");
    }

    @Test(groups = {"regression","stats"}, description = "STA-TC002 | ECP - API error shown if stats API is broken")
    public void testStatsApiErrorHandledGracefully() {
        if (statsPage.isApiErrorDisplayed()) {
            // This is the known BUG003 — API route not found
            // Test verifies error is shown to user and page is not blank/crashed
            Assert.assertFalse(statsPage.isPageBlank(),
                "BUG003: Stats API is broken — but page must show a user-friendly error, not a blank screen.");
            System.out.println("KNOWN BUG003: Stats API returns 'route not found'. Error is shown — page not blank.");
        } else {
            Assert.assertTrue(statsPage.isStatsContainerVisible(),
                "Stats data container should be visible when API is working.");
        }
    }

    @Test(groups = {"regression","stats"}, description = "ECP - Stats section has a page title")
    public void testStatsPageHasTitle() {
        String title = statsPage.getPageTitle();
        Assert.assertFalse(title.isEmpty(), "Stats page should have a visible heading/title.");
    }

    @Test(groups = {"regression","security"}, description = "STA-TC007 | EG - Stats page not accessible without login")
    public void testStatsNotAccessibleWithoutLogin() {
        // Log out first, then try to access stats directly
        driver.get("https://www.ndhtechnologies.com/admin/logout");
        driver.get("https://www.ndhtechnologies.com/admin/stats");
        Assert.assertFalse(driver.getCurrentUrl().contains("stats") && !driver.getCurrentUrl().contains("login"),
            "Stats page should not be accessible without login — should redirect to login.");
    }
}
