package edu.hm.hafner.dashboard.archunit;

import static org.assertj.core.api.Assertions.*;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import edu.hm.hafner.dashboard.usecase.IssuesService;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Verifies the architecture rules in {@link ArchitectureTest}.
 *
 * @author Michael Gasser
 */
@SuppressWarnings({"all"}) // The violations are intentionally created so that the tests can expose them
class ArchitectureRulesTest {
    /**
     * Tests the given rule with a violated and a correct class.
     *
     * @param rule
     *         architecture rule
     * @param violated
     *         violated test class
     * @param passed
     *         correct test class
     */
    @ParameterizedTest
    @MethodSource
    void verifyRule(final ArchRule rule, final Class<?> violated, final Class<?> passed) {
        // Given
        JavaClasses violatedClasses = importClasses(violated);
        JavaClasses passedClasses = new ClassFileImporter().importClasses(passed);

        // When & Then
        assertThatExceptionOfType(AssertionError.class).isThrownBy(() -> rule.check(violatedClasses));
        assertThatNoException().isThrownBy(() -> rule.check(passedClasses));
    }

    static Stream<Arguments> verifyRule() {
        return Stream.of(
                Arguments.arguments(
                        ArchitectureTest.NO_PUBLIC_TEST_CLASSES,
                        NoPublicTestElementsViolatedTest.class,
                        NoPublicTestElementsPassedTest.class),
                Arguments.arguments(
                        ArchitectureTest.ONLY_PACKAGE_PRIVATE_TEST_METHODS,
                        NoPublicTestElementsViolatedTest.class,
                        NoPublicTestElementsPassedTest.class),
                Arguments.arguments(
                        ArchitectureTest.ONLY_PACKAGE_PRIVATE_TEST_METHODS,
                        NoPublicTestElementsViolatedTest.class,
                        NoPublicTestElementsPassedTest.class),
                Arguments.arguments(
                        ProductionCodeArchitectureTest.NO_FIELD_INJECTION,
                        NoFieldInjectionViolatedTest.class,
                        NoFieldOrSetterInjectionPassedTest.class),
                Arguments.arguments(
                        ProductionCodeArchitectureTest.NO_SETTER_INJECTION,
                        NoSetterInjectionViolatedTest.class,
                        NoFieldOrSetterInjectionPassedTest.class),
                Arguments.arguments(
                        ArchitectureTest.NO_ENTITY_USAGE_OUTSIDE_DB,
                        NoEntityUsageOutsideDbViolatedTest.class,
                        EntityNeedsDefaultConstructorPassedTest.class),
                Arguments.arguments(
                        ArchitectureTest.ENTITY_NEEDS_DEFAULT_CONSTRUCTOR,
                        EntityNeedsDefaultConstructorViolatedTest.class,
                        EntityNeedsDefaultConstructorPassedTest.class),
                Arguments.arguments(
                        ArchitectureTest.ENTITY_NEEDS_DEFAULT_CONSTRUCTOR,
                        EntityNeedsDefaultConstructorViolatedAgainTest.class,
                        EntityNeedsDefaultConstructorPassedTest.class),
                Arguments.arguments(
                        ProductionCodeArchitectureTest.NO_ENTITY_DEFAULT_CONSTRUCTOR_USAGE,
                        NoEntityDefaultConstructorUsageViolatedTest.class,
                        NoFieldOrSetterInjectionPassedTest.class),
                Arguments.arguments(
                        ArchitectureTest.ONLY_SUPPRESS_WITH_JUSTIFICATION_CLASS,
                        OnlySuppressWithJustificationClassViolatedTest.class,
                        OnlySuppressWithJustificationClassPassedTest.class),
                Arguments.arguments(
                        ArchitectureTest.ONLY_SUPPRESS_WITH_JUSTIFICATION_MEMBER,
                        OnlySuppressWithJustificationMemberViolatedTest.class,
                        OnlySuppressWithJustificationMemberPassedTest.class),
                Arguments.arguments(
                        PackageArchitectureTest.ADHERES_TO_PACKAGE_DESIGN,
                        VerifyForTestAdheresToPackageDesignViolatedClass.class,
                        IssuesService.class),
                Arguments.arguments(
                        ProductionCodeArchitectureTest.CONSTRUCTOR_INJECTION_CLASSES_MUST_BE_ANNOTATED,
                        ConstructorInjectionViolated.class,
                        ConstructorInjectionPassed.class));
    }

    /**
     * Tests the ENTITY_REQUIRES_CORRECTLY_ANNOTATED_FIELD rule with a correct and two violated classes.
     */
    @Test
    void shouldVerifyEntityRequiresCorrectlyAnnotatedFieldRule() {
        JavaClasses moreThanOneCorrect = importClasses(EntityRequiresCorrectlyAnnotatedFieldMoreThanOneCorrect.class);
        assertThatExceptionOfType(AssertionError.class)
                .isThrownBy(() -> ArchitectureTest.ENTITY_REQUIRES_CORRECTLY_ANNOTATED_FIELD.check(moreThanOneCorrect))
                .withMessageContaining("more than one field");

        JavaClasses missingAnnotation = importClasses(EntityRequiresCorrectlyAnnotatedFieldMissingAnnotation.class);
        assertThatExceptionOfType(AssertionError.class)
                .isThrownBy(() -> ArchitectureTest.ENTITY_REQUIRES_CORRECTLY_ANNOTATED_FIELD.check(missingAnnotation))
                .withMessageContaining("no field");

        JavaClasses passedClasses = importClasses(TestEntity.class);
        assertThatNoException()
                .isThrownBy(() -> ArchitectureTest.ENTITY_REQUIRES_CORRECTLY_ANNOTATED_FIELD.check(passedClasses));
    }

    private JavaClasses importClasses(final Class<?>... classes) {
        return new ClassFileImporter().importClasses(classes);
    }

    static class ConstructorInjectionViolated {
        private final Object dependency;

        @Autowired
        public ConstructorInjectionViolated(Object dependency) {
            this.dependency = dependency;
        }
    }

    @Component
    static class ConstructorInjectionPassed {
        private final Object dependency;

        @Autowired
        public ConstructorInjectionPassed(Object dependency) {
            this.dependency = dependency;
        }
    }

    @Entity
    static final class TestEntity {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private int id;

        public TestEntity() {}
    }

    public static class NoPublicTestElementsViolatedTest {
        @Test
        public void shouldFail() {}
    }

    static class NoPublicTestElementsPassedTest {
        @Test
        void shouldPass() {}
    }

    @SuppressFBWarnings(
            value = "UUF_UNUSED_FIELD, URF_UNREAD_FIELD",
            justification = "Unused fields should be detected in the test cases")
    static class NoFieldInjectionViolatedTest {
        @Autowired
        private String name;
    }

    @SuppressWarnings("all")
    @SuppressFBWarnings(
            value = "UUF_UNUSED_FIELD, URF_UNREAD_FIELD",
            justification = "Unused fields should be detected in the test cases")
    static class NoFieldOrSetterInjectionPassedTest {
        private String name;

        public void setName(final String name) {
            this.name = name;
        }
    }

    @SuppressFBWarnings(
            value = "UUF_UNUSED_FIELD, URF_UNREAD_FIELD",
            justification = "Unused fields should be detected in the test cases")
    static class NoSetterInjectionViolatedTest {
        private String name;

        @Autowired
        public void setName(final String name) {
            this.name = name;
        }
    }

    @SuppressFBWarnings(
            value = "UUF_UNUSED_FIELD, URF_UNREAD_FIELD",
            justification = "Unused fields should be detected in the test cases")
    static class NoEntityUsageOutsideDbViolatedTest {
        private TestEntity issue;
    }

    @Entity
    public static class EntityNeedsDefaultConstructorViolatedTest {}

    @Entity
    static class EntityNeedsDefaultConstructorViolatedAgainTest {
        public EntityNeedsDefaultConstructorViolatedAgainTest() {}
    }

    @Entity
    static class EntityNeedsDefaultConstructorPassedTest {
        EntityNeedsDefaultConstructorPassedTest() {}
    }

    @SuppressFBWarnings(
            value = "UUF_UNUSED_FIELD, URF_UNREAD_FIELD",
            justification = "Unused fields should be detected in the test cases")
    static class NoEntityDefaultConstructorUsageViolatedTest {
        private final TestEntity entity = new TestEntity();
    }

    @SuppressFBWarnings("NP")
    static class OnlySuppressWithJustificationClassViolatedTest {}

    @SuppressFBWarnings(value = "NP", justification = "valid reason")
    static class OnlySuppressWithJustificationClassPassedTest {}

    static class OnlySuppressWithJustificationMemberViolatedTest {
        @SuppressFBWarnings("NP, UUF_UNUSED_FIELD, URF_UNREAD_FIELD")
        private String name;
    }

    static class OnlySuppressWithJustificationMemberPassedTest {
        @SuppressFBWarnings(value = "NP, UUF_UNUSED_FIELD, URF_UNREAD_FIELD", justification = "valid reason")
        private String name;
    }

    @Entity
    @SuppressFBWarnings(
            value = "UUF_UNUSED_FIELD, URF_UNREAD_FIELD",
            justification = "Unused fields should be detected in the test cases")
    static class EntityRequiresCorrectlyAnnotatedFieldMoreThanOneCorrect {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private int id;

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private int secondId;
    }

    @Entity
    @SuppressFBWarnings(
            value = "UUF_UNUSED_FIELD, URF_UNREAD_FIELD",
            justification = "Unused fields should be detected in the test cases")
    static class EntityRequiresCorrectlyAnnotatedFieldMissingAnnotation {
        private int id;
    }
}
