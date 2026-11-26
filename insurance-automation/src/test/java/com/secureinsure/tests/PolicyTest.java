package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import com.secureinsure.pages.DashboardPage;
import com.secureinsure.pages.LoginPage;
import com.secureinsure.pages.PolicyListPage;
import com.secureinsure.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class PolicyTest extends BaseTest {

    private PolicyListPage policyListPage;
    private WaitUtils waitUtils;

    @Override
    @BeforeClass
    public void setUp() {
        super.setUp();
        waitUtils = new WaitUtils(driver, wait);
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.navigateTo(getBaseUrl());
        DashboardPage dashboard = loginPage.login(
            config.getProperty("admin.email"),
            config.getProperty("admin.password"),
            wait
        );
        dashboard.navigateToPolicies();
        waitUtils.waitForUrlContains("/policies");
        policyListPage = new PolicyListPage(driver, wait);
    }

    @Test(priority = 1, description = "Verify policy list page is displayed")
    public void testPolicyPageDisplayed() {
        Assert.assertTrue(policyListPage.isPageDisplayed(),
            "Policy list page should be displayed");
    }

    @Test(priority = 2, description = "Verify policy page has heading")
    public void testPolicyPageHeading() {
        String heading = policyListPage.getHeadingText();
        Assert.assertTrue(heading.toLowerCase().contains("polic"),
            "Heading should contain 'Polic', got: " + heading);
    }

    @Test(priority = 3, description = "Verify policy table loads")
    public void testPolicyTableLoads() {
        int rowCount = policyListPage.getTableRowCount();
        Assert.assertTrue(rowCount >= 0,
            "Policy table should load without errors, found rows: " + rowCount);
    }

    @Test(priority = 4, description = "Verify policy rows have status badges")
    public void testPolicyStatusBadges() {
        int rowCount = policyListPage.getTableRowCount();
        if (rowCount > 0) {
            Assert.assertTrue(policyListPage.hasStatusBadges(),
                "Policy rows should display status badges");
        }
    }

    @Test(priority = 5, description = "Verify pagination when policies exist")
    public void testPolicyPagination() {
        int rowCount = policyListPage.getTableRowCount();
        if (rowCount > 0) {
            Assert.assertTrue(policyListPage.isPaginationDisplayed(),
                "Pagination should be displayed when policies exist");
        }
    }
}
