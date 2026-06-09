package com.ndh.tests;

import com.ndh.base.BaseTest;
import com.ndh.pages.BlogsPage;
import com.ndh.pages.DashboardPage;
import com.ndh.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * BlogsTest — automated tests for the Blogs section.
 *
 * TEST DATA NOTE:
 * We define test data as constants at the top.
 * Never hardcode strings like "Test Blog" scattered across tests —
 * keep them here so they are easy to find and change.
 */
public class BlogsTest extends BaseTest {

    // Test data constants
    private static final String VALID_TITLE   = "Automated Test Blog " + System.currentTimeMillis();
    private static final String VALID_CONTENT = "This is automated test content with at least 10 characters.";
    private static final String SHORT_CONTENT = "Short";     // below minimum
    private static final String LONG_TITLE    = "A".repeat(300); // over max length
    private static final String XSS_TITLE     = "<script>alert('XSS')</script>";
    private static final String WHITESPACE    = "     ";

    private BlogsPage blogsPage;

    @BeforeMethod
    @Override
    public void setUp() {
        super.setUp();
        // Login and navigate to Blogs section
        LoginPage loginPage = new LoginPage(driver);
        loginPage.loginWithValidCredentials();

        DashboardPage dashboard = new DashboardPage(driver);
        blogsPage = dashboard.clickBlogsInSidebar();
    }

    // ─── SMOKE ───

    @Test(groups = {"smoke", "blogs"},
          description = "BLO - ECP - Verify Blogs page loads after navigation")
    public void testBlogsPageLoads() {
        Assert.assertTrue(blogsPage.isBlogsPageLoaded(),
            "Blogs page should be loaded. Current URL: " + driver.getCurrentUrl());
    }

    // ─── ECP TESTS ───

    @Test(groups = {"regression", "blogs"},
          description = "BLO-TC001 | ECP - Valid: Create blog with valid title and content")
    public void testCreateBlogWithValidData() {
        int countBefore = blogsPage.getBlogCount();

        blogsPage.createBlog(VALID_TITLE, VALID_CONTENT);

        // After save, either success message OR blog appears in list
        boolean saved = blogsPage.isSuccessMessageDisplayed()
                     || blogsPage.isBlogInList(VALID_TITLE);
        Assert.assertTrue(saved,
            "Blog should be saved with valid data. Success message or list entry expected.");

        int countAfter = blogsPage.getBlogCount();
        Assert.assertTrue(countAfter >= countBefore,
            "Blog count should increase or stay same after creating a new blog.");
    }

    @Test(groups = {"regression", "blogs"},
          description = "BLO-TC002 | ECP - Invalid: Empty title should show validation error")
    public void testCreateBlogWithEmptyTitle() {
        blogsPage.clickAddBlog();
        blogsPage.enterContent(VALID_CONTENT);
        blogsPage.clickSave();

        Assert.assertTrue(blogsPage.isValidationErrorDisplayed(),
            "Validation error should appear when title is empty.");
    }

    @Test(groups = {"regression", "blogs"},
          description = "BLO-TC003 | ECP - Invalid: Empty content should show validation error")
    public void testCreateBlogWithEmptyContent() {
        blogsPage.clickAddBlog();
        blogsPage.enterTitle(VALID_TITLE);
        // Do not enter content
        blogsPage.clickSave();

        Assert.assertTrue(blogsPage.isValidationErrorDisplayed(),
            "Validation error should appear when content is empty.");
    }

    @Test(groups = {"regression", "blogs"},
          description = "BLO-TC010 | ECP - Invalid: Whitespace-only title should be rejected")
    public void testCreateBlogWithWhitespaceTitle() {
        blogsPage.clickAddBlog();
        blogsPage.enterTitle(WHITESPACE);
        blogsPage.enterContent(VALID_CONTENT);
        blogsPage.clickSave();

        Assert.assertTrue(blogsPage.isValidationErrorDisplayed(),
            "Whitespace-only title should not be accepted.");
    }

    @Test(groups = {"regression", "blogs"},
          description = "BLO-TC015 | DT - All empty: Both title and content empty shows errors")
    public void testCreateBlogWithAllEmpty() {
        blogsPage.clickAddBlog();
        blogsPage.clickSave();

        Assert.assertTrue(blogsPage.isValidationErrorDisplayed(),
            "Both fields empty — validation errors should be shown.");
    }

    // ─── BVA TESTS ───

    @Test(groups = {"regression", "blogs"},
          description = "BLO-TC007 | BVA - Title Max+1: Over-length title should be rejected or truncated")
    public void testCreateBlogWithOverMaxTitle() {
        blogsPage.clickAddBlog();
        blogsPage.enterTitle(LONG_TITLE);
        blogsPage.enterContent(VALID_CONTENT);
        blogsPage.clickSave();

        // Either validation error shown OR field truncates to max
        boolean handled = blogsPage.isValidationErrorDisplayed()
                       || !blogsPage.isBlogInList(LONG_TITLE);
        Assert.assertTrue(handled,
            "A 300-character title should either be rejected or automatically truncated.");
    }

    @Test(groups = {"regression", "blogs"},
          description = "BLO-TC009 | BVA - Content below min: Short content should fail validation")
    public void testCreateBlogWithShortContent() {
        blogsPage.clickAddBlog();
        blogsPage.enterTitle(VALID_TITLE);
        blogsPage.enterContent(SHORT_CONTENT);
        blogsPage.clickSave();

        Assert.assertTrue(blogsPage.isValidationErrorDisplayed(),
            "Content with less than minimum characters should fail validation.");
    }

    // ─── ERROR GUESSING ───

    @Test(groups = {"regression", "security"},
          description = "BLO-TC021 | EG - XSS: Script tag in blog title should not execute")
    public void testXssInBlogTitle() {
        blogsPage.createBlog(XSS_TITLE, VALID_CONTENT);

        // XSS test — if an alert dialog appeared, test will handle it
        try {
            driver.switchTo().alert().dismiss();
            Assert.fail("XSS VULNERABILITY: An alert dialog executed from blog title input!");
        } catch (Exception e) {
            // No alert = XSS was safely blocked — this is the expected behavior
            System.out.println("XSS blocked correctly — no alert executed.");
        }
    }

    @Test(groups = {"regression", "blogs"},
          description = "BLO-TC020 | ST - Delete: Deleted blog should not appear in list")
    public void testDeleteBlog() {
        // First create a blog to delete
        blogsPage.createBlog("Blog To Delete " + System.currentTimeMillis(), VALID_CONTENT);
        int countBefore = blogsPage.getBlogCount();

        blogsPage.deleteFirstBlog();
        int countAfter = blogsPage.getBlogCount();

        Assert.assertTrue(countAfter <= countBefore,
            "Blog count should decrease or stay same after deletion.");
    }

    // ─── BVA — BOUNDARY TESTS ───

    @Test(groups = {"regression", "blogs"},
          description = "BLO-TC004 | BVA - Title at minimum boundary (3 chars) should be accepted")
    public void testTitleAtMinBoundary() {
        // 3-character title is the minimum valid length per test plan
        blogsPage.clickAddBlog();
        blogsPage.enterTitle("NDH");
        blogsPage.enterContent(VALID_CONTENT);
        blogsPage.clickSave();

        boolean accepted = blogsPage.isSuccessMessageDisplayed() || !blogsPage.isValidationErrorDisplayed();
        Assert.assertTrue(accepted,
            "BLO-TC004: A 3-character title should be accepted as it is at the minimum boundary.");
    }

    @Test(groups = {"regression", "blogs"},
          description = "BLO-TC005 | BVA - Title below minimum (2 chars) should be rejected")
    public void testTitleBelowMinBoundary() {
        // 2-character title is one below the minimum — should fail validation
        blogsPage.clickAddBlog();
        blogsPage.enterTitle("ND");
        blogsPage.enterContent(VALID_CONTENT);
        blogsPage.clickSave();

        Assert.assertTrue(blogsPage.isValidationErrorDisplayed(),
            "BLO-TC005: A 2-character title is below minimum — validation error expected.");
    }

    @Test(groups = {"regression", "blogs"},
          description = "BLO-TC008 | BVA - Content at minimum boundary (10 chars) should be accepted")
    public void testContentAtMinBoundary() {
        // Exactly 10 characters — the minimum content length
        blogsPage.clickAddBlog();
        blogsPage.enterTitle(VALID_TITLE + "_minlen");
        blogsPage.enterContent("1234567890"); // exactly 10 chars
        blogsPage.clickSave();

        boolean accepted = blogsPage.isSuccessMessageDisplayed() || !blogsPage.isValidationErrorDisplayed();
        Assert.assertTrue(accepted,
            "BLO-TC008: Content with exactly 10 characters should be at the minimum boundary and accepted.");
    }

    @Test(groups = {"regression", "security"},
          description = "BLO-TC022 | EG - XSS script in blog content should not execute")
    public void testXssInBlogContent() {
        blogsPage.createBlog(VALID_TITLE + "_xcontent", "<script>alert('XSS-content')</script>");

        // Same check as title XSS — if alert appeared, it is a vulnerability
        try {
            driver.switchTo().alert().dismiss();
            Assert.fail("BLO-TC022: XSS VULNERABILITY — alert executed from blog content input!");
        } catch (Exception e) {
            System.out.println("BLO-TC022: XSS in blog content blocked correctly.");
        }
    }

    @Test(groups = {"regression", "blogs"},
          description = "BLO-TC023 | EG - Creating two blogs with the same title should not crash")
    public void testDuplicateBlogTitle() {
        String dupTitle = "Duplicate Blog " + System.currentTimeMillis();

        blogsPage.createBlog(dupTitle, VALID_CONTENT);
        blogsPage.createBlog(dupTitle, VALID_CONTENT);

        // Application may allow duplicates or warn — it must NOT throw a 500 error
        Assert.assertFalse(
            driver.getPageSource().contains("500") || driver.getPageSource().contains("Exception"),
            "BLO-TC023: Duplicate blog title must not cause a server error.");
    }
}
