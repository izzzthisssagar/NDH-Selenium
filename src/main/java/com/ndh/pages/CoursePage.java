package com.ndh.pages;

import com.ndh.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;

public class CoursePage {

    private WebDriver driver;

    // Course form
    private final By addCourseButton    = By.xpath("//button[contains(text(),'Add') or contains(text(),'New Course')] | //a[contains(@href,'create') or contains(text(),'Add')]");
    private final By courseTitleField   = By.xpath("//input[@name='title' or @name='course_title' or @placeholder[contains(.,'Title') or contains(.,'Course')]]");
    private final By courseDescField    = By.xpath("//textarea[@name='description']");
    private final By courseDurationField= By.xpath("//input[@name='duration']");
    private final By courseFeesField    = By.xpath("//input[@name='fees'] | //input[@name='price'] | //input[@name='fee']");
    private final By courseSaveButton   = By.xpath("//button[@type='submit'] | //button[contains(text(),'Save')]");

    // Course list
    private final By courseListRows     = By.cssSelector("table tbody tr, .course-item, [class*='course-card']");
    private final By deleteButtons      = By.xpath("//button[contains(text(),'Delete') or contains(@class,'delete')] | //a[contains(text(),'Delete')]");
    private final By editButtons        = By.xpath("//button[contains(text(),'Edit') or contains(@class,'edit')] | //a[contains(text(),'Edit')]");
    private final By confirmDelete      = By.xpath("//button[contains(text(),'Confirm') or contains(text(),'Yes') or contains(text(),'OK')]");

    // Batch form
    private final By addBatchButton     = By.xpath("//button[contains(text(),'Add Batch') or contains(text(),'New Batch')] | //a[contains(text(),'Add Batch') or contains(@href,'batch')]");
    private final By batchNameField     = By.xpath("//input[@name='batch_name'] | //input[@name='name'] | //input[@placeholder[contains(.,'Batch')]]");
    private final By batchStartDate     = By.xpath("//input[@name='start_date'] | //input[@type='date'][1]");
    private final By batchEndDate       = By.xpath("//input[@name='end_date'] | //input[@type='date'][2]");
    private final By batchSeatsField    = By.xpath("//input[@name='seats'] | //input[@name='capacity']");
    private final By batchSaveButton    = By.xpath("//button[@type='submit'] | //button[contains(text(),'Save')]");
    private final By batchListRows      = By.cssSelector(".batch-item, [class*='batch'], table tbody tr");

    // Enrollment
    private final By enrollButton       = By.xpath("//button[contains(text(),'Enroll') or contains(text(),'+') or contains(@class,'enroll')] | //a[contains(text(),'Enroll')]");
    private final By studentNameField   = By.xpath("//input[@name='student_name'] | //input[@name='name']");
    private final By studentEmailField  = By.xpath("//input[@name='email'] | //input[@type='email']");
    private final By studentPhoneField  = By.xpath("//input[@name='phone']");
    private final By enrollSaveButton   = By.xpath("//button[@type='submit'] | //button[contains(text(),'Enroll') or contains(text(),'Save')]");
    private final By enrollmentListRows = By.cssSelector(".enrollment-item, [class*='enrollment'], table tbody tr");

    // Shared
    private final By validationErrors   = By.cssSelector(".error, .invalid-feedback, .alert-danger, [class*='error']");
    private final By successMessage     = By.cssSelector(".alert-success, [class*='success']");

    public CoursePage(WebDriver driver) {
        this.driver = driver;
    }

    // ── Course CRUD ──

    public boolean isCoursePageLoaded() {
        return driver.getCurrentUrl().contains("course");
    }

    public void clickAddCourse() {
        WaitUtils.waitForClickable(driver, addCourseButton).click();
    }

    public void enterCourseTitle(String title) {
        WebElement field = WaitUtils.waitForVisible(driver, courseTitleField);
        field.clear();
        field.sendKeys(title);
    }

    public void enterCourseDescription(String desc) {
        try {
            WebElement field = driver.findElement(courseDescField);
            field.clear();
            field.sendKeys(desc);
        } catch (Exception e) { System.out.println("Course description field not found."); }
    }

    public void enterCourseFees(String fees) {
        try {
            WebElement field = driver.findElement(courseFeesField);
            field.clear();
            field.sendKeys(fees);
        } catch (Exception e) { System.out.println("Fees field not found."); }
    }

    public void saveForm() {
        WaitUtils.waitForClickable(driver, courseSaveButton).click();
    }

    public void addCourse(String title, String description, String fees) {
        clickAddCourse();
        enterCourseTitle(title);
        enterCourseDescription(description);
        enterCourseFees(fees);
        saveForm();
    }

    public int getCourseCount() {
        return driver.findElements(courseListRows).size();
    }

    public boolean isCourseInList(String title) {
        for (WebElement row : driver.findElements(courseListRows)) {
            if (row.getText().contains(title)) return true;
        }
        return false;
    }

    public void deleteFirstCourse() {
        List<WebElement> btns = driver.findElements(deleteButtons);
        if (!btns.isEmpty()) {
            btns.get(0).click();
            try { WaitUtils.waitForClickable(driver, confirmDelete).click(); } catch (Exception ignored) {}
        }
    }

    public void clickEditOnCourse(String title) {
        for (WebElement row : driver.findElements(courseListRows)) {
            if (row.getText().contains(title)) {
                row.findElement(By.xpath(".//button[contains(text(),'Edit')] | .//a[contains(text(),'Edit')]")).click();
                return;
            }
        }
    }

    // ── Batch ──

    public void clickAddBatch() {
        WaitUtils.waitForClickable(driver, addBatchButton).click();
    }

    public void enterBatchName(String name) {
        try {
            WebElement field = WaitUtils.waitForVisible(driver, batchNameField);
            field.clear();
            field.sendKeys(name);
        } catch (Exception e) { System.out.println("Batch name field not found."); }
    }

    public void enterBatchSeats(String seats) {
        try {
            WebElement field = driver.findElement(batchSeatsField);
            field.clear();
            field.sendKeys(seats);
        } catch (Exception e) { System.out.println("Seats field not found."); }
    }

    public void addBatch(String batchName, String seats) {
        clickAddBatch();
        enterBatchName(batchName);
        enterBatchSeats(seats);
        saveForm();
    }

    public int getBatchCount() {
        return driver.findElements(batchListRows).size();
    }

    // ── Enrollment ──

    public boolean isEnrollButtonVisible() {
        try { return driver.findElement(enrollButton).isDisplayed(); } catch (Exception e) { return false; }
    }

    public void clickEnroll() {
        WaitUtils.waitForClickable(driver, enrollButton).click();
    }

    public void enterStudentName(String name) {
        try {
            WebElement field = WaitUtils.waitForVisible(driver, studentNameField);
            field.clear();
            field.sendKeys(name);
        } catch (Exception e) { System.out.println("Student name field not found."); }
    }

    public void enterStudentEmail(String email) {
        try {
            WebElement field = driver.findElement(studentEmailField);
            field.clear();
            field.sendKeys(email);
        } catch (Exception e) { System.out.println("Student email field not found."); }
    }

    public void enrollStudent(String name, String email) {
        clickEnroll();
        enterStudentName(name);
        enterStudentEmail(email);
        saveForm();
    }

    public int getEnrollmentCount() {
        return driver.findElements(enrollmentListRows).size();
    }

    // ── Verifications ──

    public boolean isValidationErrorDisplayed() {
        try { return !driver.findElements(validationErrors).isEmpty(); } catch (Exception e) { return false; }
    }

    public boolean isSuccessMessageDisplayed() {
        try { return WaitUtils.waitForVisible(driver, successMessage).isDisplayed(); } catch (Exception e) { return false; }
    }
}
