package com.qamadeeasy.tests.base;

import com.qamadeeasy.api.ShopApi;
import com.qamadeeasy.config.ConfigReader;
import com.qamadeeasy.driver.BrowserType;
import com.qamadeeasy.driver.DriverManager;
import org.openqa.selenium.Cookie;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/** Every test class extends this: fresh test data once per run, a fresh browser for every test. */
public abstract class BaseTest {

    // #region suite
    @BeforeSuite(alwaysRun = true)
    public void resetShopData() {
        ShopApi.resetData();               // every run starts from the same products, users and stock
    }
    // #endregion

    // #region method
    @Parameters("browser")
    @BeforeMethod(alwaysRun = true)
    public void startBrowser(@Optional String browserFromXml) {
        String browser = System.getProperty("browser") != null ? System.getProperty("browser")
                : browserFromXml != null ? browserFromXml
                : ConfigReader.get("browser");
        DriverManager.startDriver(BrowserType.from(browser));
    }

    @AfterMethod(alwaysRun = true)
    public void quitBrowser() {
        DriverManager.quitDriver();
    }
    // #endregion

    // #region session
    /** Log in without the UI: get a token from the API and give it to the browser as the session cookie. */
    protected void loginWithApi(String email, String password) {
        String token = ShopApi.login(email, password);
        DriverManager.getDriver().get(ConfigReader.get("baseUrl") + "/");
        DriverManager.getDriver().manage().addCookie(new Cookie("qms_session", token));
    }

    protected String sessionToken() {
        return DriverManager.getDriver().manage().getCookieNamed("qms_session").getValue();
    }
    // #endregion
}
