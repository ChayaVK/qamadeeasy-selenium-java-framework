package com.qamadeeasy.pages;

import com.qamadeeasy.reports.Log;
import com.qamadeeasy.utils.WaitUtils;
import org.openqa.selenium.By;

/** One product: /products/{id} */
public class ProductPage extends BasePage {

    private final By name = By.cssSelector("#product h1");
    private final By price = By.cssSelector("#product [data-testid='product-price']");
    private final By stock = By.cssSelector("[data-testid='stock-status']");
    private final By plus = By.id("plus");
    private final By quantity = By.id("qty");
    private final By addButton = By.id("add");

    public ProductPage open(int productId) {
        Log.step("Open product " + productId);
        openPath("/products/" + productId);
        return waitUntilLoaded();
    }

    public ProductPage waitUntilLoaded() {
        WaitUtils.visible(addButton);
        return this;
    }

    public String name() {
        return text(name);
    }

    public int price() {
        return rupees(text(price));
    }

    public String stockStatus() {
        return text(stock);
    }

    public ProductPage setQuantity(int qty) {
        Log.step("Set quantity to " + qty);
        while (Integer.parseInt(text(quantity)) < qty) {
            click(plus);
        }
        return this;
    }

    public ProductPage addToCart(int expectedCartCount) {
        Log.step("Add to cart");
        click(addButton);
        header().waitForCartCount(expectedCartCount);
        return this;
    }
}
