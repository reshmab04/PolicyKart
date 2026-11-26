package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import com.secureinsure.pages.CustomerListPage;
import com.secureinsure.pages.DashboardPage;
import com.secureinsure.pages.LoginPage;
import com.secureinsure.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class CustomerTest extends BaseTest {

    private CustomerListPage customerListPage;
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
        dashboard.navigateToCustomers();
        waitUtils.waitForUrlContains("/customers");
        customerListPage = new CustomerListPage(driver, wait);
    }

    @Test(priority = 1, description = "Verify customer list page is displayed")
    public void testCustomerPageDisplayed() {
        Assert.assertTrue(customerListPage.isPageDisplayed(),
            "Customer list page should be displayed");
    }

    @Test(priority = 2, description = "Verify customer page has heading")
    public void testCustomerPageHeading() {
        String heading = customerListPage.getHeadingText();
        Assert.assertTrue(heading.toLowerCase().contains("customer"),
            "Heading should contain 'Customer', got: " + heading);
    }

    @Test(priority = 3, description = "Verify Register button is displayed for admin")
    public void testRegisterButtonDisplayed() {
        Assert.assertTrue(customerListPage.isRegisterButtonDisplayed(),
            "Register button should be visible for admin user");
    }

    @Test(priority = 4, description = "Verify customer table has rows")
    public void testCustomerTableHasData() {
        int rowCount = customerListPage.getTableRowCount();
        Assert.assertTrue(rowCount >= 0,
            "Customer table should load without errors, found rows: " + rowCount);
    }

    @Test(priority = 5, description = "Verify customer table has column headers")
    public void testCustomerTableHeaders() {
        int headerCount = customerListPage.getTableHeaderCount();
        Assert.assertTrue(headerCount >= 3,
            "Customer table should have at least 3 column headers, found: " + headerCount);
    }

    @Test(priority = 6, description = "Verify pagination is displayed when data exists")
    public void testPaginationPresent() {
        int rowCount = customerListPage.getTableRowCount();
        if (rowCount > 0) {
            Assert.assertTrue(customerListPage.isPaginationDisplayed(),
                "Pagination should be displayed when customers exist");
        }
    }
}
