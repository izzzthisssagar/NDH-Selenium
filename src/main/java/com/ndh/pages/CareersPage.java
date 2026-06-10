package com.ndh.pages;

import com.ndh.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class CareersPage {

    private WebDriver driver;

    private final By addJobButton     = By.xpath("//button[contains(text(),'Add') or contains(text(),'Post') or contains(text(),'New')] | //a[contains(@href,'create')]");
    private final By titleField       = By.xpath("//input[@name='title' or @name='job_title' or @placeholder[contains(.,'Title') or contains(.,'Position')]]");
    private final By descField        = By.xpath("//textarea[@name='description'] | //textarea[@name='job_description']");
    private final By requirementsField= By.xpath("//textarea[@name='requirements'] | //textarea[@name='skills']");
    private final By locationField    = By.xpath("//input[@name='location']");
    private final By deadlineField    = By.xpath("//input[@name='deadline'] | //input[@type='date']");
    private final By saveButton       = By.xpath("//button[@type='submit'] | //button[contains(text(),'Save') or contains(text(),'Post')]");
    private final By jobListRows      = By.cssSelector("table tbody tr, .job-item, .career-item, [class*='job-card']");
    private final By validationErrors = By.cssSelector(".error, .invalid-feedback, .alert-danger, [class*='error']");
    private final By successMessage   = By.cssSelector(".alert-success, [class*='success']");
    private final By deleteButtons    = By.xpath("//button[contains(text(),'Delete') or contains(@class,'delete')] | //a[contains(text(),'Delete')]");
    private final By confirmDelete    = By.xpath("//button[contains(text(),'Confirm') or contains(text(),'Yes') or contains(text(),'OK')]");

    public CareersPage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean isCareersPageLoaded() {
        return driver.getCurrentUrl().contains("career");
    }

    public void clickAddJob() {
        WaitUtils.waitForClickable(driver, addJobButton).click();
    }

    public void enterTitle(String title) {
        WebElement field = WaitUtils.waitForVisible(driver, titleField);
        field.clear();
        field.sendKeys(title);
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

    public void enterRequirements(String req) {
        try {
            WebElement field = driver.findElement(requirementsField);
            field.clear();
            field.sendKeys(req);
        } catch (Exception e) {
            System.out.println("Requirements field not found.");
        }
    }

    public void enterLocation(String location) {
        try {
            WebElement field = driver.findElement(locationField);
            field.clear();
            field.sendKeys(location);
        } catch (Exception e) {
            System.out.println("Location field not found.");
        }
    }

    public void clickSave() {
        WaitUtils.waitForClickable(driver, saveButton).click();
    }

    public void postJob(String title, String description, String requirements) {
        clickAddJob();
        enterTitle(title);
        enterDescription(description);
        enterRequirements(requirements);
        clickSave();
    }

    public int getJobCount() {
        return driver.findElements(jobListRows).size();
    }

    public boolean isJobInList(String title) {
        for (WebElement row : driver.findElements(jobListRows)) {
            if (row.getText().contains(title)) return true;
        }
        return false;
    }

    public void deleteFirstJob() {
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
