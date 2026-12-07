package com.qamadeeasy.pages;

import com.qamadeeasy.reports.Log;
import com.qamadeeasy.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** The cart: /cart */
public class CartPage extends BasePage {

    private final By rows = By.cssSelector("[data-testid='cart-row']");
    private final By emptyMessage = By.cssSelector("[data-testid='empty-cart']");
    private final By emptyCartButton = By.id("empty-cart");
    private final By couponBox = By.name("code");
    private final By applyCoupon = By.cssSelector("#coupon-form button");
    private final By couponApplied = By.cssSelector("[data-testid='coupon-applied']");
    private final By couponError = By.cssSelector("[data-testid='coupon-error']");
    private final By subtotal = By.cssSelector("[data-testid='subtotal']");
    private final By discount = By.cssSelector("[data-testid='discount']");
    private final By total = By.cssSelector("[data-testid='total']");
    private final By checkout = By.linkText("Proceed to checkout");

    public CartPage open() {
        Log.step("Open the cart page");
        openPath("/cart");
        return waitUntilLoaded();
    }

    public CartPage waitUntilLoaded() {
        WaitUtils.waitFor().until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(rows),
                ExpectedConditions.visibilityOfElementLocated(emptyMessage)));
        return this;
    }

    public boolean isEmpty() {
        return isVisible(emptyMessage);
    }

    public int itemCount() {
        return driver.findElements(rows).size();
    }

    public int lineTotal(String productName) {
        WebElement row = driver.findElement(By.xpath(
                "//tr[@data-testid='cart-row'][.//a[normalize-space()='" + productName + "']]"));
        return rupees(row.findElement(By.cssSelector("[data-testid='line-total']")).getText());
    }

    public CartPage emptyCart() {
        Log.step("Empty the cart (and confirm)");
        click(emptyCartButton);
        WaitUtils.waitFor().until(ExpectedConditions.alertIsPresent()).accept();
        WaitUtils.visible(emptyMessage);
        return this;
    }

    // #region coupon
    public CartPage applyCoupon(String code) {
        Log.step("Apply coupon " + code);
        type(couponBox, code);
        click(applyCoupon);
        WaitUtils.waitFor().until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(couponApplied),
                ExpectedConditions.visibilityOfElementLocated(couponError)));
        return this;
    }

    public String couponError() {
        return isVisible(couponError) ? text(couponError) : "";
    }

    public int subtotal() {
        return rupees(text(subtotal));
    }

    public int discount() {
        return rupees(text(discount));
    }

    public int total() {
        return rupees(text(total));
    }
    // #endregion

    public CheckoutPage proceedToCheckout() {
        Log.step("Proceed to checkout");
        click(checkout);
        return new CheckoutPage().waitUntilLoaded();
    }
}
