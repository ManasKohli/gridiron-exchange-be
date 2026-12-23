# 1. Monorepo with Gradle multi-module

## Status

Accepted

## Context

Eight Spring Boot services plus two shared libraries need to be built, versioned, and evolved together
during a solo portfolio project. Options were: one repo per service, or a single Gradle multi-module
monorepo.

## Decision

Use a single repository (`gridiron-exchange-be`) with a Gradle (Kotlin DSL) multi-module build: a
version catalog (`gradle/libs.versions.toml`) as the single source of dependency truth, and
`build-logic/` convention plugins so each service's `build.gradle.kts` stays a few lines of
configuration, not boilerplate.

## Consequences

- One `./gradlew build` builds and tests everything; CI is a single workflow.
- Shared code (`libs/event-contracts`, `libs/platform`) is a normal project dependency, not a published
  artifact to version and coordinate across repos.
- Services can still be deployed independently — the monorepo is a build-time convenience, not a
  runtime coupling. Database-per-service and Kafka-only inter-service communication keep them
  decoupled at runtime (see [[0002]]).
- Trade-off: a change to `build-logic/` or a version catalog entry can affect every module in one
  commit. Acceptable here because there is one contributor and the modules are meant to evolve in
  lockstep (same Spring Boot/Java version across the board).
- If this were a multi-team project, per-service repos with published contract artifacts would be the
  more conventional choice.
