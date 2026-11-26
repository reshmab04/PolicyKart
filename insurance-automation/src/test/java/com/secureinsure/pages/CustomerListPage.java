package com.secureinsure.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class CustomerListPage extends BasePage {

    private static final By PAGE_HEADING = By.xpath("//h2[contains(text(),'Customer')]");
    private static final By REGISTER_BUTTON = By.xpath("//a[contains(@href,'register')] | //button[contains(text(),'Register')]");
    private static final By TABLE_ROWS = By.cssSelector("table tbody tr");
    private static final By TABLE_HEADERS = By.cssSelector("table thead th");
    private static final By SEARCH_INPUT = By.cssSelector("input[placeholder*='search' i], input[placeholder*='Search']");
    private static final By PAGINATION_NEXT = By.xpath("//button[contains(@class,'outline')][last()]");
    private static final By PAGINATION_INFO = By.xpath("//*[contains(text(),'Showing')]");
    private static final By EMPTY_STATE = By.xpath("//*[contains(text(),'No customers')]");

    public CustomerListPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public boolean isPageDisplayed() {
        waitUtils.waitForPageLoad();
        return isDisplayed(PAGE_HEADING);
    }

    public String getHeadingText() {
        return getText(PAGE_HEADING);
    }

    public int getTableRowCount() {
        waitUtils.sleep(500);
        List<WebElement> rows = findElements(TABLE_ROWS);
        return rows.size();
    }

    public boolean isRegisterButtonDisplayed() {
        return isDisplayed(REGISTER_BUTTON);
    }

    public void clickRegister() {
        click(REGISTER_BUTTON);
    }

    public void clickFirstRow() {
        waitUtils.sleep(300);
        List<WebElement> rows = findElements(TABLE_ROWS);
        if (!rows.isEmpty()) {
            rows.get(0).click();
        }
    }

    public boolean isEmptyStateDisplayed() {
        return isDisplayed(EMPTY_STATE);
    }

    public boolean isPaginationDisplayed() {
        return isDisplayed(PAGINATION_INFO);
    }

    public void searchCustomer(String query) {
        type(SEARCH_INPUT, query);
    }

    public int getTableHeaderCount() {
        return findElements(TABLE_HEADERS).size();
    }
}
