package com.qamadeeasy.bdd.context;

import com.qamadeeasy.models.User;
import com.qamadeeasy.pages.CartPage;
import com.qamadeeasy.pages.LoginPage;
import com.qamadeeasy.pages.OrderPage;
import com.qamadeeasy.pages.ProductsPage;

/**
 * What the steps of ONE scenario share: the user, the API token and the page the scenario is on.
 * PicoContainer creates a fresh TestContext for every scenario and hands the same one
 * to every step class that asks for it in its constructor.
 */
public class TestContext {

    // #region fields
    public User user;            // who is logged in
    public String token;         // their API session token
    public LoginPage loginPage;
    public ProductsPage productsPage;
    public CartPage cartPage;
    public OrderPage orderPage;
    // #endregion
}
