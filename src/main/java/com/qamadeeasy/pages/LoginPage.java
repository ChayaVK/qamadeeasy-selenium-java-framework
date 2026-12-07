package com.qamadeeasy.pages;

import com.qamadeeasy.models.User;
import com.qamadeeasy.reports.Log;
import com.qamadeeasy.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** The login page: /login */
public class LoginPage extends BasePage {

    // #region locators
    private final By emailBox = By.id("email");
    private final By passwordBox = By.id("password");
    private final By loginButton = By.id("login-button");
    private final By errorMessage = By.id("login-error");
    // #endregion

    // #region actions
    public LoginPage open() {
        Log.step("Open the login page");
        openPath("/login");
        WaitUtils.visible(emailBox);
        return this;
    }

    private void submit(String email, String password) {
        type(emailBox, email);
        type(passwordBox, password);
        click(loginButton);
    }

    public ProductsPage loginAs(User user) {
        Log.step("Log in as " + user);
        submit(user.email(), user.password());
        WaitUtils.waitFor().until(ExpectedConditions.titleContains("Products"));
        return new ProductsPage();
    }

    public LoginPage loginExpectingError(String email, String password) {
        Log.step("Try to log in as " + email + " (expecting an error)");
        submit(email, password);
        WaitUtils.visible(errorMessage);
        return this;
    }

    public String errorMessage() {
        return text(errorMessage);
    }
    // #endregion
}
