package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import com.secureinsure.pages.DashboardPage;
import com.secureinsure.pages.LoginPage;
import com.secureinsure.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    private LoginPage loginPage;
    private WaitUtils waitUtils;

    @Override
    @BeforeClass
    public void setUp() {
        super.setUp();
        waitUtils = new WaitUtils(driver, wait);
    }

    @BeforeMethod
    public void init() {
        loginPage = new LoginPage(driver, wait);
        loginPage.navigateTo(getBaseUrl());
    }

    @Test(priority = 1, description = "Verify login page is displayed")
    public void testLoginPageDisplayed() {
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
            "Login page should display email and password fields");
    }

    @Test(priority = 2, description = "Verify successful admin login redirects to dashboard")
    public void testValidAdminLogin() {
        DashboardPage dashboard = loginPage.login(
            config.getProperty("admin.email"),
            config.getProperty("admin.password"),
            wait
        );
        Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard"),
            "Should redirect to /dashboard after login");
        Assert.assertTrue(dashboard.isDashboardDisplayed(),
            "Dashboard heading should be visible");
    }

    @Test(priority = 3, description = "Verify invalid password shows error")
    public void testInvalidPassword() {
        loginPage.enterEmail(config.getProperty("admin.email"));
        loginPage.enterPassword("wrongpassword");
        loginPage.clickSignIn();
        waitUtils.sleep(1500);
        Assert.assertTrue(
            driver.getCurrentUrl().contains("/login"),
            "Should remain on login page after invalid credentials"
        );
    }

    @Test(priority = 4, description = "Verify empty fields prevent submission")
    public void testEmptyFieldsValidation() {
        loginPage.clickSignIn();
        waitUtils.sleep(500);
        Assert.assertTrue(
            driver.getCurrentUrl().contains("/login"),
            "Should remain on login page when fields are empty"
        );
    }

    @Test(priority = 5, description = "Verify login page has Sign In button")
    public void testSignInButtonPresent() {
        Assert.assertTrue(loginPage.isSignInButtonEnabled(),
            "Sign In button should be present and enabled");
    }
}
