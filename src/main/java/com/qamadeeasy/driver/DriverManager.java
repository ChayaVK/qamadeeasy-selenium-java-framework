package com.qamadeeasy.driver;

import com.qamadeeasy.exceptions.FrameworkException;
import org.openqa.selenium.WebDriver;

/** Keeps one WebDriver per thread, so tests can run in parallel without sharing a browser. */
public final class DriverManager {

    // #region threadlocal
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private static final ThreadLocal<BrowserType> BROWSER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void startDriver(BrowserType browser) {
        DRIVER.set(DriverFactory.createDriver(browser));
        BROWSER.set(browser);
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new FrameworkException("No browser for this thread. Did @BeforeMethod run?");
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static BrowserType getBrowser() {
        return BROWSER.get();
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
            DRIVER.remove();
            BROWSER.remove();
        }
    }
    // #endregion
}
