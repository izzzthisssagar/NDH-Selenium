package com.ndh.pages;

import com.ndh.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class ServicesPage {

    private WebDriver driver;

    // Service list locators
    private final By addServiceButton    = By.xpath("//button[contains(text(),'Add') or contains(text(),'New')] | //a[contains(@href,'create') or contains(text(),'Add')]");
    private final By nameField           = By.xpath("//input[@name='name' or @name='title' or @placeholder[contains(.,'Name') or contains(.,'Service')]]");
    private final By descField           = By.xpath("//textarea[@name='description'] | //input[@name='description']");
    private final By iconUpload          = By.xpath("//input[@type='file']");
    private final By saveButton          = By.xpath("//button[@type='submit'] | //button[contains(text(),'Save')]");
    private final By serviceListRows     = By.cssSelector("table tbody tr, .service-item, [class*='service-card']");
    private final By validationErrors    = By.cssSelector(".error, .invalid-feedback, .alert-danger, [class*='error']");
    private final By successMessage      = By.cssSelector(".alert-success, [class*='success']");
    private final By deleteButtons       = By.xpath("//button[contains(text(),'Delete') or contains(@class,'delete')] | //a[contains(text(),'Delete')]");
    private final By confirmDelete       = By.xpath("//button[contains(text(),'Confirm') or contains(text(),'Yes') or contains(text(),'OK')]");

    // Service Detail locators
    private final By addDetailButton     = By.xpath("//button[contains(text(),'Add Detail') or contains(text(),'Add Service Detail')] | //a[contains(text(),'Add Detail')]");
    private final By detailTitleField    = By.xpath("//input[@name='title' or @name='detail_title']");
    private final By detailDescField     = By.xpath("//textarea[@name='description'] | //textarea[@name='detail_description']");
    private final By parentServiceSelect = By.xpath("//select[@name='service_id' or @name='service'] | //select[contains(@id,'service')]");

    public ServicesPage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean isServicesPageLoaded() {
        return driver.getCurrentUrl().contains("service");
    }

    public void clickAddService() {
        WaitUtils.waitForClickable(driver, addServiceButton).click();
    }

    public void enterName(String name) {
        WebElement field = WaitUtils.waitForVisible(driver, nameField);
        field.clear();
        field.sendKeys(name);
    }

    public void enterDescription(String desc) {
        try {
            WebElement field = driver.findElement(descField);
            field.clear();
            field.sendKeys(desc);
        } catch (Exception e) {
            System.out.println("Description field not found.");
        }
    }

    public void uploadIcon(String absolutePath) {
        try {
            driver.findElement(iconUpload).sendKeys(absolutePath);
        } catch (Exception e) {
            System.out.println("Icon upload not found.");
        }
    }

    public void clickSave() {
        WaitUtils.waitForClickable(driver, saveButton).click();
    }

    public void addService(String name, String description) {
        clickAddService();
        enterName(name);
        enterDescription(description);
        clickSave();
    }

    public int getServiceCount() {
        return driver.findElements(serviceListRows).size();
    }

    public boolean isServiceInList(String name) {
        for (WebElement row : driver.findElements(serviceListRows)) {
            if (row.getText().contains(name)) return true;
        }
        return false;
    }

    public void deleteFirstService() {
        List<WebElement> btns = driver.findElements(deleteButtons);
        if (!btns.isEmpty()) {
            btns.get(0).click();
            try { WaitUtils.waitForClickable(driver, confirmDelete).click(); } catch (Exception ignored) {}
        }
    }

    public void clickAddServiceDetail() {
        WaitUtils.waitForClickable(driver, addDetailButton).click();
    }

    public boolean isValidationErrorDisplayed() {
        try { return !driver.findElements(validationErrors).isEmpty(); } catch (Exception e) { return false; }
    }

    public boolean isSuccessMessageDisplayed() {
        try { return WaitUtils.waitForVisible(driver, successMessage).isDisplayed(); } catch (Exception e) { return false; }
    }
}
