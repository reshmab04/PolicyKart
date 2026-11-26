package com.secureinsure.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class NotificationPage extends BasePage {

    private static final By PAGE_HEADING = By.xpath("//h2[contains(text(),'Notification')]");
    private static final By ALL_TAB = By.xpath("//button[contains(text(),'All')]");
    private static final By UNREAD_TAB = By.xpath("//button[contains(text(),'Unread')]");
    private static final By MARK_ALL_READ = By.xpath("//button[contains(text(),'Mark All')]");
    private static final By EMPTY_STATE = By.xpath("//*[contains(text(),'No notifications')]");
    private static final By NOTIFICATION_ITEMS = By.cssSelector("[class*='divide'] > div");

    public NotificationPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public boolean isPageDisplayed() {
        waitUtils.waitForPageLoad();
        return isDisplayed(PAGE_HEADING);
    }

    public boolean isAllTabDisplayed() {
        return isDisplayed(ALL_TAB);
    }

    public boolean isUnreadTabDisplayed() {
        return isDisplayed(UNREAD_TAB);
    }

    public boolean isMarkAllReadDisplayed() {
        return isDisplayed(MARK_ALL_READ);
    }

    public boolean isEmptyStateDisplayed() {
        return isDisplayed(EMPTY_STATE);
    }

    public void clickAllTab() {
        click(ALL_TAB);
    }

    public void clickUnreadTab() {
        click(UNREAD_TAB);
    }

    public int getNotificationCount() {
        waitUtils.sleep(300);
        return findElements(NOTIFICATION_ITEMS).size();
    }
}
