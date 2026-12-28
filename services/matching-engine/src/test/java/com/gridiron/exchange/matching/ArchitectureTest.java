package com.gridiron.exchange.matching;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

/**
 * Enforces the service/model layering from CLAUDE.md. matching-engine has no {@code repository} (no
 * JPA — state is in-memory) and no {@code controller} (no REST API — see the architecture table),
 * so this is a smaller version of the same rule every other service's test applies.
 */
class ArchitectureTest {

  private static final String BASE_PACKAGE = "com.gridiron.exchange.matching";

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
            .layer("Service")
            .definedBy(BASE_PACKAGE + ".service..")
            .layer("Model")
            .definedBy(BASE_PACKAGE + ".model..")
            .layer("Messaging")
            .definedBy(BASE_PACKAGE + ".messaging..")
            .layer("Config")
            .definedBy(BASE_PACKAGE + ".config..")
            .whereLayer("Service")
            .mayOnlyBeAccessedByLayers("Messaging", "Config")
            .whereLayer("Messaging")
            .mayOnlyBeAccessedByLayers("Config");

    rule.check(classes);
  }
}
