package com.gridiron.exchange.portfolio;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RestController;

/**
 * Enforces the controller/service/repository/model layering from CLAUDE.md. {@code
 * withOptionalLayers(true)} stays set even now that every layer exists, since it's a no-op once a
 * layer is non-empty and keeps this test from needing to change again if a future layer starts
 * empty.
 */
class ArchitectureTest {

  private static final String BASE_PACKAGE = "com.gridiron.exchange.portfolio";

  private final JavaClasses classes =
      new ClassFileImporter()
          .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
          .importPackages(BASE_PACKAGE);

  @Test
  void layersRespectDependencyRules() {
    ArchRule rule =
        layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .withOptionalLayers(true)
            .layer("Controller")
            .definedBy(BASE_PACKAGE + ".controller..")
            .layer("Service")
            .definedBy(BASE_PACKAGE + ".service..")
            .layer("Repository")
            .definedBy(BASE_PACKAGE + ".repository..")
            .layer("Model")
            .definedBy(BASE_PACKAGE + ".model..")
            .layer("Messaging")
            .definedBy(BASE_PACKAGE + ".messaging..")
            .layer("Config")
            .definedBy(BASE_PACKAGE + ".config..")
            .whereLayer("Controller")
            .mayOnlyBeAccessedByLayers("Config")
            .whereLayer("Service")
            .mayOnlyBeAccessedByLayers("Controller", "Messaging", "Config")
            .whereLayer("Repository")
            .mayOnlyBeAccessedByLayers("Service", "Messaging", "Config")
            .whereLayer("Messaging")
            .mayOnlyBeAccessedByLayers("Service", "Config");

    rule.check(classes);
  }

  @Test
  void controllersAreAnnotatedRestControllers() {
    ArchRule rule =
        classes()
            .that()
            .resideInAPackage(BASE_PACKAGE + ".controller..")
            .and()
            .haveSimpleNameEndingWith("Controller")
            .should()
            .beAnnotatedWith(RestController.class)
            .allowEmptyShould(true);

    rule.check(classes);
  }
}
