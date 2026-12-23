plugins {
    id("gridiron.java-conventions")
    id("gridiron.testing-conventions")
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}

// Versions here are intentionally duplicated from gradle/libs.versions.toml — see the note
// in build-logic/build.gradle.kts for why an included build can't share the root catalog.
dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:2025.1.6")
    }
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
}
