package com.qa.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;
import java.util.List;

public class PimEmployeeListPage extends BasePage {

    private final By employeeNameSearchInput =
            By.xpath("//label[text()='Employee Name']/../..//input");
    private final By employeeIdSearchInput =
            By.xpath("//label[normalize-space()='Employee Id']/../..//input");
    private final By searchButton = By.cssSelector("button[type='submit']");
    private final By addButton = By.xpath("//button[normalize-space()='Add']");
    private final By employeeGridRows = By.cssSelector(".oxd-table-body .oxd-table-row");
    private final By firstEmployeeId = By.cssSelector(
            ".oxd-table-body .oxd-table-row:first-child .oxd-table-cell:nth-child(2)");
    private final By noRecordsFound = By.xpath("//span[text()='No Records Found']");
    private final By recordsFoundText = By.cssSelector(".oxd-text--span");

    public PimEmployeeListPage(WebDriver driver) {
        super(driver);
    }

    public PimEmployeeListPage searchByEmployeeName(String name) {
        type(employeeNameSearchInput, name);
        click(searchButton);
        // Wait for the AJAX grid to refresh before asserting on it (see OBS-05).
        new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.or(
                        ExpectedConditions.visibilityOfElementLocated(employeeGridRows),
                        ExpectedConditions.visibilityOfElementLocated(noRecordsFound)));
        return this;
    }

    public PimEmployeeListPage searchByEmployeeId(String employeeId) {
        type(employeeIdSearchInput, employeeId);
        click(searchButton);
        new org.openqa.selenium.support.ui.WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.or(
                        ExpectedConditions.visibilityOfElementLocated(employeeGridRows),
                        ExpectedConditions.visibilityOfElementLocated(noRecordsFound)));
        return this;
    }

    public int getResultRowCount() {
        List<org.openqa.selenium.WebElement> rows = driver.findElements(employeeGridRows);
        return rows.size();
    }

    public String getFirstEmployeeId() {
        return waitUtils.waitForVisible(firstEmployeeId).getText().trim();
    }

    public boolean isNoRecordsFoundDisplayed() {
        return isDisplayed(noRecordsFound);
    }

    public boolean gridContainsName(String fullName) {
        return driver.findElements(By.xpath(
                "//div[@class='oxd-table-body']//div[contains(text(),\"" + fullName + "\")]"))
                .size() > 0;
    }

    public boolean gridContainsEmployeeId(String employeeId) {
        return driver.findElements(By.xpath(
                "//div[contains(@class,'oxd-table-body')]//div[normalize-space()='" + employeeId + "']"))
                .size() > 0;
    }

    public AddEmployeePage clickAdd() {
        click(addButton);
        return new AddEmployeePage(driver);
    }
}
