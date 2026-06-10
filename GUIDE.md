# NDH Selenium Automation — Complete Beginner's Guide

---

## TABLE OF CONTENTS

1. [What is Automation Testing?](#1-what-is-automation-testing)
2. [What is Selenium?](#2-what-is-selenium)
3. [Why Selenium for This Project?](#3-why-selenium-for-this-project)
4. [How Selenium Works — The Big Picture](#4-how-selenium-works--the-big-picture)
5. [Tools in This Project and Why Each One Exists](#5-tools-in-this-project-and-why-each-one-exists)
6. [Project Structure — Every File Explained](#6-project-structure--every-file-explained)
7. [Maven — Dependency Manager](#7-maven--dependency-manager)
8. [WebDriver — The Browser Controller](#8-webdriver--the-browser-controller)
9. [Locators — How to Find Elements on a Page](#9-locators--how-to-find-elements-on-a-page)
10. [Waits — Handling Page Load Timing](#10-waits--handling-page-load-timing)
11. [Page Object Model — The Design Pattern](#11-page-object-model--the-design-pattern)
12. [TestNG — The Test Framework](#12-testng--the-test-framework)
13. [Assertions — How Tests Pass or Fail](#13-assertions--how-tests-pass-or-fail)
14. [Testing Techniques Used in This Project](#14-testing-techniques-used-in-this-project)
15. [Setup — Do This Before Running Anything](#15-setup--do-this-before-running-anything)
16. [How to Fix Locators (Most Important Step)](#16-how-to-fix-locators-most-important-step)
17. [Running Tests](#17-running-tests)
18. [Reading Test Results](#18-reading-test-results)
19. [What Happens When a Test Runs — Step by Step](#19-what-happens-when-a-test-runs--step-by-step)
20. [Common Errors and How to Fix Them](#20-common-errors-and-how-to-fix-them)
21. [Manual QA vs Automation QA](#21-manual-qa-vs-automation-qa)
22. [How Real Companies Use Automation](#22-how-real-companies-use-automation)
23. [Glossary — All Terms Explained](#23-glossary--all-terms-explained)
24. [Git — Version Control Explained](#24-git--version-control-explained)
25. [GitHub — Sharing and Storing Code Online](#25-github--sharing-and-storing-code-online)
26. [Security — Why We Never Commit Credentials](#26-security--why-we-never-commit-credentials)
27. [config.properties, .gitignore, and .example — All Three Explained](#27-configproperties-gitignore-and-example--all-three-explained)
28. [Environment Variables — What, Why, and How](#28-environment-variables--what-why-and-how)
29. [CI/CD — What Happens After You Push to GitHub](#29-cicd--what-happens-after-you-push-to-github)
30. [The Full Real-World Workflow — Day to Day](#30-the-full-real-world-workflow--day-to-day)

---

## 1. What is Automation Testing?

When you test a website manually, you:
- Open the browser
- Type in a username and password
- Click the login button
- Check if the dashboard loaded
- Write the result in Excel

This takes time. And if someone changes the code, you have to do it all again — every single test, every single time.

**Automation testing** means writing code that does all of that for you. You write it once, and you can run it a thousand times without touching the keyboard.

### Manual vs Automated — Real Example

| Action | Manual (you do it) | Automated (code does it) |
|--------|-------------------|--------------------------|
| Login with correct password | 2 minutes | 3 seconds |
| Test 20 wrong password combos | 40 minutes | 1 minute |
| Re-test after a bug fix | 40 minutes again | 1 minute again |
| Run overnight while you sleep | Not possible | Possible |

### What automation does NOT replace
Automation is great for repetitive, predictable tests. But it does NOT replace:
- Exploratory testing (randomly trying things to find unknown bugs)
- UI aesthetics (does it look good?)
- First-time test case design (you still need to think of what to test)

---

## 2. What is Selenium?

Selenium is an **open-source tool** that lets you control a real web browser using code.

When your Java code says:
```java
driver.findElement(By.name("email")).sendKeys("admin@ndh.com");
```

Selenium literally opens Chrome, finds the email input field, and types those characters — exactly like a human would.

### Selenium's History
- Created at ThoughtWorks in 2004 by Jason Huggins
- Now maintained by the **Selenium Project** under the W3C standard
- The current version is **Selenium 4** (which this project uses)
- Supports Chrome, Firefox, Edge, Safari, Opera

### What Selenium Can Do
- Open and close browsers
- Navigate to URLs
- Find elements (buttons, inputs, links, text)
- Click, type, scroll, drag and drop
- Handle dropdowns, alerts, pop-ups, iframes
- Take screenshots
- Execute JavaScript in the browser
- Run tests in multiple browsers (cross-browser testing)

### What Selenium CANNOT Do
- Test mobile apps natively (use Appium for that)
- Perform API testing (use REST Assured for that)
- Visual/pixel comparison (use Applitools or similar)
- Load/performance testing (use JMeter for that)

---

## 3. Why Selenium for This Project?

The NDH admin panel is a **web application**. Every module (Blogs, Team, Projects, etc.) is a web page. Selenium is the standard industry tool for automating web application testing.

**Why Java specifically?**
- Java is the most widely used language for Selenium in companies
- Strong typing means fewer bugs in test code
- Huge ecosystem of libraries (TestNG, Maven, ExtentReports)
- Most QA job postings require Java + Selenium

**Why not Cypress or Playwright?**
Those are also good tools, but they use JavaScript. Since you are learning Selenium in Java, this project follows that path. The concepts you learn here (locators, waits, POM, assertions) apply to all tools.

---

## 4. How Selenium Works — The Big Picture

```
Your Java Code
      ↓
  Selenium WebDriver (Java library)
      ↓
  ChromeDriver (bridge between Selenium and Chrome)
      ↓
  Google Chrome (real browser)
      ↓
  NDH Admin Panel Website
```

When you write `driver.findElement(By.id("username"))`, here is the actual chain:

1. Your Java code calls Selenium's API
2. Selenium sends an HTTP request to ChromeDriver (running as a local server on your machine)
3. ChromeDriver translates it into Chrome DevTools Protocol commands
4. Chrome executes the command on the actual webpage
5. Chrome sends the result back through ChromeDriver back to your code

This is why Selenium opens a **real Chrome browser** — it is literally controlling the browser, not simulating it.

---

## 5. Tools in This Project and Why Each One Exists

| Tool | What it is | Why we use it |
|------|-----------|---------------|
| **Selenium WebDriver** | Browser automation library | Controls Chrome to test the NDH admin panel |
| **Java** | Programming language | Write test logic in Java |
| **Maven** | Build and dependency manager | Downloads libraries, compiles code, runs tests |
| **TestNG** | Test framework | Organizes tests, runs them, generates results |
| **WebDriverManager** | Driver auto-installer | Auto-downloads the correct ChromeDriver — no manual setup |
| **ExtentReports** | HTML report generator | Creates beautiful test reports with charts |
| **Apache Commons IO** | File utility library | Helps save screenshots to disk |

---

## 6. Project Structure — Every File Explained

```
NDH-Selenium/
│
├── pom.xml
│     What: Maven configuration file
│     Why:  Lists all libraries the project needs
│     When: Maven reads this to download Selenium, TestNG, etc.
│
├── src/main/java/com/ndh/
│   │
│   ├── base/
│   │   └── BaseTest.java
│   │         What: Parent class that every test class extends
│   │         Why:  Opens browser before each test, closes after
│   │               Takes screenshot on test failure automatically
│   │         Rule: Never put test logic here — only setup/teardown
│   │
│   ├── config/
│   │   └── ConfigReader.java
│   │         What: Reads values from config.properties file
│   │         Why:  Keeps URLs and passwords out of test code
│   │               If URL changes, you update ONE file, not 30 tests
│   │
│   ├── pages/                        ← PAGE OBJECT MODEL
│   │   ├── LoginPage.java
│   │   ├── DashboardPage.java
│   │   ├── BlogsPage.java
│   │   ├── TeamPage.java
│   │   ├── PartnersPage.java
│   │   ├── ProjectsPage.java
│   │   ├── ServicesPage.java
│   │   ├── CareersPage.java
│   │   ├── ApplicationsPage.java
│   │   ├── FAQsPage.java
│   │   ├── TestimonialsPage.java
│   │   ├── ContactPage.java
│   │   ├── StatsPage.java
│   │   ├── SiteContentPage.java
│   │   └── CoursePage.java
│   │         What: One Java class for each page/section of the admin panel
│   │         Why:  Separates WHAT the page has (locators) from
│   │               WHAT tests do (test logic). Reusable across tests.
│   │
│   └── utils/
│       ├── DriverManager.java
│       │     What: Creates and manages the WebDriver (browser) instance
│       │     Why:  Uses ThreadLocal so parallel tests don't share browsers
│       │
│       ├── WaitUtils.java
│       │     What: Helper methods for waiting on page elements
│       │     Why:  Web pages load at different speeds — waits prevent
│       │           "element not found" failures
│       │
│       └── ScreenshotUtils.java
│             What: Captures and saves a screenshot as a PNG file
│             Why:  Automatically called on test failure so you can see
│                   exactly what the browser looked like when it broke
│
├── src/test/java/com/ndh/tests/
│   ├── LoginTest.java
│   ├── DashboardTest.java
│   ├── BlogsTest.java
│   ├── TeamTest.java
│   ├── PartnersTest.java
│   ├── ProjectsTest.java
│   ├── ServicesTest.java
│   ├── CareersTest.java
│   ├── ApplicationsTest.java
│   ├── FAQsTest.java
│   ├── TestimonialsTest.java
│   ├── ContactTest.java
│   ├── StatsTest.java
│   ├── SiteContentTest.java
│   └── CourseTest.java
│         What: The actual test cases written in Java
│         Why:  Each file covers one module — matches the Excel test sheets
│         Rule: No locators here. Call page methods only.
│
├── src/test/resources/
│   ├── config.properties
│   │     What: Configuration file with URLs, credentials, timeouts
│   │     Why:  One place to change environment — no code editing needed
│   │     IMPORTANT: Fill in your real admin username and password here
│   │
│   └── testng.xml
│         What: TestNG suite file — defines which tests run and in what order
│         Why:  Lets you run "smoke only" or "full regression" with one command
│
├── screenshots/
│     What: Auto-created folder where failed test screenshots are saved
│
└── reports/
      What: Folder for HTML test reports (when ExtentReports is wired up)
```

---

## 7. Maven — Dependency Manager

Maven is a tool that manages your project's **dependencies** (libraries) and **builds** your code.

### The Problem Maven Solves
Without Maven, to use Selenium you would:
1. Go to selenium.dev
2. Download selenium-java-4.18.1.jar
3. Go to testng.org, download testng-7.9.0.jar
4. Download 10 more dependency jars manually
5. Add all of them to your project classpath

With Maven, you just write in `pom.xml`:
```xml
<dependency>
    <groupId>org.seleniumhq.selenium</groupId>
    <artifactId>selenium-java</artifactId>
    <version>4.18.1</version>
</dependency>
```
And Maven downloads everything automatically — including all the libraries that Selenium itself depends on.

### Key Maven Commands
```bash
mvn test              # compile + run all tests
mvn compile           # compile code only (no tests)
mvn clean             # delete compiled files (target/ folder)
mvn clean test        # delete old files then compile and run tests fresh
```

### pom.xml Structure
```xml
<project>
  <groupId>com.ndh</groupId>       ← your company/package name
  <artifactId>NDH-Selenium</artifactId>  ← project name
  <version>1.0</version>

  <dependencies>
    <!-- libraries go here -->
  </dependencies>

  <build>
    <plugins>
      <!-- maven-surefire-plugin runs TestNG tests -->
    </plugins>
  </build>
</project>
```

---

## 8. WebDriver — The Browser Controller

`WebDriver` is the **interface** (think: a set of rules/methods) that Selenium defines to control browsers.

`ChromeDriver` is the **concrete implementation** of that interface for Chrome specifically.

```java
WebDriver driver = new ChromeDriver();  // opens Chrome
driver.get("https://ndhtechnologies.com");   // navigates
driver.findElement(By.id("username"));       // finds element
driver.quit();                               // closes Chrome
```

### WebDriverManager
Normally, you would have to manually download `chromedriver.exe` from Google and make sure the version matches your Chrome version. This is fragile — Chrome auto-updates but chromedriver does not.

`WebDriverManager` solves this:
```java
WebDriverManager.chromedriver().setup();  // downloads correct version automatically
```
This single line checks your Chrome version and downloads the matching chromedriver. You never manage driver files manually again.

### ThreadLocal Driver
In `DriverManager.java`, the driver is stored in a `ThreadLocal`:
```java
private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();
```
**Why:** If you ever run tests in parallel (multiple tests at the same time), each test thread gets its own separate browser instance. Without ThreadLocal, two tests would share one browser and interfere with each other — one test logging in while another is on a different page.

---

## 9. Locators — How to Find Elements on a Page

A **locator** tells Selenium where to find a specific element (button, input field, link, etc.) on the page.

Think of locators like GPS coordinates for HTML elements.

### The 4 Main Locator Types

#### 1. By.id  — Best choice when available
```java
driver.findElement(By.id("username"))
```
HTML that matches: `<input id="username" ...>`

Every `id` is supposed to be unique on a page — makes this the most reliable locator.

#### 2. By.name  — Great for form fields
```java
driver.findElement(By.name("email"))
```
HTML that matches: `<input name="email" ...>`

#### 3. By.cssSelector  — Flexible and fast
```java
driver.findElement(By.cssSelector(".login-btn"))          // by class
driver.findElement(By.cssSelector("button[type='submit']"))  // by attribute
driver.findElement(By.cssSelector("#form input"))           // parent → child
```
CSS selectors are the same syntax used in stylesheets. Fast and widely used in industry.

#### 4. By.xpath  — Most powerful, use as last resort
```java
driver.findElement(By.xpath("//button[contains(text(),'Login')]"))
driver.findElement(By.xpath("//input[@name='email']"))
driver.findElement(By.xpath("//div[@class='card']//h2"))
```
XPath can traverse the entire HTML tree. Use when id/name/css are not available. Slower than CSS.

### Locator Priority — Use This Order
```
1st: By.id          → most stable, fastest
2nd: By.name        → good for form fields
3rd: By.cssSelector → flexible, good performance
4th: By.xpath       → use only when others don't work
NEVER: By.className → too fragile, classes change often
NEVER: By.tagName   → too broad, matches many elements
```

### How to Find the Right Locator
1. Open Chrome → go to the admin page you want to test
2. Right-click the element (button/field/link) → click **Inspect**
3. The DevTools panel opens with that element's HTML highlighted
4. Look for `id`, `name`, or unique `class` attributes

```html
<!-- Example: login form HTML -->
<input type="email" name="email" id="loginEmail" class="form-control">
<input type="password" name="password" id="loginPassword">
<button type="submit" class="btn btn-primary">Login</button>
```

From this HTML:
- Username field: `By.id("loginEmail")` or `By.name("email")`
- Password field: `By.id("loginPassword")` or `By.name("password")`
- Button: `By.cssSelector("button[type='submit']")`

### Important: Update Locators Before Running Tests
The locators written in the Page classes are educated guesses based on common patterns. You MUST inspect the actual NDH admin HTML and update them.

This is normal — locator writing is a core QA automation skill.

---

## 10. Waits — Handling Page Load Timing

This is the #1 cause of flaky (unreliable) tests. A test fails not because the feature is broken, but because Selenium tried to click a button before the page finished loading.

### The Problem
```
Selenium: "Click the Save button"
Browser: "The page is still loading... Save button not in DOM yet"
Selenium: "NoSuchElementException — test FAILED"
```

### The Wrong Solution — Thread.sleep()
```java
Thread.sleep(3000);  // wait 3 seconds
driver.findElement(By.id("saveBtn")).click();
```
This is **terrible** because:
- If the page loads in 0.5 seconds, you still wait 3 full seconds — wasteful
- If the page takes 4 seconds (slow network), it still fails — unreliable
- **Never use Thread.sleep() in real test code**

### The Three Types of Waits

#### Implicit Wait — Set once, applies everywhere
```java
driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
```
Tells Selenium: "If you can't find an element, wait up to 10 seconds before giving up."
Set once in DriverManager — applies to every `findElement` call automatically.

**Limitation:** Does not work for conditions (like "wait until text changes"). Only waits for the element to appear in the DOM.

#### Explicit Wait — Wait for a specific condition on a specific element
```java
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
WebElement button = wait.until(ExpectedConditions.elementToBeClickable(By.id("saveBtn")));
button.click();
```
This says: "Wait up to 15 seconds specifically for this button to become clickable."

Much smarter than implicit wait because you define exactly what condition to wait for.

**Common ExpectedConditions:**
```java
ExpectedConditions.visibilityOfElementLocated(locator)   // element visible on screen
ExpectedConditions.elementToBeClickable(locator)         // visible AND enabled
ExpectedConditions.textToBePresentInElement(element, text) // specific text present
ExpectedConditions.urlContains("dashboard")              // URL changed
ExpectedConditions.invisibilityOfElementLocated(locator) // element disappeared (spinner gone)
ExpectedConditions.presenceOfElementLocated(locator)     // exists in DOM (not necessarily visible)
```

#### Fluent Wait — Advanced with polling interval
```java
Wait<WebDriver> wait = new FluentWait<>(driver)
    .withTimeout(Duration.ofSeconds(30))
    .pollingEvery(Duration.ofSeconds(2))
    .ignoring(NoSuchElementException.class);
```
Checks every 2 seconds for up to 30 seconds. Ignores `NoSuchElementException` while waiting. Good for elements that appear/disappear dynamically.

### Rule in This Project
`WaitUtils.java` wraps explicit waits. Always use `WaitUtils.waitForVisible()` or `WaitUtils.waitForClickable()` instead of `driver.findElement()` directly when timing matters.

---

## 11. Page Object Model — The Design Pattern

**Page Object Model (POM)** is a design pattern where you create one Java class for each page (or section) of the application.

### Without POM — The Problem
```java
// Test 1: Login test
driver.findElement(By.name("email")).sendKeys("admin@ndh.com");
driver.findElement(By.name("password")).sendKeys("pass123");
driver.findElement(By.cssSelector("button[type='submit']")).click();

// Test 2: Dashboard test (also needs to login first)
driver.findElement(By.name("email")).sendKeys("admin@ndh.com");
driver.findElement(By.name("password")).sendKeys("pass123");
driver.findElement(By.cssSelector("button[type='submit']")).click();

// Test 3: Blogs test (also needs to login first)
driver.findElement(By.name("email")).sendKeys("admin@ndh.com");
driver.findElement(By.name("password")).sendKeys("pass123");
driver.findElement(By.cssSelector("button[type='submit']")).click();
```
If the submit button's CSS changes from `button[type='submit']` to `button.login-btn`, you have to find and update every single test file. With 15 modules and 100 tests — this is a maintenance nightmare.

### With POM — The Solution

**LoginPage.java** (the page class):
```java
public class LoginPage {
    // Locators defined ONCE here
    private final By emailField  = By.name("email");
    private final By passField   = By.name("password");
    private final By loginButton = By.cssSelector("button[type='submit']");

    public void loginWithCredentials(String email, String password) {
        driver.findElement(emailField).sendKeys(email);
        driver.findElement(passField).sendKeys(password);
        driver.findElement(loginButton).click();
    }
}
```

**LoginTest.java** (the test class):
```java
LoginPage loginPage = new LoginPage(driver);
loginPage.loginWithCredentials("admin@ndh.com", "pass123");
```

**DashboardTest.java** (also uses LoginPage):
```java
LoginPage loginPage = new LoginPage(driver);
loginPage.loginWithCredentials("admin@ndh.com", "pass123");
```

Now if the button CSS changes, you fix it in **one place** — `LoginPage.java`. All 100 tests automatically use the updated locator.

### POM Rules
- Page classes go in `pages/` folder
- Test classes go in `tests/` folder
- Page classes hold: locators + action methods + verification methods
- Test classes hold: test scenarios and assertions ONLY
- Tests should never reference `By.id(...)` or HTML directly — only call page methods

### What Each Part of a Page Class Does
```java
public class LoginPage {

    private WebDriver driver;  // receives browser from constructor

    // ─── LOCATORS ─── (HTML element finders)
    private final By usernameField = By.name("email");
    private final By loginButton   = By.cssSelector("button[type='submit']");

    // ─── CONSTRUCTOR ─── (receives driver from the test)
    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    // ─── ACTION METHODS ─── (what you can do on this page)
    public void enterUsername(String username) {
        driver.findElement(usernameField).sendKeys(username);
    }

    public void clickLogin() {
        driver.findElement(loginButton).click();
    }

    // ─── VERIFICATION METHODS ─── (check what happened)
    public boolean isDashboardDisplayed() {
        return driver.getCurrentUrl().contains("dashboard");
    }
}
```

---

## 12. TestNG — The Test Framework

**TestNG** (Test Next Generation) is the framework that organizes and runs your tests.

### Why TestNG over JUnit?
Both work with Selenium. TestNG has more features for QA:
- `@BeforeMethod` / `@AfterMethod` hooks
- Test **groups** (smoke, regression, security)
- Data providers (run same test with different data)
- Built-in parallel execution
- Better HTML reports

### TestNG Annotations Explained

```java
@BeforeSuite    // runs ONCE before the entire test suite starts
@BeforeClass    // runs ONCE before all tests in this class
@BeforeMethod   // runs before EACH @Test method ← most used
@Test           // marks a method as a test case
@AfterMethod    // runs after EACH @Test method ← most used
@AfterClass     // runs ONCE after all tests in this class
@AfterSuite     // runs ONCE after the entire suite finishes
```

### How Annotations Work in This Project

```
@BeforeSuite
    └── (not used)

@BeforeMethod in BaseTest
    └── Opens browser, initializes WebDriver

@BeforeMethod in DashboardTest (overrides BaseTest's)
    └── Opens browser + ALSO logs into admin

@Test
    └── Your actual test case runs here

@AfterMethod in BaseTest
    └── Takes screenshot if test failed
    └── Closes browser

@AfterSuite
    └── (not used yet — would generate final report)
```

### The @Test Annotation Parameters
```java
@Test(
    groups = {"smoke", "login"},      // which group(s) this test belongs to
    description = "Verify valid login redirects to dashboard",  // what this test checks
    priority = 1,                     // run order (lower number = runs first)
    enabled = true,                   // set to false to skip this test
    dependsOnMethods = {"testLogin"}  // only run after testLogin passes
)
public void testDashboardAfterLogin() { ... }
```

### testng.xml — The Test Suite Configuration
```xml
<suite name="NDH Admin Suite">
    <test name="Smoke Tests">
        <groups>
            <run>
                <include name="smoke"/>  <!-- only run tests tagged @Test(groups="smoke") -->
            </run>
        </groups>
        <classes>
            <class name="com.ndh.tests.LoginTest"/>
        </classes>
    </test>
</suite>
```

---

## 13. Assertions — How Tests Pass or Fail

An **assertion** is how a test verifies that the expected result matches the actual result.

If the assertion passes → test is marked **PASS**
If the assertion fails → test is marked **FAIL** and throws an exception (test stops)

### Assert Methods

```java
// assertTrue — pass if condition is true
Assert.assertTrue(loginPage.isDashboardDisplayed(),
    "Should be on dashboard after login.");

// assertFalse — pass if condition is false
Assert.assertFalse(loginPage.isLoginPageDisplayed(),
    "Should NOT be on login page after successful login.");

// assertEquals — pass if two values are equal
Assert.assertEquals(blogCount, 5,
    "Expected 5 blogs but found: " + blogCount);

// assertNotEquals — pass if two values are NOT equal
Assert.assertNotEquals(driver.getCurrentUrl(), "about:blank",
    "Page should have navigated somewhere.");

// assertNotNull — pass if value is not null
Assert.assertNotNull(driver.findElement(By.id("logo")),
    "Logo element should exist on the page.");
```

### The Second Parameter — The Error Message
Always provide a helpful message:
```java
// BAD — no message, hard to debug when it fails
Assert.assertTrue(loginPage.isDashboardDisplayed());

// GOOD — message tells you exactly what went wrong
Assert.assertTrue(loginPage.isDashboardDisplayed(),
    "Expected dashboard URL after login. Current URL: " + driver.getCurrentUrl());
```

When the test fails, TestNG shows that message in the report. Without it, you just see "AssertionError" with no context.

---

## 14. Testing Techniques Used in This Project

Every test in this project uses one of five techniques. These come from your Excel test cases.

### ECP — Equivalence Class Partitioning

**What:** Divide inputs into groups (partitions) where all values in the group behave the same way. Test one value from each group.

**Example — Blog title field:**
```
Valid partition:   "My Blog"     → 3 to 100 chars → test ONE value: "Test Blog"
Invalid partition: ""            → empty          → test ONE value: ""
Invalid partition: "AB"          → below 3 chars  → test ONE value: "AB"
Invalid partition: "A" × 300    → over 100 chars  → test ONE value: 300 A's
```

Why not test every possible value? Because "Test Blog 1" and "Test Blog 2" will behave identically — no point testing both. Test ONE representative from each class.

```java
@Test(description = "ECP - Valid: Blog title saves correctly")
public void testBlogValidTitle() { ... }

@Test(description = "ECP - Invalid: Empty title shows validation error")
public void testBlogEmptyTitle() { ... }
```

### BVA — Boundary Value Analysis

**What:** Bugs love boundaries. Test the exact minimum, maximum, one below minimum, and one above maximum.

**Example — Blog title (3 to 100 chars):**
```
Min - 1 = 2 chars  → should FAIL  ← BVA test
Min     = 3 chars  → should PASS  ← BVA test
Max     = 100 chars → should PASS  ← BVA test
Max + 1 = 101 chars → should FAIL  ← BVA test
```

Why? Because developers often write code like `if (length > 3)` when they meant `if (length >= 3)` — an off-by-one error. BVA catches that.

```java
@Test(description = "BVA - Title Min Boundary: 3 chars should save")
public void testTitleAtMin() { ... }

@Test(description = "BVA - Title Below Min: 2 chars should fail")
public void testTitleBelowMin() { ... }
```

### DT — Decision Table

**What:** When multiple conditions affect the outcome, create a table of all combinations.

**Example — Blog form (Title, Content, Image):**

| Title | Content | Image | Expected Result |
|-------|---------|-------|-----------------|
| ✓ filled | ✓ filled | ✓ uploaded | SAVE SUCCESS |
| ✗ empty | ✓ filled | ✓ uploaded | VALIDATION ERROR: title |
| ✓ filled | ✗ empty | ✓ uploaded | VALIDATION ERROR: content |
| ✗ empty | ✗ empty | ✗ none | VALIDATION ERRORS: all |

```java
@Test(description = "DT - Title+Content+Image all empty")
public void testAllFieldsEmpty() { ... }

@Test(description = "DT - Title only filled, content empty")
public void testOnlyTitleFilled() { ... }
```

### ST — State Transition

**What:** Test that the system moves correctly between states.

**Example — Blog lifecycle:**
```
[Not Exists] → Create → [Exists in List]
[Exists]     → Edit   → [Exists with Updated Data]
[Exists]     → Delete → [Not Exists]
[Admin Save] → Publish→ [Visible on Live Site]
```

```java
@Test(description = "ST - Create: Blog appears in list after save")
public void testCreateBlogAppearsInList() { ... }

@Test(description = "ST - Delete: Blog removed from list after delete")
public void testDeleteRemovesBlog() { ... }

@Test(description = "ST - Publish: Blog visible on live site after admin save")
public void testBlogVisibleOnLiveSite() { ... }
```

### EG — Error Guessing

**What:** Use your experience and intuition to guess where bugs might hide. There are no rules — think like an attacker or a careless user.

**Examples:**
```
- What if I type <script>alert('xss')</script> in the title?
- What if I paste 5000 characters?
- What if I click Submit twice rapidly?
- What if I go back/forward in the browser?
- What if I enter ' OR 1=1-- in the email field?
- What if I upload a .exe file as an image?
```

```java
@Test(description = "EG - XSS: Script tag in title should not execute")
public void testXssInTitle() { ... }

@Test(description = "EG - SQL Injection in login username field")
public void testSqlInjectionLogin() { ... }
```

---

## 15. Setup — Do This Before Running Anything

### Step 1 — Check Java is installed
```bash
java -version
# Output should show: java version "11.x.x" or higher
```
If not installed: download JDK 11+ from adoptium.net (free)

### Step 2 — Check Maven is installed
```bash
mvn -version
# Output: Apache Maven 3.x.x
```
If not installed: download from maven.apache.org

### Step 3 — Install IntelliJ IDEA
- Download **Community Edition** (free) from jetbrains.com/idea
- Community Edition supports Java and Maven fully

### Step 4 — Open the Project in IntelliJ
1. Open IntelliJ → **File → Open**
2. Navigate to `/Users/sajanathapa/Desktop/NDH/NDH-Selenium`
3. Click **Open**
4. IntelliJ detects `pom.xml` and asks "Open as Maven Project?" → click **Yes**
5. Wait for the bottom progress bar to finish (Maven downloading dependencies)

### Step 5 — Add Your Credentials
Open `src/test/resources/config.properties`:
```properties
admin.username=YOUR_ACTUAL_USERNAME
admin.password=YOUR_ACTUAL_PASSWORD
```
Replace `YOUR_ACTUAL_USERNAME` and `YOUR_ACTUAL_PASSWORD` with the real NDH admin credentials.

### Step 6 — Verify Chrome is Installed
WebDriverManager downloads ChromeDriver automatically, but you still need Chrome browser installed on your Mac. Check: open Chrome → it should open normally.

---

## 16. How to Fix Locators (Most Important Step)

The locators written in the Page classes are reasonable guesses — but they must be verified against the real NDH HTML before running tests. **This is normal and expected in real QA work.**

### The Process

**1. Open the admin page in Chrome**

Go to `https://www.ndhtechnologies.com/admin/login`

**2. Right-click the element you want to locate → Inspect**

The DevTools panel opens with that element highlighted in the HTML.

**3. Read the HTML attributes**

```html
<!-- What you see in DevTools: -->
<input 
  type="email" 
  name="email" 
  id="loginEmail" 
  class="form-control input-field"
  placeholder="Enter your email"
>
```

**4. Choose the best locator**
- Has `id` → use `By.id("loginEmail")` ← best
- Has `name` → use `By.name("email")` ← second best
- No id/name → use `By.cssSelector(".form-control.input-field")` or attribute: `By.cssSelector("input[placeholder='Enter your email']")`

**5. Update the Page class**

Open `LoginPage.java`, find the locator line, update it:
```java
// Before (guess):
private final By usernameField = By.name("email");

// After (verified from real HTML):
private final By usernameField = By.id("loginEmail");
```

### How to Verify a Locator Without Running the Full Test

In Chrome DevTools, press **Ctrl+F** (or **Cmd+F** on Mac) while in the Elements tab.

A search box appears. Type your CSS selector or XPath:
- Type `#loginEmail` to test `By.id("loginEmail")`
- Type `input[name='email']` to test `By.cssSelector("input[name='email']")`
- Type `//input[@name='email']` to test an XPath

DevTools highlights matching elements. If **1 of 1** is shown, your locator is unique and correct. If **3 of 5** is shown, your locator is too broad and will click the wrong element.

---

## 17. Running Tests

### From IntelliJ (Easiest for Beginners)
1. Open any test file (e.g. `LoginTest.java`)
2. Right-click anywhere inside the file → **Run 'LoginTest'**
3. IntelliJ opens a Run window at the bottom showing results

**Run a single test method:**
Right-click the method name → Run

**Run a specific class:**
Right-click the class name → Run

### From Terminal
```bash
# Navigate to project folder first
cd /Users/sajanathapa/Desktop/NDH/NDH-Selenium

# Run all tests
mvn test

# Run only smoke tests (quick — critical tests only)
mvn test -Dgroups=smoke

# Run only security tests
mvn test -Dgroups=security

# Run one test class only
mvn -Dtest=LoginTest test

# Run two test classes
mvn -Dtest=LoginTest,BlogsTest test

# Run a specific test method
mvn -Dtest=LoginTest#testValidLogin test

# Clean compiled files then run tests fresh
mvn clean test
```

---

## 18. Reading Test Results

### In IntelliJ
After running, the Run panel at the bottom shows:
```
✓ LoginTest                    (green = all passed)
  ✓ testValidLogin
  ✓ testInvalidPassword
  ✗ testEmptyCredentials       (red = failed)
    → AssertionError: Should stay on login page. Current URL: /dashboard
```

Click any failed test to see the error message and stack trace.

### In Terminal
```
Tests run: 7, Failures: 1, Errors: 0, Skipped: 0

FAILED: testEmptyCredentials
java.lang.AssertionError: Should stay on login page. Current URL: .../dashboard
```

### Test Result Statuses
| Status | Meaning |
|--------|---------|
| PASS | Test ran, assertion passed — feature works as expected |
| FAIL | Test ran, assertion failed — feature does NOT work as expected → BUG |
| ERROR | Test crashed before assertion — usually a locator or timing issue |
| SKIP | Test did not run — marked as disabled or dependency failed |

### Screenshots on Failure
When any test fails, `ScreenshotUtils.java` automatically saves a PNG in the `screenshots/` folder.

Filename format: `testMethodName_20260610_143022.png`

Open this file to see exactly what the browser looked like at the moment of failure.

---

## 19. What Happens When a Test Runs — Step by Step

Let's trace `testValidLogin()` in `LoginTest.java` from start to finish:

```
Step 1: TestNG calls @BeforeMethod in BaseTest
        → DriverManager.initDriver() runs
        → WebDriverManager.chromedriver().setup()
          → Checks your Chrome version
          → Downloads matching ChromeDriver if not cached
        → new ChromeDriver(options) runs
          → Chrome browser opens on your screen
        → driver.manage().timeouts().implicitlyWait(10 seconds) set
        → BaseTest.driver = the Chrome browser

Step 2: @BeforeMethod in DashboardTest overrides BaseTest
        (LoginTest uses BaseTest directly — so BaseTest's BeforeMethod runs)

Step 3: TestNG calls testValidLogin() method
        → new LoginPage(driver) created
          → No browser action yet, just stores the driver reference

        → loginPage.loginWithValidCredentials() called
          → opens config.properties, reads admin.url
          → driver.get("https://www.ndhtechnologies.com/admin/login")
            → Chrome navigates to the login page
          → WaitUtils.waitForVisible(driver, usernameField)
            → WebDriverWait waits up to 15 seconds for the email field to appear
            → Field found — returns the WebElement
          → field.clear() — clears any existing text
          → field.sendKeys("admin@example.com")
            → Chrome types the email into the field
          → driver.findElement(passwordField).sendKeys("password123")
            → Chrome types the password
          → WaitUtils.waitForClickable(driver, loginButton).click()
            → Waits for button to be clickable, then clicks it
            → Chrome submits the login form
          → Browser redirects to /admin/dashboard

        → loginPage.isDashboardDisplayed() called
          → WaitUtils.waitForUrlContains(driver, "dashboard")
          → WebDriverWait checks every 500ms if URL contains "dashboard"
          → URL now is: .../admin/dashboard ← contains "dashboard" = true
          → returns true

Step 4: Assert.assertTrue(true, "message")
        → true is true → PASS

Step 5: TestNG calls @AfterMethod in BaseTest
        → result.getStatus() == ITestResult.SUCCESS (not failure)
        → screenshot NOT taken (only taken on failure)
        → DriverManager.quitDriver() called
          → driver.quit() closes Chrome completely
          → driver.remove() cleans ThreadLocal memory
```

**If the test had FAILED** (e.g. URL was still `/login` after clicking):
```
Step 4: Assert.assertTrue(false, "Expected dashboard URL after login...")
        → false is NOT true → FAIL
        → AssertionError thrown

Step 5: @AfterMethod in BaseTest
        → result.getStatus() == ITestResult.FAILURE
        → ScreenshotUtils.capture(driver, "testValidLogin")
          → saves "testValidLogin_20260610_143022.png" in screenshots/
        → DriverManager.quitDriver() closes Chrome
```

---

## 20. Common Errors and How to Fix Them

### NoSuchElementException
```
org.openqa.selenium.NoSuchElementException:
no such element: Unable to locate element: {"method":"css selector","selector":"#loginBtn"}
```
**Cause:** The locator does not match any element on the page.

**Fix:**
1. Open the admin page in Chrome
2. Press F12 → Elements tab
3. Press Ctrl+F → search for your selector (`#loginBtn`)
4. If no match — inspect the actual button and find the correct id/name/class
5. Update the locator in the Page class

---

### ElementNotInteractableException
```
org.openqa.selenium.ElementNotInteractableException:
element not interactable
```
**Cause:** Element exists in the DOM but is hidden, off-screen, or behind another element.

**Fix:**
```java
// Option 1: Scroll the element into view first
((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
element.click();

// Option 2: Use JavaScript click directly
((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
```

---

### StaleElementReferenceException
```
org.openqa.selenium.StaleElementReferenceException:
stale element reference: element is not attached to the page document
```
**Cause:** You found an element, the page refreshed or DOM changed, then you tried to use the old element reference — it no longer exists.

**Fix:** Find the element again after the page changes:
```java
// WRONG: storing element reference before page changes
WebElement btn = driver.findElement(By.id("save"));
driver.navigate().refresh();  // page reloads
btn.click();  // StaleElementReferenceException!

// RIGHT: find element again after page changes
driver.navigate().refresh();
driver.findElement(By.id("save")).click();  // fresh reference
```

---

### TimeoutException
```
org.openqa.selenium.TimeoutException:
Expected condition failed: waiting for visibility of element
```
**Cause:** The element did not appear within the wait timeout (15 seconds by default).

**Fix:**
1. Check if the locator is correct (element may never load because locator is wrong)
2. Increase the timeout in `config.properties` → `explicit.wait=30`
3. Check if the page is actually loading (maybe there is a bug in the app itself)

---

### WebDriverException: chromedriver version mismatch
```
org.openqa.selenium.WebDriverException:
ChromeDriver version 114 only supports Chrome version 114
```
**Cause:** ChromeDriver version does not match Chrome version.

**Fix:** This should not happen because WebDriverManager handles it. If it does:
```java
// In DriverManager.java, make sure this line is present:
WebDriverManager.chromedriver().setup();
// This auto-resolves the version
```
If still failing, try:
```java
WebDriverManager.chromedriver().browserVersion("stable").setup();
```

---

### SessionNotFoundException
```
org.openqa.selenium.remote.SessionNotFoundException:
Session not found
```
**Cause:** The browser was closed (manually or by an earlier test crash) but the code still tries to use it.

**Fix:** The `@AfterMethod` in BaseTest should handle this. Make sure:
1. Every test class extends `BaseTest`
2. If overriding `@BeforeMethod`, always call `super.setUp()` first

---

## 21. Manual QA vs Automation QA

| Aspect | Manual QA | Automation QA |
|--------|-----------|---------------|
| Speed | Slow (minutes per test) | Fast (seconds per test) |
| Cost to set up | Low | High (time to write tests) |
| Cost to maintain | Low | Medium (update locators when UI changes) |
| Consistency | Human error possible | Always same steps, same result |
| Exploratory testing | Excellent | Not suitable |
| Running at night | Not possible | Possible |
| Running on every code push | Impractical | Standard (CI/CD) |
| Finding new unknown bugs | Human intuition | Only tests what was programmed |
| UI aesthetics check | Yes | No |

### The Right Strategy for NDH
```
Manual testing for:
  - New features being tested for the first time
  - Exploratory: "click around and see what breaks"
  - UI aesthetics and responsiveness
  - One-time or rarely-changing flows

Automation testing for:
  - Login and core security checks (run on every deploy)
  - CRUD operations (run after every backend change)
  - Validation rules (run after every form change)
  - Regression: "make sure old features still work after new code"
```

---

## 22. How Real Companies Use Automation

### The CI/CD Pipeline
In professional companies, automation tests run automatically every time a developer pushes new code:

```
Developer pushes code to GitHub
        ↓
CI Server (Jenkins / GitHub Actions) detects the push
        ↓
CI Server runs: mvn test
        ↓
Selenium tests run against staging environment
        ↓
If all PASS → code merged to main branch
If any FAIL → developer gets notified → fix the bug
        ↓
Passed code deployed to production
```

### Test Pyramid
```
        /\
       /  \
      / E2E \        ← 10%  Selenium tests (slow, expensive, test full flows)
     /--------\
    / Integration\   ← 20%  API tests (medium speed, test backend)
   /--------------\
  /   Unit Tests   \ ← 70%  JUnit/TestNG (fast, test small pieces of code)
 /------------------\
```

The pyramid tells you: write mostly unit tests, some integration tests, and fewer (but critical) E2E Selenium tests.

### Test Environments
Real companies run tests on different environments:

```
Local (your machine)
  ↓ develop tests here

Dev environment (shared server)
  ↓ run tests after developer merges code

Staging / QA environment (copy of production)
  ↓ run full regression suite here

Production (live website)
  ↓ only smoke tests run here (to avoid affecting real users)
```

For NDH, you are testing directly on the production admin panel. This is common for smaller projects, but be careful — creating/deleting test data affects the live site.

### Smoke vs Regression

**Smoke tests** — small, fast, most critical:
- Does the login work?
- Does the dashboard load?
- Can a blog be created?
- Run time: 2-3 minutes
- Run: after every deployment

**Regression tests** — full coverage:
- Every module, every validation, every edge case
- Run time: 20-30 minutes
- Run: nightly or after major code changes

In `testng.xml`, this project has both defined:
- Smoke: only tests tagged `groups="smoke"`
- Full regression: all test classes

---

## 23. Glossary — All Terms Explained

| Term | Plain English Explanation |
|------|--------------------------|
| **Selenium** | A tool that controls a web browser using code |
| **WebDriver** | The Selenium interface that defines browser control methods |
| **ChromeDriver** | A program that acts as a bridge between Selenium and Chrome |
| **WebDriverManager** | A library that auto-downloads the correct ChromeDriver |
| **Maven** | A tool that downloads libraries and runs your Java project |
| **pom.xml** | Maven's configuration file — lists all project dependencies |
| **TestNG** | A framework that organizes, runs, and reports test results |
| **@Test** | Annotation that marks a Java method as a test case |
| **@BeforeMethod** | Code that runs before every test method |
| **@AfterMethod** | Code that runs after every test method |
| **Assertion** | A check that verifies expected result equals actual result |
| **Assert.assertTrue** | Pass if condition is true, Fail if false |
| **Locator** | How Selenium finds an element on the page (By.id, By.name, etc.) |
| **By.id** | Find element by its HTML `id` attribute |
| **By.name** | Find element by its HTML `name` attribute |
| **By.cssSelector** | Find element using CSS selector syntax |
| **By.xpath** | Find element using XPath query |
| **Implicit Wait** | Set once — Selenium waits X seconds before failing to find any element |
| **Explicit Wait** | Wait for a specific condition on a specific element |
| **ExpectedConditions** | Pre-built conditions for explicit waits (visible, clickable, URL changed) |
| **Thread.sleep** | Hardcoded pause — bad practice, never use in real tests |
| **Page Object Model** | Design pattern — one Java class per web page |
| **BaseTest** | Parent class with setup/teardown that all test classes inherit |
| **config.properties** | File storing URLs, credentials, settings — keeps them out of code |
| **ConfigReader** | Java class that reads values from config.properties |
| **DriverManager** | Java class that creates and manages the browser instance |
| **ThreadLocal** | Java concept ensuring each test thread has its own browser instance |
| **ScreenshotUtils** | Utility that saves a PNG screenshot when a test fails |
| **testng.xml** | File defining which test classes to run and in what configuration |
| **Smoke Tests** | Small set of critical tests — run after every deployment |
| **Regression Tests** | Full test suite — run to ensure old features still work |
| **ECP** | Equivalence Class Partitioning — test one value per group of similar inputs |
| **BVA** | Boundary Value Analysis — test at minimum, maximum, and one beyond each |
| **Decision Table** | Test all combinations of multiple conditions |
| **State Transition** | Test that system moves correctly between states (create→edit→delete) |
| **Error Guessing** | Use intuition to find edge cases (XSS, SQL injection, blank inputs) |
| **XSS** | Cross-Site Scripting — injecting scripts into inputs to attack users |
| **SQL Injection** | Injecting SQL code into inputs to attack the database |
| **CI/CD** | Continuous Integration / Delivery — automated build and deploy pipelines |
| **Flaky Test** | A test that sometimes passes and sometimes fails without code changes |
| **NoSuchElementException** | Selenium could not find the element — locator is wrong or page not loaded |
| **StaleElementException** | Element was found but page changed — reference is now invalid |
| **TimeoutException** | Explicit wait ran out before condition was met |

---

*This guide covers everything in the NDH-Selenium project. When in doubt, come back here first.*

---

## 24. Git — Version Control Explained

### What is Git?

Git is a **version control system**. It tracks every change you make to your code files over time.

Think of it like this: imagine you are writing a document and you save it as:
- `report_v1.docx`
- `report_v2.docx`
- `report_final.docx`
- `report_final_ACTUAL.docx`

That is messy and confusing. Git does the same thing — tracks versions — but in a clean, automatic, and powerful way.

### Why Do We Need Git?

| Problem without Git | How Git solves it |
|---------------------|-------------------|
| You changed code and broke it — can't go back | Git lets you "undo" to any previous version instantly |
| Two people edited the same file — one person's work is lost | Git merges both changes and flags conflicts |
| "Who changed this line and why?" — no idea | Git shows exactly who changed what, when, and with what message |
| Your laptop dies — all code is gone | Git stores history, and GitHub keeps a backup online |

### The Three Areas of Git

```
WORKING DIRECTORY     →    STAGING AREA    →    REPOSITORY (commit)
(your files)               (what you're            (permanently saved
                           about to save)           in history)
```

1. **Working Directory** — your files on disk. You edit them normally.
2. **Staging Area** — you tell Git "I want to include this file in the next save." This is `git add`.
3. **Repository** — the permanent snapshot. This is `git commit`.

### Core Git Commands — What Each One Does

```bash
# Check what has changed since the last commit
git status

# See the exact line-by-line differences
git diff

# Tell Git to track a specific file (add to staging area)
git add src/main/java/com/ndh/pages/LoginPage.java

# Tell Git to track ALL changed files at once
git add .

# Save a permanent snapshot with a description
git commit -m "Add login page object with credentials support"

# See the history of all commits
git log
git log --oneline     # shorter view

# Go back to the last committed version of a file (undo edits)
git checkout -- LoginPage.java

# Create a new branch (a separate line of work)
git branch feature/add-course-tests

# Switch to a branch
git checkout feature/add-course-tests

# Combine a branch back into main
git merge feature/add-course-tests
```

### What is a Commit?

A commit is a **snapshot** of your project at one moment in time. Every commit has:
- A unique ID (called a hash, like `a3f2c19`)
- The author's name and email
- A timestamp
- A message describing what changed
- The actual file changes

```
a3f2c19  "Add login test for wrong password"     Sajan  2026-06-10
b7e1d45  "Build LoginPage object"                Sajan  2026-06-09
c2a8f01  "Initial project setup with Maven"      Sajan  2026-06-09
```

You can jump back to any of these states at any time.

### What is a Branch?

A branch is a **separate copy of the codebase** where you can work without affecting the main code.

```
main branch:          A --- B --- C
                                   \
feature branch:                     D --- E --- F
```

When your feature is done and tested, you merge it back into `main`.

This is how real teams work: everyone works on their own branch, nobody breaks `main`.

### What is HEAD?

`HEAD` is just a pointer that says "this is the commit I am currently on." When you commit, HEAD moves forward.

---

## 25. GitHub — Sharing and Storing Code Online

### What is GitHub?

GitHub is a **website** that stores your Git repository online (in the cloud). It is like Google Drive, but specifically for code with all of Git's version control features built in.

- **Git** = the tool that runs on your computer
- **GitHub** = the website that stores your code online

They are different things. Git works without GitHub. GitHub is built on top of Git.

### Why Use GitHub?

| Reason | Explanation |
|--------|-------------|
| **Backup** | If your laptop dies, your code is safe on GitHub |
| **Share with team** | Your manager or senior dev can see your code |
| **Portfolio** | Your GitHub profile shows your skills to future employers |
| **Collaboration** | Multiple people can work on the same project from anywhere |
| **CI/CD pipelines** | GitHub can automatically run your tests when you push code |
| **Issue tracking** | Track bugs and features right alongside the code |

### Key GitHub Concepts

**Repository (Repo)** — One project. Contains all your code, history, and branches.
Your project: `https://github.com/izzzthisssagar/NDH-Selenium`

**Remote** — The online copy of your repo on GitHub. Your local copy talks to it.
```bash
git remote -v        # shows the URL of your remote
# origin  https://github.com/izzzthisssagar/NDH-Selenium.git (fetch)
# origin  https://github.com/izzzthisssagar/NDH-Selenium.git (push)
```

**Push** — Send your local commits to GitHub (upload).
```bash
git push origin main
```

**Pull** — Get the latest changes from GitHub to your machine (download).
```bash
git pull origin main
```

**Clone** — Copy an entire repo from GitHub to your machine for the first time.
```bash
git clone https://github.com/izzzthisssagar/NDH-Selenium.git
```

**Fork** — Your own personal copy of someone else's repository.

**Pull Request (PR)** — A request to merge your branch into `main`. Used for code review.

### Your Project on GitHub

Your repo is at: `https://github.com/izzzthisssagar/NDH-Selenium`

It contains:
- All your source code (page objects, test classes, utilities)
- `GUIDE.md` — this file
- `pom.xml` — Maven configuration
- `testng.xml` — test suite configuration
- `config.properties.example` — safe template (no real credentials)
- `.gitignore` — tells Git what NOT to upload

It does NOT contain:
- `config.properties` — your real username and password (blocked by `.gitignore`)
- `target/` — compiled class files (auto-generated, not needed)
- `screenshots/` — test failure screenshots (machine-specific)

### The Push Flow (What Just Happened)

```
Your Machine                          GitHub
─────────────                         ──────────────────────────────
NDH-Selenium/
├── all your code         git push →  izzzthisssagar/NDH-Selenium
└── .gitignore blocks                 ├── all your code
    config.properties                 ├── config.properties.example
    (never uploaded)                  └── .gitignore
```

Anyone who clones your repo gets the code but NOT your password. They use `config.properties.example` as a template to create their own `config.properties`.

---

## 26. Security — Why We Never Commit Credentials

### The Problem: What is a Credential?

A credential is any secret that gives access to a system:
- Admin username and password for NDH admin panel
- Database passwords
- API keys (for payment gateways, email services, etc.)
- Access tokens

### What Happens If You Put a Password in Code?

```java
// THIS IS DANGEROUS — NEVER DO THIS
WebElement username = driver.findElement(By.name("email"));
username.sendKeys("admin@ndhtechnologies.com");   // REAL EMAIL IN CODE

WebElement password = driver.findElement(By.name("password"));
password.sendKeys("SuperSecret123!");             // REAL PASSWORD IN CODE
```

If you push this to GitHub:
1. The password is in the git history **forever** — even if you delete it later
2. Anyone who sees your public repo can log in as admin
3. GitHub scans for exposed credentials and alerts security teams
4. In real companies, this is a fireable offense
5. Hackers scan GitHub 24/7 specifically looking for exposed credentials

### Real Incident to Understand the Severity

In 2019, a developer at a major company accidentally pushed AWS access keys to GitHub. Within 4 minutes, automated bots found the keys and started launching hundreds of servers on the company's account. The bill was over $50,000 before anyone noticed. This happens constantly.

### Our Solution: Three-Layer Protection

We use three things working together:

```
Layer 1: .gitignore          → Prevents config.properties from ever being committed
Layer 2: config.properties   → Stores real credentials locally (NEVER pushed)
Layer 3: config.properties   → .example template shows what keys are needed (safe to push)
          .example
```

If you want CI/CD (automatic tests on GitHub), we add a fourth layer:

```
Layer 4: Environment Variables → Credentials injected at runtime, stored as GitHub Secrets
```

### How We Store Credentials — The Right Way

```java
// ConfigReader.java — credentials come from a file or environment variable, not hardcoded
public static String getAdminUsername() {
    return get("admin.username");
}

public static String get(String key) {
    // Check environment variable first (for CI/CD)
    String envValue = System.getenv("NDH_ADMIN_USERNAME");
    if (envValue != null) return envValue;

    // Fall back to local config.properties file
    return properties.getProperty(key);
}
```

Your test code calls `ConfigReader.getAdminUsername()` — it never knows where the value comes from. The source changes depending on the environment (local vs CI) but the test code stays the same.

---

## 27. config.properties, .gitignore, and .example — All Three Explained

### File 1: config.properties (the real file — local only)

**What it is:** A plain text file that stores all configuration values for your tests.

**Where it lives:** `src/test/resources/config.properties`

**What it looks like:**
```properties
base.url=https://www.ndhtechnologies.com
admin.url=https://www.ndhtechnologies.com/admin/login
admin.dashboard.url=https://www.ndhtechnologies.com/admin/dashboard

admin.username=yourrealEmail@ndhtechnologies.com
admin.password=yourRealPassword123

browser=chrome
implicit.wait=10
explicit.wait=15
```

**Why it exists:** Tests need to know the URL, username, and password. Hardcoding them in Java files is dangerous. This file is a safe place to store them locally.

**Who can see it:** Only you, on your machine. It is blocked from GitHub by `.gitignore`.

**How to create it:**
```bash
# In the NDH-Selenium directory:
cp src/test/resources/config.properties.example src/test/resources/config.properties
# Then open config.properties and fill in your real username/password
```

---

### File 2: .gitignore (the gatekeeper)

**What it is:** A special Git file that lists paths Git should completely ignore.

**Where it lives:** Root of the project: `NDH-Selenium/.gitignore`

**What it looks like:**
```
# CREDENTIALS — never commit this
src/test/resources/config.properties

# Maven build output — auto-generated, not needed in git
target/
*.class

# Test artifacts
screenshots/
reports/
```

**Why it exists:** Without `.gitignore`, every time you do `git add .`, Git would include `config.properties` and you would accidentally push your password.

**How it works:**
```
You run: git add .

Git checks: Is config.properties in .gitignore?
  YES → Skip it, pretend it doesn't exist
  NO  → Include it (would upload to GitHub)
```

**Verification — how to confirm your password is NOT staged:**
```bash
git status
# You should see config.properties nowhere in this list
# If you do see it, something is wrong with .gitignore
```

---

### File 3: config.properties.example (the safe template)

**What it is:** A copy of the config file with placeholder values instead of real credentials.

**Where it lives:** `src/test/resources/config.properties.example`

**What it looks like:**
```properties
base.url=https://www.ndhtechnologies.com
admin.url=https://www.ndhtechnologies.com/admin/login

admin.username=YOUR_ADMIN_EMAIL_HERE
admin.password=YOUR_ADMIN_PASSWORD_HERE

browser=chrome
implicit.wait=10
explicit.wait=15
```

**Why it exists:** If someone clones your GitHub repo, they need to know what keys to put in `config.properties`. This template shows them exactly that — without exposing real values.

**Who can see it:** Everyone. It is committed to GitHub. This is safe because it has no real secrets.

**The workflow for a new developer:**
```bash
git clone https://github.com/izzzthisssagar/NDH-Selenium.git
cd NDH-Selenium
cp src/test/resources/config.properties.example src/test/resources/config.properties
# Open config.properties and fill in your own credentials
mvn test
```

---

### How All Three Work Together — Visual Summary

```
Your Machine                         GitHub (Public)
────────────────────────────         ────────────────────────────
config.properties          ✗ BLOCKED  (not uploaded — .gitignore)
  admin.username=real@...
  admin.password=secret

config.properties.example  ✓ SAFE    config.properties.example
  admin.username=YOUR_...            admin.username=YOUR_...
  admin.password=YOUR_...            admin.password=YOUR_...

.gitignore                 ✓ SAFE    .gitignore
  config.properties                  config.properties
  target/                            target/
```

---

## 28. Environment Variables — What, Why, and How

### What is an Environment Variable?

An environment variable is a value stored in your operating system (not in any file), accessible by any program.

Think of it like a bulletin board in the office. Anyone in the office (any program on the machine) can read the board. You write your config there once and all programs read it.

```bash
# On Mac/Linux — see all current environment variables
env

# Set one temporarily (only lasts until you close the terminal)
export MY_NAME="Sajan"

# Read it
echo $MY_NAME
# Output: Sajan
```

### Why Use Environment Variables for Credentials?

In CI/CD systems (like GitHub Actions, Jenkins), there is no `config.properties` file. The machine that runs your tests is a temporary server that is created fresh every run.

You cannot copy your `config.properties` there — it's a disposable machine you don't control.

The solution: store credentials as **GitHub Secrets** (an encrypted store). GitHub injects them as environment variables when the tests run.

```
GitHub Secrets (encrypted store)
  NDH_ADMIN_USERNAME = real@ndhtechnologies.com
  NDH_ADMIN_PASSWORD = yourRealPassword
         │
         │  injected at runtime as environment variables
         ▼
Test runner machine
  System.getenv("NDH_ADMIN_USERNAME")  →  "real@ndhtechnologies.com"
  System.getenv("NDH_ADMIN_PASSWORD")  →  "yourRealPassword"
```

### How ConfigReader.java Uses Environment Variables

```java
public static String get(String key) {
    // Convert "admin.username" to "NDH_ADMIN_USERNAME"
    String envKey = "NDH_" + key.replace(".", "_").toUpperCase();

    // Step 1: check env var (used in CI/CD)
    String envValue = System.getenv(envKey);
    if (envValue != null && !envValue.isEmpty()) {
        return envValue.trim();
    }

    // Step 2: fall back to config.properties (used on your local machine)
    String propValue = properties.getProperty(key);
    if (propValue != null && !propValue.isEmpty()) {
        return propValue.trim();
    }

    throw new RuntimeException("Config value not found for key: " + key);
}
```

The key name mapping:

| config.properties key | Environment variable name |
|-----------------------|--------------------------|
| `admin.username`      | `NDH_ADMIN_USERNAME`     |
| `admin.password`      | `NDH_ADMIN_PASSWORD`     |
| `base.url`            | `NDH_BASE_URL`           |
| `admin.url`           | `NDH_ADMIN_URL`          |
| `browser`             | `NDH_BROWSER`            |

### Setting Environment Variables Locally (Optional)

You can also use env vars on your own machine instead of `config.properties`:

```bash
# Mac/Linux — add to ~/.zshrc or ~/.bashrc so they persist
export NDH_ADMIN_USERNAME="your_real_email@ndhtechnologies.com"
export NDH_ADMIN_PASSWORD="your_real_password"

# Reload terminal settings
source ~/.zshrc

# Verify
echo $NDH_ADMIN_USERNAME
```

But for local development, using `config.properties` is simpler. Env vars matter most for CI/CD.

---

## 29. CI/CD — What Happens After You Push to GitHub

### What is CI/CD?

**CI = Continuous Integration**
Every time you push code to GitHub, automated checks run immediately.

**CD = Continuous Delivery / Deployment**
After the checks pass, the code is automatically deployed to production.

```
You push code to GitHub
       │
       ▼
CI system detects the push
       │
       ▼
Runs: build → unit tests → integration tests → Selenium tests
       │
  All pass?
  YES ─► deploy to production automatically
  NO  ─► send you an email "Build Failed" with the error
```

### Why This Matters for QA

In a company without CI/CD, developers deploy code manually. They might forget to run tests. A bug slips to production.

With CI/CD, **it is impossible to deploy code without tests passing first**. This is the most valuable thing QA automation gives a team.

### What a GitHub Actions Workflow Looks Like

GitHub Actions is GitHub's built-in CI/CD tool. You create a file (a "workflow") and GitHub runs it automatically.

Here is a simplified version of what ours would look like:

```yaml
# .github/workflows/selenium-tests.yml

name: NDH Selenium Tests

on:
  push:
    branches: [ main ]        # Run when anyone pushes to main
  pull_request:
    branches: [ main ]        # Run when anyone creates a PR to main

jobs:
  test:
    runs-on: ubuntu-latest    # Temporary Linux machine

    steps:
      - name: Get the code
        uses: actions/checkout@v3

      - name: Set up Java 11
        uses: actions/setup-java@v3
        with:
          java-version: '11'

      - name: Set up Chrome
        uses: browser-actions/setup-chrome@v1

      - name: Run smoke tests
        env:
          NDH_ADMIN_USERNAME: ${{ secrets.NDH_ADMIN_USERNAME }}   # from GitHub Secrets
          NDH_ADMIN_PASSWORD: ${{ secrets.NDH_ADMIN_PASSWORD }}   # from GitHub Secrets
          NDH_BASE_URL: https://www.ndhtechnologies.com
          NDH_ADMIN_URL: https://www.ndhtechnologies.com/admin/login
          NDH_BROWSER: chrome
          NDH_IMPLICIT_WAIT: "10"
          NDH_EXPLICIT_WAIT: "15"
        run: mvn test -Dgroups=smoke

      - name: Upload test report
        if: always()    # Upload even if tests fail
        uses: actions/upload-artifact@v3
        with:
          name: test-report
          path: reports/
```

### How to Set Up GitHub Secrets

1. Go to your repo: `https://github.com/izzzthisssagar/NDH-Selenium`
2. Click **Settings** tab
3. Left sidebar → **Secrets and variables** → **Actions**
4. Click **New repository secret**
5. Name: `NDH_ADMIN_USERNAME`, Value: your real email
6. Click **Add secret**
7. Repeat for `NDH_ADMIN_PASSWORD`

Secrets are encrypted. Not even GitHub employees can read them. They are only injected into your workflows as environment variables.

### The Full CI/CD Picture

```
Developer writes a test
       │
       ▼
git commit -m "Add test for blog creation"
       │
       ▼
git push origin main
       │
       ▼
GitHub detects push
       │
       ▼
GitHub Actions starts a temporary Ubuntu machine
Injects NDH_ADMIN_USERNAME, NDH_ADMIN_PASSWORD from Secrets
Runs: mvn test -Dgroups=smoke
       │
  Tests pass? ──YES──► Green checkmark on GitHub ──► Auto-deploy (if configured)
       │
      NO
       │
       ▼
Red X on GitHub
Email to developer: "Tests failed on commit a3f2c19"
Report uploaded showing which test failed and why
Developer fixes the bug BEFORE it reaches users
```

### What "Headless" Means in CI

On a CI server there is no screen. Chrome can't open a visible window. We run Chrome in "headless" mode — it works exactly the same but renders everything in memory without displaying it.

To enable headless mode, you would add this to `DriverManager.java`:

```java
if (Boolean.parseBoolean(ConfigReader.get("headless"))) {
    ChromeOptions options = new ChromeOptions();
    options.addArguments("--headless");
    options.addArguments("--no-sandbox");
    options.addArguments("--disable-dev-shm-usage");
    driver = new ChromeDriver(options);
}
```

And in `config.properties`:
```properties
headless=false    # on your machine — you want to see the browser
```

On CI, `NDH_HEADLESS=true` is set as an environment variable, so tests run without a display.

---

## 30. The Full Real-World Workflow — Day to Day

### As a QA Intern, Your Daily Workflow

```
Morning: Pull latest code
  git pull origin main
  (get any changes teammates made overnight)

During the day: Write or fix tests
  Open IntelliJ
  Edit page objects and test classes
  Run tests locally: mvn -Dtest=LoginTest test

When tests pass locally: Push your work
  git add src/test/java/com/ndh/tests/LoginTest.java
  git add src/main/java/com/ndh/pages/LoginPage.java
  git commit -m "Fix login test to handle new error message"
  git push origin main

GitHub Actions runs automatically
  You see a green checkmark or red X on GitHub

If red X: check the failure report, fix the test, push again
If green: done for that feature
```

### The Connection Between Manual QA and Automation

You are doing both right now. Here is how they connect:

```
Day 1-2: Manual testing of the admin panel
  → You find bugs
  → You write them in the Excel tracker

Day 3+: Automation
  → You turn your manual test cases into Java code
  → The automation runs those same test cases automatically
  → When a developer fixes a bug and pushes code, automation
     immediately re-runs those tests and confirms the fix worked

This is called "regression testing" — ensuring old bugs don't come back
```

### File Change Workflow — What to Edit, Where

| Task | Files to change |
|------|----------------|
| New page discovered on admin panel | Create new `src/main/java/com/ndh/pages/NewPage.java` |
| Write tests for that page | Create `src/test/java/com/ndh/tests/NewPageTest.java` |
| Add it to test suite | Add class to `src/test/resources/testng.xml` |
| Element locator is wrong | Fix `By.xxx` in the page object file |
| Test URL changed | Update `config.properties` |
| New config key needed | Add to `config.properties` AND `config.properties.example` AND `ConfigReader.java` |
| Ran tests — failures reported | Read ExtentReports in `reports/` folder |

### When You Join a New Company — The Setup Ritual

Every developer/QA does this on day one at any company:

```bash
# 1. Clone the repo
git clone https://github.com/company/automation-tests.git
cd automation-tests

# 2. Create your local config
cp src/test/resources/config.properties.example src/test/resources/config.properties
# Ask your team lead for the real credentials
# Fill them in config.properties

# 3. Install dependencies
mvn install

# 4. Run a quick smoke test to verify setup works
mvn test -Dgroups=smoke

# 5. You're ready to work
```

This process works because of the `.gitignore` + `.example` pattern. The project is portable — anyone can set it up in 5 minutes without you needing to share your password.

### Summary: The Big Picture

```
Your Code (local machine)
  ↓ git add + git commit
Local Git History
  ↓ git push
GitHub (online backup + collaboration)
  ↓ triggers automatically
GitHub Actions (CI)
  ↓ reads credentials from GitHub Secrets as env vars
Test run on temporary Ubuntu machine
  ↓ pass or fail
Report uploaded to GitHub
  ↓ if pass
Auto-deploy to production (when configured)
```

Every piece of this system you now have in place:
- Code written ✓
- Git initialized ✓
- GitHub repo live ✓
- Credentials secured with `.gitignore` ✓
- `config.properties.example` for new developers ✓
- `ConfigReader.java` reads env vars for CI/CD ✓

The only thing left is setting up GitHub Actions (Section 29) and adding GitHub Secrets — which you do when the team is ready to automate deployments.

---

*This guide covers everything in the NDH-Selenium project. When in doubt, come back here first.*
