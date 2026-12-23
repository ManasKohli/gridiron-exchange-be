package com.gridiron.exchange.ledger;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RestController;

/**
 * Enforces the controller/service/repository/model layering from CLAUDE.md: controller only talks
 * to service, service orchestrates repository/messaging/model, repository only touches model, and
 * nothing but config depends on controller. Rules hold vacuously until real classes land in each
 * package — see {@code withOptionalLayers}/{@code allowEmptyShould} below.
 */
class ArchitectureTest {

  private static final String BASE_PACKAGE = "com.gridiron.exchange.ledger";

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
            // Messaging is included because the outbox relay (CLAUDE.md: "messaging/ ... the
            // outbox relay") polls and marks rows published directly via OutboxRecordRepository.
            .mayOnlyBeAccessedByLayers("Service", "Messaging", "Config")
            .whereLayer("Messaging")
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
    // Spring Data repositories are always interfaces — Spring generates the implementation.
    // (Not yet depending on spring-data-jpa here; tighten this with
    // areAssignableTo(Repository.class)
    // once that dependency is added alongside real persistence.)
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
