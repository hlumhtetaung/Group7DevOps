# BUG-004: ByteBuddy / Mockito Runtime Instrumentation Failure on JDK 26

## Metadata
- **Date Identified:** December 1, 2026
- **Project:** Group7DevOps (Java / MySQL Reporting Application)
- **Severity:** High
- **Priority:** High
- **Status:** Resolved
- **Environment:** Group7DevOps (Java / Maven), JDK 26 (migrated to Eclipse Temurin JDK 21), Mockito / ByteBuddy

## Summary
Running the Maven test suite under JDK 26 caused Mockito's underlying ByteBuddy agent to fail during dynamic class instrumentation and mock creation.

## Steps to Reproduce
1. Set local `JAVA_HOME` / active JDK to Java 26.
2. Execute `mvn test` on a test suite utilizing Mockito mocks (`Mockito.mock(...)` or `@Mock`).
3. Observe runtime exceptions thrown by ByteBuddy when attempting to instrument classes on an unsupported Java class file version.

## Expected Behavior
Mockito initializes its mock maker cleanly and instruments target classes without bytecode version errors.

## Actual Behavior
ByteBuddy throws an `IllegalStateException` / `UnsupportedOperationException` indicating that Java 26 class file bytecode is not supported by the bundled ByteBuddy version.

## Root Cause Analysis
The installed JDK 26 runtime exceeded the maximum Java class file version supported by the project's Mockito/ByteBuddy dependencies.

## Fix & Verification
Switched the local development environment and Maven compiler/CI configuration to LTS **Eclipse Temurin JDK 21** (`<java.version>21</java.version>`), and updated Mockito dependencies in `pom.xml`. Verified with `mvn clean test` passing all unit tests.