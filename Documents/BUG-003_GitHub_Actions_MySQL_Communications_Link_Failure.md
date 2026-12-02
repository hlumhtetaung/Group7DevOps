# BUG-003: GitHub Actions CI Build Failure (`Communications link failure` & `MojoFailureException`)

## Metadata
- **Date Identified:** December 1, 2026
- **Project:** Group7DevOps (Java / MySQL Reporting Application)
- **Severity:** Critical
- **Priority:** High
- **Status:** Resolved
- **Environment:** GitHub Actions CI (Ubuntu runner), Maven Surefire, MySQL 8.4, Group7DevOps

## Summary
GitHub Actions CI pipeline exited with code 1 due to `Communications link failure` when integration tests attempted to connect to a MySQL database instance, triggering a Maven Surefire `MojoFailureException`.

## Steps to Reproduce
1. Push commits to the GitHub repository to trigger the GitHub Actions CI workflow.
2. Workflow runs `mvn test` / `mvn verify` without an active/reachable MySQL service container or proper test isolation.
3. Observe CI job failing with exit code 1.

## Expected Behavior
CI pipeline connects to the MySQL service container (or isolates unit tests from live DB dependencies) and passes all checks.

## Actual Behavior
Tests fail with `com.mysql.cj.jdbc.exceptions.CommunicationsException: Communications link failure`, resulting in `org.apache.maven.plugin.MojoFailureException` and exit code 1.

## Root Cause Analysis
Integration tests attempted to reach `localhost:3306` before/without a properly configured MySQL service container or network health check in the GitHub Actions workflow.

## Fix & Verification
Configured CI database service connectivity / separated unit tests from live integration tests so the CI build and coverage checks pass cleanly.
