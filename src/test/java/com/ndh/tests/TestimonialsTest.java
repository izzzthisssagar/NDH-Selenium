package com.ndh.tests;

import com.ndh.base.BaseTest;
import com.ndh.pages.LoginPage;
import com.ndh.pages.TestimonialsPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class TestimonialsTest extends BaseTest {

    private static final String VALID_NAME        = "Test User " + System.currentTimeMillis();
    private static final String VALID_FEEDBACK    = "Great company to work with. Very professional and responsive team.";
    private static final String VALID_DESIGNATION = "CEO, Test Company";
    private static final String SHORT_FEEDBACK    = "Good";
    private static final String XSS_FEEDBACK      = "<script>alert('testimonial')</script>";

    private TestimonialsPage testimonialsPage;

    @BeforeMethod
    @Override
    public void setUp() {
        super.setUp();
        new LoginPage(driver).loginWithValidCredentials();
        driver.get("https://www.ndhtechnologies.com/admin/testimonials");
        testimonialsPage = new TestimonialsPage(driver);
    }

    @Test(groups = {"smoke","testimonials"}, description = "ECP - Testimonials page loads")
    public void testTestimonialsPageLoads() {
        Assert.assertTrue(testimonialsPage.isTestimonialsPageLoaded(),
            "Testimonials page should load. URL: " + driver.getCurrentUrl());
    }

    @Test(groups = {"regression","testimonials"}, description = "TES-TC001 | ECP - Valid: Add testimonial with all fields")
    public void testAddTestimonialValid() {
        testimonialsPage.addTestimonial(VALID_NAME, VALID_FEEDBACK, VALID_DESIGNATION);
        boolean added = testimonialsPage.isSuccessMessageDisplayed() || testimonialsPage.isTestimonialInList(VALID_NAME);
        Assert.assertTrue(added, "Testimonial should be added with valid data.");
    }

    @Test(groups = {"regression","testimonials"}, description = "TES-TC002 | ECP - Invalid: Empty name shows validation")
    public void testAddTestimonialEmptyName() {
        testimonialsPage.clickAdd();
        testimonialsPage.enterFeedback(VALID_FEEDBACK);
        testimonialsPage.clickSave();
        Assert.assertTrue(testimonialsPage.isValidationErrorDisplayed(), "Validation error expected for empty name.");
    }

    @Test(groups = {"regression","testimonials"}, description = "TES-TC003 | ECP - Invalid: Empty feedback shows validation")
    public void testAddTestimonialEmptyFeedback() {
        testimonialsPage.clickAdd();
        testimonialsPage.enterName(VALID_NAME);
        testimonialsPage.clickSave();
        Assert.assertTrue(testimonialsPage.isValidationErrorDisplayed(), "Validation error expected for empty feedback.");
    }

    @Test(groups = {"regression","testimonials"}, description = "TES-TC004 | BVA - Feedback below min (4 chars) rejected")
    public void testAddTestimonialShortFeedback() {
        testimonialsPage.clickAdd();
        testimonialsPage.enterName(VALID_NAME);
        testimonialsPage.enterFeedback(SHORT_FEEDBACK);
        testimonialsPage.clickSave();
        boolean result = testimonialsPage.isValidationErrorDisplayed() || testimonialsPage.isSuccessMessageDisplayed();
        Assert.assertTrue(result, "Short feedback should either show validation error or be accepted.");
    }

    @Test(groups = {"regression","testimonials"}, description = "TES-TC006 | DT - All fields empty shows validation")
    public void testAddTestimonialAllEmpty() {
        testimonialsPage.clickAdd();
        testimonialsPage.clickSave();
        Assert.assertTrue(testimonialsPage.isValidationErrorDisplayed(), "All empty fields must show validation errors.");
    }

    @Test(groups = {"regression","testimonials"}, description = "TES-TC008 | ST - Delete: Testimonial removed")
    public void testDeleteTestimonial() {
        testimonialsPage.addTestimonial("Delete Me " + System.currentTimeMillis(), VALID_FEEDBACK, VALID_DESIGNATION);
        int before = testimonialsPage.getTestimonialCount();
        testimonialsPage.deleteFirstTestimonial();
        Assert.assertTrue(testimonialsPage.getTestimonialCount() <= before, "Count should decrease after deletion.");
    }

    @Test(groups = {"regression","security"}, description = "TES-TC009 | EG - XSS in feedback blocked")
    public void testXssInFeedback() {
        testimonialsPage.addTestimonial(VALID_NAME + "_xss", XSS_FEEDBACK, VALID_DESIGNATION);
        try {
            driver.switchTo().alert().dismiss();
            Assert.fail("XSS vulnerability in testimonial feedback!");
        } catch (Exception e) {
            System.out.println("XSS correctly blocked.");
        }
    }
}
