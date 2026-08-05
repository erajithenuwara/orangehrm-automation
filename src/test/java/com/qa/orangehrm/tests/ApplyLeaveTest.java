package com.qa.orangehrm.tests;

import com.qa.orangehrm.base.BaseTest;
import com.qa.orangehrm.config.ConfigReader;
import com.qa.orangehrm.pages.ApplyLeavePage;
import com.qa.orangehrm.pages.DashboardPage;
import com.qa.orangehrm.pages.MyLeavePage;
import com.qa.orangehrm.utils.TestDataGenerator;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * Automates TS-13: apply for leave using valid data. FR-15, FR-16.
 */
public class ApplyLeaveTest extends BaseTest {

    @Test(description = "TS-13: Apply for leave using valid data")
    public void testApplyLeaveWithValidData() {
        DashboardPage dashboardPage = loginPage().loginAs(
                ConfigReader.get("admin.username"), ConfigReader.get("admin.password"));

        String fromDate = TestDataGenerator.futureDate(7);
        String toDate = TestDataGenerator.futureDate(7); // single-day leave

        ApplyLeavePage applyLeavePage = dashboardPage.goToLeave().goToApply();
        if (!applyLeavePage.selectFirstAvailableLeaveType()) {
            throw new SkipException(
                    "The shared OrangeHRM demo account has no leave type with an available balance.");
        }
        applyLeavePage.setFromDate(fromDate);
        applyLeavePage.setToDate(toDate);

        boolean successToastShown = applyLeavePage.submit();
        Assert.assertTrue(successToastShown, "A success notification should be shown after applying for leave.");

        MyLeavePage myLeavePage = applyLeavePage.goToLeave().goToMyLeave();
        Assert.assertTrue(myLeavePage.hasAtLeastOneLeaveRecord(),
                "The submitted leave request should appear in My Leave.");
    }
}
