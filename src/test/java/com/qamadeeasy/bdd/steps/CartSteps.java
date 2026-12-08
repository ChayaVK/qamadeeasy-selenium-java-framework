package com.qamadeeasy.bdd.steps;

import com.qamadeeasy.api.ShopApi;
import com.qamadeeasy.bdd.context.TestContext;
import com.qamadeeasy.data.TestDataFactory;
import com.qamadeeasy.driver.DriverManager;
import com.qamadeeasy.config.ConfigReader;
import com.qamadeeasy.pages.CartPage;
import com.qamadeeasy.pages.ProductPage;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.Cookie;
import org.testng.Assert;

import java.util.List;
import java.util.Map;

public class CartSteps {

    private final TestContext context;

    public CartSteps(TestContext context) {
        this.context = context;
    }

    // #region apisetup
    @Given("a new customer has these items in the cart:")
    public void aNewCustomerHasTheseItems(List<Map<String, String>> items) {
        context.user = TestDataFactory.newCustomer();
        context.token = ShopApi.login(context.user.email(), context.user.password());
        for (Map<String, String> item : items) {               // one map per table row
            ShopApi.addToCart(context.token,
                    Integer.parseInt(item.get("product id")),
                    Integer.parseInt(item.get("quantity")));
        }
        // log the browser in with the same session, without the login page
        DriverManager.getDriver().get(ConfigReader.get("baseUrl") + "/");
        DriverManager.getDriver().manage().addCookie(new Cookie("qms_session", context.token));
    }
    // #endregion

    @When("I add {int} of product {int} to the cart")
    public void iAddToTheCart(int quantity, int productId) {
        ProductPage product = new ProductPage().open(productId).setQuantity(quantity).addToCart(quantity);
        context.cartPage = product.header().openCart();
    }

    @When("I open the cart")
    public void iOpenTheCart() {
        context.cartPage = new CartPage().open();
    }

    @Then("the line total of {string} is {int} rupees")
    public void theLineTotalIs(String product, int expected) {
        Assert.assertEquals(context.cartPage.lineTotal(product), expected);
    }

    @Then("the cart has {int} item(s)")
    public void theCartHasItems(int expected) {
        Assert.assertEquals(context.cartPage.itemCount(), expected);
    }

    // #region coupon
    @When("I apply the coupon {string}")
    public void iApplyTheCoupon(String code) {
        context.cartPage.applyCoupon(code);
    }

    @Then("the discount is {int} rupees")
    public void theDiscountIs(int expected) {
        Assert.assertEquals(context.cartPage.discount(), expected);
    }

    @And("the total is the subtotal minus the discount")
    public void theTotalIsSubtotalMinusDiscount() {
        CartPage cart = context.cartPage;
        Assert.assertEquals(cart.total(), cart.subtotal() - cart.discount());
    }
    // #endregion

    @Then("I see the coupon error {string}")
    public void iSeeTheCouponError(String expected) {
        Assert.assertEquals(context.cartPage.couponError(), expected);
    }

    @When("I empty the cart")
    public void iEmptyTheCart() {
        context.cartPage.emptyCart();
    }

    @Then("the cart is empty on the page and on the server")
    public void theCartIsEmpty() {
        Assert.assertTrue(context.cartPage.isEmpty(), "Empty-cart message not shown");
        Assert.assertEquals(ShopApi.cartItemCount(context.token), 0, "The server still has items");
    }
}
