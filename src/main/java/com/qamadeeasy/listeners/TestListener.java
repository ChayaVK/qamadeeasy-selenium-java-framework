package com.qamadeeasy.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.qamadeeasy.config.ConfigReader;
import com.qamadeeasy.driver.DriverManager;
import com.qamadeeasy.reports.ExtentManager;
import com.qamadeeasy.utils.ScreenshotUtils;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;

/** Connects TestNG events to the logs, the Extent report, Allure and screenshots. */
public class TestListener implements ITestListener, ISuiteListener {

    private static final Logger LOG = LogManager.getLogger(TestListener.class);

    // #region suite
    @Override
    public void onStart(ISuite suite) {
        ExtentManager.init();
        writeAllureEnvironment();
        LOG.info("===== Suite '{}' started =====", suite.getName());
    }

    @Override
    public void onFinish(ISuite suite) {
        ExtentManager.flush();
        LOG.info("===== Suite '{}' finished. Extent report: target/reports/extent-report.html =====", suite.getName());
    }
    // #endregion

    // #region tests
    @Override
    public void onTestStart(ITestResult result) {
        String name = testName(result);
        ExtentTest test = ExtentManager.createTest(name, result.getMethod().getDescription());
        test.assignCategory(result.getMethod().getGroups());
        if (DriverManager.getBrowser() != null) test.assignDevice(DriverManager.getBrowser().name().toLowerCase());
        LOG.info(">>> START {}", name);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentManager.getTest().pass("Test passed");
        LOG.info("<<< PASS  {}", testName(result));
        ExtentManager.unload();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = ExtentManager.getTest();
        test.fail(result.getThrowable());
        if (DriverManager.hasDriver()) {
            String base64 = ScreenshotUtils.asBase64();
            test.fail("Screenshot at the moment of failure",
                    MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build());
            Allure.addAttachment("Screenshot on failure", "image/png",
                    new ByteArrayInputStream(ScreenshotUtils.asBytes()), ".png");
            ScreenshotUtils.saveToFile(result.getName());
        }
        LOG.error("<<< FAIL  {}: {}", testName(result), result.getThrowable().getMessage());
        ExtentManager.unload();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = ExtentManager.getTest();
        if (result.wasRetried()) {
            ExtentManager.removeTest(test);                // the retry gets its own entry
            LOG.warn("<<< RETRY {} after: {}", testName(result),
                    result.getThrowable() == null ? "?" : result.getThrowable().getMessage().lines().findFirst().orElse(""));
        } else if (test != null) {
            test.log(Status.SKIP, result.getThrowable() == null ? "Skipped" : result.getThrowable().getMessage());
            LOG.warn("<<< SKIP  {}", testName(result));
        }
        ExtentManager.unload();
    }
    // #endregion

    /** Shows the run's settings on the Allure overview page. */
    private static void writeAllureEnvironment() {
        try {
            Path folder = Path.of(
                    System.getProperty("allure.results.directory", "target/allure-results"));
            Files.createDirectories(folder);
            Files.writeString(folder.resolve("environment.properties"),
                    "Environment=" + ConfigReader.env() + "\n"
                    + "Base.URL=" + ConfigReader.get("baseUrl") + "\n"
                    + "Browser=" + System.getProperty("browser", ConfigReader.get("browser")) + "\n"
                    + "Selenium.Grid=" + ConfigReader.get("remote") + "\n");
        } catch (IOException e) {
            LOG.warn("Could not write Allure environment: {}", e.getMessage());
        }
    }

    private static String testName(ITestResult result) {
        Object[] params = result.getParameters();
        String base = result.getTestClass().getRealClass().getSimpleName() + "." + result.getName();
        if (params.length == 0) return base;
        // a row from Excel is a Map: show its scenario name, never its passwords
        Object[] shown = Arrays.stream(params)
                .map(p -> p instanceof Map<?, ?> row && row.containsKey("scenario") ? row.get("scenario") : p)
                .toArray();
        return base + " " + Arrays.toString(shown);
    }
}
