package edu.hm.hafner.dashboard.archunit;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaAnnotation;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClass.Predicates;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.core.importer.Location;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import edu.hm.hafner.archunit.ArchitectureRules;
import edu.hm.hafner.dashboard.archunit.ArchitectureTest.DoNotIncludeRulesUnderTest;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * Checks the architecture of this module.
 *
 * @author Ullrich Hafner
 * @author Michael Gasser
 */
@SuppressWarnings({"checkstyle:InnerTypeLast", "checkstyle:ImmutableField"})
@AnalyzeClasses(packages = "edu.hm.hafner.dashboard", importOptions = DoNotIncludeRulesUnderTest.class)
class ArchitectureTest {
    @ArchTest
    static final ArchRule NO_FIELDS_IN_TESTS = fields().that()
            .areNotAnnotatedWith(Autowired.class)
            .and()
            .areNotAnnotatedWith(MockitoBean.class)
            .and()
            .areDeclaredInClassesThat()
            .haveSimpleNameEndingWith("Test")
            .should()
            .beFinal()
            .andShould()
            .haveModifier(JavaModifier.STATIC)
            .because("factory methods should be used in favor of instance fields when creating stubs or mocks in tests")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule NO_PUBLIC_TEST_CLASSES = ArchitectureRules.NO_PUBLIC_TEST_CLASSES;

    @ArchTest
    static final ArchRule ONLY_PACKAGE_PRIVATE_TEST_METHODS = ArchitectureRules.ONLY_PACKAGE_PRIVATE_TEST_METHODS;

    @ArchTest
    static final ArchRule NO_FORBIDDEN_PACKAGE_ACCESSED = noClasses()
            .should()
            .dependOnClassesThat(Predicates.resideInAnyPackage(
                    "org.apache.commons.lang..",
                    "org.joda.time..",
                    "javax.xml.bind..",
                    "net.jcip.annotations..",
                    "junit..",
                    "com.google.common..",
                    "org.junit"));

    @ArchTest
    static final ArchRule NO_FORBIDDEN_CLASSES_CALLED = ArchitectureRules.NO_FORBIDDEN_CLASSES_CALLED;

    @ArchTest
    static final ArchRule NO_FORBIDDEN_ANNOTATION_USED = ArchitectureRules.NO_FORBIDDEN_ANNOTATION_USED;

    @ArchTest
    static final ArchRule NO_ENTITY_USAGE_OUTSIDE_DB = noClasses()
            .that()
            .resideOutsideOfPackage("edu.hm.hafner.dashboard.persistence")
            .should()
            .dependOnClassesThat()
            .areAnnotatedWith(Entity.class);

    /**
     * Asserts that entity classes have a public default constructor.
     */
    @ArchTest
    static final ArchRule ENTITY_NEEDS_DEFAULT_CONSTRUCTOR =
            classes().that().areAnnotatedWith(Entity.class).should(new HavePackagePrivateDefaultConstructor());

    /**
     * Condition that verifies if the given class contains a package private default constructor.
     */
    private static class HavePackagePrivateDefaultConstructor extends ArchCondition<JavaClass> {
        HavePackagePrivateDefaultConstructor() {
            super("have a package private default constructor");
        }

        @Override
        public void check(final JavaClass javaClass, final ConditionEvents conditionEvents) {
            boolean hasPackagePrivateDefaultConstructor = javaClass.getConstructors().stream()
                    .anyMatch(constructor -> constructor.getModifiers().isEmpty()
                            && constructor.getParameters().isEmpty());

            if (!hasPackagePrivateDefaultConstructor) {
                String message = "Class %s does not have a package private default constructor"
                        .formatted(javaClass.getFullName());
                conditionEvents.add(SimpleConditionEvent.violated(javaClass, message));
            }
        }
    }

    /**
     * Asserts that a {@link SuppressFBWarnings} annotation for a class contains a non-empty justification property.
     */
    @ArchTest
    static final ArchRule ONLY_SUPPRESS_WITH_JUSTIFICATION_CLASS = classes()
            .that()
            .areAnnotatedWith(SuppressFBWarnings.class)
            .should()
            .beAnnotatedWith(new NonEmptyJustificationProperty())
            .allowEmptyShould(true);

    /**
     * Asserts that a {@link SuppressFBWarnings} annotation for a member contains a non-empty justification property.
     */
    @ArchTest
    static final ArchRule ONLY_SUPPRESS_WITH_JUSTIFICATION_MEMBER = members()
            .that()
            .areAnnotatedWith(SuppressFBWarnings.class)
            .should()
            .beAnnotatedWith(new NonEmptyJustificationProperty())
            .allowEmptyShould(true);

    /**
     * Predicate that verifies if the given annotation contains a non-empty justification property.
     */
    private static class NonEmptyJustificationProperty extends DescribedPredicate<JavaAnnotation<?>> {
        private static final String JUSTIFICATION = "justification";

        NonEmptyJustificationProperty() {
            super("a non-empty justification property");
        }

        @Override
        public boolean test(final JavaAnnotation<?> javaAnnotation) {
            if (javaAnnotation.getProperties().containsKey(JUSTIFICATION)) {
                Object value = javaAnnotation.getProperties().get(JUSTIFICATION);
                if (value instanceof final String string) {
                    return !string.isEmpty();
                }
            }
            return false;
        }
    }

    /**
     * Asserts that an entity class has exactly one field correctly annotated with @Id and @GeneratedValue(strategy =
     * GenerationType.IDENTITY).
     */
    @ArchTest
    static final ArchRule ENTITY_REQUIRES_CORRECTLY_ANNOTATED_FIELD =
            classes().that().areAnnotatedWith(Entity.class).should(new HaveCorrectAnnotatedField());

    /**
     * Condition that verifies if the given class has one field annotated with @Id and @GeneratedValue(strategy =
     * GenerationType.IDENTITY).
     */
    private static class HaveCorrectAnnotatedField extends ArchCondition<JavaClass> {
        HaveCorrectAnnotatedField() {
            super("have one field annotated with @Id and @GeneratedValue(strategy = GenerationType.IDENTITY)");
        }

        private boolean hasCorrectAnnotation(final JavaField field) {
            Optional<Id> idAnnotation = field.tryGetAnnotationOfType(Id.class);
            Optional<GeneratedValue> generatedValueAnnotation = field.tryGetAnnotationOfType(GeneratedValue.class);
            if (idAnnotation.isPresent() && generatedValueAnnotation.isPresent()) {
                GeneratedValue annotation = generatedValueAnnotation.get();
                return annotation.strategy() == GenerationType.IDENTITY;
            }
            return false;
        }

        @Override
        public void check(final JavaClass javaClass, final ConditionEvents conditionEvents) {
            boolean foundCorrectFieldAlready = false;
            for (JavaField field : javaClass.getFields()) {
                if (hasCorrectAnnotation(field)) {
                    if (foundCorrectFieldAlready) {
                        String message = ("Class %s has more than one field annotated with "
                                        + "@Id and @GeneratedValue(strategy = GenerationType.IDENTITY)")
                                .formatted(javaClass.getFullName());
                        conditionEvents.add(SimpleConditionEvent.violated(javaClass, message));
                    } else {
                        foundCorrectFieldAlready = true;
                    }
                }
            }
            if (!foundCorrectFieldAlready) {
                String message = ("Class %s has no field annotated with "
                                + "@Id and @GeneratedValue(strategy = GenerationType.IDENTITY)")
                        .formatted(javaClass.getFullName());
                conditionEvents.add(SimpleConditionEvent.violated(javaClass, message));
            }
        }
    }

    static final class DoNotIncludeRulesUnderTest implements ImportOption {
        @Override
        public boolean includes(final Location location) {
            return !location.contains(ArchitectureRulesTest.class.getSimpleName());
        }
    }
}
