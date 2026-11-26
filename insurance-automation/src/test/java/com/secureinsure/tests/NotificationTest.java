package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import com.secureinsure.pages.DashboardPage;
import com.secureinsure.pages.LoginPage;
import com.secureinsure.pages.NotificationPage;
import com.secureinsure.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class NotificationTest extends BaseTest {

    private NotificationPage notificationPage;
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
        dashboard.navigateToNotifications();
        waitUtils.waitForUrlContains("/notifications");
        notificationPage = new NotificationPage(driver, wait);
    }

    @Test(priority = 1, description = "Verify notification page is displayed")
    public void testNotificationPageDisplayed() {
        Assert.assertTrue(notificationPage.isPageDisplayed(),
            "Notification page should be displayed");
    }

    @Test(priority = 2, description = "Verify All tab is displayed")
    public void testAllTabDisplayed() {
        Assert.assertTrue(notificationPage.isAllTabDisplayed(),
            "All tab should be displayed on notifications page");
    }

    @Test(priority = 3, description = "Verify Unread tab is displayed")
    public void testUnreadTabDisplayed() {
        Assert.assertTrue(notificationPage.isUnreadTabDisplayed(),
            "Unread tab should be displayed on notifications page");
    }

    @Test(priority = 4, description = "Verify Mark All Read button is present")
    public void testMarkAllReadButton() {
        Assert.assertTrue(notificationPage.isMarkAllReadDisplayed(),
            "Mark All Read button should be displayed");
    }

    @Test(priority = 5, description = "Verify clicking Unread tab works")
    public void testClickUnreadTab() {
        notificationPage.clickUnreadTab();
        waitUtils.sleep(500);
        notificationPage.clickAllTab();
        waitUtils.sleep(500);
        Assert.assertTrue(notificationPage.isPageDisplayed(),
            "Page should remain displayed after switching tabs");
    }
}
