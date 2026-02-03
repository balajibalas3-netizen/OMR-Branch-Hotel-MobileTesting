package com.omrbranch.runner;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.AfterClass;
import org.junit.runner.RunWith;

import com.omrbranch.base.ConfigManager;
import com.omrbranch.report.Reporting;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import io.cucumber.junit.CucumberOptions.SnippetType;

/**
 * TestRunnerClass
 * ===============
 * Main runner class for executing Cucumber BDD test scenarios using JUnit.
 *
 * Framework Alignment:
 * -> Uses ConfigManager for config keys (NO FrameworkBase)
 * -> Generates Masterthought JVM report in @AfterClass
 *
 * Output:
 * -> Cucumber JSON  : target/output.json
 * -> Masterthought : target/JVM_Report_<timestamp>/
 */
@RunWith(Cucumber.class)
@CucumberOptions(
    tags = ("@Login"),
    stepNotifications = true,
    snippets = SnippetType.CAMELCASE,
    dryRun = false,
    publish = true,
    monochrome = false,

    plugin = {
        "pretty",
        "json:target/output.json",
        "html:target/cucumber-report.html",
        "rerun:target/failed_scenarios.txt"
    },

    glue = { "com.omrbranch.stepdefinition", "com.omrbranch.hooks" },
    features = "src\\test\\resources\\features"
)
public class TestRunnerClass {

  private static final Logger logger = LogManager.getLogger(TestRunnerClass.class);

  /**
   * Executes after all scenarios finish.
   *
   * <p>Generates JVM report using Masterthought cucumber-reporting.
   * JSON path is taken from Config.properties key: jsonFilePath.
   *
   * <p>Note:
   * Your Reporting class already converts paths like "/target/output.json"                                                                                                                               
   * into project-relative paths (user.dir/target/output.json).
   */
  @AfterClass
  public static void afterClass() {

    logger.info("========== CUCUMBER EXECUTION COMPLETED ==========");

    try {
      // Single source of truth (Config.properties)
      String jsonPathFromConfig = ConfigManager.get("jsonFilePath");
      logger.info("Generating JVM report using JSON path from config: {}", jsonPathFromConfig);

      // Reporting handles relative + /target style paths internally
      Reporting.generateJvmReport(jsonPathFromConfig);

      logger.info("========== JVM REPORT GENERATED SUCCESSFULLY ==========");

    } catch (Exception e) {
      logger.error("❌ Failed to generate JVM report.", e);
      throw e;
    }
  }
}

