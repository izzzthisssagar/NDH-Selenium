package com.ndh.pages;

import com.ndh.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

/**
 * BlogsPage — Page Object for the Blogs section of the admin panel.
 *
 * Covers: blog list, add blog form, edit blog, delete blog.
 */
public class BlogsPage {

    private WebDriver driver;

    // ─── LOCATORS ─── (inspect NDH admin Blogs section to get exact values)
    private final By pageHeading      = By.cssSelector("h1, h2, .page-title");
    private final By addBlogButton    = By.xpath("//button[contains(text(),'Add') or contains(text(),'New') or contains(text(),'Create')] | //a[contains(text(),'Add') or contains(@href,'create')]");
    private final By blogTitleField   = By.xpath("//input[@name='title' or @placeholder[contains(.,'Title') or contains(.,'title')]]");
    private final By blogContentField = By.xpath("//textarea[@name='content' or @name='description'] | //div[@contenteditable='true']");
    private final By imageUploadField = By.xpath("//input[@type='file']");
    private final By saveButton       = By.xpath("//button[@type='submit'] | //button[contains(text(),'Save') or contains(text(),'Submit')]");
    private final By cancelButton     = By.xpath("//button[contains(text(),'Cancel')] | //a[contains(text(),'Cancel')]");
    private final By blogListRows     = By.cssSelector("table tbody tr, .blog-item, [class*='list-item']");
    private final By validationErrors = By.cssSelector(".error, .invalid-feedback, [class*='error'], .alert-danger");
    private final By successMessage   = By.cssSelector(".alert-success, .success, [class*='success']");
    private final By deleteButtons    = By.xpath("//button[contains(text(),'Delete') or contains(@class,'delete')] | //a[contains(text(),'Delete')]");
    private final By editButtons      = By.xpath("//button[contains(text(),'Edit') or contains(@class,'edit')] | //a[contains(text(),'Edit')]");
    private final By confirmDeleteBtn = By.xpath("//button[contains(text(),'Confirm') or contains(text(),'Yes') or contains(text(),'OK')]");

    public BlogsPage(WebDriver driver) {
        this.driver = driver;
    }

    // ─── NAVIGATION ───

    public boolean isBlogsPageLoaded() {
        return driver.getCurrentUrl().contains("blog");
    }

    public void clickAddBlog() {
        WaitUtils.waitForClickable(driver, addBlogButton).click();
    }

    // ─── FORM ACTIONS ───

    public void enterTitle(String title) {
        WebElement field = WaitUtils.waitForVisible(driver, blogTitleField);
        field.clear();
        field.sendKeys(title);
    }

    public void enterContent(String content) {
        WebElement field = WaitUtils.waitForVisible(driver, blogContentField);
        field.clear();
        field.sendKeys(content);
    }

    public void clickSave() {
        WaitUtils.waitForClickable(driver, saveButton).click();
    }

    public void clickCancel() {
        WaitUtils.waitForClickable(driver, cancelButton).click();
    }

    // ─── COMBINED: Create a blog in one call ───
    public void createBlog(String title, String content) {
        clickAddBlog();
        enterTitle(title);
        enterContent(content);
        clickSave();
    }

    // ─── LIST OPERATIONS ───

    public int getBlogCount() {
        List<WebElement> rows = driver.findElements(blogListRows);
        return rows.size();
    }

    public boolean isBlogInList(String title) {
        List<WebElement> rows = driver.findElements(blogListRows);
        for (WebElement row : rows) {
            if (row.getText().contains(title)) return true;
        }
        return false;
    }

    public void deleteFirstBlog() {
        List<WebElement> btns = driver.findElements(deleteButtons);
        if (!btns.isEmpty()) {
            btns.get(0).click();
            // Handle confirm dialog if it appears
            try {
                WaitUtils.waitForClickable(driver, confirmDeleteBtn).click();
            } catch (Exception ignored) {}
        }
    }

    public void clickEditOnBlog(String blogTitle) {
        List<WebElement> rows = driver.findElements(blogListRows);
        for (WebElement row : rows) {
            if (row.getText().contains(blogTitle)) {
                row.findElement(By.xpath(".//button[contains(text(),'Edit')] | .//a[contains(text(),'Edit')]")).click();
                break;
            }
        }
    }

    // ─── VERIFICATIONS ───

    public boolean isValidationErrorDisplayed() {
        try {
            return !driver.findElements(validationErrors).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public String getValidationErrorText() {
        try {
            return WaitUtils.waitForVisible(driver, validationErrors).getText();
        } catch (Exception e) {
            return "";
        }
    }

    public boolean isSuccessMessageDisplayed() {
        try {
            return WaitUtils.waitForVisible(driver, successMessage).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
