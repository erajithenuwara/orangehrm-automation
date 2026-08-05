package com.qa.orangehrm.tests;

import com.qa.orangehrm.base.BaseTest;
import com.qa.orangehrm.config.ConfigReader;
import com.qa.orangehrm.pages.AddEmployeePage;
import com.qa.orangehrm.pages.DashboardPage;
import com.qa.orangehrm.utils.TestDataGenerator;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Automates TS-09: add a new employee using valid data. FR-10, FR-11.
 */
public class AddEmployeeTest extends BaseTest {

    @Test(description = "TS-09: Add a new employee using valid data")
    public void testAddEmployeeWithValidData() {
        String firstName = TestDataGenerator.uniqueFirstName();
        String lastName = TestDataGenerator.uniqueLastName();
        String employeeId = TestDataGenerator.uniqueSuffix();

        DashboardPage dashboardPage = loginPage().loginAs(
                ConfigReader.get("admin.username"), ConfigReader.get("admin.password"));

        AddEmployeePage addEmployeePage = dashboardPage.goToPimEmployeeList().clickAdd();
        addEmployeePage.enterFirstName(firstName).enterLastName(lastName).enterEmployeeId(employeeId);
        String generatedEmployeeId = addEmployeePage.saveAndGetGeneratedEmployeeId();

        Assert.assertTrue(addEmployeePage.isPersonalDetailsPageDisplayed(),
                "Saving a valid employee should redirect to the Personal Details tab.");
        Assert.assertNotNull(generatedEmployeeId, "An Employee Id should be auto-generated.");
        Assert.assertFalse(generatedEmployeeId.trim().isEmpty(),
                "The generated Employee Id should not be blank.");
    }
}
