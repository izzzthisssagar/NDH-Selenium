package com.ndh.pages;

import com.ndh.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class ApplicationsPage {

    private WebDriver driver;

    private final By applicationRows  = By.cssSelector("table tbody tr, .application-item, [class*='application']");
    private final By viewButtons      = By.xpath("//button[contains(text(),'View')] | //a[contains(text(),'View') or contains(@class,'view')]");
    private final By searchField      = By.xpath("//input[@type='search' or @placeholder[contains(.,'Search') or contains(.,'search')]]");
    private final By filterDropdown   = By.xpath("//select[@name='filter'] | //select[contains(@id,'filter')]");
    private final By noDataMessage    = By.xpath("//*[contains(text(),'No data') or contains(text(),'No applications') or contains(text(),'Empty')]");
    private final By applicantName    = By.xpath("//td[1] | .//td[contains(@class,'name')]");
    private final By applicantEmail   = By.xpath("//td[2] | .//td[contains(@class,'email')]");
    private final By applicationDetail= By.cssSelector(".application-detail, .modal, [class*='detail']");
    private final By closeDetailBtn   = By.xpath("//button[contains(text(),'Close') or contains(@class,'close') or contains(text(),'Back')]");
    private final By paginationNext   = By.xpath("//a[contains(text(),'Next') or contains(@class,'next')] | //button[contains(text(),'Next')]");

    public ApplicationsPage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean isApplicationsPageLoaded() {
        return driver.getCurrentUrl().contains("application");
    }

    public int getApplicationCount() {
        return driver.findElements(applicationRows).size();
    }

    public boolean hasApplications() {
        return getApplicationCount() > 0;
    }

    public boolean isNoDataMessageShown() {
        try { return driver.findElement(noDataMessage).isDisplayed(); } catch (Exception e) { return false; }
    }

    public void searchApplication(String keyword) {
        try {
            WebElement field = WaitUtils.waitForVisible(driver, searchField);
            field.clear();
            field.sendKeys(keyword);
        } catch (Exception e) {
            System.out.println("Search field not found on Applications page.");
        }
    }

    public void clickViewOnFirstApplication() {
        List<WebElement> btns = driver.findElements(viewButtons);
        if (!btns.isEmpty()) {
            btns.get(0).click();
        }
    }

    public boolean isApplicationDetailVisible() {
        try { return WaitUtils.waitForVisible(driver, applicationDetail).isDisplayed(); } catch (Exception e) { return false; }
    }

    public void closeDetail() {
        try { WaitUtils.waitForClickable(driver, closeDetailBtn).click(); } catch (Exception e) {}
    }

    public String getFirstApplicantName() {
        try {
            List<WebElement> rows = driver.findElements(applicationRows);
            if (!rows.isEmpty()) return rows.get(0).findElement(By.xpath(".//td[1]")).getText();
        } catch (Exception e) {}
        return "";
    }

    public boolean isPaginationPresent() {
        try { return driver.findElement(paginationNext).isDisplayed(); } catch (Exception e) { return false; }
    }

    public void clickNextPage() {
        try { WaitUtils.waitForClickable(driver, paginationNext).click(); } catch (Exception e) {}
    }
}
