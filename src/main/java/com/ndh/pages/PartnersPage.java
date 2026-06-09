package com.ndh.pages;

import com.ndh.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class PartnersPage {

    private WebDriver driver;

    private final By addPartnerButton = By.xpath("//button[contains(text(),'Add') or contains(text(),'New')] | //a[contains(@href,'create') or contains(text(),'Add')]");
    private final By nameField        = By.xpath("//input[@name='name' or @placeholder[contains(.,'Name') or contains(.,'Partner')]]");
    private final By logoUpload       = By.xpath("//input[@type='file']");
    private final By saveButton       = By.xpath("//button[@type='submit'] | //button[contains(text(),'Save')]");
    private final By partnerListRows  = By.cssSelector("table tbody tr, .partner-item, [class*='partner']");
    private final By validationErrors = By.cssSelector(".error, .invalid-feedback, .alert-danger, [class*='error']");
    private final By successMessage   = By.cssSelector(".alert-success, [class*='success']");
    private final By deleteButtons    = By.xpath("//button[contains(text(),'Delete') or contains(@class,'delete')] | //a[contains(text(),'Delete')]");
    private final By confirmDelete    = By.xpath("//button[contains(text(),'Confirm') or contains(text(),'Yes') or contains(text(),'OK')]");

    public PartnersPage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean isPartnersPageLoaded() {
        return driver.getCurrentUrl().contains("partner");
    }

    public void clickAddPartner() {
        WaitUtils.waitForClickable(driver, addPartnerButton).click();
    }

    public void enterName(String name) {
        WebElement field = WaitUtils.waitForVisible(driver, nameField);
        field.clear();
        field.sendKeys(name);
    }

    public void uploadLogo(String absolutePath) {
        try {
            driver.findElement(logoUpload).sendKeys(absolutePath);
        } catch (Exception e) {
            System.out.println("Logo upload field not found.");
        }
    }

    public void clickSave() {
        WaitUtils.waitForClickable(driver, saveButton).click();
    }

    public void addPartner(String name) {
        clickAddPartner();
        enterName(name);
        clickSave();
    }

    public int getPartnerCount() {
        return driver.findElements(partnerListRows).size();
    }

    public boolean isPartnerInList(String name) {
        for (WebElement row : driver.findElements(partnerListRows)) {
            if (row.getText().contains(name)) return true;
        }
        return false;
    }

    public void deleteFirstPartner() {
        List<WebElement> btns = driver.findElements(deleteButtons);
        if (!btns.isEmpty()) {
            btns.get(0).click();
            try { WaitUtils.waitForClickable(driver, confirmDelete).click(); } catch (Exception ignored) {}
        }
    }

    public boolean isValidationErrorDisplayed() {
        try { return !driver.findElements(validationErrors).isEmpty(); } catch (Exception e) { return false; }
    }

    public boolean isSuccessMessageDisplayed() {
        try { return WaitUtils.waitForVisible(driver, successMessage).isDisplayed(); } catch (Exception e) { return false; }
    }
}
