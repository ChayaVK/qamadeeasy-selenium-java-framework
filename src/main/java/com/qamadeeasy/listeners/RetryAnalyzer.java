package com.qamadeeasy.listeners;

import com.qamadeeasy.config.ConfigReader;
import com.qamadeeasy.reports.Log;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/** Runs a failed test again, up to retryCount times (from config). */
public class RetryAnalyzer implements IRetryAnalyzer {

    private int attempt = 0;

    @Override
    public boolean retry(ITestResult result) {
        int max = ConfigReader.getInt("retryCount");
        if (attempt < max) {
            attempt++;
            Log.warn("Retrying " + result.getName() + " (" + attempt + " of " + max + ")");
            return true;
        }
        return false;
    }
}
