package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import com.secureinsure.pages.AuditLogPage;
import com.secureinsure.pages.DashboardPage;
import com.secureinsure.pages.LoginPage;
import com.secureinsure.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class AuditLogTest extends BaseTest {

    private AuditLogPage auditLogPage;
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
        dashboard.navigateToAuditLog();
        waitUtils.waitForUrlContains("/audit");
        auditLogPage = new AuditLogPage(driver, wait);
    }

    @Test(priority = 1, description = "Verify audit log page is displayed")
    public void testAuditLogPageDisplayed() {
        Assert.assertTrue(auditLogPage.isPageDisplayed(),
            "Audit log page should be displayed");
    }

    @Test(priority = 2, description = "Verify audit log heading")
    public void testAuditLogHeading() {
        String heading = auditLogPage.getHeadingText();
        Assert.assertTrue(heading.toLowerCase().contains("audit"),
            "Heading should contain 'Audit', got: " + heading);
    }

    @Test(priority = 3, description = "Verify audit log table has entries")
    public void testAuditLogTableHasEntries() {
        int rowCount = auditLogPage.getTableRowCount();
        Assert.assertTrue(rowCount > 0,
            "Audit log should have at least one entry after login, found: " + rowCount);
    }

    @Test(priority = 4, description = "Verify action badges are displayed")
    public void testActionBadgesDisplayed() {
        Assert.assertTrue(auditLogPage.hasActionBadges(),
            "Audit log entries should display action badges");
    }

    @Test(priority = 5, description = "Verify entity filter is present")
    public void testEntityFilterPresent() {
        Assert.assertTrue(auditLogPage.isFilterDisplayed(),
            "Entity filter dropdown should be displayed");
    }

    @Test(priority = 6, description = "Verify pagination on audit log")
    public void testAuditLogPagination() {
        Assert.assertTrue(auditLogPage.isPaginationDisplayed(),
            "Pagination should be displayed on audit log");
    }
}
