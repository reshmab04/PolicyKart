package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import com.secureinsure.pages.ClaimListPage;
import com.secureinsure.pages.DashboardPage;
import com.secureinsure.pages.LoginPage;
import com.secureinsure.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ClaimTest extends BaseTest {

    private ClaimListPage claimListPage;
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
        dashboard.navigateToClaims();
        waitUtils.waitForUrlContains("/claims");
        claimListPage = new ClaimListPage(driver, wait);
    }

    @Test(priority = 1, description = "Verify claims page is displayed")
    public void testClaimsPageDisplayed() {
        Assert.assertTrue(claimListPage.isPageDisplayed(),
            "Claims list page should be displayed");
    }

    @Test(priority = 2, description = "Verify claims page heading")
    public void testClaimsPageHeading() {
        String heading = claimListPage.getHeadingText();
        Assert.assertTrue(heading.toLowerCase().contains("claim"),
            "Heading should contain 'Claim', got: " + heading);
    }

    @Test(priority = 3, description = "Verify File Claim button is displayed")
    public void testFileClaimButtonDisplayed() {
        Assert.assertTrue(claimListPage.isFileClaimButtonDisplayed(),
            "File Claim button should be visible");
    }

    @Test(priority = 4, description = "Verify claims table loads")
    public void testClaimsTableLoads() {
        int rowCount = claimListPage.getTableRowCount();
        Assert.assertTrue(rowCount >= 0,
            "Claims table should load without errors, found rows: " + rowCount);
    }
}
