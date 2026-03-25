package edu.hm.hafner.dashboard.archunit;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;
import static com.tngtech.archunit.library.plantuml.rules.PlantUmlArchCondition.*;
import static com.tngtech.archunit.library.plantuml.rules.PlantUmlArchCondition.Configuration.*;

import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import java.net.URL;
import java.util.Objects;

/**
 * Checks correct layering of the dashboard server (only the relevant packages are considered).
 *
 * @author Michael Gasser
 */
@AnalyzeClasses(packages = "edu.hm.hafner.dashboard", importOptions = DoNotIncludeTests.class)
class PackageArchitectureTest {
    private static final URL PACKAGE_DESIGN = PackageArchitectureTest.class.getResource("/design.puml");

    /**
     * Verifies the correct layering of the dashboard server (only the relevant packages are considered).
     */
    @ArchTest
    static final ArchRule ADHERES_TO_PACKAGE_DESIGN = classes()
            .should(adhereToPlantUmlDiagram(
                    Objects.requireNonNull(PACKAGE_DESIGN),
                    consideringOnlyDependenciesInAnyPackage("edu.hm.hafner.dashboard..")));
}
