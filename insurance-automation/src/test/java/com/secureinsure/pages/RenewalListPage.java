package com.secureinsure.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class RenewalListPage extends BasePage {

    private static final By PAGE_HEADING = By.xpath("//h2[contains(text(),'Renewal')]");
    private static final By TABLE_ROWS = By.cssSelector("table tbody tr");
    private static final By CONFIRM_BUTTONS = By.cssSelector("button[class*='emerald'], button[class*='green']");
    private static final By DECLINE_BUTTONS = By.cssSelector("button[class*='red'], button[class*='destructive']");

    public RenewalListPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public boolean isPageDisplayed() {
        waitUtils.waitForPageLoad();
        waitUtils.sleep(500);
        return isDisplayed(PAGE_HEADING);
    }

    public int getTableRowCount() {
        waitUtils.sleep(500);
        return findElements(TABLE_ROWS).size();
    }

    public boolean hasActionButtons() {
        return !findElements(CONFIRM_BUTTONS).isEmpty() || !findElements(DECLINE_BUTTONS).isEmpty();
    }
}
