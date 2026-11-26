package com.secureinsure.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Properties;

public class BaseTest {

    protected static WebDriver driver;
    protected static WebDriverWait wait;
    protected static Properties config;

    @BeforeSuite
    public void loadConfig() throws IOException {
        config = new Properties();
        config.load(new FileInputStream("src/test/resources/config.properties"));
    }

    @BeforeClass
    public void setUp() {
        String browser = config.getProperty("browser", "chrome");
        boolean headless = Boolean.parseBoolean(config.getProperty("headless", "true"));

        if (browser.equalsIgnoreCase("firefox")) {
            WebDriverManager.firefoxdriver().setup();
            FirefoxOptions options = new FirefoxOptions();
            if (headless) options.addArguments("--headless");
            driver = new FirefoxDriver(options);
        } else {
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();
            if (headless) {
                options.addArguments("--headless=new");
                options.addArguments("--no-sandbox");
                options.addArguments("--disable-dev-shm-usage");
            }
            options.addArguments("--window-size=1920,1080");
            options.addArguments("--disable-gpu");
            driver = new ChromeDriver(options);
        }

        int implicitWait = Integer.parseInt(config.getProperty("implicit.wait", "10"));
        int pageLoad = Integer.parseInt(config.getProperty("page.load.timeout", "30"));

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoad));

        int explicitWait = Integer.parseInt(config.getProperty("explicit.wait", "15"));
        wait = new WebDriverWait(driver, Duration.ofSeconds(explicitWait));
    }

    @AfterMethod
    public void captureScreenshotOnFailure(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            boolean capture = Boolean.parseBoolean(config.getProperty("screenshot.on.failure", "true"));
            if (capture && driver instanceof TakesScreenshot) {
                try {
                    File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                    String dir = config.getProperty("screenshot.dir", "screenshots/");
                    Path destDir = Paths.get(dir);
                    Files.createDirectories(destDir);
                    String filename = result.getName() + "_" + System.currentTimeMillis() + ".png";
                    Files.copy(src.toPath(), destDir.resolve(filename));
                    System.out.println("Screenshot saved: " + destDir.resolve(filename));
                } catch (IOException e) {
                    System.err.println("Failed to save screenshot: " + e.getMessage());
                }
            }
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    protected void navigateTo(String path) {
        driver.get(config.getProperty("base.url") + path);
    }

    protected String getBaseUrl() {
        return config.getProperty("base.url");
    }
}
