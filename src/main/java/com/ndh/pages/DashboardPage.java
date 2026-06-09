package com.ndh.pages;

import com.ndh.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

/**
 * DashboardPage — Page Object for the admin dashboard.
 *
 * The Dashboard is the landing page after login.
 * It shows stat counters (blog count, team count, partner count).
 */
public class DashboardPage {

    private WebDriver driver;

    // ─── LOCATORS ─── (inspect the actual dashboard HTML to get these)
    private final By pageHeading       = By.cssSelector("h1, h2, .page-title, [class*='heading']");
    private final By blogCounter       = By.xpath("//*[contains(text(),'Blog') or contains(text(),'blog')]/following-sibling::*[contains(@class,'count') or contains(@class,'number')] | //*[contains(@class,'stat')][.//*[contains(text(),'Blog')]]");
    private final By teamCounter       = By.xpath("//*[contains(text(),'Team') or contains(text(),'team')]/following-sibling::*[contains(@class,'count')] | //*[contains(@class,'stat')][.//*[contains(text(),'Team')]]");
    private final By partnerCounter    = By.xpath("//*[contains(text(),'Partner') or contains(text(),'partner')]/following-sibling::*[contains(@class,'count')] | //*[contains(@class,'stat')][.//*[contains(text(),'Partner')]]");
    private final By allStatCards      = By.cssSelector(".stat-card, .card, [class*='stats'], [class*='counter']");
    private final By sidebarBlogsLink  = By.xpath("//a[contains(@href,'blog') or contains(text(),'Blog')]");
    private final By sidebarTeamLink   = By.xpath("//a[contains(@href,'team') or contains(text(),'Team')]");
    private final By logoutButton      = By.xpath("//a[contains(text(),'Logout') or contains(text(),'logout') or contains(@href,'logout')]");

    public DashboardPage(WebDriver driver) {
        this.driver = driver;
    }

    // ─── VERIFICATIONS ───

    public boolean isDashboardLoaded() {
        return WaitUtils.waitForUrlContains(driver, "dashboard");
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    // ─── STAT COUNTERS ───

    public String getBlogCount() {
        try {
            return WaitUtils.waitForVisible(driver, blogCounter).getText().trim();
        } catch (Exception e) {
            return "Element not found";
        }
    }

    public String getTeamCount() {
        try {
            return driver.findElement(teamCounter).getText().trim();
        } catch (Exception e) {
            return "Element not found";
        }
    }

    public String getPartnerCount() {
        try {
            return driver.findElement(partnerCounter).getText().trim();
        } catch (Exception e) {
            return "Element not found";
        }
    }

    public int getNumberOfStatCards() {
        List<WebElement> cards = driver.findElements(allStatCards);
        return cards.size();
    }

    // ─── NAVIGATION ───

    public BlogsPage clickBlogsInSidebar() {
        WaitUtils.waitForClickable(driver, sidebarBlogsLink).click();
        return new BlogsPage(driver);
    }

    public void clickLogout() {
        WaitUtils.waitForClickable(driver, logoutButton).click();
    }

    public boolean isLoggedIn() {
        return driver.getCurrentUrl().contains("dashboard");
    }
}
