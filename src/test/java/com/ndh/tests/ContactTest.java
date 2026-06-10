package com.ndh.tests;

import com.ndh.base.BaseTest;
import com.ndh.pages.ContactPage;
import com.ndh.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class ContactTest extends BaseTest {

    private static final String VALID_NAME    = "Sajan Thapa";
    private static final String VALID_EMAIL   = "test.automation@ndh.com";
    private static final String INVALID_EMAIL = "notanemail";
    private static final String VALID_PHONE   = "9800000000";
    private static final String INVALID_PHONE = "abc";
    private static final String VALID_MESSAGE = "This is a test message from Selenium automation for NDH QA testing.";
    private static final String XSS_NAME      = "<script>alert('contact-xss')</script>";
    private static final String SQL_EMAIL     = "' OR 1=1--";

    private ContactPage contactPage;

    // ── Admin-side tests (view submissions) ──

    @BeforeMethod
    @Override
    public void setUp() {
        super.setUp();
        new LoginPage(driver).loginWithValidCredentials();
        driver.get("https://www.ndhtechnologies.com/admin/contacts");
        contactPage = new ContactPage(driver);
    }

    @Test(groups = {"smoke","contact"}, description = "ECP - Admin contact page loads")
    public void testAdminContactPageLoads() {
        Assert.assertTrue(contactPage.isContactAdminPageLoaded(),
            "Admin contact page should load. URL: " + driver.getCurrentUrl());
    }

    @Test(groups = {"regression","contact"}, description = "CON-TC010 | ECP - Shows submissions list or empty state")
    public void testContactListOrEmptyState() {
        boolean hasData  = contactPage.hasSubmissions();
        boolean emptyMsg = contactPage.isNoDataMessageShown();
        Assert.assertTrue(hasData || emptyMsg,
            "Admin contact page should show submissions or an empty state message — not a blank page.");
    }

    // ── Live site contact form tests ──

    @Test(groups = {"regression","contact"}, description = "CON-TC001 | ECP - Valid: Submit contact form on live site")
    public void testSubmitContactFormValid() {
        contactPage.submitContactForm(VALID_NAME, VALID_EMAIL, VALID_PHONE, VALID_MESSAGE);
        Assert.assertTrue(contactPage.isSuccessMessageDisplayed(),
            "Success message should appear after valid contact form submission.");
    }

    @Test(groups = {"regression","contact"}, description = "CON-TC002 | ECP - Invalid: Empty name shows validation")
    public void testContactFormEmptyName() {
        contactPage.openLiveSiteContactPage();
        contactPage.enterEmail(VALID_EMAIL);
        contactPage.enterPhone(VALID_PHONE);
        contactPage.enterMessage(VALID_MESSAGE);
        contactPage.clickSubmit();
        Assert.assertTrue(contactPage.isValidationErrorDisplayed(),
            "Validation error expected when name is empty.");
    }

    @Test(groups = {"regression","contact"}, description = "CON-TC003 | ECP - Invalid: Bad email format rejected")
    public void testContactFormInvalidEmail() {
        contactPage.openLiveSiteContactPage();
        contactPage.enterName(VALID_NAME);
        contactPage.enterEmail(INVALID_EMAIL);
        contactPage.enterPhone(VALID_PHONE);
        contactPage.enterMessage(VALID_MESSAGE);
        contactPage.clickSubmit();
        Assert.assertTrue(contactPage.isValidationErrorDisplayed(),
            "Invalid email format should be rejected with validation error.");
    }

    @Test(groups = {"regression","contact"}, description = "CON-TC009 | DT - All fields empty shows validation")
    public void testContactFormAllEmpty() {
        contactPage.openLiveSiteContactPage();
        contactPage.clickSubmit();
        Assert.assertTrue(contactPage.isValidationErrorDisplayed(),
            "All empty fields should show validation errors.");
    }

    @Test(groups = {"regression","security"}, description = "CON-TC011 | EG - XSS in name field blocked")
    public void testXssInContactName() {
        contactPage.submitContactForm(XSS_NAME, VALID_EMAIL, VALID_PHONE, VALID_MESSAGE);
        try {
            driver.switchTo().alert().dismiss();
            Assert.fail("XSS vulnerability in contact form name field!");
        } catch (Exception e) {
            System.out.println("XSS correctly blocked in contact form.");
        }
    }

    @Test(groups = {"regression","security"}, description = "CON-TC012 | EG - SQL injection in email rejected")
    public void testSqlInjectionInEmail() {
        contactPage.openLiveSiteContactPage();
        contactPage.enterName(VALID_NAME);
        contactPage.enterEmail(SQL_EMAIL);
        contactPage.enterPhone(VALID_PHONE);
        contactPage.enterMessage(VALID_MESSAGE);
        contactPage.clickSubmit();
        Assert.assertFalse(driver.getPageSource().contains("SQL") || driver.getPageSource().contains("syntax error"),
            "SQL injection should not expose database errors.");
        Assert.assertTrue(contactPage.isValidationErrorDisplayed(),
            "SQL injection in email field should trigger validation error.");
    }
}
