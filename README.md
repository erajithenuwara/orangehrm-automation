# OrangeHRM Selenium + TestNG + Page Object Model Automation

Automates 5 scenarios from the manual test-scenario document against the
OrangeHRM public demo (`https://opensource-demo.orangehrmlive.com`).

## Framework Design
orangehrm-automation/
├── pom.xml                     Maven build file (Selenium, TestNG, WebDriverManager)
├── testng.xml                  TestNG suite definition — the entry point mvn uses
├── src/main/java/com/qa/orangehrm/
│   ├── base/
│   │   ├── DriverFactory.java  Creates/quits WebDriver; ThreadLocal-safe for parallel runs
│   │   └── BaseTest.java       @BeforeMethod/@AfterMethod lifecycle all test classes extend
│   ├── config/
│   │   └── ConfigReader.java   Loads config.properties (URL, credentials, timeouts)
│   ├── pages/                  One class per screen — Page Object Model
│   │   ├── BasePage.java       Shared driver/wait handling + top-menu navigation
│   │   ├── LoginPage.java
│   │   ├── DashboardPage.java
│   │   ├── PimEmployeeListPage.java
│   │   ├── AddEmployeePage.java
│   │   ├── LeaveMenuPage.java
│   │   ├── ApplyLeavePage.java
│   │   └── MyLeavePage.java
│   └── utils/
│       ├── WaitUtils.java      Explicit-wait wrapper (no Thread.sleep anywhere)
│       └── TestDataGenerator.java  Timestamp-based unique names/usernames/dates
├── src/test/java/com/qa/orangehrm/tests/
│   ├── LoginTests.java         TS-02, TS-03 (valid / invalid login)
│   ├── EmployeeSearchTest.java TS-07 (search employee)
│   ├── AddEmployeeTest.java    TS-09 (add employee)
│   └── ApplyLeaveTest.java     TS-13 (apply for leave)
└── src/test/resources/
    └── config.properties       Environment values (no secrets beyond the public demo login)
```

### Why this structure

- **Page Object Model** — every screen is one class holding its own locators
  and actions. Tests never contain a `By` locator directly, so a UI change
  (risk R-02) only requires editing one page class, not every test.
- **`BasePage`** centralises the WebDriver reference, the `WaitUtils` helper,
  and the top navigation menu (present on every authenticated screen), so
  it isn't duplicated across page classes.
- **`DriverFactory` + `ThreadLocal<WebDriver>`** keeps browser lifecycle out
  of the tests and makes the suite safe to later run in parallel.
- **`ConfigReader`** keeps the base URL, credentials and timeouts in one
  properties file instead of hard-coded strings, addressing risk R-11
  (don't commit secrets/hard-coded environment values into test code).
- **`TestDataGenerator`** produces a unique, timestamp-based first/last
  name, username and date for every run, so tests never collide with data
  left over from a previous run on the shared public demo (risks R-03,
  R-04, R-05, R-09) and so every test can set up its own preconditions
  instead of depending on another test's leftover data.
- **Explicit waits only** — `WaitUtils` wraps `WebDriverWait`/
  `ExpectedConditions`; the WebDriver's implicit wait is left at `0` in
  config to avoid mixing implicit and explicit waits, which produces
  unpredictable effective timeouts (risk R-08).
- **TestNG** provides `@BeforeMethod`/`@AfterMethod` lifecycle hooks,
  assertions, and the `testng.xml` suite file used to select which tests run.

## Prerequisites

- JDK 17+
- Maven 3.9+
- Google Chrome installed (WebDriverManager resolves the matching
  ChromeDriver automatically — no manual driver download needed)
- Internet access to `opensource-demo.orangehrmlive.com`

## Running the suite

```bash
cd orangehrm-automation
mvn test
```

This runs `testng.xml`, which executes all four test classes (five
`@Test` methods total). Run a single class instead with:

```bash
mvn test -Dtest=LoginTests
```

To run with a visible browser vs. headless, edit `headless` in
`src/test/resources/config.properties`.

## Automated scenarios

| Test class | Manual scenario | Requirement |
|---|---|---|
| `LoginTests.testValidLoginNavigatesToDashboard` | TS-02 | FR-02 |
| `LoginTests.testInvalidLoginShowsErrorMessage` | TS-03 | FR-03, FR-22 |
| `EmployeeSearchTest.testSearchForExistingEmployee` | TS-07 | FR-07, FR-08 |
| `AddEmployeeTest.testAddEmployeeWithValidData` | TS-09 | FR-10, FR-11 |
| `ApplyLeaveTest.testApplyLeaveWithValidData` | TS-13 | FR-15, FR-16 |

## Known locator risk

The demo site's DOM can change between visits (it's actively developed
public software). If a test fails immediately with a `TimeoutException` or
`NoSuchElementException`, first check whether the relevant page class's
locator still matches the live DOM using Chrome DevTools before assuming
the framework logic is wrong — see `DEBUGGING_CHALLENGE.md` for a worked
example of exactly this failure mode.
