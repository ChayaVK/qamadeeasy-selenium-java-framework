package com.qamadeeasy.tests;

import com.qamadeeasy.data.JsonDataReader;
import com.qamadeeasy.models.User;
import com.qamadeeasy.pages.LoginPage;
import com.qamadeeasy.pages.ProductsPage;
import com.qamadeeasy.tests.base.BaseTest;
import com.qamadeeasy.tests.dataproviders.TestDataProviders;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;

// #region tests
public class LoginTests extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "A registered customer can log in and is greeted by name")
    public void customerCanLogIn() {
        User customer = JsonDataReader.user("customer");

        ProductsPage products = new LoginPage().open().loginAs(customer);

        Assert.assertEquals(products.title(), "Products | QAMadeEasy Shop");
        Assert.assertTrue(products.header().greeting().startsWith("Hi, Asha"),
                "Greeting was: " + products.header().greeting());
    }

    @Test(groups = "regression", dataProvider = "loginExcel", dataProviderClass = TestDataProviders.class,
            description = "Login rules from login-data.xlsx")
    public void loginMatrixFromExcel(Map<String, String> row) {
        LoginPage login = new LoginPage().open();
        if (row.get("expected").equals("success")) {
            ProductsPage products = login.loginAs(new User("", row.get("email"), row.get("password"), ""));
            Assert.assertTrue(products.title().startsWith("Products"), row.get("scenario"));
        } else {
            String error = login.loginExpectingError(row.get("email"), row.get("password")).errorMessage();
            Assert.assertTrue(error.toLowerCase().contains(row.get("message")),
                    row.get("scenario") + ": error was '" + error + "'");
        }
    }

    @Test(groups = "regression", description = "Logging out returns to the login page")
    public void customerCanLogOut() {
        LoginPage login = new LoginPage().open()
                .loginAs(JsonDataReader.user("customer"))
                .header().logout();
        Assert.assertEquals(login.title(), "Log in | QAMadeEasy Shop");
    }
}
// #endregion
