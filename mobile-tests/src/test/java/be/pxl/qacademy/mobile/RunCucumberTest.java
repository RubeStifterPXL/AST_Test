package be.pxl.qacademy.mobile;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

/**
 * Start alle Gherkin-scenario's in src/test/resources/features via het JUnit Platform.
 * Filteren: {@code mvnw test -Dtags="@M13"} of {@code -Dtags=@smoke} (Cucumber-tags, zie pom.xml).
 * Rapporten: Cucumber (target/reports) en Allure-resultaten (target/allure-results).
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "be.pxl.qacademy.mobile")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
        value = "pretty, summary, html:target/reports/cucumber.html, json:target/reports/cucumber.json, junit:target/reports/cucumber.xml, "
                + "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm")
public class RunCucumberTest {
}
