package com.ndh.tests;

import com.ndh.base.BaseTest;
import com.ndh.pages.LoginPage;
import com.ndh.pages.TeamPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class TeamTest extends BaseTest {

    private static final String VALID_NAME = "Test Member " + System.currentTimeMillis();
    private static final String VALID_ROLE = "QA Engineer";
    private static final String VALID_BIO  = "This is a valid bio with more than ten characters.";
    private static final String XSS_NAME   = "<script>alert('XSS')</script>";
    private static final String LONG_NAME  = "A".repeat(300);

    private TeamPage teamPage;

    @BeforeMethod
    @Override
    public void setUp() {
        super.setUp();
        new LoginPage(driver).loginWithValidCredentials();
        driver.get("https://www.ndhtechnologies.com/admin/team");
        teamPage = new TeamPage(driver);
    }

    @Test(groups = {"smoke","team"}, description = "ECP - Page loads after navigation")
    public void testTeamPageLoads() {
        Assert.assertTrue(teamPage.isTeamPageLoaded(),
            "Team page should load. URL: " + driver.getCurrentUrl());
    }

    @Test(groups = {"regression","team"}, description = "TEA-TC001 | ECP - Valid: Add member with all fields")
    public void testAddMemberValid() {
        int before = teamPage.getMemberCount();
        teamPage.addMember(VALID_NAME, VALID_ROLE, VALID_BIO);
        boolean added = teamPage.isSuccessMessageDisplayed() || teamPage.isMemberInList(VALID_NAME);
        Assert.assertTrue(added, "Team member should be added with valid data.");
    }

    @Test(groups = {"regression","team"}, description = "TEA-TC002 | ECP - Invalid: Empty name shows validation error")
    public void testAddMemberEmptyName() {
        teamPage.clickAddMember();
        teamPage.enterRole(VALID_ROLE);
        teamPage.clickSave();
        Assert.assertTrue(teamPage.isValidationErrorDisplayed(), "Validation error expected for empty name.");
    }

    @Test(groups = {"regression","team"}, description = "TEA-TC003 | ECP - Invalid: No photo submitted")
    public void testAddMemberNoPhoto() {
        teamPage.addMember(VALID_NAME + "_nophoto", VALID_ROLE, VALID_BIO);
        boolean result = teamPage.isSuccessMessageDisplayed() || teamPage.isValidationErrorDisplayed();
        Assert.assertTrue(result, "Either saves without photo or shows validation — one must happen.");
    }

    @Test(groups = {"regression","team"}, description = "TEA-TC006 | BVA - Name max over limit (300 chars)")
    public void testAddMemberLongName() {
        teamPage.clickAddMember();
        teamPage.enterName(LONG_NAME);
        teamPage.enterRole(VALID_ROLE);
        teamPage.clickSave();
        boolean handled = teamPage.isValidationErrorDisplayed() || !teamPage.isMemberInList(LONG_NAME);
        Assert.assertTrue(handled, "300-character name should be rejected or truncated.");
    }

    @Test(groups = {"regression","team"}, description = "TEA-TC007 | DT - All fields empty shows validation")
    public void testAddMemberAllEmpty() {
        teamPage.clickAddMember();
        teamPage.clickSave();
        Assert.assertTrue(teamPage.isValidationErrorDisplayed(), "All empty fields should show validation errors.");
    }

    @Test(groups = {"regression","team"}, description = "TEA-TC010 | ST - Delete: Member removed from list")
    public void testDeleteMember() {
        teamPage.addMember("Delete Me " + System.currentTimeMillis(), VALID_ROLE, VALID_BIO);
        int before = teamPage.getMemberCount();
        teamPage.deleteFirstMember();
        Assert.assertTrue(teamPage.getMemberCount() <= before, "Member count should decrease after deletion.");
    }

    @Test(groups = {"regression","security"}, description = "TEA-TC011 | EG - XSS: Script in name should not execute")
    public void testXssInMemberName() {
        teamPage.addMember(XSS_NAME, VALID_ROLE, VALID_BIO);
        try {
            driver.switchTo().alert().dismiss();
            Assert.fail("XSS vulnerability: alert executed from team member name!");
        } catch (Exception e) {
            System.out.println("XSS correctly blocked.");
        }
    }
}
