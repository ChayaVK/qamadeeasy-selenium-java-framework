package com.qamadeeasy.reports;

import com.aventstack.extentreports.ExtentTest;
import io.qameta.allure.Allure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** One call writes a step to the log file, the Extent report and the Allure report. */
public final class Log {

    private static final Logger LOG = LogManager.getLogger("steps");

    private Log() {
    }

    // #region step
    public static void step(String message) {
        LOG.info(message);
        ExtentTest test = ExtentManager.getTest();
        if (test != null) test.info(message);
        Allure.step(message);
    }
    // #endregion

    public static void warn(String message) {
        LOG.warn(message);
        ExtentTest test = ExtentManager.getTest();
        if (test != null) test.warning(message);
    }
}
