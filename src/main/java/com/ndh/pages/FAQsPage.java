package com.ndh.pages;

import com.ndh.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class FAQsPage {

    private WebDriver driver;

    private final By addFaqButton     = By.xpath("//button[contains(text(),'Add') or contains(text(),'New')] | //a[contains(@href,'create') or contains(text(),'Add')]");
    private final By questionField    = By.xpath("//input[@name='question'] | //textarea[@name='question'] | //input[@placeholder[contains(.,'Question')]]");
    private final By answerField      = By.xpath("//textarea[@name='answer'] | //input[@name='answer'] | //div[@contenteditable='true']");
    private final By saveButton       = By.xpath("//button[@type='submit'] | //button[contains(text(),'Save')]");
    private final By faqListRows      = By.cssSelector("table tbody tr, .faq-item, [class*='faq']");
    private final By validationErrors = By.cssSelector(".error, .invalid-feedback, .alert-danger, [class*='error']");
    private final By successMessage   = By.cssSelector(".alert-success, [class*='success']");
    private final By deleteButtons    = By.xpath("//button[contains(text(),'Delete') or contains(@class,'delete')] | //a[contains(text(),'Delete')]");
    private final By editButtons      = By.xpath("//button[contains(text(),'Edit') or contains(@class,'edit')] | //a[contains(text(),'Edit')]");
    private final By confirmDelete    = By.xpath("//button[contains(text(),'Confirm') or contains(text(),'Yes') or contains(text(),'OK')]");

    public FAQsPage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean isFaqsPageLoaded() {
        return driver.getCurrentUrl().contains("faq");
    }

    public void clickAddFaq() {
        WaitUtils.waitForClickable(driver, addFaqButton).click();
    }

    public void enterQuestion(String question) {
        WebElement field = WaitUtils.waitForVisible(driver, questionField);
        field.clear();
        field.sendKeys(question);
    }

    public void enterAnswer(String answer) {
        try {
            WebElement field = driver.findElement(answerField);
            field.clear();
            field.sendKeys(answer);
        } catch (Exception e) {
            System.out.println("Answer field not found.");
        }
    }

    public void clickSave() {
        WaitUtils.waitForClickable(driver, saveButton).click();
    }

    public void addFaq(String question, String answer) {
        clickAddFaq();
        enterQuestion(question);
        enterAnswer(answer);
        clickSave();
    }

    public int getFaqCount() {
        return driver.findElements(faqListRows).size();
    }

    public boolean isFaqInList(String question) {
        for (WebElement row : driver.findElements(faqListRows)) {
            if (row.getText().contains(question)) return true;
        }
        return false;
    }

    public void deleteFirstFaq() {
        List<WebElement> btns = driver.findElements(deleteButtons);
        if (!btns.isEmpty()) {
            btns.get(0).click();
            try { WaitUtils.waitForClickable(driver, confirmDelete).click(); } catch (Exception ignored) {}
        }
    }

    public void clickEditOnFaq(String question) {
        for (WebElement row : driver.findElements(faqListRows)) {
            if (row.getText().contains(question)) {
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
