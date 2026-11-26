package com.secureinsure.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class PaymentListPage extends BasePage {

    private static final By PAGE_HEADING = By.xpath("//h2[contains(text(),'Payment')]");
    private static final By TABLE_ROWS = By.cssSelector("table tbody tr");
    private static final By STATUS_BADGES = By.cssSelector("table tbody tr span[class*='badge'], table tbody tr [class*='Badge']");

    public PaymentListPage(WebDriver driver, WebDriverWait wait) {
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

    public void clickFirstRow() {
        waitUtils.sleep(300);
        List<WebElement> rows = findElements(TABLE_ROWS);
        if (!rows.isEmpty()) {
            rows.get(0).click();
        }
    }
}
