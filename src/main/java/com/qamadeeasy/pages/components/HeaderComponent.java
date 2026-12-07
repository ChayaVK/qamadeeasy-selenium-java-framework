package com.qamadeeasy.pages.components;

import com.qamadeeasy.pages.BasePage;
import com.qamadeeasy.pages.CartPage;
import com.qamadeeasy.pages.LoginPage;
import com.qamadeeasy.pages.ProductsPage;
import com.qamadeeasy.reports.Log;
import com.qamadeeasy.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;

/** The header that appears on every page: search, cart badge, user menu. */
public class HeaderComponent extends BasePage {

    // #region header
    private final By searchBox = By.cssSelector("[data-testid='header-search']");
    private final By cartLink = By.cssSelector("[data-testid='cart-link']");
    private final By cartCount = By.cssSelector("[data-testid='cart-count']");
    private final By userMenu = By.cssSelector("[data-testid='user-menu']");
    private final By logoutButton = By.cssSelector("[data-testid='logout']");

    public ProductsPage search(String term) {
        Log.step("Search for '" + term + "'");
        type(searchBox, term);
        driver.findElement(searchBox).sendKeys(Keys.ENTER);
        WaitUtils.urlContains("search=");
        return new ProductsPage();
    }

    public int cartCount() {
        return Integer.parseInt(text(cartCount));
    }

    public void waitForCartCount(int expected) {
        WaitUtils.textToBe(cartCount, String.valueOf(expected));
    }

    public CartPage openCart() {
        Log.step("Open the cart");
        click(cartLink);
        return new CartPage().waitUntilLoaded();
    }

    public String greeting() {
        return text(userMenu);
    }

    public LoginPage logout() {
        Log.step("Log out");
        click(userMenu);
        click(logoutButton);
        WaitUtils.urlContains("/login");
        return new LoginPage();
    }
    // #endregion
}
