package com.ndh.pages;

import com.ndh.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class TeamPage {

    private WebDriver driver;

    private final By addMemberButton  = By.xpath("//button[contains(text(),'Add') or contains(text(),'New')] | //a[contains(@href,'create') or contains(text(),'Add')]");
    private final By nameField        = By.xpath("//input[@name='name' or @placeholder[contains(.,'Name') or contains(.,'name')]]");
    private final By roleField        = By.xpath("//input[@name='role' or @name='designation' or @placeholder[contains(.,'Role') or contains(.,'Designation')]]");
    private final By bioField         = By.xpath("//textarea[@name='bio' or @name='description'] | //input[@name='bio']");
    private final By photoUpload      = By.xpath("//input[@type='file']");
    private final By saveButton       = By.xpath("//button[@type='submit'] | //button[contains(text(),'Save')]");
    private final By memberListRows   = By.cssSelector("table tbody tr, .team-member, [class*='member-item']");
    private final By validationErrors = By.cssSelector(".error, .invalid-feedback, .alert-danger, [class*='error']");
    private final By successMessage   = By.cssSelector(".alert-success, [class*='success']");
    private final By deleteButtons    = By.xpath("//button[contains(text(),'Delete') or contains(@class,'delete')] | //a[contains(text(),'Delete')]");
    private final By editButtons      = By.xpath("//button[contains(text(),'Edit') or contains(@class,'edit')] | //a[contains(text(),'Edit')]");
    private final By confirmDelete    = By.xpath("//button[contains(text(),'Confirm') or contains(text(),'Yes') or contains(text(),'OK')]");

    public TeamPage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean isTeamPageLoaded() {
        return driver.getCurrentUrl().contains("team");
    }

    public void clickAddMember() {
        WaitUtils.waitForClickable(driver, addMemberButton).click();
    }

    public void enterName(String name) {
        WebElement field = WaitUtils.waitForVisible(driver, nameField);
        field.clear();
        field.sendKeys(name);
    }

    public void enterRole(String role) {
        try {
            WebElement field = driver.findElement(roleField);
            field.clear();
            field.sendKeys(role);
        } catch (Exception e) {
            System.out.println("Role field not found — may not exist on this form.");
        }
    }

    public void enterBio(String bio) {
        try {
            WebElement field = driver.findElement(bioField);
            field.clear();
            field.sendKeys(bio);
        } catch (Exception e) {
            System.out.println("Bio field not found — may be optional.");
        }
    }

    public void uploadPhoto(String absolutePath) {
        try {
            driver.findElement(photoUpload).sendKeys(absolutePath);
        } catch (Exception e) {
            System.out.println("Photo upload field not found.");
        }
    }

    public void clickSave() {
        WaitUtils.waitForClickable(driver, saveButton).click();
    }

    public void addMember(String name, String role, String bio) {
        clickAddMember();
        enterName(name);
        enterRole(role);
        enterBio(bio);
        clickSave();
    }

    public int getMemberCount() {
        return driver.findElements(memberListRows).size();
    }

    public boolean isMemberInList(String name) {
        for (WebElement row : driver.findElements(memberListRows)) {
            if (row.getText().contains(name)) return true;
        }
        return false;
    }

    public void deleteFirstMember() {
        List<WebElement> btns = driver.findElements(deleteButtons);
        if (!btns.isEmpty()) {
            btns.get(0).click();
            try { WaitUtils.waitForClickable(driver, confirmDelete).click(); } catch (Exception ignored) {}
        }
    }

    public void clickEditOnMember(String name) {
        for (WebElement row : driver.findElements(memberListRows)) {
            if (row.getText().contains(name)) {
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
