package com.qa.orangehrm.tests;

import com.qa.orangehrm.base.BaseTest;
import com.qa.orangehrm.config.ConfigReader;
import com.qa.orangehrm.pages.DashboardPage;
import com.qa.orangehrm.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Automates TS-02 (valid login) and TS-03 (invalid login) from the manual
 * test-scenario document. FR-02, FR-03, FR-22.
 */
public class LoginTests extends BaseTest {

    @Test(description = "TS-02: Log in using valid credentials")
    public void testValidLoginNavigatesToDashboard() {
        LoginPage loginPage = loginPage();
        DashboardPage dashboardPage = loginPage.loginAs(
                ConfigReader.get("admin.username"),
                ConfigReader.get("admin.password"));

        Assert.assertTrue(dashboardPage.isDisplayed(),
                "Dashboard should be displayed after a valid login.");
    }

    @Test(description = "TS-03: Log in using invalid credentials")
    public void testInvalidLoginShowsErrorMessage() {
        LoginPage loginPage = loginPage();
        loginPage.attemptLogin(ConfigReader.get("admin.username"), "WrongPassword123!");

        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                "User should remain on the login page after an invalid login attempt.");
        Assert.assertTrue(loginPage.getErrorMessage().toLowerCase().contains("invalid"),
                "An 'Invalid credentials' message should be displayed.");
    }
}
