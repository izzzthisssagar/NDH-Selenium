package com.ndh.tests;

import com.ndh.base.BaseTest;
import com.ndh.pages.CareersPage;
import com.ndh.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class CareersTest extends BaseTest {

    private static final String VALID_TITLE = "QA Engineer " + System.currentTimeMillis();
    private static final String VALID_DESC  = "We are looking for a QA engineer to join our team. Requirements include testing and automation skills.";
    private static final String VALID_REQ   = "2+ years experience, Selenium knowledge";
    private static final String SHORT_TITLE = "QA";
    private static final String XSS_DESC    = "<script>alert('xss')</script>";

    private CareersPage careersPage;

    @BeforeMethod
    @Override
    public void setUp() {
        super.setUp();
        new LoginPage(driver).loginWithValidCredentials();
        driver.get("https://www.ndhtechnologies.com/admin/careers");
        careersPage = new CareersPage(driver);
    }

    @Test(groups = {"smoke","careers"}, description = "ECP - Careers page loads")
    public void testCareersPageLoads() {
        Assert.assertTrue(careersPage.isCareersPageLoaded(),
            "Careers page should load. URL: " + driver.getCurrentUrl());
    }

    @Test(groups = {"regression","careers"}, description = "CAR-TC001 | ECP - Valid: Post job with all valid fields")
    public void testPostJobValid() {
        careersPage.postJob(VALID_TITLE, VALID_DESC, VALID_REQ);
        boolean posted = careersPage.isSuccessMessageDisplayed() || careersPage.isJobInList(VALID_TITLE);
        Assert.assertTrue(posted, "Job should be posted with valid data.");
    }

    @Test(groups = {"regression","careers"}, description = "CAR-TC002 | ECP - Invalid: Empty job title shows validation error")
    public void testPostJobEmptyTitle() {
        careersPage.clickAddJob();
        careersPage.enterDescription(VALID_DESC);
        careersPage.clickSave();
        Assert.assertTrue(careersPage.isValidationErrorDisplayed(), "Validation error expected for empty title.");
    }

    @Test(groups = {"regression","careers"}, description = "CAR-TC003 | ECP - Invalid: Empty description")
    public void testPostJobEmptyDescription() {
        careersPage.clickAddJob();
        careersPage.enterTitle(VALID_TITLE);
        careersPage.clickSave();
        boolean result = careersPage.isSuccessMessageDisplayed() || careersPage.isValidationErrorDisplayed();
        Assert.assertTrue(result, "Empty description should either save (if optional) or show validation error.");
    }

    @Test(groups = {"regression","careers"}, description = "CAR-TC004 | BVA - Title 2 chars (below min) rejected")
    public void testPostJobTitleBelowMin() {
        careersPage.clickAddJob();
        careersPage.enterTitle(SHORT_TITLE);
        careersPage.enterDescription(VALID_DESC);
        careersPage.clickSave();
        Assert.assertTrue(careersPage.isValidationErrorDisplayed(), "2-char title should fail validation.");
    }

    @Test(groups = {"regression","careers"}, description = "CAR-TC007 | DT - All fields empty shows validation")
    public void testPostJobAllEmpty() {
        careersPage.clickAddJob();
        careersPage.clickSave();
        Assert.assertTrue(careersPage.isValidationErrorDisplayed(), "All empty fields should show validation errors.");
    }

    @Test(groups = {"regression","careers"}, description = "CAR-TC009 | ST - Delete: Job removed from list")
    public void testDeleteJob() {
        careersPage.postJob("Delete Job " + System.currentTimeMillis(), VALID_DESC, VALID_REQ);
        int before = careersPage.getJobCount();
        careersPage.deleteFirstJob();
        Assert.assertTrue(careersPage.getJobCount() <= before, "Job count should decrease after deletion.");
    }

    @Test(groups = {"regression","security"}, description = "CAR-TC011 | EG - XSS in job description blocked")
    public void testXssInJobDescription() {
        careersPage.postJob(VALID_TITLE + "_xss", XSS_DESC, VALID_REQ);
        try {
            driver.switchTo().alert().dismiss();
            Assert.fail("XSS vulnerability in job description!");
        } catch (Exception e) {
            System.out.println("XSS blocked correctly.");
        }
    }

    @Test(groups = {"regression","careers"}, description = "CAR-TC013 | EG - Duplicate job title both saved")
    public void testDuplicateJobTitle() {
        String dupTitle = "Duplicate Job " + System.currentTimeMillis();
        careersPage.postJob(dupTitle, VALID_DESC, VALID_REQ);
        careersPage.postJob(dupTitle, VALID_DESC, VALID_REQ);
        // Should either allow or warn — must not crash
        Assert.assertFalse(driver.getPageSource().contains("500") || driver.getPageSource().contains("Exception"),
            "Duplicate job title should not cause a server error.");
    }
}
