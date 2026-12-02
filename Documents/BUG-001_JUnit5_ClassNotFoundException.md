# BUG-001: JUnit 5 Test Discovery Failure (`ClassNotFoundException`)

## Metadata
- **Date Identified:** December 1, 2026
- **Project:** Group7DevOps (Java / MySQL Reporting Application)
- **Severity:** High
- **Priority:** High
- **Status:** Resolved
- **Environment:** Group7DevOps (Java / Maven), JUnit 5, Eclipse Temurin JDK 21 (migrated from JDK 26)

## Summary
Maven Surefire / JUnit 5 failed during test discovery and execution with a `ClassNotFoundException` due to dependency mismatches and Java runtime/ByteBuddy compatibility issues.

## Steps to Reproduce
1. Configure `pom.xml` with JUnit 5 dependencies while running on an incompatible JDK/Surefire setup.
2. Execute `mvn test` locally or in CI.
3. Observe JUnit 5 test discovery failing to locate/load test classes.

## Expected Behavior
Maven Surefire discovers all JUnit 5 test classes and executes the test suite cleanly.

## Actual Behavior
Build aborts during the test phase with `java.lang.ClassNotFoundException`.

## Root Cause Analysis
Mismatched JUnit 5 / Maven Surefire plugin versions and bytecode compatibility issues between JDK 26 and test libraries.

## Fix & Verification
Updated JUnit 5 and Maven Surefire plugin versions in `pom.xml` and standardized the runtime environment to Eclipse Temurin JDK 21.
