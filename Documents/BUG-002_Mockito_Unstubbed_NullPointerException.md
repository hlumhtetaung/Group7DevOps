# BUG-002: `NullPointerException` in Database Query Module Due to Un-stubbed Mockito Mocks

## Metadata
- **Date Identified:** December 1, 2026
- **Project:** Group7DevOps (Java / MySQL Reporting Application)
- **Severity:** High
- **Priority:** High
- **Status:** Resolved
- **Environment:** Group7DevOps (Java 21, JUnit 5, Mockito, MySQL 8.4)

## Summary
Unit tests in the database query module threw unhandled `NullPointerException`s when interacting with mocked JDBC objects (`Connection`, `PreparedStatement`, `ResultSet`).

## Steps to Reproduce
1. Create mocked JDBC dependencies (`Connection`, `Statement`/`PreparedStatement`, `ResultSet`) in unit tests.
2. Invoke database query methods without stubbing intermediate JDBC calls (e.g., `createStatement()`, `executeQuery()`).
3. Run `mvn test`.

## Expected Behavior
Mocked JDBC calls return controlled `ResultSet` stubs so query logic can be verified without a live database.

## Actual Behavior
Un-stubbed Mockito methods defaulted to returning `null`, causing `NullPointerException`s inside the database query module.

## Root Cause Analysis
Incomplete Mockito stubbing chains for nested JDBC objects and Java/ByteBuddy instrumentation compatibility.

## Fix & Verification
Updated Mockito dependencies in `pom.xml` for JDK 21 compatibility and explicitly stubbed the full JDBC call chain (`Connection` -> `Statement` -> `ResultSet`).
