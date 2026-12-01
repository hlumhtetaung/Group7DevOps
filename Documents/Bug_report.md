# Bug Report: [Concise Title Summarizing the Issue]

- **Severity:** [Critical / High / Medium / Low — *impact on system stability, data integrity, or core functionality*]
- **Priority:** [P1 - Urgent / P2 - High / P3 - Normal / P4 - Low — *urgency of fix in current sprint/release*]
- **Reported By:** Group 7
- **Assigned To:** Developers, Scrum master, Product Owner
- **Date Reported:** 2026-12-01
- **Component / Module / Service:** [e.g., Query Service / Auth Middleware / Checkout UI / CI Workflow]
- **Build / Commit / Version:** [e.g., `1.0-SNAPSHOT`, commit `a1b2c3d`, build `1.4.2 (18)`]
- **Related Issue / PR / Test Case:** [e.g., `#128`, `TC-DB-09`, or `N/A`]

---

## 1. Summary
Provide a clear, 2–3 sentence overview of:
1. What fails and where in the system it happens.
2. Under what condition or input it triggers.
3. How it disrupts normal workflows, data accuracy, or user experience.

---

## 2. Environment Details
- **Operating System:** [e.g., Windows 11 Pro 24H2 / Ubuntu 22.04.4 LTS / iOS 18.x]
- **Runtime / Language / Framework:** [e.g., Java 21 (Temurin) / Python 3.14 / Node.js 20.x / React 19]
- **Database / Backend / Infrastructure:** [e.g., MySQL 8.4 on port 3307 / PostgreSQL 16 / Docker Compose / GitHub Actions runner]
- **Client / Browser / Device:** [e.g., Chrome 131.0 / iPhone 15 / Windows PowerShell 7.4]
- **Environment Variables & Config:** [e.g., `DB_HOST=localhost`, `DB_PORT=3307`, feature flags, or active profile]
- **Reproducibility Rate:** [e.g., Always (10/10) / Intermittent (~30%) / Race condition under load]

---

## 3. Preconditions & Test Data
List every state requirement, fixture, or dataset needed before running the steps:
1. **Service & Data State:** [e.g., Database container is running, healthy, and seeded with `world.sql` sample data.]
2. **Account / Session / Permissions:** [e.g., Authenticated standard user with read-only permissions; session token valid.]
3. **Input Fixtures & Edge Cases:** [e.g., Empty string `""`, null value, boundary integer `0` or `-1`, Unicode text, or large payload.]
4. **Isolation / Mocks:** [e.g., Live service enabled; no test mocks or local overrides active.]

---

## 4. Steps to Reproduce
Write exact, repeatable steps in chronological order without skipping implicit actions:
1. **Launch / Setup:** [e.g., Start the database and run `mvn test -Dtest=AppIntegrationTest` or open `http://localhost:8080`.]
2. **Navigate / Trigger Action:** [e.g., Select menu option `3` ("Top N Populated Cities by Country") or send `POST /api/v1/reports`.]
3. **Enter Input / Parameters:** [e.g., Enter country code `"JPN"` and limit `"0"`, or submit payload `{"limit": -5}`.]
4. **Observe Result:** [e.g., Inspect console output, HTTP status code/body, UI screen state, or database rows.]

---

## 5. Expected Behavior
Specify exact expected outcomes across functional, data, and UI/API layers:
- **Functional Output:** [e.g., Returns the top `N` cities ordered by population descending, or rejects invalid input with a clear validation message.]
- **HTTP / Return Code & State:** [e.g., Returns HTTP `400 Bad Request` with a structured error message rather than an unhandled `500 Internal Server Error`.]
- **Resource & Database Integrity:** [e.g., Closes database connections/streams in `finally` or try-with-resources blocks and leaves database state unchanged on failed writes.]

---

## 6. Actual Behavior
Document what actually happens compared to expectations:
- **Observed Failure:** [e.g., Application throws an unhandled `NullPointerException` / `SQLException`, hangs indefinitely, renders blank UI, or returns wrong totals.]
- **Incorrect Data / Side Effects:** [e.g., Partial record saved before failure, stale cache displayed, or unclosed connection leaked.]
- **Workaround (if any):** [e.g., Retrying the request or restarting the container temporarily bypasses the issue, or `None known`.]

---

## 7. Logs, Stack Trace & Evidence
Include raw logs, request/response samples, and visual proof (redact secrets, tokens, passwords, or PII):

```text
[Paste full stack trace, SQL error code, container logs, or CLI output here]