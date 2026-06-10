package com.ndh.pages;

import com.ndh.config.ConfigReader;
import com.ndh.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class SiteContentPage {

    private WebDriver driver;

    // Navigation to sub-sections
    private final By footerNavLink      = By.xpath("//a[contains(text(),'Footer') or contains(@href,'footer')]");
    private final By contactInfoNavLink = By.xpath("//a[contains(text(),'Contact Info') or contains(@href,'contact-info')]");
    private final By whatWeDoNavLink    = By.xpath("//a[contains(text(),'What We Do') or contains(@href,'what-we-do')]");

    // Footer editor
    private final By footerTextField    = By.xpath("//textarea[@name='footer'] | //textarea[@name='footer_text'] | //div[@contenteditable='true']");
    private final By footerSaveButton   = By.xpath("//button[@type='submit'] | //button[contains(text(),'Save') or contains(text(),'Update')]");

    // Contact Info editor
    private final By contactPhoneField  = By.xpath("//input[@name='phone'] | //input[@name='contact_phone']");
    private final By contactEmailField  = By.xpath("//input[@name='email'] | //input[@name='contact_email']");
    private final By contactAddressField= By.xpath("//input[@name='address'] | //textarea[@name='address']");
    private final By contactSaveButton  = By.xpath("//button[@type='submit'] | //button[contains(text(),'Save')]");

    // What We Do editor
    private final By whatWeDoField      = By.xpath("//textarea[@name='what_we_do'] | //textarea[@name='description'] | //div[@contenteditable='true']");
    private final By whatWeDoSaveButton = By.xpath("//button[@type='submit'] | //button[contains(text(),'Save')]");

    // Shared
    private final By successMessage     = By.cssSelector(".alert-success, [class*='success']");
    private final By validationErrors   = By.cssSelector(".error, .invalid-feedback, .alert-danger, [class*='error']");

    public SiteContentPage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean isSiteContentPageLoaded() {
        return driver.getCurrentUrl().contains("site-content") || driver.getCurrentUrl().contains("content");
    }

    // ── Footer ──

    public void navigateToFooter() {
        try { WaitUtils.waitForClickable(driver, footerNavLink).click(); } catch (Exception e) {
            System.out.println("Footer nav link not found — may be on same page.");
        }
    }

    public void clearAndTypeFooter(String text) {
        WebElement field = WaitUtils.waitForVisible(driver, footerTextField);
        field.clear();
        field.sendKeys(text);
    }

    public void saveFooter() {
        WaitUtils.waitForClickable(driver, footerSaveButton).click();
    }

    public void updateFooter(String text) {
        navigateToFooter();
        clearAndTypeFooter(text);
        saveFooter();
    }

    // ── Contact Info ──

    public void navigateToContactInfo() {
        try { WaitUtils.waitForClickable(driver, contactInfoNavLink).click(); } catch (Exception e) {
            System.out.println("Contact Info nav link not found.");
        }
    }

    public void enterContactPhone(String phone) {
        try {
            WebElement field = driver.findElement(contactPhoneField);
            field.clear();
            field.sendKeys(phone);
        } catch (Exception e) { System.out.println("Contact phone field not found."); }
    }

    public void enterContactEmail(String email) {
        try {
            WebElement field = driver.findElement(contactEmailField);
            field.clear();
            field.sendKeys(email);
        } catch (Exception e) { System.out.println("Contact email field not found."); }
    }

    public void enterContactAddress(String address) {
        try {
            WebElement field = driver.findElement(contactAddressField);
            field.clear();
            field.sendKeys(address);
        } catch (Exception e) { System.out.println("Contact address field not found."); }
    }

    public void saveContactInfo() {
        WaitUtils.waitForClickable(driver, contactSaveButton).click();
    }

    // ── What We Do ──

    public void navigateToWhatWeDo() {
        try { WaitUtils.waitForClickable(driver, whatWeDoNavLink).click(); } catch (Exception e) {
            System.out.println("What We Do nav link not found.");
        }
    }

    public void clearAndTypeWhatWeDo(String text) {
        WebElement field = WaitUtils.waitForVisible(driver, whatWeDoField);
        field.clear();
        field.sendKeys(text);
    }

    public void saveWhatWeDo() {
        WaitUtils.waitForClickable(driver, whatWeDoSaveButton).click();
    }

    // ── Verification ──

    public boolean isSuccessMessageDisplayed() {
        try { return WaitUtils.waitForVisible(driver, successMessage).isDisplayed(); } catch (Exception e) { return false; }
    }

    public boolean isValidationErrorDisplayed() {
        try { return !driver.findElements(validationErrors).isEmpty(); } catch (Exception e) { return false; }
    }

    // ── Live site check ──

    public boolean isTextOnLiveSite(String textToFind, String liveSitePath) {
        String currentUrl = driver.getCurrentUrl();
        driver.get(ConfigReader.getBaseUrl() + liveSitePath);
        String pageSource = driver.getPageSource();
        driver.get(currentUrl); // navigate back
        return pageSource.contains(textToFind);
    }
}
