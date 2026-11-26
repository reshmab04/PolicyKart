package com.secureinsure.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class DashboardPage extends BasePage {

    private static final By DASHBOARD_HEADING = By.xpath("//h2[contains(text(),'Dashboard')]");
    private static final By STAT_CARDS = By.cssSelector("[class*='CardContent'], [class*='card-content']");
    private static final By RECENT_ACTIVITY_SECTION = By.xpath("//*[contains(text(),'Recent Activity')]");
    private static final By SIDEBAR_NAV_ITEMS = By.cssSelector("nav a, aside a");
    private static final By USER_MENU_BUTTON = By.cssSelector("[class*='avatar'], button[class*='user']");
    private static final By LOGOUT_BUTTON = By.xpath("//button[contains(text(),'Logout')] | //*[contains(text(),'Logout')]");

    // Sidebar navigation links
    private static final By NAV_CUSTOMERS = By.xpath("//a[contains(@href,'/customers')]");
    private static final By NAV_PRODUCTS = By.xpath("//a[contains(@href,'/products')]");
    private static final By NAV_QUOTES = By.xpath("//a[contains(@href,'/quotes')]");
    private static final By NAV_APPLICATIONS = By.xpath("//a[contains(@href,'/applications')]");
    private static final By NAV_POLICIES = By.xpath("//a[contains(@href,'/policies')]");
    private static final By NAV_PAYMENTS = By.xpath("//a[contains(@href,'/payments')]");
    private static final By NAV_CLAIMS = By.xpath("//a[contains(@href,'/claims')]");
    private static final By NAV_RENEWALS = By.xpath("//a[contains(@href,'/renewals')]");
    private static final By NAV_NOTIFICATIONS = By.xpath("//a[contains(@href,'/notifications')]");
    private static final By NAV_AUDIT = By.xpath("//a[contains(@href,'/audit')]");

    public DashboardPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public boolean isDashboardDisplayed() {
        waitUtils.waitForPageLoad();
        return isDisplayed(DASHBOARD_HEADING);
    }

    public String getDashboardTitle() {
        return getText(DASHBOARD_HEADING);
    }

    public int getStatCardCount() {
        waitUtils.sleep(500);
        return findElements(STAT_CARDS).size();
    }

    public boolean isRecentActivityDisplayed() {
        return isDisplayed(RECENT_ACTIVITY_SECTION);
    }

    public int getSidebarNavItemCount() {
        return findElements(SIDEBAR_NAV_ITEMS).size();
    }

    public List<WebElement> getSidebarNavItems() {
        return findElements(SIDEBAR_NAV_ITEMS);
    }

    public void navigateToCustomers() { click(NAV_CUSTOMERS); }
    public void navigateToProducts() { click(NAV_PRODUCTS); }
    public void navigateToQuotes() { click(NAV_QUOTES); }
    public void navigateToApplications() { click(NAV_APPLICATIONS); }
    public void navigateToPolicies() { click(NAV_POLICIES); }
    public void navigateToPayments() { click(NAV_PAYMENTS); }
    public void navigateToClaims() { click(NAV_CLAIMS); }
    public void navigateToRenewals() { click(NAV_RENEWALS); }
    public void navigateToNotifications() { click(NAV_NOTIFICATIONS); }
    public void navigateToAuditLog() { click(NAV_AUDIT); }

    public boolean isSidebarLinkPresent(String linkText) {
        By locator = By.xpath("//a[contains(text(),'" + linkText + "')]");
        return isDisplayed(locator);
    }

    public void clickUserMenu() {
        click(USER_MENU_BUTTON);
    }

    public void logout() {
        clickUserMenu();
        waitUtils.sleep(300);
        click(LOGOUT_BUTTON);
    }
}
