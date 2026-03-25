package edu.hm.hafner.dashboard.archunit;

import edu.hm.hafner.dashboard.web.AnalysisDashboardController;

/**
 * Simple test class that violates the layering, because it uses a class of the layer above.
 *
 * @author Michael Gasser
 */
@SuppressWarnings({"all", "UnusedVariable", "NullAway"
}) // The violations are intentionally created so that the tests can expose them
public class VerifyForTestAdheresToPackageDesignViolatedClass {
    private AnalysisDashboardController dashboard;
}
