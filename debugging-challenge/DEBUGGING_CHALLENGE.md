## 1. The intentional failure

A one-line change was made to `LoginPage.java`, changing the username
locator from the real HTML attribute to a plausible-looking but wrong one:

```java
// Working locator (matches the real DOM):
private final By usernameField = By.name("username");

// Intentionally broken locator introduced for this exercise:
private final By usernameField = By.name("user-name");
```

`LoginPage.buggy.txt` in this folder contains the full buggy version of the
class for reference/diffing.

This single change breaks **every test that logs in** — i.e. all five
automated tests — because `LoginPage.loginAs()` is the first step of every
scenario.

## 2. Symptom

Running `mvn test` with the broken locator produces a failure like this on
every test class:

```
org.openqa.selenium.TimeoutException: Expected condition failed:
waiting for visibility of element located by By.name: user-name
(tried for 15 second(s) with 500 milliseconds interval)

	at com.qa.orangehrm.utils.WaitUtils.waitForVisible(WaitUtils.java:27)
	at com.qa.orangehrm.pages.BasePage.type(BasePage.java:24)
	at com.qa.orangehrm.pages.LoginPage.loginAs(LoginPage.java:23)
	at com.qa.orangehrm.tests.LoginTests.testValidLoginNavigatesToDashboard(LoginTests.java:19)
```

All four test classes fail with the same `TimeoutException`, all pointing
into `LoginPage.loginAs()` — a strong first clue that the problem is
upstream of every scenario, not specific to any one workflow.

## 3. Root-cause debugging process

1. **Read the stack trace bottom-up.** Every test fails inside
   `LoginPage.loginAs()`, at the `type(usernameField, ...)` call — not
   inside PIM, Leave, or search logic. This narrows the problem to the
   login step shared by all tests, which is exactly why POM pays off here:
   one shared page class, one place to look.
2. **Run a single failing test in a visible (non-headless) browser**
   (`headless=false` in `config.properties`) and watch what happens. The
   browser opens the login page and the automation immediately times out
   without ever typing into the username field — so the element genuinely
   isn't being found, it isn't a timing/race issue.
3. **Inspect the real DOM.** Open the login page in Chrome, right-click the
   username field, "Inspect", and read its actual `name` attribute in
   DevTools. The real attribute is `name="username"`.
4. **Compare to the locator in code.** `LoginPage.java` uses
   `By.name("user-name")` — a mismatch against the real attribute. That
   mismatch is the root cause: `By.name("user-name")` matches zero elements,
   so Selenium's explicit wait for visibility correctly times out.
5. **Rule out alternative explanations before concluding.** Two other
   common causes were checked and excluded: (a) a slow-loading page —
   ruled out because the field is visible instantly when checked manually;
   (b) an iframe wrapping the form — ruled out because DevTools shows the
   input directly in the main document, not inside an `<iframe>`.

## 4. The fix

Revert the locator to match the real DOM attribute:

```java
private final By usernameField = By.name("username");
```

No other file needed to change. Because the locator lived in exactly one
place (`LoginPage`, per the Page Object Model), fixing it there immediately
fixed all five dependent tests — this is the direct payoff of the framework
design described in Step 5: a UI/locator change (risk R-02) is a one-line
fix instead of a find-and-replace across every test file.

## 5. Verification

After the fix, `mvn test -Dtest=LoginTests` was re-run and both login tests
passed, followed by the full suite (`mvn test`) to confirm the other three
test classes — which depend on `LoginPage.loginAs()` as their first step —
passed as well.

## How to reproduce this yourself

1. Open `src/main/java/com/qa/orangehrm/pages/LoginPage.java`.
2. Change `By.name("username")` to `By.name("user-name")`.
3. Run `mvn test` and capture the failing output/screenshot for your report.
4. Revert the change and re-run `mvn test` to capture the passing output.
5. Use both captures as your before/after evidence for Step 7.
