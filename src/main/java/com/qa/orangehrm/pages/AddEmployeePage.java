package com.qa.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AddEmployeePage extends BasePage {

    private final By firstNameInput = By.name("firstName");
    private final By lastNameInput = By.name("lastName");
    private final By employeeIdInput = By.xpath("//label[normalize-space()='Employee Id']/../..//input");
    private final By saveButton = By.xpath("//button[normalize-space()='Save']");
    private final By requiredFieldMessages = By.cssSelector(".oxd-input-field-error-message");
    // After a successful save, OrangeHRM redirects to the employee's Personal Details
    // tab and shows the auto-generated Employee Id field.
    private final By personalDetailsHeader = By.xpath("//h6[text()='Personal Details']");
    private static final Pattern EMPLOYEE_NUMBER_IN_URL = Pattern.compile("/empNumber/(\\d+)");

    public AddEmployeePage(WebDriver driver) {
        super(driver);
    }

    public AddEmployeePage enterFirstName(String firstName) {
        type(firstNameInput, firstName);
        return this;
    }

    public AddEmployeePage enterLastName(String lastName) {
        type(lastNameInput, lastName);
        return this;
    }

    public AddEmployeePage enterEmployeeId(String employeeId) {
        type(employeeIdInput, employeeId);
        return this;
    }

    /** Saves the form and returns the page still on Add Employee (for negative/validation tests). */
    public AddEmployeePage clickSaveExpectingValidationError() {
        click(saveButton);
        return this;
    }

    public boolean isRequiredFieldMessageDisplayed() {
        return isDisplayed(requiredFieldMessages);
    }

    /** Saves the form and waits for the redirect to the created employee's Personal Details page. */
    public String saveAndGetGeneratedEmployeeId() {
        click(saveButton);
        waitUtils.waitForVisible(personalDetailsHeader);
        Matcher matcher = EMPLOYEE_NUMBER_IN_URL.matcher(driver.getCurrentUrl());
        if (matcher.find()) {
            return matcher.group(1);
        }

        // Fallback for OrangeHRM installations that do not include the employee number in the URL.
        return waitUtils.waitForVisible(employeeIdInput).getAttribute("value");
    }

    public boolean isPersonalDetailsPageDisplayed() {
        return isDisplayed(personalDetailsHeader);
    }
}
