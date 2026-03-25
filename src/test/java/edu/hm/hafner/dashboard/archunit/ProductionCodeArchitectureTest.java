package edu.hm.hafner.dashboard.archunit;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaConstructor;
import com.tngtech.archunit.core.domain.JavaConstructorCall;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.syntax.ArchRuleDefinition;
import edu.hm.hafner.archunit.ArchitectureRules;
import jakarta.persistence.Entity;
import java.util.Optional;
import java.util.function.Predicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;

/**
 * Checks the architecture of this module.
 *
 * @author Ullrich Hafner
 * @author Michael Gasser
 */
@SuppressWarnings({"checkstyle:InnerTypeLast", "checkstyle:ImmutableField"})
@AnalyzeClasses(packages = "edu.hm.hafner.dashboard", importOptions = DoNotIncludeTests.class)
class ProductionCodeArchitectureTest {
    @ArchTest
    static final ArchRule NO_TEST_API_CALLED = ArchitectureRules.NO_TEST_API_CALLED;

    @ArchTest
    static final ArchRule NO_EXCEPTIONS_WITH_NO_ARG_CONSTRUCTOR =
            ArchitectureRules.NO_EXCEPTIONS_WITH_NO_ARG_CONSTRUCTOR;

    @ArchTest
    static final ArchRule NO_FIELD_INJECTION =
            ArchRuleDefinition.noFields().should().beAnnotatedWith(Autowired.class);

    @ArchTest
    static final ArchRule NO_SETTER_INJECTION = ArchRuleDefinition.noMethods()
            .that()
            .haveNameStartingWith("set")
            .should()
            .beAnnotatedWith(Autowired.class)
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule CONSTRUCTOR_INJECTION_CLASSES_MUST_BE_ANNOTATED = ArchRuleDefinition.constructors()
            .that()
            .areAnnotatedWith(Autowired.class)
            .should()
            .beDeclaredInClassesThat()
            .areAnnotatedWith(Controller.class)
            .orShould()
            .beDeclaredInClassesThat()
            .areAnnotatedWith(Component.class)
            .orShould()
            .beDeclaredInClassesThat()
            .areAnnotatedWith(Service.class)
            .as(
                    "Classes using @Autowired on a constructor must be annotated with @Controller, @Component, or @Service.")
            .allowEmptyShould(true);

    /**
     * Asserts that production code does not use the entity default constructor.
     */
    @ArchTest
    static final ArchRule NO_ENTITY_DEFAULT_CONSTRUCTOR_USAGE =
            ArchRuleDefinition.noClasses().should().callConstructorWhere(new IsEntityDefaultConstructor());

    /**
     * Predicate that verifies if the target constructor is the default constructor of a class that is annotated with @Entity.
     */
    private static class IsEntityDefaultConstructor extends DescribedPredicate<JavaConstructorCall> {
        IsEntityDefaultConstructor() {
            super("is default constructor of an Entity annotated class");
        }

        /**
         * Predicate that verifies if the given constructor is public.
         */
        private static final Predicate<JavaConstructor> IS_PUBLIC =
                constructor -> constructor.getModifiers().contains(JavaModifier.PUBLIC);

        @Override
        public boolean test(final JavaConstructorCall javaConstructorCall) {
            JavaClass targetClass = javaConstructorCall.getTargetOwner();
            if (targetClass.isAnnotatedWith(Entity.class)) {
                Optional<JavaConstructor> targetConstructor =
                        javaConstructorCall.getTarget().resolveMember();
                return targetConstructor.isPresent()
                        && IS_PUBLIC
                                .and(constructor -> constructor.getParameters().isEmpty())
                                .test(targetConstructor.get());
            }
            return false;
        }
    }
}
