package com.qamadeeasy.bdd.steps;

import com.qamadeeasy.bdd.context.TestContext;
import com.qamadeeasy.pages.ProductsPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.List;

public class ProductSteps {

    private final TestContext context;

    public ProductSteps(TestContext context) {
        this.context = context;
    }

    @Given("I am on the products page")
    public void iAmOnTheProductsPage() {
        context.productsPage = new ProductsPage().open();
    }

    @When("I search for {string}")
    public void iSearchFor(String term) {
        context.productsPage = context.productsPage.header().search(term);
    }

    // #region count
    @Then("I see {int} product(s)")
    public void iSeeProducts(int expected) {
        Assert.assertEquals(context.productsPage.cardTexts().size(), expected);
    }
    // #endregion

    @Then("every product name contains {string}")
    public void everyNameContains(String word) {
        for (String card : context.productsPage.cardTexts()) {
            Assert.assertTrue(card.contains(word), "Card without '" + word + "': " + card);
        }
    }

    // #region list
    @Then("I see these products:")
    public void iSeeTheseProducts(List<String> expectedNames) {
        Assert.assertEquals(context.productsPage.productNames(), expectedNames);
    }
    // #endregion

    @When("I sort by price from low to high")
    public void iSortByPriceLowToHigh() {
        context.productsPage.sortBy("price-asc");
    }

    @Then("the prices go up")
    public void thePricesGoUp() {
        List<Integer> prices = context.productsPage.prices();
        Assert.assertEquals(prices, prices.stream().sorted().toList(), "Prices: " + prices);
    }
}
