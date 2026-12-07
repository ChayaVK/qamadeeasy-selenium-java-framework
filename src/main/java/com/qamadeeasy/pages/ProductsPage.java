package com.qamadeeasy.pages;

import com.qamadeeasy.reports.Log;
import com.qamadeeasy.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** The product list: /products, with search, filters and sorting. */
public class ProductsPage extends BasePage {

    private final By resultCount = By.id("result-count");
    private final By productNames = By.cssSelector("[data-testid='product-name']");
    private final By productPrices = By.cssSelector("[data-testid='product-price']");
    private final By productCards = By.cssSelector("[data-testid='product-card']");
    private final By sortDropdown = By.id("sort");
    private final By applyFilters = By.cssSelector("#filters button[type='submit']");
    private final By noResults = By.cssSelector("[data-testid='no-results']");

    public ProductsPage open() {
        Log.step("Open the products page");
        openPath("/products");
        return waitForResults();
    }

    public String resultCount() {
        return text(resultCount);
    }

    /** Waits until the list has loaded: either products or the "no results" message. */
    public ProductsPage waitForResults() {
        WaitUtils.waitFor().until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(productCards),
                ExpectedConditions.visibilityOfElementLocated(noResults)));
        return this;
    }

    public List<String> productNames() {
        waitForResults();
        return texts(productNames);
    }

    public List<Integer> prices() {
        return texts(productPrices).stream().map(BasePage::rupees).toList();
    }

    public List<String> cardTexts() {
        waitForResults();
        return texts(productCards);
    }

    public ProductsPage sortBy(String value) {
        Log.step("Sort by " + value);
        selectByValue(sortDropdown, value);
        WaitUtils.urlContains("sort=" + value);
        return this;
    }

    public ProductsPage filterByCategory(String category) {
        Log.step("Filter by category " + category);
        click(By.cssSelector("input[name='category'][value='" + category + "']"));
        click(applyFilters);
        WaitUtils.urlContains("category=" + category);
        return this;
    }

    public ProductPage openProduct(String name) {
        Log.step("Open product '" + name + "'");
        click(By.linkText(name));
        return new ProductPage().waitUntilLoaded();
    }
}
