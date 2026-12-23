plugins {
    id("gridiron.java-conventions")
}

// Versions here are intentionally duplicated from gradle/libs.versions.toml — see the note
// in build-logic/build.gradle.kts for why an included build can't share the root catalog.
dependencies {
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.assertj:assertj-core:3.27.6")
    testImplementation("com.tngtech.archunit:archunit-junit5:1.5.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
