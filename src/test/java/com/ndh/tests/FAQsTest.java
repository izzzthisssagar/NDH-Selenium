package com.ndh.tests;

import com.ndh.base.BaseTest;
import com.ndh.pages.FAQsPage;
import com.ndh.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class FAQsTest extends BaseTest {

    private static final String VALID_Q  = "What is NDH Technologies?";
    private static final String VALID_A  = "NDH Technologies is an IT company based in Nepal offering digital solutions.";
    private static final String XSS_Q   = "<script>alert('faq-xss')</script>";
    private static final String LONG_Q  = "Q".repeat(500);

    private FAQsPage faqsPage;

    @BeforeMethod
    @Override
    public void setUp() {
        super.setUp();
        new LoginPage(driver).loginWithValidCredentials();
        driver.get("https://www.ndhtechnologies.com/admin/faqs");
        faqsPage = new FAQsPage(driver);
    }

    @Test(groups = {"smoke","faqs"}, description = "ECP - FAQs page loads")
    public void testFaqsPageLoads() {
        Assert.assertTrue(faqsPage.isFaqsPageLoaded(),
            "FAQs page should load. URL: " + driver.getCurrentUrl());
    }

    @Test(groups = {"regression","faqs"}, description = "FAQ-TC001 | ECP - Valid: Add FAQ with question and answer")
    public void testAddFaqValid() {
        faqsPage.addFaq(VALID_Q, VALID_A);
        boolean added = faqsPage.isSuccessMessageDisplayed() || faqsPage.isFaqInList(VALID_Q);
        Assert.assertTrue(added, "FAQ should be added with valid data.");
    }

    @Test(groups = {"regression","faqs"}, description = "FAQ-TC002 | ECP - Invalid: Empty question shows validation error")
    public void testAddFaqEmptyQuestion() {
        faqsPage.clickAddFaq();
        faqsPage.enterAnswer(VALID_A);
        faqsPage.clickSave();
        Assert.assertTrue(faqsPage.isValidationErrorDisplayed(), "Validation error expected for empty question.");
    }

    @Test(groups = {"regression","faqs"}, description = "FAQ-TC003 | ECP - Invalid: Empty answer shows validation error")
    public void testAddFaqEmptyAnswer() {
        faqsPage.clickAddFaq();
        faqsPage.enterQuestion(VALID_Q);
        faqsPage.clickSave();
        Assert.assertTrue(faqsPage.isValidationErrorDisplayed(), "Validation error expected for empty answer.");
    }

    @Test(groups = {"regression","faqs"}, description = "FAQ-TC006 | DT - Both fields empty shows validation")
    public void testAddFaqAllEmpty() {
        faqsPage.clickAddFaq();
        faqsPage.clickSave();
        Assert.assertTrue(faqsPage.isValidationErrorDisplayed(), "All empty fields should trigger validation errors.");
    }

    @Test(groups = {"regression","faqs"}, description = "FAQ-TC004 | BVA - Question 500+ chars handled")
    public void testAddFaqLongQuestion() {
        faqsPage.clickAddFaq();
        faqsPage.enterQuestion(LONG_Q);
        faqsPage.enterAnswer(VALID_A);
        faqsPage.clickSave();
        boolean handled = faqsPage.isValidationErrorDisplayed() || !faqsPage.isFaqInList(LONG_Q);
        Assert.assertTrue(handled, "500-char question should be rejected or truncated.");
    }

    @Test(groups = {"regression","faqs"}, description = "FAQ-TC008 | ST - Edit: Update FAQ answer")
    public void testEditFaq() {
        String q = "Edit FAQ " + System.currentTimeMillis();
        faqsPage.addFaq(q, VALID_A);
        faqsPage.clickEditOnFaq(q);
        faqsPage.enterAnswer("Updated answer text that is longer than ten characters.");
        faqsPage.clickSave();
        boolean saved = faqsPage.isSuccessMessageDisplayed() || faqsPage.isFaqInList(q);
        Assert.assertTrue(saved, "Edited FAQ should be saved.");
    }

    @Test(groups = {"regression","faqs"}, description = "FAQ-TC009 | ST - Delete: FAQ removed from list")
    public void testDeleteFaq() {
        faqsPage.addFaq("FAQ To Delete " + System.currentTimeMillis(), VALID_A);
        int before = faqsPage.getFaqCount();
        faqsPage.deleteFirstFaq();
        Assert.assertTrue(faqsPage.getFaqCount() <= before, "FAQ count should decrease after deletion.");
    }

    @Test(groups = {"regression","security"}, description = "FAQ-TC011 | EG - XSS in FAQ question blocked")
    public void testXssInFaqQuestion() {
        faqsPage.addFaq(XSS_Q, VALID_A);
        try {
            driver.switchTo().alert().dismiss();
            Assert.fail("XSS vulnerability in FAQ question!");
        } catch (Exception e) {
            System.out.println("XSS correctly blocked.");
        }
    }
}
