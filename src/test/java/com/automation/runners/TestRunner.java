package com.automation.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

@CucumberOptions(
        features = "src/test/resources/features",  // Path to feature files
        glue = {"com.automation.stepdefinitions"},  // Package containing step definitions
        plugin = {
                "pretty",                                      // Console output
                "html:target/cucumber-reports/cucumber.html", // HTML report
                "json:target/cucumber-reports/cucumber.json", // JSON report
                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:" // Extent report
        },
        monochrome = true,          // Readable console output
        dryRun = false,             // Set to true to check if all steps are defined
        tags = "@smoke or @regression"  // Run tests with these tags
)
public class TestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}