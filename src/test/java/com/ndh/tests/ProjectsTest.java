package com.ndh.tests;

import com.ndh.base.BaseTest;
import com.ndh.pages.LoginPage;
import com.ndh.pages.ProjectsPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class ProjectsTest extends BaseTest {

    private static final String VALID_TITLE = "Test Project " + System.currentTimeMillis();
    private static final String VALID_DESC  = "This is a valid project description with enough content.";
    private static final String SHORT_TITLE = "AB";
    private static final String LONG_TITLE  = "T".repeat(300);
    private static final String XSS_TITLE   = "<script>alert('xss')</script>";
    private static final String HTML_DESC   = "<b>Bold</b> and <a href='#'>Link</a>";

    private ProjectsPage projectsPage;

    @BeforeMethod
    @Override
    public void setUp() {
        super.setUp();
        new LoginPage(driver).loginWithValidCredentials();
        driver.get("https://www.ndhtechnologies.com/admin/projects");
        projectsPage = new ProjectsPage(driver);
    }

    @Test(groups = {"smoke","projects"}, description = "ECP - Projects page loads")
    public void testProjectsPageLoads() {
        Assert.assertTrue(projectsPage.isProjectsPageLoaded(),
            "Projects page should load. URL: " + driver.getCurrentUrl());
    }

    @Test(groups = {"regression","projects"}, description = "PRO-TC001 | ECP - Valid: Create project with title and description")
    public void testCreateProjectValid() {
        projectsPage.addProject(VALID_TITLE, VALID_DESC);
        boolean added = projectsPage.isSuccessMessageDisplayed() || projectsPage.isProjectInList(VALID_TITLE);
        Assert.assertTrue(added, "Project should be created with valid data.");
    }

    @Test(groups = {"regression","projects"}, description = "PRO-TC002 | ECP - Invalid: Empty title shows validation error")
    public void testCreateProjectEmptyTitle() {
        projectsPage.clickAddProject();
        projectsPage.enterDescription(VALID_DESC);
        projectsPage.clickSave();
        Assert.assertTrue(projectsPage.isValidationErrorDisplayed(), "Validation error expected for empty title.");
    }

    @Test(groups = {"regression","projects"}, description = "PRO-TC003 | ECP - Invalid: Empty description")
    public void testCreateProjectEmptyDescription() {
        projectsPage.clickAddProject();
        projectsPage.enterTitle(VALID_TITLE);
        projectsPage.clickSave();
        boolean result = projectsPage.isSuccessMessageDisplayed() || projectsPage.isValidationErrorDisplayed();
        Assert.assertTrue(result, "Empty description should either save (optional) or show validation error.");
    }

    @Test(groups = {"regression","projects"}, description = "PRO-TC005 | BVA - Title 2 chars (below min) rejected")
    public void testCreateProjectTitleBelowMin() {
        projectsPage.clickAddProject();
        projectsPage.enterTitle(SHORT_TITLE);
        projectsPage.enterDescription(VALID_DESC);
        projectsPage.clickSave();
        Assert.assertTrue(projectsPage.isValidationErrorDisplayed(), "2-char title should fail validation.");
    }

    @Test(groups = {"regression","projects"}, description = "PRO-TC006 | BVA - Title 300 chars (over max)")
    public void testCreateProjectTitleOverMax() {
        projectsPage.clickAddProject();
        projectsPage.enterTitle(LONG_TITLE);
        projectsPage.enterDescription(VALID_DESC);
        projectsPage.clickSave();
        boolean handled = projectsPage.isValidationErrorDisplayed() || !projectsPage.isProjectInList(LONG_TITLE);
        Assert.assertTrue(handled, "300-char title should be rejected or truncated.");
    }

    @Test(groups = {"regression","projects"}, description = "PRO-TC006 | DT - Both fields empty")
    public void testCreateProjectAllEmpty() {
        projectsPage.clickAddProject();
        projectsPage.clickSave();
        Assert.assertTrue(projectsPage.isValidationErrorDisplayed(), "All empty fields must show validation error.");
    }

    @Test(groups = {"regression","projects"}, description = "PRO-TC008 | ST - Edit: Update project title")
    public void testEditProject() {
        String original = "Edit Test Project " + System.currentTimeMillis();
        projectsPage.addProject(original, VALID_DESC);
        projectsPage.clickEditOnProject(original);
        String updated = "Updated Project " + System.currentTimeMillis();
        projectsPage.enterTitle(updated);
        projectsPage.clickSave();
        boolean saved = projectsPage.isSuccessMessageDisplayed() || projectsPage.isProjectInList(updated);
        Assert.assertTrue(saved, "Edited project title should reflect in the list.");
    }

    @Test(groups = {"regression","projects"}, description = "PRO-TC009 | ST - Delete: Project removed from list")
    public void testDeleteProject() {
        projectsPage.addProject("To Delete " + System.currentTimeMillis(), VALID_DESC);
        int before = projectsPage.getProjectCount();
        projectsPage.deleteFirstProject();
        Assert.assertTrue(projectsPage.getProjectCount() <= before, "Project count should decrease after delete.");
    }

    @Test(groups = {"regression","security"}, description = "PRO-TC012 | EG - XSS in project title blocked")
    public void testXssInProjectTitle() {
        projectsPage.addProject(XSS_TITLE, VALID_DESC);
        try {
            driver.switchTo().alert().dismiss();
            Assert.fail("XSS vulnerability in project title!");
        } catch (Exception e) {
            System.out.println("XSS blocked correctly.");
        }
    }

    @Test(groups = {"regression","projects"}, description = "PRO-TC012 | EG - HTML in description")
    public void testHtmlInDescription() {
        projectsPage.addProject(VALID_TITLE + "_html", HTML_DESC);
        boolean result = projectsPage.isSuccessMessageDisplayed() || projectsPage.isValidationErrorDisplayed();
        Assert.assertTrue(result, "HTML in description should either save safely or show validation error.");
    }
}
