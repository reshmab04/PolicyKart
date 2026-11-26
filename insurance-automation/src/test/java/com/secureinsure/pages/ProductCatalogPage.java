package com.secureinsure.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class ProductCatalogPage extends BasePage {

    private static final By PAGE_HEADING = By.xpath("//h2[contains(text(),'Product')]");
    private static final By PRODUCT_CARDS = By.cssSelector("[class*='CardContent'], [class*='card']");
    private static final By GET_QUOTE_BUTTONS = By.xpath("//a[contains(text(),'Quote')] | //button[contains(text(),'Quote')]");
    private static final By PRODUCT_NAMES = By.cssSelector("[class*='CardTitle'], h3");

    public ProductCatalogPage(WebDriver driver, WebDriverWait wait) {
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

    public int getProductCardCount() {
        waitUtils.sleep(500);
        return findElements(PRODUCT_CARDS).size();
    }

    public List<WebElement> getProductNames() {
        return findElements(PRODUCT_NAMES);
    }

    public void clickFirstProduct() {
        List<WebElement> cards = findElements(PRODUCT_CARDS);
        if (!cards.isEmpty()) {
            cards.get(0).click();
        }
    }
}
