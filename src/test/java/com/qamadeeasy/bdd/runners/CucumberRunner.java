package com.qamadeeasy.bdd.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/** Runs every feature file as TestNG tests: one TestNG test per scenario. */
// #region options
@CucumberOptions(
        features = "src/test/resources/features",       // where the .feature files are
        glue = "com.qamadeeasy.bdd",                     // where the step definitions and hooks are
        tags = "not @wip",                               // skip scenarios still being written
        plugin = {
                "pretty",                                        // readable steps in the console
                "html:target/cucumber/report.html",              // a one-page HTML report
                "json:target/cucumber/report.json",              // for other report tools
                "rerun:target/cucumber/rerun.txt"                // the scenarios that failed
        },
        monochrome = true                                // no colour codes in CI logs
)
// #endregion
public class CucumberRunner extends AbstractTestNGCucumberTests {

    // #region parallel
    @Override
    @DataProvider(parallel = true)                       // run scenarios at the same time
    public Object[][] scenarios() {
        return super.scenarios();
    }
    // #endregion
}
