package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import com.secureinsure.pages.DashboardPage;
import com.secureinsure.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class DashboardTest extends BaseTest {

    private DashboardPage dashboardPage;

    @Override
    @BeforeClass
    public void setUp() {
        super.setUp();
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.navigateTo(getBaseUrl());
        dashboardPage = loginPage.login(
            config.getProperty("admin.email"),
            config.getProperty("admin.password"),
            wait
        );
    }

    @Test(priority = 1, description = "Verify admin dashboard is displayed after login")
    public void testDashboardDisplayed() {
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
            "Dashboard should be displayed after login");
    }

    @Test(priority = 2, description = "Verify dashboard title contains 'Admin Dashboard'")
    public void testDashboardTitle() {
        String title = dashboardPage.getDashboardTitle();
        Assert.assertTrue(title.contains("Dashboard"),
            "Dashboard title should contain 'Dashboard', got: " + title);
    }

    @Test(priority = 3, description = "Verify stat cards are displayed")
    public void testStatCardsDisplayed() {
        int cardCount = dashboardPage.getStatCardCount();
        Assert.assertTrue(cardCount >= 4,
            "Should have at least 4 stat cards, found: " + cardCount);
    }

    @Test(priority = 4, description = "Verify Recent Activity section is present")
    public void testRecentActivitySection() {
        Assert.assertTrue(dashboardPage.isRecentActivityDisplayed(),
            "Recent Activity section should be displayed on admin dashboard");
    }

    @Test(priority = 5, description = "Verify sidebar navigation has expected links")
    public void testSidebarNavigation() {
        int navCount = dashboardPage.getSidebarNavItemCount();
        Assert.assertTrue(navCount >= 8,
            "Sidebar should have at least 8 navigation links, found: " + navCount);
    }

    @Test(priority = 6, description = "Verify sidebar has Dashboard link")
    public void testSidebarDashboardLink() {
        Assert.assertTrue(dashboardPage.isSidebarLinkPresent("Dashboard"),
            "Sidebar should contain Dashboard link");
    }

    @Test(priority = 7, description = "Verify sidebar has Customers link")
    public void testSidebarCustomersLink() {
        Assert.assertTrue(dashboardPage.isSidebarLinkPresent("Customers"),
            "Sidebar should contain Customers link");
    }

    @Test(priority = 8, description = "Verify sidebar has Policies link")
    public void testSidebarPoliciesLink() {
        Assert.assertTrue(dashboardPage.isSidebarLinkPresent("Policies"),
            "Sidebar should contain Policies link");
    }
}
