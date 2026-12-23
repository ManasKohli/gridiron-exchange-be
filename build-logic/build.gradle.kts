plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

dependencies {
    // Versions here are plugin versions for use *inside* convention plugins.
    // Keep them in sync with gradle/libs.versions.toml — an included build cannot
    // read the root project's version catalog, so this is the one place these are
    // intentionally duplicated.
    implementation("org.springframework.boot:spring-boot-gradle-plugin:4.1.4")
    implementation("io.spring.gradle:dependency-management-plugin:1.1.7")
    implementation("com.diffplug.spotless:spotless-plugin-gradle:8.12.0")
}
