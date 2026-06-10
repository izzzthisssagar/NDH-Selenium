package com.ndh.pages;

import com.ndh.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class StatsPage {

    private WebDriver driver;

    private final By statsContainer  = By.cssSelector(".stats, [class*='stats'], [class*='analytics'], [class*='chart']");
    private final By statValues      = By.cssSelector(".stat-value, .number, [class*='count'], [class*='metric']");
    private final By errorMessage    = By.cssSelector(".alert-danger, .error, [class*='error']");
    private final By apiErrorText    = By.xpath("//*[contains(text(),'not found') or contains(text(),'error') or contains(text(),'Error')]");
    private final By loadingSpinner  = By.cssSelector(".spinner, .loading, [class*='loader']");
    private final By pageTitle       = By.cssSelector("h1, h2, .page-title");

    public StatsPage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean isStatsPageLoaded() {
        return driver.getCurrentUrl().contains("stat");
    }

    public boolean isStatsContainerVisible() {
        try { return driver.findElement(statsContainer).isDisplayed(); } catch (Exception e) { return false; }
    }

    public boolean isErrorMessageShown() {
        try {
            return !driver.findElements(errorMessage).isEmpty()
                || !driver.findElements(apiErrorText).isEmpty();
        } catch (Exception e) { return false; }
    }

    public int getStatCardCount() {
        return driver.findElements(statValues).size();
    }

    public String getPageTitle() {
        try { return driver.findElement(pageTitle).getText(); } catch (Exception e) { return ""; }
    }

    public boolean isApiErrorDisplayed() {
        try {
            List<WebElement> errors = driver.findElements(apiErrorText);
            return errors.stream().anyMatch(e -> e.getText().toLowerCase().contains("not found")
                                              || e.getText().toLowerCase().contains("api")
                                              || e.getText().toLowerCase().contains("error"));
        } catch (Exception e) { return false; }
    }

    public boolean isPageBlank() {
        try {
            String bodyText = driver.findElement(By.tagName("body")).getText().trim();
            return bodyText.isEmpty();
        } catch (Exception e) { return false; }
    }
}
