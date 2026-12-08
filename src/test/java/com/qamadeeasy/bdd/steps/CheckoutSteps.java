package com.qamadeeasy.bdd.steps;

import com.qamadeeasy.bdd.context.TestContext;
import com.qamadeeasy.models.Address;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

public class CheckoutSteps {

    private final TestContext context;

    public CheckoutSteps(TestContext context) {
        this.context = context;
    }

    // #region place
    @When("I check out to this address paying by {payment}:")
    public void iCheckOut(String payment, Address address) {      // {payment} and the table both converted
        context.orderPage = context.cartPage.proceedToCheckout()
                .fillAddress(address)
                .choosePayment(payment)
                .placeOrder();
    }
    // #endregion

    // #region docstring
    @Then("I see this message:")
    public void iSeeThisMessage(String expected) {
        String withId = expected.replace("<order id>", context.orderPage.orderId());
        Assert.assertEquals(context.orderPage.successMessage(), withId);
    }
    // #endregion

    @Then("the order status is {string}")
    public void theOrderStatusIs(String status) {
        Assert.assertEquals(context.orderPage.status(), status);
    }
}
