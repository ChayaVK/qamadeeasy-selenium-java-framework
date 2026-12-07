package com.qamadeeasy.pages;

import com.qamadeeasy.models.Address;
import com.qamadeeasy.reports.Log;
import com.qamadeeasy.utils.WaitUtils;
import org.openqa.selenium.By;

/** Checkout: /checkout */
public class CheckoutPage extends BasePage {

    private final By fullName = By.id("fullName");
    private final By line1 = By.id("line1");
    private final By city = By.id("city");
    private final By pincode = By.id("pincode");
    private final By phone = By.id("phone");
    private final By placeOrder = By.id("place-order");

    public CheckoutPage open() {
        Log.step("Open checkout");
        openPath("/checkout");
        return waitUntilLoaded();
    }

    public CheckoutPage waitUntilLoaded() {
        WaitUtils.visible(placeOrder);
        return this;
    }

    public CheckoutPage fillAddress(Address address) {
        Log.step("Fill the shipping address for " + address.fullName());
        type(fullName, address.fullName());
        type(line1, address.line1());
        type(city, address.city());
        type(pincode, address.pincode());
        type(phone, address.phone());
        return this;
    }

    public CheckoutPage choosePayment(String method) {
        Log.step("Choose payment: " + method);
        click(By.cssSelector("input[name='payment'][value='" + method + "']"));
        return this;
    }

    public OrderPage placeOrder() {
        Log.step("Place the order");
        click(placeOrder);
        return new OrderPage().waitUntilLoaded();
    }
}
