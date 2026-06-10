# NDH-Selenium

Selenium automation project I'm building during my QA internship at [NDH Technologies](https://www.ndhtechnologies.com). Covers the admin panel across 15 modules.

## Stack

- Java 11 + Maven
- Selenium WebDriver 4
- TestNG
- WebDriverManager (auto-downloads chromedriver)
- ExtentReports (HTML test reports)
- Page Object Model

## Setup

```bash
git clone https://github.com/izzzthisssagar/NDH-Selenium.git
cd NDH-Selenium

# copy the example config and fill in your credentials
cp src/test/resources/config.properties.example src/test/resources/config.properties

mvn install -DskipTests
```

> `config.properties` is gitignored so credentials never get committed.

## Running tests

```bash
mvn test                       # full suite
mvn test -Dgroups=smoke        # smoke only
mvn -Dtest=LoginTest test      # single class
```

Reports go to `reports/` and screenshots on failure go to `screenshots/`.

## Project structure

```
src/main/java/com/ndh/
  base/      BaseTest.java — setup and teardown
  config/    ConfigReader.java — reads config or env vars
  pages/     one class per page (15 modules)
  utils/     DriverManager, WaitUtils, ScreenshotUtils

src/test/java/com/ndh/tests/   test classes
src/test/resources/            testng.xml, config.properties.example
```

## Modules

Login · Dashboard · Blogs · Team · Partners · Projects · Services · Careers · Applications · FAQs · Testimonials · Contact · Stats · Site Content · Courses
