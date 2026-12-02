# Bug Report: PMD Static Analysis Violations Across `com.napier.group7` (1,311 Total / 20 `errorprone`)

- **Severity:** Medium
- **Priority:** P2 - High
- **Reported By:** Group 7
- **Assigned To:** Developers, Scrum master, Product Owner
- **Date Reported:** 2026-12-01
- **Component / Module / Service:** `com.napier.group7` (`WorldDatabaseConnectionApp`, `US_E4_PopulationOfNCountry`, `AppIntegrationTest`, `MyTest`, and 36 scanned files)
- **Build / Commit / Version:** `1.0-SNAPSHOT` (branch `features/hlumhtetaung` / `develop`)
- **Related Issue / PR / Test Case:** PR `#64` (`features/hlumhtetaung` -> `develop`), PMD scan across 36 files and 8 rule sets (1,311 violations; targeting `errorprone` with 20 violations)

## PMD Scan Overview & Rule Set Breakdown (1,311 Violations in 36 Scanned Files Using 8 Rule Sets)
- **Scan Scope:** `PMD Results (1311 violations in 36 scanned files using 8 rule sets)`
- **Rule Set Summary:**
    - `bestpractices`: **517 violations** (`430 + 87`)
    - `codestyle`: **408 violations** (`93 + 310 + 5`)
    - `design`: **76 violations** (`76`)
    - `documentation`: **227 violations** (`227`)
    - `errorprone` *(target fix set)*: **20 violations** (`20`)
    - `multithreading`: **42 violations** (`42`)
    - `performance`: **21 violations** (`21`)
    - *(8th rule set included in scan total; 0 violations shown in expanded tree)*

## Detected PMD `errorprone` Violations (20 Total)
- **AvoidCatchingGenericException (1):**
    - `AppIntegrationTest.runWithSafeConnection()` (line 58, col 18)
- **AvoidDuplicateLiterals (11):**
    - `AppIntegrationTest.testReport6_TopNCountriesByRegion()` (line 100, col 112)
    - `AppIntegrationTest.testReport9_DistrictPopulation()` (line 118, col 111)
    - `MyTest.createPopulatedConnection()` (line 59, col 63)
    - `MyTest.createPopulatedConnection()` (line 61, col 56)
    - `MyTest.createPopulatedConnection()` (line 69, col 58)
    - `MyTest.createPopulatedConnection()` (line 70, col 62)
    - `MyTest.createPopulatedConnection()` (line 72, col 63)
    - `MyTest.createPopulatedConnection()` (line 72, col 71)
    - `MyTest.createPopulatedConnection()` (line 73, col 94)
    - `MyTest.testCountryReports_NullInputsAndNullCapitals()` (line 331, col 127)
    - `MyTest.testApp_DisconnectAndSqlErrors()` (line 478, col 72)
- **CloseResource (7):**
    - `US_E4_PopulationOfNCountry.generateReport()` (line 42, col 19)
    - `US_E4_PopulationOfNCountry.generateReport()` (line 43, col 19)
    - `MyTest.createPopulatedConnection()` (line 37, col 19)
    - `MyTest.createFailingQueryConnection()` (line 102, col 19)
    - `MyTest.testDriverManagerFallback_WhenConnectionIsNullOrClosed()` (line 419, col 20)
    - `MyTest.testApp_DisconnectAndSqlErrors()` (line 464, col 20)
    - `MyTest.testApp_DisconnectAndSqlErrors()` (line 468, col 20)
- **NullAssignment (1):**
    - `WorldDatabaseConnectionApp.disconnect()` (line 85, col 23)

---

## 1. Summary
Running PMD across 36 scanned files using 8 rule sets in `com.napier.group7` reports 1,311 total static analysis violations, including 20 `errorprone` violations across `WorldDatabaseConnectionApp`, `US_E4_PopulationOfNCountry`, `AppIntegrationTest`, and `MyTest`. These findings appear when running PMD static analysis in IntelliJ IDEA or Maven. While the full scan spans style, documentation, design, best practices, multithreading, and performance rules, the 20 `errorprone` issues—especially unclosed JDBC/mock resources (`CloseResource`), generic exception catching (`AvoidCatchingGenericException`), explicit null assignments (`NullAssignment`), and repeated string literals (`AvoidDuplicateLiterals`)—present higher bug and resource-leak risks and are prioritized for remediation.

---

## 2. Environment Details
- **Operating System:** Windows / Linux (GitHub Actions runner)
- **Runtime / Language / Framework:** Java 21 (`eclipse-temurin:21-jdk`), Apache Maven, JUnit 5, Mockito
- **Database / Backend / Infrastructure:** MySQL (`world` database), Docker, IntelliJ IDEA with PMDPlugin
- **Client / Browser / Device:** IntelliJ IDEA PMD Tool Window / CLI (`mvn`)
- **Environment Variables & Config:** JDBC connection URL/credentials and app CLI arguments (e.g., host:port, delay)
- **Reproducibility Rate:** Always (10/10) when running PMD across the 36 scanned files in the current codebase

---

## 3. Preconditions & Test Data
1. **Service & Data State:** Project `com.napier.group7` builds cleanly with Maven (`mvn test-compile` / `mvn test`), with optional MySQL `world` dataset for integration tests.
2. **Account / Session / Permissions:** Local developer workspace or CI runner with read/write access to `src/main/java` and `src/test/java`.
3. **Input Fixtures & Edge Cases:** Mocked `Connection`, `Statement`, `PreparedStatement`, `ResultSet`, and `ResultSetMetaData` fixtures in `MyTest`, plus null/blank region/country/city inputs and error-path connection mocks.
4. **Isolation / Mocks:** Static analysis runs pre-compile/static checks via PMD; unit tests use Mockito mocks and `MockedStatic<DriverManager>`.

---

## 4. Steps to Reproduce
1. **Launch / Setup:** Open the `Group7DevOps` (`com.napier.group7`) project in IntelliJ IDEA with `PMDPlugin` installed.
2. **Navigate / Trigger Action:** Select **Tools -> Run PMD -> Pre Defined** and run across the project's rule sets (8 rule sets across 36 scanned files).
3. **Enter Input / Parameters:** Run analysis across the project sources and test suite in `com.napier.group7`.
4. **Observe Result:** Inspect the PMD Results tree showing `1311 violations in 36 scanned files using 8 rule sets`, including `bestpractices` (517), `codestyle` (408), `design` (76), `documentation` (227), `errorprone` (20), `multithreading` (42), and `performance` (21).

---

## 5. Expected Behavior
- **Functional Output:** All 20 `errorprone` violations in `com.napier.group7` are resolved or intentionally handled without breaking report output or test assertions.
- **HTTP / Return Code & State:** Maven builds (`mvn clean test`) and CI workflows succeed with all unit/integration tests passing and JaCoCo coverage preserved.
- **Resource & Database Integrity:** JDBC/test resources (`Connection`, `Statement`, `PreparedStatement`, `ResultSet`, `MockedStatic`) are closed or managed safely without leaks, specific exceptions are caught instead of overly broad generic exceptions, and null assignments/duplicate literals are cleaned up cleanly.

---

## 6. Actual Behavior
- **Observed Failure:** PMD reports 1,311 total violations across 36 scanned files and 8 rule sets, including 20 `errorprone` violations (1 `AvoidCatchingGenericException`, 11 `AvoidDuplicateLiterals`, 7 `CloseResource`, and 1 `NullAssignment`).
- **Incorrect Data / Side Effects:** No runtime crash occurs during the scan itself, though PMD parser errors (`ContextedRuntimeException`) can occur on specific files if syntax/version mismatches exist, and unclosed resources or overly broad exception handling can mask bugs or leak resources at runtime.
- **Workaround (if any):** Focus remediation first on the 20 `errorprone` violations (`CloseResource`, `NullAssignment`, `AvoidCatchingGenericException`, and `AvoidDuplicateLiterals`) while avoiding disruptive mass renames in `codestyle` or `documentation`.

---

## 7. Logs, Stack Trace & Evidence
Include raw logs, request/response samples, and visual proof (redact secrets, tokens, passwords, or PII):

```text
PMD Results (1311 violations in 36 scanned files using 8 rule sets)
  bestpractices (517 violations: 430 + 87)
  codestyle (408 violations: 93 + 310 + 5)
  design (76 violations: 76)
  documentation (227 violations: 227)
  errorprone (20 violations: 20)
    AvoidCatchingGenericException (1 violation)
      (58, 18) AppIntegrationTest.runWithSafeConnection() in com.napier.group7
    AvoidDuplicateLiterals (11 violations)
      (100, 112) AppIntegrationTest.testReport6_TopNCountriesByRegion() in com.napier.group7
      (118, 111) AppIntegrationTest.testReport9_DistrictPopulation() in com.napier.group7
      (59, 63) MyTest.createPopulatedConnection() in com.napier.group7
      (61, 56) MyTest.createPopulatedConnection() in com.napier.group7
      (69, 58) MyTest.createPopulatedConnection() in com.napier.group7
      (70, 62) MyTest.createPopulatedConnection() in com.napier.group7
      (72, 63) MyTest.createPopulatedConnection() in com.napier.group7
      (72, 71) MyTest.createPopulatedConnection() in com.napier.group7
      (73, 94) MyTest.createPopulatedConnection() in com.napier.group7
      (331, 127) MyTest.testCountryReports_NullInputsAndNullCapitals() in com.napier.group7
      (478, 72) MyTest.testApp_DisconnectAndSqlErrors() in com.napier.group7
    CloseResource (7 violations)
      (42, 19) US_E4_PopulationOfNCountry.generateReport() in com.napier.group7
      (43, 19) US_E4_PopulationOfNCountry.generateReport() in com.napier.group7
      (37, 19) MyTest.createPopulatedConnection() in com.napier.group7
      (102, 19) MyTest.createFailingQueryConnection() in com.napier.group7
      (419, 20) MyTest.testDriverManagerFallback_WhenConnectionIsNullOrClosed() in com.napier.group7
      (464, 20) MyTest.testApp_DisconnectAndSqlErrors() in com.napier.group7
      (468, 20) MyTest.testApp_DisconnectAndSqlErrors() in com.napier.group7
    NullAssignment (1 violation)
      (85, 23) WorldDatabaseConnectionApp.disconnect() in com.napier.group7
  multithreading (42 violations: 42)
  performance (21 violations: 21)
```
````[cite: 5, 6, 7]