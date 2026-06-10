package com.ndh.pages;

import com.ndh.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class ProjectsPage {

    private WebDriver driver;

    private final By addProjectButton = By.xpath("//button[contains(text(),'Add') or contains(text(),'New')] | //a[contains(@href,'create') or contains(text(),'Add')]");
    private final By titleField       = By.xpath("//input[@name='title' or @placeholder[contains(.,'Title') or contains(.,'title')]]");
    private final By descField        = By.xpath("//textarea[@name='description' or @name='desc'] | //input[@name='description']");
    private final By imageUpload      = By.xpath("//input[@type='file']");
    private final By saveButton       = By.xpath("//button[@type='submit'] | //button[contains(text(),'Save')]");
    private final By projectListRows  = By.cssSelector("table tbody tr, .project-item, [class*='project-card']");
    private final By validationErrors = By.cssSelector(".error, .invalid-feedback, .alert-danger, [class*='error']");
    private final By successMessage   = By.cssSelector(".alert-success, [class*='success']");
    private final By deleteButtons    = By.xpath("//button[contains(text(),'Delete') or contains(@class,'delete')] | //a[contains(text(),'Delete')]");
    private final By editButtons      = By.xpath("//button[contains(text(),'Edit') or contains(@class,'edit')] | //a[contains(text(),'Edit')]");
    private final By confirmDelete    = By.xpath("//button[contains(text(),'Confirm') or contains(text(),'Yes') or contains(text(),'OK')]");

    public ProjectsPage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean isProjectsPageLoaded() {
        return driver.getCurrentUrl().contains("project");
    }

    public void clickAddProject() {
        WaitUtils.waitForClickable(driver, addProjectButton).click();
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

    public void uploadImage(String absolutePath) {
        try {
            driver.findElement(imageUpload).sendKeys(absolutePath);
        } catch (Exception e) {
            System.out.println("Image upload field not found.");
        }
    }

    public void clickSave() {
        WaitUtils.waitForClickable(driver, saveButton).click();
    }

    public void addProject(String title, String description) {
        clickAddProject();
        enterTitle(title);
        enterDescription(description);
        clickSave();
    }

    public int getProjectCount() {
        return driver.findElements(projectListRows).size();
    }

    public boolean isProjectInList(String title) {
        for (WebElement row : driver.findElements(projectListRows)) {
            if (row.getText().contains(title)) return true;
        }
        return false;
    }

    public void deleteFirstProject() {
        List<WebElement> btns = driver.findElements(deleteButtons);
        if (!btns.isEmpty()) {
            btns.get(0).click();
            try { WaitUtils.waitForClickable(driver, confirmDelete).click(); } catch (Exception ignored) {}
        }
    }

    public void clickEditOnProject(String title) {
        for (WebElement row : driver.findElements(projectListRows)) {
            if (row.getText().contains(title)) {
                row.findElement(By.xpath(".//button[contains(text(),'Edit')] | .//a[contains(text(),'Edit')]")).click();
                return;
            }
        }
    }

    public boolean isValidationErrorDisplayed() {
        try { return !driver.findElements(validationErrors).isEmpty(); } catch (Exception e) { return false; }
    }

    public boolean isSuccessMessageDisplayed() {
        try { return WaitUtils.waitForVisible(driver, successMessage).isDisplayed(); } catch (Exception e) { return false; }
    }
}
