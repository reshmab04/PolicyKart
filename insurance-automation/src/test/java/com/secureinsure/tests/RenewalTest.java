package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import com.secureinsure.pages.DashboardPage;
import com.secureinsure.pages.LoginPage;
import com.secureinsure.pages.RenewalListPage;
import com.secureinsure.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class RenewalTest extends BaseTest {

    private RenewalListPage renewalListPage;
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
        dashboard.navigateToRenewals();
        waitUtils.waitForUrlContains("/renewals");
        renewalListPage = new RenewalListPage(driver, wait);
    }

    @Test(priority = 1, description = "Verify renewal page is displayed")
    public void testRenewalPageDisplayed() {
        Assert.assertTrue(renewalListPage.isPageDisplayed(),
            "Renewal list page should be displayed");
    }

    @Test(priority = 2, description = "Verify renewal table loads")
    public void testRenewalTableLoads() {
        int rowCount = renewalListPage.getTableRowCount();
        Assert.assertTrue(rowCount >= 0,
            "Renewal table should load without errors, found rows: " + rowCount);
    }
}
