package com.secureinsure.tests;

import com.secureinsure.base.BaseTest;
import com.secureinsure.pages.DashboardPage;
import com.secureinsure.pages.LoginPage;
import com.secureinsure.pages.ProductCatalogPage;
import com.secureinsure.utils.WaitUtils;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class ProductCatalogTest extends BaseTest {

    private ProductCatalogPage productCatalogPage;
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
        dashboard.navigateToProducts();
        waitUtils.waitForUrlContains("/products");
        productCatalogPage = new ProductCatalogPage(driver, wait);
    }

    @Test(priority = 1, description = "Verify product catalog page is displayed")
    public void testProductCatalogDisplayed() {
        Assert.assertTrue(productCatalogPage.isPageDisplayed(),
            "Product catalog page should be displayed");
    }

    @Test(priority = 2, description = "Verify product catalog heading")
    public void testProductCatalogHeading() {
        String heading = productCatalogPage.getHeadingText();
        Assert.assertTrue(heading.toLowerCase().contains("product"),
            "Heading should contain 'Product', got: " + heading);
    }

    @Test(priority = 3, description = "Verify product cards are displayed")
    public void testProductCardsDisplayed() {
        int cardCount = productCatalogPage.getProductCardCount();
        Assert.assertTrue(cardCount >= 1,
            "Should have at least 1 product card, found: " + cardCount);
    }

    @Test(priority = 4, description = "Verify product names are visible")
    public void testProductNamesVisible() {
        int nameCount = productCatalogPage.getProductNames().size();
        Assert.assertTrue(nameCount >= 1,
            "Product names should be visible, found: " + nameCount);
    }
}
