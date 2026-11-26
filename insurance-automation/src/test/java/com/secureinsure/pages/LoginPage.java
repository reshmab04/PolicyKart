package com.secureinsure.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage extends BasePage {

    private static final By EMAIL_INPUT = By.cssSelector("input[type='email'], input[name='email'], input[placeholder*='email' i]");
    private static final By PASSWORD_INPUT = By.cssSelector("input[type='password']");
    private static final By SIGN_IN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By ERROR_MESSAGE = By.cssSelector("[role='alert'], .text-destructive, [data-sonner-toast]");
    private static final By PAGE_HEADING = By.cssSelector("h1, h2");
    private static final By LOGO = By.cssSelector("img[alt*='SecureInsure' i], .logo, [class*='logo']");

    public LoginPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public LoginPage navigateTo(String baseUrl) {
        driver.get(baseUrl + "/login");
        waitUtils.waitForPageLoad();
        return this;
    }

    public LoginPage enterEmail(String email) {
        type(EMAIL_INPUT, email);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(PASSWORD_INPUT, password);
        return this;
    }

    public void clickSignIn() {
        click(SIGN_IN_BUTTON);
    }

    public DashboardPage loginAs(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        clickSignIn();
        waitUtils.waitForUrlContains("/dashboard");
        return new DashboardPage(driver, wait);
    }

    public DashboardPage login(String email, String password, WebDriverWait wait) {
        enterEmail(email);
        enterPassword(password);
        clickSignIn();
        waitUtils.waitForUrlContains("/dashboard");
        return new DashboardPage(driver, wait);
    }

    public boolean isLoginPageDisplayed() {
        return isDisplayed(EMAIL_INPUT) && isDisplayed(PASSWORD_INPUT);
    }

    public boolean isErrorDisplayed() {
        waitUtils.sleep(1000);
        return isDisplayed(ERROR_MESSAGE);
    }

    public String getErrorMessage() {
        return getText(ERROR_MESSAGE);
    }

    public boolean isSignInButtonEnabled() {
        return driver.findElement(SIGN_IN_BUTTON).isEnabled();
    }

    public String getHeadingText() {
        return getText(PAGE_HEADING);
    }
}
