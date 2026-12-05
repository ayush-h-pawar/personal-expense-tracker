# Verification checkpoint

Date: 4 December 2026.

- Java 17 (Temurin), Maven 3.9.9, MySQL Community Server 8.4.7.
- `clean install`: BUILD SUCCESS.
- 17 integration tests: 17 run, 0 failures, 0 errors, 0 skipped.
- Executable JAR started and served pages with real MySQL.
- Browser work: login, currency default/search, invalid-login message, registration and empty-account dashboard reached and captured.
- Browser suite is incomplete: first income submission did not reach the expected transactions page before timeout. Diagnose before recording it as passed.
- Source formatting followed the latest successful build; repeat the final build after fixes.
- PDF, DOCX, final ZIP and hosted CI result are not yet available.

See ../RESUME.md for the continuation checklist. This is an honest intermediate checkpoint, not the final testing report.
