package com.qa.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class MyLeavePage extends BasePage {

    private final By leaveGridRows = By.cssSelector(".oxd-table-body .oxd-table-row");

    public MyLeavePage(WebDriver driver) {
        super(driver);
    }

    public boolean hasAtLeastOneLeaveRecord() {
        return driver.findElements(leaveGridRows).size() > 0;
    }
}
