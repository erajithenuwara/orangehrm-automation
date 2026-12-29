# OrangeHRM Selenium + TestNG + Page Object Model Automation

Automates 5 test scenarios against the OrangeHRM public demo
(`https://opensource-demo.orangehrmlive.com`).

## Framework Design

```
orangehrm-automation/
├── pom.xml                     Maven build file (Selenium, TestNG, WebDriverManager)
├── testng.xml                  TestNG suite definition — the entry point mvn uses
├── src/main/java/com/qa/orangehrm/
│   ├── base/
│   │   └── DriverFactory.java  Creates/quits WebDriver; ThreadLocal-safe for parallel runs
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
│       └── TestDataGenerator.java  Timestamp-based unique names and dates
├── src/test/java/com/qa/orangehrm/
│   ├── base/
│   │   └── BaseTest.java       Browser setup/teardown that all tests extend
│   └── tests/
│       ├── LoginTests.java         TS-02, TS-03 (valid / invalid login)
│       ├── EmployeeSearchTest.java TS-07 (search employee)
│       ├── AddEmployeeTest.java    TS-09 (add employee)
│       └── ApplyLeaveTest.java     TS-13 (apply for leave)
└── src/test/resources/
    └── config.properties       Environment values (public demo login only)
```

### Why this structure

- **Page Object Model** — every screen is one class holding its own locators
  and actions. Tests never contain a `By` locator directly, so a UI change
  only requires editing one page class, not every test.
- **`BasePage`** centralises the WebDriver reference, the `WaitUtils` helper,
  and the top navigation menu (present on every authenticated screen), so
  it isn't duplicated across page classes.
- **`DriverFactory` + `ThreadLocal<WebDriver>`** keeps browser lifecycle out
  of the tests and makes the suite safe to later run in parallel.
- **`ConfigReader`** keeps the base URL, credentials and timeouts in one
  properties file instead of hard-coded strings.
- **`TestDataGenerator`** produces unique, timestamp-based names and future
  dates, to avoid collisions with data left over from previous runs on the
  shared public demo.
- **Explicit waits only** — `WaitUtils` wraps `WebDriverWait`/
  `ExpectedConditions`; the WebDriver's implicit wait is left at `0` in
  config to avoid mixing implicit and explicit waits, which produces
  unpredictable effective timeouts.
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

| Test class | Scenario ID | What it checks |
|---|---|---|
| `LoginTests.testValidLoginNavigatesToDashboard` | TS-02 | Valid login opens the dashboard |
| `LoginTests.testInvalidLoginShowsErrorMessage` | TS-03 | Invalid login shows an error |
| `EmployeeSearchTest.testSearchForExistingEmployee` | TS-07 | Existing employee is found by ID |
| `AddEmployeeTest.testAddEmployeeWithValidData` | TS-09 | New employee is saved |
| `ApplyLeaveTest.testApplyLeaveWithValidData` | TS-13 | Leave request is submitted (skipped if no leave type is available) |

## Known locator risk

The demo site's DOM can change between visits (it's actively developed
public software). If a test fails immediately with a `TimeoutException` or
`NoSuchElementException`, first check whether the relevant page class's
locator still matches the live DOM using Chrome DevTools before assuming
the framework logic is wrong — see
[the debugging challenge](debugging-challenge/DEBUGGING_CHALLENGE.md)
for a worked example of exactly this failure mode.
