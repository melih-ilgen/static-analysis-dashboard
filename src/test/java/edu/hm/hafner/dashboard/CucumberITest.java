package edu.hm.hafner.dashboard;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * JUnit 5 test suite that loads all Cucumber features found in the classpath.
 */
@Suite
@IncludeEngines("cucumber")
@ConfigurationParameter(key = "cucumber.glue", value = "edu.hm.hafner.dashboard")
@SelectPackages("edu.hm.hafner.dashboard")
class CucumberITest {
    // Empty by design
}
