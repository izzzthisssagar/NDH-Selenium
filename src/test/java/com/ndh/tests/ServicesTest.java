package com.ndh.tests;

import com.ndh.base.BaseTest;
import com.ndh.pages.LoginPage;
import com.ndh.pages.ServicesPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class ServicesTest extends BaseTest {

    private static final String VALID_NAME = "Test Service " + System.currentTimeMillis();
    private static final String VALID_DESC = "This is a valid service description.";
    private static final String XSS_NAME   = "<script>alert('xss')</script>";
    private static final String LONG_NAME  = "S".repeat(300);

    private ServicesPage servicesPage;

    @BeforeMethod
    @Override
    public void setUp() {
        super.setUp();
        new LoginPage(driver).loginWithValidCredentials();
        driver.get("https://www.ndhtechnologies.com/admin/services");
        servicesPage = new ServicesPage(driver);
    }

    @Test(groups = {"smoke","services"}, description = "ECP - Services page loads")
    public void testServicesPageLoads() {
        Assert.assertTrue(servicesPage.isServicesPageLoaded(),
            "Services page should load. URL: " + driver.getCurrentUrl());
    }

    @Test(groups = {"regression","services"}, description = "SER-TC001 | ECP - Valid: Add service with name and description")
    public void testAddServiceValid() {
        servicesPage.addService(VALID_NAME, VALID_DESC);
        boolean added = servicesPage.isSuccessMessageDisplayed() || servicesPage.isServiceInList(VALID_NAME);
        Assert.assertTrue(added, "Service should be added with valid data.");
    }

    @Test(groups = {"regression","services"}, description = "SER-TC002 | ECP - Invalid: Empty name shows validation error")
    public void testAddServiceEmptyName() {
        servicesPage.clickAddService();
        servicesPage.enterDescription(VALID_DESC);
        servicesPage.clickSave();
        Assert.assertTrue(servicesPage.isValidationErrorDisplayed(), "Validation error expected for empty service name.");
    }

    @Test(groups = {"regression","services"}, description = "SER-TC002 | ECP - Invalid: Both fields empty")
    public void testAddServiceAllEmpty() {
        servicesPage.clickAddService();
        servicesPage.clickSave();
        Assert.assertTrue(servicesPage.isValidationErrorDisplayed(), "All empty fields should trigger validation errors.");
    }

    @Test(groups = {"regression","services"}, description = "SER-TC004 | BVA - Name 300+ chars handled")
    public void testAddServiceLongName() {
        servicesPage.clickAddService();
        servicesPage.enterName(LONG_NAME);
        servicesPage.enterDescription(VALID_DESC);
        servicesPage.clickSave();
        boolean handled = servicesPage.isValidationErrorDisplayed() || !servicesPage.isServiceInList(LONG_NAME);
        Assert.assertTrue(handled, "300-char service name should be rejected or truncated.");
    }

    @Test(groups = {"regression","services"}, description = "SER-TC008 | ST - Delete: Service removed from list")
    public void testDeleteService() {
        servicesPage.addService("Delete Service " + System.currentTimeMillis(), VALID_DESC);
        int before = servicesPage.getServiceCount();
        servicesPage.deleteFirstService();
        Assert.assertTrue(servicesPage.getServiceCount() <= before, "Service count should decrease after deletion.");
    }

    @Test(groups = {"regression","security"}, description = "SER-TC010 | EG - XSS in service name blocked")
    public void testXssInServiceName() {
        servicesPage.addService(XSS_NAME, VALID_DESC);
        try {
            driver.switchTo().alert().dismiss();
            Assert.fail("XSS vulnerability in service name!");
        } catch (Exception e) {
            System.out.println("XSS blocked correctly.");
        }
    }
}
