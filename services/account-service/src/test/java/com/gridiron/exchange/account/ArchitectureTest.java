package com.gridiron.exchange.account;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RestController;

/**
 * Enforces the controller/service/repository/model layering from CLAUDE.md. account-service has no
 * {@code messaging} package — it publishes no Kafka events (docs/architecture.md) — so that layer
 * is simply absent rather than empty.
 */
class ArchitectureTest {

  private static final String BASE_PACKAGE = "com.gridiron.exchange.account";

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
            .layer("Config")
            .definedBy(BASE_PACKAGE + ".config..")
            .whereLayer("Controller")
            .mayOnlyBeAccessedByLayers("Config")
            .whereLayer("Service")
            .mayOnlyBeAccessedByLayers("Controller", "Config")
            .whereLayer("Repository")
            .mayOnlyBeAccessedByLayers("Service", "Config");

    rule.check(classes);
  }

  @Test
  void controllersAreAnnotatedRestControllers() {
    // Only classes named *Controller must be @RestController — the controller package also holds
    // request/response DTOs and exception handlers (CLAUDE.md), which aren't REST controllers.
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

  @Test
  void repositoriesAreInterfaces() {
    ArchRule rule =
        classes()
            .that()
            .resideInAPackage(BASE_PACKAGE + ".repository..")
            .should()
            .beInterfaces()
            .allowEmptyShould(true);

    rule.check(classes);
  }
}
