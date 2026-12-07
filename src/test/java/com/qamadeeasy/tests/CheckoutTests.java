package com.qamadeeasy.tests;

import com.qamadeeasy.api.ShopApi;
import com.qamadeeasy.data.TestDataFactory;
import com.qamadeeasy.models.Address;
import com.qamadeeasy.models.User;
import com.qamadeeasy.pages.CartPage;
import com.qamadeeasy.pages.OrderPage;
import com.qamadeeasy.tests.base.BaseTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

public class CheckoutTests extends BaseTest {

    // #region e2e
    @Test(groups = {"smoke", "regression"}, description = "A new customer places a cash-on-delivery order with QA10")
    public void placeOrderWithCoupon() {
        User user = TestDataFactory.newCustomer();
        ShopApi.addToCart(ShopApi.login(user.email(), user.password()), 12, 2);
        loginWithApi(user.email(), user.password());

        CartPage cart = new CartPage().open().applyCoupon("QA10");
        int expectedTotal = cart.total();
        OrderPage order = cart.proceedToCheckout()
                .fillAddress(Address.sample())
                .choosePayment("cod")
                .placeOrder();

        Assert.assertTrue(order.successMessage().matches("Thank you! Your order #\\d+ has been placed\\."),
                order.successMessage());
        Assert.assertEquals(order.status(), "Placed");
        Assert.assertEquals(order.total(), expectedTotal, "Order total matches the cart total");
    }
    // #endregion

    // #region invoice
    @Test(groups = "regression", description = "The invoice of a new order is a PDF")
    public void invoiceIsAPdf() {
        User user = TestDataFactory.newCustomer();
        ShopApi.addToCart(ShopApi.login(user.email(), user.password()), 1, 1);
        loginWithApi(user.email(), user.password());

        OrderPage order = new CartPage().open().proceedToCheckout()
                .fillAddress(Address.sample()).choosePayment("upi").placeOrder();

        Response invoice = ShopApi.invoice(sessionToken(), order.orderId());
        Assert.assertEquals(invoice.statusCode(), 200);
        Assert.assertTrue(invoice.contentType().contains("pdf"), "Content type: " + invoice.contentType());
        Assert.assertEquals(new String(invoice.asByteArray(), 0, 4), "%PDF");
    }
    // #endregion
}
