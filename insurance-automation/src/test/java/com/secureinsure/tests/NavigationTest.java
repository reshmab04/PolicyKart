package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import com.secureinsure.pages.DashboardPage;
import com.secureinsure.pages.LoginPage;
import com.secureinsure.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class NavigationTest extends BaseTest {

    private DashboardPage dashboardPage;
    private WaitUtils waitUtils;

    @Override
    @BeforeClass
    public void setUp() {
        super.setUp();
        waitUtils = new WaitUtils(driver, wait);
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.navigateTo(getBaseUrl());
        dashboardPage = loginPage.login(
            config.getProperty("admin.email"),
            config.getProperty("admin.password"),
            wait
        );
    }

    @Test(priority = 1, description = "Navigate to Customers page via sidebar")
    public void testNavigateToCustomers() {
        dashboardPage.navigateToCustomers();
        waitUtils.waitForUrlContains("/customers");
        Assert.assertTrue(driver.getCurrentUrl().contains("/customers"),
            "URL should contain /customers");
    }

    @Test(priority = 2, description = "Navigate to Products page via sidebar")
    public void testNavigateToProducts() {
        dashboardPage.navigateToProducts();
        waitUtils.waitForUrlContains("/products");
        Assert.assertTrue(driver.getCurrentUrl().contains("/products"),
            "URL should contain /products");
    }

    @Test(priority = 3, description = "Navigate to Policies page via sidebar")
    public void testNavigateToPolicies() {
        dashboardPage.navigateToPolicies();
        waitUtils.waitForUrlContains("/policies");
        Assert.assertTrue(driver.getCurrentUrl().contains("/policies"),
            "URL should contain /policies");
    }

    @Test(priority = 4, description = "Navigate to Claims page via sidebar")
    public void testNavigateToClaims() {
        dashboardPage.navigateToClaims();
        waitUtils.waitForUrlContains("/claims");
        Assert.assertTrue(driver.getCurrentUrl().contains("/claims"),
            "URL should contain /claims");
    }

    @Test(priority = 5, description = "Navigate to Payments page via sidebar")
    public void testNavigateToPayments() {
        dashboardPage.navigateToPayments();
        waitUtils.waitForUrlContains("/payments");
        Assert.assertTrue(driver.getCurrentUrl().contains("/payments"),
            "URL should contain /payments");
    }

    @Test(priority = 6, description = "Navigate to Notifications page via sidebar")
    public void testNavigateToNotifications() {
        dashboardPage.navigateToNotifications();
        waitUtils.waitForUrlContains("/notifications");
        Assert.assertTrue(driver.getCurrentUrl().contains("/notifications"),
            "URL should contain /notifications");
    }

    @Test(priority = 7, description = "Navigate to Audit Log page via sidebar")
    public void testNavigateToAuditLog() {
        dashboardPage.navigateToAuditLog();
        waitUtils.waitForUrlContains("/audit");
        Assert.assertTrue(driver.getCurrentUrl().contains("/audit"),
            "URL should contain /audit");
    }

    @Test(priority = 8, description = "Navigate to Renewals page via sidebar")
    public void testNavigateToRenewals() {
        dashboardPage.navigateToRenewals();
        waitUtils.waitForUrlContains("/renewals");
        Assert.assertTrue(driver.getCurrentUrl().contains("/renewals"),
            "URL should contain /renewals");
    }
}
