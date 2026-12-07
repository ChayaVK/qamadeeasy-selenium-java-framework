package com.qamadeeasy.tests;

import com.qamadeeasy.api.ShopApi;
import com.qamadeeasy.data.TestDataFactory;
import com.qamadeeasy.models.User;
import com.qamadeeasy.pages.CartPage;
import com.qamadeeasy.pages.LoginPage;
import com.qamadeeasy.pages.ProductPage;
import com.qamadeeasy.tests.base.BaseTest;
import com.qamadeeasy.tests.dataproviders.TestDataProviders;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

public class CartTests extends BaseTest {

    // #region ui
    @Test(groups = {"smoke", "regression"}, description = "Adding 2 of a product makes the line total price x 2")
    public void lineTotalIsPriceTimesQuantity() {
        User user = TestDataFactory.newCustomer();               // a brand new user: an empty cart, no clashes
        new LoginPage().open().loginAs(user);

        ProductPage product = new ProductPage().open(12).setQuantity(2).addToCart(2);
        int price = product.price();
        CartPage cart = product.header().openCart();

        Assert.assertEquals(cart.lineTotal("Pulse Buds Pro"), price * 2);
    }
    // #endregion

    // #region hybrid
    @Test(groups = "regression", dataProvider = "coupons", dataProviderClass = TestDataProviders.class,
            description = "Coupons give the right discount")
    public void couponDiscounts(String code, int productId, int qty, String rule) {
        User user = TestDataFactory.newCustomer();
        String token = ShopApi.login(user.email(), user.password());
        ShopApi.addToCart(token, productId, qty);               // set up the cart through the API: fast
        loginWithApi(user.email(), user.password());

        CartPage cart = new CartPage().open().applyCoupon(code);
        int subtotal = cart.subtotal();
        int expectedDiscount = rule.endsWith("%")
                ? (int) Math.round(subtotal * Integer.parseInt(rule.replace("%", "")) / 100.0)
                : Integer.parseInt(rule);

        SoftAssert soft = new SoftAssert();
        soft.assertEquals(cart.discount(), expectedDiscount, code + " discount");
        soft.assertEquals(cart.total(), subtotal - expectedDiscount, code + " total");
        soft.assertAll();
    }
    // #endregion

    @Test(groups = "regression", description = "An expired coupon shows an error and gives no discount")
    public void expiredCouponIsRejected() {
        User user = TestDataFactory.newCustomer();
        ShopApi.addToCart(ShopApi.login(user.email(), user.password()), 12, 1);
        loginWithApi(user.email(), user.password());

        CartPage cart = new CartPage().open().applyCoupon("EXPIRED20");

        Assert.assertEquals(cart.couponError(), "This coupon has expired");
        Assert.assertEquals(cart.total(), cart.subtotal());
    }

    @Test(groups = "regression", description = "Emptying the cart asks for confirmation and removes everything")
    public void emptyCartRemovesEverything() {
        User user = TestDataFactory.newCustomer();
        String token = ShopApi.login(user.email(), user.password());
        ShopApi.addToCart(token, 1, 1);
        ShopApi.addToCart(token, 12, 2);
        loginWithApi(user.email(), user.password());

        CartPage cart = new CartPage().open();
        Assert.assertEquals(cart.itemCount(), 2);
        cart.emptyCart();

        Assert.assertTrue(cart.isEmpty(), "Empty-cart message not shown");
        Assert.assertEquals(ShopApi.cartItemCount(token), 0, "The server still has items");
    }
}
