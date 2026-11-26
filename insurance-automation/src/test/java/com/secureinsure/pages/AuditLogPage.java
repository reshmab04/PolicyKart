package com.secureinsure.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class AuditLogPage extends BasePage {

    private static final By PAGE_HEADING = By.xpath("//h2[contains(text(),'Audit')]");
    private static final By ENTITY_FILTER = By.cssSelector("[role='combobox'], select");
    private static final By TABLE_ROWS = By.cssSelector("table tbody tr");
    private static final By ACTION_BADGES = By.cssSelector("table tbody tr span[class*='badge'], table tbody tr [class*='Badge']");
    private static final By PAGINATION_INFO = By.xpath("//*[contains(text(),'Showing')]");
    private static final By EMPTY_STATE = By.xpath("//*[contains(text(),'No audit')]");

    public AuditLogPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public boolean isPageDisplayed() {
        waitUtils.waitForPageLoad();
        waitUtils.sleep(500);
        return isDisplayed(PAGE_HEADING);
    }

    public String getHeadingText() {
        return getText(PAGE_HEADING);
    }

    public int getTableRowCount() {
        waitUtils.sleep(500);
        return findElements(TABLE_ROWS).size();
    }

    public boolean hasActionBadges() {
        return !findElements(ACTION_BADGES).isEmpty();
    }

    public boolean isFilterDisplayed() {
        return isDisplayed(ENTITY_FILTER);
    }

    public boolean isPaginationDisplayed() {
        return isDisplayed(PAGINATION_INFO);
    }

    public void clickFirstRow() {
        waitUtils.sleep(300);
        List<WebElement> rows = findElements(TABLE_ROWS);
        if (!rows.isEmpty()) {
            rows.get(0).click();
        }
    }
}
