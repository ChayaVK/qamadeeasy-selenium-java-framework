package com.qamadeeasy.utils;

import com.qamadeeasy.config.ConfigReader;
import com.qamadeeasy.driver.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Explicit waits with the timeout from config. */
public final class WaitUtils {

    private WaitUtils() {
    }

    public static WebDriverWait waitFor() {
        return new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(ConfigReader.getInt("explicitWait")));
    }

    public static WebElement visible(By locator) {
        return waitFor().until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public static WebElement clickable(By locator) {
        return waitFor().until(ExpectedConditions.elementToBeClickable(locator));
    }

    public static void invisible(By locator) {
        waitFor().until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public static void textToBe(By locator, String text) {
        waitFor().until(ExpectedConditions.textToBe(locator, text));
    }

    public static void urlContains(String part) {
        waitFor().until(ExpectedConditions.urlContains(part));
    }
}
