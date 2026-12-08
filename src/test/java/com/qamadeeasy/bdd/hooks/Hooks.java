package com.qamadeeasy.bdd.hooks;

import com.qamadeeasy.api.ShopApi;
import com.qamadeeasy.config.ConfigReader;
import com.qamadeeasy.driver.BrowserType;
import com.qamadeeasy.driver.DriverManager;
import com.qamadeeasy.reports.Log;
import com.qamadeeasy.utils.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;

/** Code that runs around every scenario: the Cucumber version of BaseTest. */
public class Hooks {

    // #region beforeall
    @BeforeAll
    public static void resetShopData() {
        ShopApi.resetData();                       // once, before the first scenario
    }
    // #endregion

    // #region before
    @Before(order = 0)
    public void startBrowser(Scenario scenario) {
        String browser = System.getProperty("browser", ConfigReader.get("browser"));
        DriverManager.startDriver(BrowserType.from(browser));
        Log.step("Scenario: " + scenario.getName());
    }
    // #endregion

    // #region afterstep
    @AfterStep("@screenshots")
    public void screenshotAfterEveryStep(Scenario scenario) {
        scenario.attach(ScreenshotUtils.asBytes(), "image/png", "after step");
    }
    // #endregion

    // #region after
    @After(order = 0)
    public void quitBrowser(Scenario scenario) {
        if (scenario.isFailed() && DriverManager.hasDriver()) {
            scenario.attach(ScreenshotUtils.asBytes(), "image/png", "failure screenshot");
        }
        DriverManager.quitDriver();
    }
    // #endregion
}
