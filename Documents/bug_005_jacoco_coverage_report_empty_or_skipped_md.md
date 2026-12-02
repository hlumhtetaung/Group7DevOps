# BUG-005: JaCoCo Code Coverage Report Missing or Reporting 0% Coverage

## Metadata
- **Date Identified:** December 1, 2026
- **Project:** Group7DevOps (Java / MySQL Reporting Application)
- **Severity:** Medium
- **Priority:** Medium
- **Status:** Resolved
- **Environment:** Group7DevOps (Java 21, Maven Surefire, JaCoCo Maven Plugin, GitHub Actions CI)

## Summary
JaCoCo failed to generate accurate code coverage metrics (producing missing `jacoco.exec` data or 0% coverage reports) during `mvn verify` and CI workflow runs.

## Steps to Reproduce
1. Run `mvn test` or `mvn verify` with the JaCoCo plugin configured in `pom.xml`.
2. Check `target/site/jacoco/index.html` or CI coverage badge/report outputs.
3. Observe that execution data was either not captured during Surefire execution or skipped due to plugin argument line overrides.

## Expected Behavior
JaCoCo attaches its Java agent (`@{argLine}`) to Maven Surefire during test execution, records execution data in `target/jacoco.exec`, and generates a full HTML/XML coverage report.

## Actual Behavior
Maven Surefire overrode the `argLine` property without preserving JaCoCo's agent configuration (or failed prior to report generation), resulting in missing or 0% coverage output.

## Root Cause Analysis
Explicit `<argLine>` settings in `maven-surefire-plugin` overwrote the `@{argLine}` property injected by `jacoco-maven-plugin`'s `prepare-agent` goal.

## Fix & Verification
Configured `jacoco-maven-plugin` (`prepare-agent` and `report` goals) in `pom.xml` and ensured `maven-surefire-plugin` references `@{argLine}` properly. Verified by running `mvn clean verify` and confirming populated coverage metrics in `target/site/jacoco/index.html`.