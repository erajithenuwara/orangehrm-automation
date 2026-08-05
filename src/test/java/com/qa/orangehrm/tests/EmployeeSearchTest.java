package com.qa.orangehrm.tests;

import com.qa.orangehrm.base.BaseTest;
import com.qa.orangehrm.config.ConfigReader;
import com.qa.orangehrm.pages.DashboardPage;
import com.qa.orangehrm.pages.PimEmployeeListPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Automates TS-07: search for an existing employee. FR-07, FR-08.
 *
 * Design note: the manual scenario searches for a known pre-existing employee.
 * The test reads an employee ID from the current shared dataset and searches
 * for that same ID, avoiding reliance on a hard-coded demo record.
 */
public class EmployeeSearchTest extends BaseTest {

    @Test(description = "TS-07: Search for an existing employee")
    public void testSearchForExistingEmployee() {
        DashboardPage dashboardPage = loginPage().loginAs(
                ConfigReader.get("admin.username"), ConfigReader.get("admin.password"));

        PimEmployeeListPage employeeListPage = dashboardPage.goToPimEmployeeList();
        String existingEmployeeId = employeeListPage.getFirstEmployeeId();
        employeeListPage.searchByEmployeeId(existingEmployeeId);

        Assert.assertTrue(employeeListPage.getResultRowCount() >= 1,
                "At least one matching employee row should be displayed.");
        Assert.assertTrue(employeeListPage.gridContainsEmployeeId(existingEmployeeId),
                "The search result should contain the searched employee's ID.");
    }
}
