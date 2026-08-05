package com.qa.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ApplyLeavePage extends BasePage {

    private final By leaveTypeDropdown = By.xpath("//label[normalize-space()='Leave Type']/../..//div[contains(@class,'oxd-select-text')]");
    private final By dropdownOptions = By.cssSelector(".oxd-select-dropdown .oxd-select-option");
    private final By fromDateInput = By.xpath("(//label[text()='From Date']/../..//input)[1]");
    private final By toDateInput = By.xpath("(//label[text()='To Date']/../..//input)[1]");
    private final By applyButton = By.xpath("//button[normalize-space()='Apply']");
    private final By dateRangeErrorMessage = By.cssSelector(".oxd-input-field-error-message");
    private final By successToast = By.cssSelector(".oxd-toast--success .oxd-toast-content-text");

    public ApplyLeavePage(WebDriver driver) {
        super(driver);
    }

    /** Picks the first available leave type so the test does not depend on a specific type name existing. */
    public boolean selectFirstAvailableLeaveType() {
        try {
            click(leaveTypeDropdown);
            WebElement firstOption = new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(currentDriver -> currentDriver.findElements(dropdownOptions).stream()
                            .filter(WebElement::isDisplayed)
                            .findFirst()
                            .orElse(null));
            firstOption.click();
            return true;
        } catch (TimeoutException | org.openqa.selenium.NoSuchElementException e) {
            return false;
        }
    }

    public ApplyLeavePage setFromDate(String yyyyMmDd) {
        setDate(fromDateInput, yyyyMmDd);
        return this;
    }

    public ApplyLeavePage setToDate(String yyyyMmDd) {
        setDate(toDateInput, yyyyMmDd);
        return this;
    }

    private void setDate(By locator, String date) {
        WebElement field = waitUtils.waitForVisible(locator);
        field.click();
        field.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        field.sendKeys(date);
        field.sendKeys(Keys.ESCAPE); // closes the date-picker overlay without changing focus target
    }

    public boolean submit() {
        click(applyButton);
        return isDisplayed(successToast);
    }

    /** Used by the negative-path scenario where the date range is invalid and Apply is expected to fail. */
    public void clickApplyExpectingValidationError() {
        click(applyButton);
    }

    public boolean isDateRangeErrorDisplayed() {
        return isDisplayed(dateRangeErrorMessage);
    }
}
