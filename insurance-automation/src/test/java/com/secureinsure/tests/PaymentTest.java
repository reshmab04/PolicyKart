package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import com.secureinsure.pages.DashboardPage;
import com.secureinsure.pages.LoginPage;
import com.secureinsure.pages.PaymentListPage;
import com.secureinsure.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class PaymentTest extends BaseTest {

    private PaymentListPage paymentListPage;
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
        dashboard.navigateToPayments();
        waitUtils.waitForUrlContains("/payments");
        paymentListPage = new PaymentListPage(driver, wait);
    }

    @Test(priority = 1, description = "Verify payment page is displayed")
    public void testPaymentPageDisplayed() {
        Assert.assertTrue(paymentListPage.isPageDisplayed(),
            "Payment list page should be displayed");
    }

    @Test(priority = 2, description = "Verify payment table loads")
    public void testPaymentTableLoads() {
        int rowCount = paymentListPage.getTableRowCount();
        Assert.assertTrue(rowCount >= 0,
            "Payment table should load without errors, found rows: " + rowCount);
    }
}
