package com.ndh.pages;

import com.ndh.config.ConfigReader;
import com.ndh.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class ContactPage {

    private WebDriver driver;

    // ── Admin panel — view submissions ──
    private final By submissionRows   = By.cssSelector("table tbody tr, .contact-item, [class*='contact']");
    private final By viewButtons      = By.xpath("//button[contains(text(),'View')] | //a[contains(text(),'View')]");
    private final By noDataMessage    = By.xpath("//*[contains(text(),'No data') or contains(text(),'No contacts') or contains(text(),'Empty')]");

    // ── Live site contact form ──
    private final By nameField        = By.xpath("//input[@name='name' or @placeholder[contains(.,'Name') or contains(.,'name')]]");
    private final By emailField       = By.xpath("//input[@name='email' or @type='email']");
    private final By phoneField       = By.xpath("//input[@name='phone' or @name='contact' or @type='tel']");
    private final By messageField     = By.xpath("//textarea[@name='message'] | //textarea[@name='msg']");
    private final By submitButton     = By.xpath("//button[@type='submit'] | //button[contains(text(),'Send') or contains(text(),'Submit')]");
    private final By successMessage   = By.cssSelector(".alert-success, .success-message, [class*='success']");
    private final By validationErrors = By.cssSelector(".error, .invalid-feedback, [class*='error'], .alert-danger");

    public ContactPage(WebDriver driver) {
        this.driver = driver;
    }

    // ── Admin panel methods ──

    public boolean isContactAdminPageLoaded() {
        return driver.getCurrentUrl().contains("contact");
    }

    public int getSubmissionCount() {
        return driver.findElements(submissionRows).size();
    }

    public boolean hasSubmissions() {
        return getSubmissionCount() > 0;
    }

    public boolean isNoDataMessageShown() {
        try { return driver.findElement(noDataMessage).isDisplayed(); } catch (Exception e) { return false; }
    }

    public void clickViewFirstSubmission() {
        List<WebElement> btns = driver.findElements(viewButtons);
        if (!btns.isEmpty()) btns.get(0).click();
    }

    // ── Live site contact form methods ──

    public void openLiveSiteContactPage() {
        driver.get(ConfigReader.getBaseUrl() + "/contact");
    }

    public void enterName(String name) {
        WebElement field = WaitUtils.waitForVisible(driver, nameField);
        field.clear();
        field.sendKeys(name);
    }

    public void enterEmail(String email) {
        WebElement field = driver.findElement(emailField);
        field.clear();
        field.sendKeys(email);
    }

    public void enterPhone(String phone) {
        try {
            WebElement field = driver.findElement(phoneField);
            field.clear();
            field.sendKeys(phone);
        } catch (Exception e) {
            System.out.println("Phone field not found.");
        }
    }

    public void enterMessage(String message) {
        try {
            WebElement field = driver.findElement(messageField);
            field.clear();
            field.sendKeys(message);
        } catch (Exception e) {
            System.out.println("Message field not found.");
        }
    }

    public void clickSubmit() {
        WaitUtils.waitForClickable(driver, submitButton).click();
    }

    public void submitContactForm(String name, String email, String phone, String message) {
        openLiveSiteContactPage();
        enterName(name);
        enterEmail(email);
        enterPhone(phone);
        enterMessage(message);
        clickSubmit();
    }

    public boolean isSuccessMessageDisplayed() {
        try { return WaitUtils.waitForVisible(driver, successMessage).isDisplayed(); } catch (Exception e) { return false; }
    }

    public boolean isValidationErrorDisplayed() {
        try { return !driver.findElements(validationErrors).isEmpty(); } catch (Exception e) { return false; }
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
