package com.qamadeeasy.reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.qamadeeasy.config.ConfigReader;
import com.qamadeeasy.constants.FrameworkConstants;

/** One Extent report per run, and one ExtentTest per test (per thread, for parallel runs). */
public final class ExtentManager {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> TEST = new ThreadLocal<>();

    private ExtentManager() {
    }

    // #region init
    public static synchronized void init() {
        if (extent != null) return;
        ExtentSparkReporter spark = new ExtentSparkReporter(FrameworkConstants.EXTENT_REPORT.toString());
        spark.config().setDocumentTitle("QAMadeEasy Shop · Test Report");
        spark.config().setReportName("QAMadeEasy Shop · Selenium Regression");
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setTimeStampFormat("dd MMM yyyy, HH:mm:ss");

        extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Environment", ConfigReader.env());
        extent.setSystemInfo("Base URL", ConfigReader.get("baseUrl"));
        extent.setSystemInfo("Run on", ConfigReader.getBoolean("remote") ? "Selenium Grid" : "Local browser");
        extent.setSystemInfo("Java", System.getProperty("java.version"));
    }
    // #endregion

    public static synchronized ExtentTest createTest(String name, String description) {
        ExtentTest test = extent.createTest(name, description);
        TEST.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return TEST.get();
    }

    public static synchronized void removeTest(ExtentTest test) {
        extent.removeTest(test);
    }

    public static void unload() {
        TEST.remove();
    }

    public static synchronized void flush() {
        if (extent != null) extent.flush();
    }
}
