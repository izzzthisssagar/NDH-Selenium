package com.ndh.pages;

import com.ndh.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class TestimonialsPage {

    private WebDriver driver;

    private final By addButton        = By.xpath("//button[contains(text(),'Add') or contains(text(),'New')] | //a[contains(@href,'create') or contains(text(),'Add')]");
    private final By nameField        = By.xpath("//input[@name='name' or @placeholder[contains(.,'Name')]]");
    private final By feedbackField    = By.xpath("//textarea[@name='feedback'] | //textarea[@name='message'] | //textarea[@name='testimonial']");
    private final By designationField = By.xpath("//input[@name='designation'] | //input[@name='position'] | //input[@name='role']");
    private final By photoUpload      = By.xpath("//input[@type='file']");
    private final By saveButton       = By.xpath("//button[@type='submit'] | //button[contains(text(),'Save')]");
    private final By listRows         = By.cssSelector("table tbody tr, .testimonial-item, [class*='testimonial']");
    private final By validationErrors = By.cssSelector(".error, .invalid-feedback, .alert-danger, [class*='error']");
    private final By successMessage   = By.cssSelector(".alert-success, [class*='success']");
    private final By deleteButtons    = By.xpath("//button[contains(text(),'Delete') or contains(@class,'delete')] | //a[contains(text(),'Delete')]");
    private final By confirmDelete    = By.xpath("//button[contains(text(),'Confirm') or contains(text(),'Yes') or contains(text(),'OK')]");

    public TestimonialsPage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean isTestimonialsPageLoaded() {
        return driver.getCurrentUrl().contains("testimonial");
    }

    public void clickAdd() {
        WaitUtils.waitForClickable(driver, addButton).click();
    }

    public void enterName(String name) {
        WebElement field = WaitUtils.waitForVisible(driver, nameField);
        field.clear();
        field.sendKeys(name);
    }

    public void enterFeedback(String feedback) {
        try {
            WebElement field = driver.findElement(feedbackField);
            field.clear();
            field.sendKeys(feedback);
        } catch (Exception e) {
            System.out.println("Feedback field not found.");
        }
    }

    public void enterDesignation(String designation) {
        try {
            WebElement field = driver.findElement(designationField);
            field.clear();
            field.sendKeys(designation);
        } catch (Exception e) {
            System.out.println("Designation field not found.");
        }
    }

    public void uploadPhoto(String absolutePath) {
        try {
            driver.findElement(photoUpload).sendKeys(absolutePath);
        } catch (Exception e) {
            System.out.println("Photo upload not found.");
        }
    }

    public void clickSave() {
        WaitUtils.waitForClickable(driver, saveButton).click();
    }

    public void addTestimonial(String name, String feedback, String designation) {
        clickAdd();
        enterName(name);
        enterFeedback(feedback);
        enterDesignation(designation);
        clickSave();
    }

    public int getTestimonialCount() {
        return driver.findElements(listRows).size();
    }

    public boolean isTestimonialInList(String name) {
        for (WebElement row : driver.findElements(listRows)) {
            if (row.getText().contains(name)) return true;
        }
        return false;
    }

    public void deleteFirstTestimonial() {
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
