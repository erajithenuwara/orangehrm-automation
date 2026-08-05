package com.qa.orangehrm.base;

import com.qa.orangehrm.pages.LoginPage;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Every test class extends this. It owns the WebDriver lifecycle so
 * individual @Test methods only contain page-object calls and assertions.
 */
public class BaseTest {

    protected WebDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverFactory.initDriver();
        driver = DriverFactory.getDriver();
    }

    /** Convenience accessor used by test classes to start each scenario from the login page. */
    protected LoginPage loginPage() {
        return new LoginPage(driver).open();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            System.out.println("Test failed: " + result.getName()
                    + " | URL at failure: " + driver.getCurrentUrl());
        }
        DriverFactory.quitDriver();
    }
}
