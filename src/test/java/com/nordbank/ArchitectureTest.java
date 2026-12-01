package com.nordbank;

import static com.tngtech.archunit.base.DescribedPredicate.alwaysTrue;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "com.nordbank")
class ArchitectureTest {

    // Features may use 'shared', but never each other's internals
    @ArchTest
    static final ArchRule featuresAreIndependent = slices().matching("com.nordbank.(*)..")
            .should()
            .notDependOnEachOther()
            .ignoreDependency(alwaysTrue(), resideInAPackage("com.nordbank.shared.."))
            .allowEmptyShould(true); // TODO: remove

    // Controllers must never talk to repositories directly
    @ArchTest
    static final ArchRule controllersDontUseRepositories = noClasses()
            .that()
            .haveSimpleNameEndingWith("Controller")
            .should()
            .dependOnClassesThat()
            .haveSimpleNameEndingWith("Repository");
}
