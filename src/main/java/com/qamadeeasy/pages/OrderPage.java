package com.qamadeeasy.pages;

import com.qamadeeasy.utils.WaitUtils;
import org.openqa.selenium.By;

/** Order details: /orders/{id} */
public class OrderPage extends BasePage {

    private final By success = By.cssSelector("[data-testid='order-success']");
    private final By status = By.cssSelector("[data-testid='order-status']");
    private final By total = By.cssSelector("[data-testid='order-total']");

    public OrderPage waitUntilLoaded() {
        WaitUtils.visible(status);
        return this;
    }

    public String successMessage() {
        return text(success);
    }

    public String orderId() {
        return successMessage().replaceAll("[^0-9]", "");
    }

    public String status() {
        return text(status);
    }

    public int total() {
        return rupees(text(total));
    }
}
