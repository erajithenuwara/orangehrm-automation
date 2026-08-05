package com.qa.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Represents the Leave module's left-hand submenu (Apply, My Leave, etc.). */
public class LeaveMenuPage extends BasePage {

    private final By applyLink = By.xpath("//a[normalize-space()='Apply']");
    private final By myLeaveLink = By.xpath("//a[normalize-space()='My Leave']");

    public LeaveMenuPage(WebDriver driver) {
        super(driver);
    }

    public ApplyLeavePage goToApply() {
        click(applyLink);
        return new ApplyLeavePage(driver);
    }

    public MyLeavePage goToMyLeave() {
        click(myLeaveLink);
        return new MyLeavePage(driver);
    }
}
