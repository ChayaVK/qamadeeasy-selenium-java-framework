package com.qamadeeasy.pages;

import com.qamadeeasy.config.ConfigReader;
import com.qamadeeasy.driver.DriverManager;
import com.qamadeeasy.pages.components.HeaderComponent;
import com.qamadeeasy.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** Everything every page can do. Page classes extend it and only describe their own page. */
public abstract class BasePage {

    // #region core
    protected final WebDriver driver;

    protected BasePage() {
        this.driver = DriverManager.getDriver();
    }

    protected void openPath(String path) {
        driver.get(ConfigReader.get("baseUrl") + path);
    }

    protected void click(By locator) {
        WaitUtils.clickable(locator).click();
    }

    protected void type(By locator, String text) {
        WebElement box = WaitUtils.visible(locator);
        box.clear();
        box.sendKeys(text);
    }

    protected String text(By locator) {
        return WaitUtils.visible(locator).getText().trim();
    }

    protected boolean isVisible(By locator) {
        List<WebElement> found = driver.findElements(locator);
        return !found.isEmpty() && found.get(0).isDisplayed();
    }
    // #endregion

    protected List<String> texts(By locator) {
        return driver.findElements(locator).stream().map(e -> e.getText().trim()).toList();
    }

    protected void selectByValue(By locator, String value) {
        new Select(WaitUtils.visible(locator)).selectByValue(value);
    }

    protected void scrollIntoView(By locator) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});", driver.findElement(locator));
    }

    /** Rupee text such as "₹1,299" or "− ₹1,400" as a whole number. */
    protected static int rupees(String text) {
        return Integer.parseInt(text.replaceAll("[^0-9]", ""));
    }

    public String title() {
        return driver.getTitle();
    }

    public HeaderComponent header() {
        return new HeaderComponent();
    }
}
