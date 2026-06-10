package com.ndh.tests;

import com.ndh.base.BaseTest;
import com.ndh.pages.ApplicationsPage;
import com.ndh.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class ApplicationsTest extends BaseTest {

    private ApplicationsPage applicationsPage;

    @BeforeMethod
    @Override
    public void setUp() {
        super.setUp();
        new LoginPage(driver).loginWithValidCredentials();
        driver.get("https://www.ndhtechnologies.com/admin/applications");
        applicationsPage = new ApplicationsPage(driver);
    }

    @Test(groups = {"smoke","applications"}, description = "ECP - Applications page loads")
    public void testApplicationsPageLoads() {
        Assert.assertTrue(applicationsPage.isApplicationsPageLoaded(),
            "Applications page should load. URL: " + driver.getCurrentUrl());
    }

    @Test(groups = {"regression","applications"}, description = "APP-TC008 | ECP - Page shows applications list or empty state")
    public void testApplicationsListOrEmptyState() {
        boolean hasData   = applicationsPage.hasApplications();
        boolean emptyMsg  = applicationsPage.isNoDataMessageShown();
        Assert.assertTrue(hasData || emptyMsg,
            "Applications page should show either a list of applications or an empty state message.");
    }

    @Test(groups = {"regression","applications"}, description = "APP-TC008 | ECP - View application detail opens")
    public void testViewApplicationDetail() {
        if (!applicationsPage.hasApplications()) {
            System.out.println("No applications to view — skipping detail view test.");
            return;
        }
        applicationsPage.clickViewOnFirstApplication();
        Assert.assertTrue(applicationsPage.isApplicationDetailVisible(),
            "Application detail should be visible after clicking View.");
    }

    @Test(groups = {"regression","applications"}, description = "APP-TC008 | ECP - Close detail returns to list")
    public void testCloseApplicationDetail() {
        if (!applicationsPage.hasApplications()) {
            System.out.println("No applications — skipping.");
            return;
        }
        applicationsPage.clickViewOnFirstApplication();
        applicationsPage.closeDetail();
        Assert.assertTrue(applicationsPage.isApplicationsPageLoaded(),
            "Should return to applications list after closing detail.");
    }

    @Test(groups = {"regression","applications"}, description = "APP-TC009 | BVA - Application count is non-negative")
    public void testApplicationCountNonNegative() {
        int count = applicationsPage.getApplicationCount();
        Assert.assertTrue(count >= 0, "Application count should never be negative. Got: " + count);
    }

    @Test(groups = {"regression","applications"}, description = "EG - Applicant name visible in list")
    public void testFirstApplicantNameVisible() {
        if (!applicationsPage.hasApplications()) {
            System.out.println("No applications — skipping.");
            return;
        }
        String name = applicationsPage.getFirstApplicantName();
        Assert.assertFalse(name.isEmpty(), "First applicant's name should be visible in the applications list.");
    }
}
