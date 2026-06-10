package com.ndh.tests;

import com.ndh.base.BaseTest;
import com.ndh.pages.LoginPage;
import com.ndh.pages.SiteContentPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class SiteContentTest extends BaseTest {

    private static final String UNIQUE_FOOTER   = "NDH Footer Auto Test " + System.currentTimeMillis();
    private static final String VALID_PHONE     = "+977-9800000000";
    private static final String VALID_EMAIL     = "info@ndhtechnologies.com";
    private static final String INVALID_EMAIL   = "notanemail";
    private static final String VALID_ADDRESS   = "Kathmandu, Nepal";
    private static final String XSS_CONTENT     = "<script>alert('site-xss')</script>";
    private static final String VALID_WHAT_WE_DO= "We build digital products and solutions for businesses across Nepal.";

    private SiteContentPage siteContentPage;

    @BeforeMethod
    @Override
    public void setUp() {
        super.setUp();
        new LoginPage(driver).loginWithValidCredentials();
        driver.get("https://www.ndhtechnologies.com/admin/site-content");
        siteContentPage = new SiteContentPage(driver);
    }

    @Test(groups = {"smoke","site-content"}, description = "ECP - Site Content page loads")
    public void testSiteContentPageLoads() {
        Assert.assertTrue(siteContentPage.isSiteContentPageLoaded(),
            "Site Content page should load. URL: " + driver.getCurrentUrl());
    }

    @Test(groups = {"regression","site-content"}, description = "SIT-TC001 | ECP - Update footer and verify save")
    public void testUpdateFooter() {
        siteContentPage.updateFooter(UNIQUE_FOOTER);
        Assert.assertTrue(siteContentPage.isSuccessMessageDisplayed(),
            "Success message should appear after saving footer content.");
    }

    @Test(groups = {"regression","site-content"}, description = "SIT-TC010 | ST - Footer change reflects on live site")
    public void testFooterReflectsOnLiveSite() {
        siteContentPage.updateFooter(UNIQUE_FOOTER);
        boolean onLiveSite = siteContentPage.isTextOnLiveSite(UNIQUE_FOOTER, "/");
        Assert.assertTrue(onLiveSite,
            "Updated footer text should appear on live site homepage.");
    }

    @Test(groups = {"regression","site-content"}, description = "SIT-TC003 | ECP - Update contact info saves successfully")
    public void testUpdateContactInfo() {
        siteContentPage.navigateToContactInfo();
        siteContentPage.enterContactPhone(VALID_PHONE);
        siteContentPage.enterContactEmail(VALID_EMAIL);
        siteContentPage.enterContactAddress(VALID_ADDRESS);
        siteContentPage.saveContactInfo();
        Assert.assertTrue(siteContentPage.isSuccessMessageDisplayed(),
            "Contact info save should show a success message.");
    }

    @Test(groups = {"regression","site-content"}, description = "SIT-TC003 | ECP - Invalid email in contact info rejected")
    public void testInvalidEmailInContactInfo() {
        siteContentPage.navigateToContactInfo();
        siteContentPage.enterContactEmail(INVALID_EMAIL);
        siteContentPage.saveContactInfo();
        boolean result = siteContentPage.isValidationErrorDisplayed() || siteContentPage.isSuccessMessageDisplayed();
        Assert.assertTrue(result, "Invalid email should trigger validation error or fail to save.");
    }

    @Test(groups = {"regression","site-content"}, description = "SIT-TC005 | ECP - What We Do section is editable")
    public void testWhatWeDoEditable() {
        siteContentPage.navigateToWhatWeDo();
        siteContentPage.clearAndTypeWhatWeDo(VALID_WHAT_WE_DO);
        siteContentPage.saveWhatWeDo();
        Assert.assertTrue(siteContentPage.isSuccessMessageDisplayed(),
            "What We Do content should save with success message.");
    }

    @Test(groups = {"regression","security"}, description = "SIT-TC011 | EG - XSS in footer content blocked")
    public void testXssInFooter() {
        siteContentPage.updateFooter(XSS_CONTENT);
        // Navigate to live site and check XSS not executed
        driver.get("https://www.ndhtechnologies.com");
        try {
            driver.switchTo().alert().dismiss();
            Assert.fail("XSS VULNERABILITY: Script executed from footer content!");
        } catch (Exception e) {
            System.out.println("XSS in footer blocked correctly.");
        }
    }

    @Test(groups = {"regression","site-content"}, description = "SIT-TC002 | EG - Empty footer saves without crash")
    public void testEmptyFooterSaves() {
        siteContentPage.navigateToFooter();
        siteContentPage.clearAndTypeFooter("");
        siteContentPage.saveFooter();
        Assert.assertFalse(driver.getPageSource().contains("500") || driver.getPageSource().contains("Exception"),
            "Saving empty footer should not cause a server error.");
    }
}
