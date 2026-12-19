package com.fiapx.auth.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

class CleanArchitectureTest {

    private static JavaClasses importedClasses;

    @BeforeAll
    static void setUp() {
        importedClasses = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.fiapx.auth");
    }

    @Test
    void shouldRespectCleanArchitectureLayerDependencies() {
        layeredArchitecture()
                .consideringAllDependencies()
                .layer("Domain").definedBy("com.fiapx.auth.domain..")
                .layer("Application").definedBy("com.fiapx.auth.application..")
                .layer("Interfaces").definedBy("com.fiapx.auth.interfaces..")
                .layer("Infrastructure").definedBy("com.fiapx.auth.infrastructure..")
                .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Interfaces", "Infrastructure")
                .whereLayer("Application").mayOnlyBeAccessedByLayers("Interfaces", "Infrastructure")
                .whereLayer("Interfaces").mayOnlyBeAccessedByLayers("Infrastructure")
                .whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer()
                .check(importedClasses);
    }

    @Test
    void domainShouldBePureJavaWithoutFrameworkDependencies() {
        noClasses()
                .that().resideInAPackage("com.fiapx.auth.domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "org.springframework..",
                        "jakarta.persistence..",
                        "com.fasterxml.jackson..",
                        "com.nimbusds..",
                        "io.swagger..")
                .check(importedClasses);
    }

    @Test
    void applicationShouldNotDependOnFrameworksOrAdapters() {
        noClasses()
                .that().resideInAPackage("com.fiapx.auth.application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "org.springframework..",
                        "jakarta.persistence..",
                        "com.fasterxml.jackson..",
                        "com.fiapx.auth.interfaces..",
                        "com.fiapx.auth.infrastructure..")
                .check(importedClasses);
    }
}
