rootProject.name = "gridiron-exchange-be"

pluginManagement {
    includeBuild("build-logic")
}

plugins {
    // Lets Gradle auto-provision a JDK 25 toolchain if one isn't already installed/detected.
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

include(
    "libs:event-contracts",
    "libs:platform",
    "services:account-service",
    "services:ledger-service",
    "services:order-service",
    "services:matching-engine",
    "services:market-data-service",
    "services:portfolio-service",
)
