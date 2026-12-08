package com.qamadeeasy.bdd.steps;

import com.qamadeeasy.bdd.context.TestContext;
import com.qamadeeasy.data.JsonDataReader;
import com.qamadeeasy.data.TestDataFactory;
import com.qamadeeasy.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/** Steps about logging in. Each method is the Java code behind one line of a feature file. */
public class LoginSteps {

    // #region constructor
    private final TestContext context;

    public LoginSteps(TestContext context) {      // PicoContainer passes in this scenario's TestContext
        this.context = context;
    }
    // #endregion

    // #region steps
    @Given("I am on the login page")
    public void iAmOnTheLoginPage() {
        context.loginPage = new LoginPage().open();
    }

    @When("I log in as the {string} user")
    public void iLogInAs(String userKey) {
        context.user = JsonDataReader.user(userKey);
        context.productsPage = context.loginPage.loginAs(context.user);
    }

    @Then("I see the products page")
    public void iSeeTheProductsPage() {
        Assert.assertEquals(context.productsPage.title(), "Products | QAMadeEasy Shop");
    }

    @Then("the header greets me with {string}")
    public void theHeaderGreetsMe(String greeting) {
        String shown = context.productsPage.header().greeting();
        Assert.assertTrue(shown.startsWith(greeting), "Greeting was: " + shown);
    }
    // #endregion

    // #region outline
    @When("I log in with email {string} and password {string}")
    public void iLogInWith(String email, String password) {
        context.loginPage.loginExpectingError(email, password);
    }

    @Then("I see an error containing {string}")
    public void iSeeAnErrorContaining(String expected) {
        String error = context.loginPage.errorMessage();
        Assert.assertTrue(error.toLowerCase().contains(expected), "Error was: " + error);
    }
    // #endregion

    // #region newuser
    @Given("I am logged in as a new customer")
    public void iAmLoggedInAsANewCustomer() {
        context.user = TestDataFactory.newCustomer();          // fresh user: empty cart, no clashes
        context.productsPage = new LoginPage().open().loginAs(context.user);
    }
    // #endregion
}
