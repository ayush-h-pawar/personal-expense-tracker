# Verification results

Verified on 5 December 2026 using Java 17, Maven wrapper 3.9.9 and MySQL Community Server 8.4.7.

## Build and backend

- `./mvnw clean install`: **BUILD SUCCESS**.
- **18 integration tests**, zero failures, zero errors, zero skipped tests.
- `./mvnw spring-boot:run`: started successfully and served the tested application.
- Tests use real MySQL. They cover account isolation, registration, BCrypt, currency validation, transaction CRUD, foreign-category rejection, filters/totals, budget updates, duplicate categories, CSV quoting/formula safety, authentication, CSRF, invalid amounts, page/footer rendering, exports, profile/password and demo protection.
- The ISO date regression test checks the rendered HTML date value.
- Hosted [GitHub Actions run](https://github.com/ayush-h-pawar/personal-expense-tracker/actions/runs/47533809192) passed for source commit `c404360ccbed81692b87435f2d97aeeafa460afd`.

## Browser checks

Real headless Chromium connected to the running Spring Boot app and MySQL. **13 workflow groups passed**, with **zero page JavaScript errors** and **16 real screenshots**. Mobile document-width assertions cover dashboard, transactions, transaction form, categories, budgets and profile.

- Login currency default, search and ISO list
- Registration, login, empty private account
- Income creation and INR grouping
- Expense add and edit
- Search, payment filter and filtered CSV download
- Expense deletion
- Budget creation, update and deletion
- Profile, currency, password change, reauthentication and logout
- One-click demo and rendered Chart.js charts
- Light/dark theme persistence
- Pagination, type filter and amount sort
- Demo profile protection
- Responsive mobile layout and navigation across all workspace pages

## Bugs found and corrected

- Added explicit ISO date binding so the browser date field has a valid default and submitted transaction dates bind correctly.
- Allowed chart cards to shrink below canvas intrinsic width, preventing mobile horizontal overflow.
- Corrected browser assertions to respect locale-dependent currency grouping and animated counters.

## Reproducing verification

Run the Maven commands in the README with a dedicated MySQL database. The browser script is `tools/qa/browser-checks.cjs`; it requires Playwright in the test runner environment and an available Chromium binary (optional `CHROMIUM_EXECUTABLE`). Start the application on port 8080 first. The script creates synthetic users and records, so do not point it at production data. Workspace-specific browser flags/TLS settings are test-only and do not alter application security.

The project includes CDN-delivered charts, fonts and icons. The browser verification had network access. These checks establish the documented workflows; they are not a load test or a claim that external CDNs will always be available.
