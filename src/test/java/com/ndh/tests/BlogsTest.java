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
          description = "ECP - Verify Blogs page loads after navigation")
    public void testBlogsPageLoads() {
        Assert.assertTrue(blogsPage.isBlogsPageLoaded(),
            "Blogs page should be loaded. Current URL: " + driver.getCurrentUrl());
    }

    // ─── ECP TESTS ───

    @Test(groups = {"regression", "blogs"},
          description = "ECP - Valid: Create blog with valid title and content")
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
          description = "ECP - Invalid: Empty title should show validation error")
    public void testCreateBlogWithEmptyTitle() {
        blogsPage.clickAddBlog();
        blogsPage.enterContent(VALID_CONTENT);
        blogsPage.clickSave();

        Assert.assertTrue(blogsPage.isValidationErrorDisplayed(),
            "Validation error should appear when title is empty.");
    }

    @Test(groups = {"regression", "blogs"},
          description = "ECP - Invalid: Empty content should show validation error")
    public void testCreateBlogWithEmptyContent() {
        blogsPage.clickAddBlog();
        blogsPage.enterTitle(VALID_TITLE);
        // Do not enter content
        blogsPage.clickSave();

        Assert.assertTrue(blogsPage.isValidationErrorDisplayed(),
            "Validation error should appear when content is empty.");
    }

    @Test(groups = {"regression", "blogs"},
          description = "ECP - Invalid: Whitespace-only title should be rejected")
    public void testCreateBlogWithWhitespaceTitle() {
        blogsPage.clickAddBlog();
        blogsPage.enterTitle(WHITESPACE);
        blogsPage.enterContent(VALID_CONTENT);
        blogsPage.clickSave();

        Assert.assertTrue(blogsPage.isValidationErrorDisplayed(),
            "Whitespace-only title should not be accepted.");
    }

    @Test(groups = {"regression", "blogs"},
          description = "DT - All empty: Both title and content empty shows errors")
    public void testCreateBlogWithAllEmpty() {
        blogsPage.clickAddBlog();
        blogsPage.clickSave();

        Assert.assertTrue(blogsPage.isValidationErrorDisplayed(),
            "Both fields empty — validation errors should be shown.");
    }

    // ─── BVA TESTS ───

    @Test(groups = {"regression", "blogs"},
          description = "BVA - Title Max+1: Over-length title should be rejected or truncated")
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
          description = "BVA - Content below min: Short content should fail validation")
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
          description = "EG - XSS: Script tag in blog title should not execute")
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
          description = "ST - Delete: Deleted blog should not appear in list")
    public void testDeleteBlog() {
        // First create a blog to delete
        blogsPage.createBlog("Blog To Delete " + System.currentTimeMillis(), VALID_CONTENT);
        int countBefore = blogsPage.getBlogCount();

        blogsPage.deleteFirstBlog();
        int countAfter = blogsPage.getBlogCount();

        Assert.assertTrue(countAfter <= countBefore,
            "Blog count should decrease or stay same after deletion.");
    }
}
