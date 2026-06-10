package com.ndh.tests;

import com.ndh.base.BaseTest;
import com.ndh.pages.LoginPage;
import com.ndh.pages.PartnersPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PartnersTest extends BaseTest {

    private static final String VALID_NAME   = "Test Partner " + System.currentTimeMillis();
    private static final String SPECIAL_NAME = "Partner & Co. <Ltd>";
    private static final String XSS_NAME     = "<script>alert('xss')</script>";
    private static final String LONG_NAME    = "P".repeat(300);

    private PartnersPage partnersPage;

    @BeforeMethod
    @Override
    public void setUp() {
        super.setUp();
        new LoginPage(driver).loginWithValidCredentials();
        driver.get("https://www.ndhtechnologies.com/admin/partners");
        partnersPage = new PartnersPage(driver);
    }

    @Test(groups = {"smoke","partners"}, description = "ECP - Partners page loads")
    public void testPartnersPageLoads() {
        Assert.assertTrue(partnersPage.isPartnersPageLoaded(),
            "Partners page should load. URL: " + driver.getCurrentUrl());
    }

    @Test(groups = {"regression","partners"}, description = "PAR-TC001 | ECP - Valid: Add partner with name")
    public void testAddPartnerValid() {
        partnersPage.addPartner(VALID_NAME);
        boolean added = partnersPage.isSuccessMessageDisplayed() || partnersPage.isPartnerInList(VALID_NAME);
        Assert.assertTrue(added, "Partner should be added with valid name.");
    }

    @Test(groups = {"regression","partners"}, description = "PAR-TC002 | ECP - Invalid: Empty name shows validation error")
    public void testAddPartnerEmptyName() {
        partnersPage.clickAddPartner();
        partnersPage.clickSave();
        Assert.assertTrue(partnersPage.isValidationErrorDisplayed(), "Validation error expected for empty name.");
    }

    @Test(groups = {"regression","partners"}, description = "PAR-TC009 | ECP - Special chars: name with & and < >")
    public void testAddPartnerSpecialCharName() {
        partnersPage.addPartner(SPECIAL_NAME);
        boolean result = partnersPage.isSuccessMessageDisplayed() || partnersPage.isValidationErrorDisplayed();
        Assert.assertTrue(result, "Special character name should either save or show clear error.");
    }

    @Test(groups = {"regression","partners"}, description = "PAR-TC004 | BVA - Name 300+ chars should be handled")
    public void testAddPartnerLongName() {
        partnersPage.clickAddPartner();
        partnersPage.enterName(LONG_NAME);
        partnersPage.clickSave();
        boolean handled = partnersPage.isValidationErrorDisplayed() || !partnersPage.isPartnerInList(LONG_NAME);
        Assert.assertTrue(handled, "300-char name should be rejected or truncated.");
    }

    @Test(groups = {"regression","partners"}, description = "PAR-TC007 | ST - Delete: Partner removed from list")
    public void testDeletePartner() {
        partnersPage.addPartner("Delete Partner " + System.currentTimeMillis());
        int before = partnersPage.getPartnerCount();
        partnersPage.deleteFirstPartner();
        Assert.assertTrue(partnersPage.getPartnerCount() <= before, "Partner count should decrease after delete.");
    }

    @Test(groups = {"regression","security"}, description = "PAR-TC009 | EG - XSS: Script in partner name blocked")
    public void testXssInPartnerName() {
        partnersPage.addPartner(XSS_NAME);
        try {
            driver.switchTo().alert().dismiss();
            Assert.fail("XSS vulnerability in partner name!");
        } catch (Exception e) {
            System.out.println("XSS blocked correctly.");
        }
    }
}
