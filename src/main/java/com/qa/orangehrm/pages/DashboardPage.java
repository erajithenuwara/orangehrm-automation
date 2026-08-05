package com.qa.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Represents the post-login Dashboard, and also exposes navigation to the
 * top-level menu items used across the automated scenarios. In a larger
 * framework this navigation would live in its own SidebarComponent class;
 * it is kept here for simplicity given the scope of this assignment.
 */
public class DashboardPage extends BasePage {

    private final By userDropdownName = By.cssSelector("p.oxd-userdropdown-name");
    private final By dashboardHeader = By.xpath("//h6[text()='Dashboard']");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return isDisplayed(dashboardHeader) && isDisplayed(userDropdownName);
    }

    public String getLoggedInUserName() {
        return getText(userDropdownName);
    }

    // goToPimEmployeeList() and goToLeave() are inherited from BasePage since
    // the top menu bar is shared across every authenticated page.
}
