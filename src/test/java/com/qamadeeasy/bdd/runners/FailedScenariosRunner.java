package com.qamadeeasy.bdd.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/** Runs only the scenarios listed in rerun.txt by the last CucumberRunner run. */
// #region rerun
@CucumberOptions(
        features = "@target/cucumber/rerun.txt",         // the @ means "read the list from this file"
        glue = "com.qamadeeasy.bdd",
        plugin = {"pretty", "html:target/cucumber/rerun-report.html"},
        monochrome = true
)
public class FailedScenariosRunner extends AbstractTestNGCucumberTests {
}
// #endregion
