# Personal Expense Tracker

> **Work-in-progress checkpoint — paused at the user’s request on 4 December 2026.** The Java build and 17 MySQL integration tests passed. Browser verification is incomplete; only the first five screenshots exist. PDF, DOCX and final ZIP are not yet generated. Later screenshot and document links below are planned deliverables. See [RESUME.md](RESUME.md) for the exact continuation point.

![Java 17](https://img.shields.io/badge/Java-17-orange) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.7-6DB33F) ![MySQL](https://img.shields.io/badge/MySQL-8.4-4479A1) ![Thymeleaf](https://img.shields.io/badge/UI-Thymeleaf-005F0F)

A complete personal finance workspace with an emerald dark theme, a light theme, secure accounts, and clear spending insights. Built with Java 17, Spring Boot and MySQL. **Developed By - Ayush Pawar**.

![Dashboard](docs/screenshots/06-demo-dashboard-dark.png)

## Features

- Register, sign in, remember-me for seven days, and POST-based logout; BCrypt password hashing, CSRF protection, and server-side ownership checks.
- Searchable currency selector on login, registration and profile. INR is first/default; the Java ISO 4217 currency catalog supplies codes, names and symbols. INR uses Indian grouping, such as ₹1,25,000.00.
- Income and expense creation, editing and deletion; positive decimal amounts, category, date, payment method and notes.
- Default and custom categories, scoped to each account.
- Dashboard with total income, expenses, balance, current-month spending, recent transactions, a category doughnut chart and six-month trend chart.
- Monthly overall or per-category budgets; progress, an 80% warning and a limit-reached/exceeded state.
- MySQL-backed transaction search, date/category/payment/type filters, sorting and ten-row pagination.
- Filter-aware UTF-8 CSV exports with quoting and spreadsheet formula escaping.
- Name, currency and password updates. Demo profile and password are protected.
- Responsive navigation, glowing buttons, animated counters, remembered theme, reduced-motion support and useful empty states.
- Optional demo account with six months of seeded transactions and budgets; new accounts contain no transactions or budgets.

**Currency is a display preference, not currency conversion.** Existing numeric values remain unchanged when the selection changes. A successful login applies the selected currency to a normal user's account. The shared demo stays in INR.

## Technology

| Layer         | Implementation                                                       |
| ------------- | -------------------------------------------------------------------- |
| Runtime/build | Java 17, Maven 3.9.9 wrapper                                         |
| Backend       | Spring Boot Web, Security, Validation, Data JPA                      |
| UI            | Thymeleaf, HTML5, CSS3, vanilla JavaScript                           |
| Database      | MySQL 8.4; compatible MySQL 8 installations                          |
| Visuals       | Chart.js, Bootstrap Icons and Google Fonts via CDN                   |
| Verification  | JUnit 5, Spring Boot Test, MockMvc, Spring Security Test; real MySQL |

## Prerequisites

1. A **JDK 17**, not just a Java runtime. Set `JAVA_HOME` to your JDK and check `java -version` and `javac -version`.
2. MySQL 8 running on port 3306, with an account permitted to access the application database.
3. Internet access on the first build for Maven and dependencies. Charts, web fonts and icons use CDNs; data entry and account management still work without those assets.

Maven does not need to be installed. The included `mvnw` and `mvnw.cmd` download it.

## Setup and run

### 1. Clone or unzip

```bash
git clone https://github.com/ayush-h-pawar/personal-expense-tracker.git
cd personal-expense-tracker
```

For the downloadable ZIP, extract it and open a terminal inside the `personal-expense-tracker` folder.

### 2. Prepare MySQL

Create the database in MySQL Workbench or the MySQL client:

```sql
CREATE DATABASE IF NOT EXISTS personal_expense_tracker
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

The application uses `spring.jpa.hibernate.ddl-auto=update` to create/update its tables. Alternatively, execute `database/schema.sql` before the first launch. The script includes the tables, ownership foreign keys and indexes. Do not run integration tests against a production database.

### 3. Configure local credentials

Copy `.env.example` to `.env` in the project root and edit it. Spring reads this file directly as Java properties; **do not add shell quotes around values or run it as a shell script**.

```properties
DB_URL=jdbc:mysql://localhost:3306/personal_expense_tracker?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=Asia/Kolkata
DB_USERNAME=root
DB_PASSWORD=
DEMO_ENABLED=true
```

Set `DB_PASSWORD` to your own local MySQL password. No real password is included in this repository. Environment variables with the same names override the `.env` file. A blank password is only the local default; use a dedicated database account and TLS for deployment.

For a local development MySQL installation that reports **Public Key Retrieval is not allowed**, append `&allowPublicKeyRetrieval=true` to the local, non-TLS URL. Use a TLS connection or configured server RSA key for a remote database.

Optional variables:

| Variable                               | Default / behavior                                                                                       |
| -------------------------------------- | -------------------------------------------------------------------------------------------------------- |
| `DEMO_ENABLED`                         | `true`; controls demo creation and the login-page demo button                                            |
| `REMEMBER_ME_KEY`                      | Random per process unless configured; set a long random value for remember-me tokens to survive restarts |
| `SERVER_PORT`                          | `8080`                                                                                                   |
| `SERVER_SERVLET_SESSION_COOKIE_SECURE` | Set `true` when served over HTTPS                                                                        |

Timezone defaults to **Asia/Kolkata**. Demo dates are generated relative to the first successful startup. Disabling the demo does not delete an existing demo account or its data.

### 4. Build and test

macOS/Linux:

```bash
chmod +x mvnw
./mvnw clean install
./mvnw spring-boot:run
```

Windows PowerShell:

```powershell
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```

Open **http://localhost:8080**. MySQL must be running during tests and application startup. An executable JAR is also produced:

```bash
java -jar target/personal-expense-tracker-1.0.0.jar
```

## Demo account

Click **Try Demo Account** on the login page, or use:

- Email: `demo@expense.local`
- Password: `Demo@12345`
- Currency: INR

The seeder creates the demo only when its email is absent. It never resets existing data. Demo transactions and budgets are editable and shared among demo visitors, so use a registered account for private entries. The demonstration identity is fictional. Demo profile/password changes are blocked to prevent visitors from locking others out.

## Screenshots

All images below were captured from the running Spring Boot application with MySQL.

| Login                                   | Light theme                                                 |
| --------------------------------------- | ----------------------------------------------------------- |
| ![Login](docs/screenshots/01-login.png) | ![Light dashboard](docs/screenshots/07-dashboard-light.png) |

| Transactions                                          | Budgets                                     |
| ----------------------------------------------------- | ------------------------------------------- |
| ![Transactions](docs/screenshots/10-transactions.png) | ![Budgets](docs/screenshots/13-budgets.png) |

The complete gallery in [`docs/screenshots`](docs/screenshots) covers registration, currency search, validation, empty state, income/expense forms, filters, categories, profile and mobile navigation.

## Project organization

| Path                                     | Purpose                                                               |
| ---------------------------------------- | --------------------------------------------------------------------- |
| `src/main/java/com/ayush/expense/config` | Security configuration and transactional demo seeder                  |
| `controller`                             | Authentication, page routes, shared model attributes                  |
| `service`                                | Account management, currency catalog, ownership and ledger operations |
| `repository`                             | Spring Data JPA access and specifications                             |
| `entity`                                 | Account, category, entry and budget mappings                          |
| `dto`                                    | Bean-validated form inputs                                            |
| `exception`                              | Friendly invalid-request and conflict handling                        |
| `src/main/resources/templates`           | Thymeleaf views and shared fragments                                  |
| `src/main/resources/static`              | CSS and vanilla JavaScript                                            |
| `src/test`                               | Integration tests against MySQL                                       |
| `database/schema.sql`                    | Optional explicit schema                                              |
| `docs`                                   | PDF, DOCX, diagrams, screenshots and verification summary             |
| `.github/workflows/build.yml`            | Java 17 + MySQL CI configuration                                      |

## Verification

The delivered source was built on Java 17 against MySQL 8.4.7. See [`docs/TESTING.md`](docs/TESTING.md) for the recorded results and [`docs/browser-test-results.json`](docs/browser-test-results.json) for browser checks. CI runs the Java suite on pushes and pull requests; its configuration is included without claiming a hosted run has completed.

## Deployment considerations and future scope

Before exposing an installation publicly, configure HTTPS, secure cookies, a stable remember-me key, a least-privilege database account and backups. Disable the shared demo for a private installation. The requested Hibernate `update` mode is suitable for this deliverable; reviewed schema migrations are a future improvement for managed deployments.

Possible extensions: recurring transactions, receipt attachments, password recovery and email verification, account deletion, rate limiting, bank import, savings goals, and aggregate SQL queries for very large ledgers. Currency conversion is intentionally outside the scope. Current totals and charts operate on each user's stored ledger; transaction list filtering and pagination execute in MySQL.

## Documentation

- [Project document (PDF)](docs/Personal-Expense-Tracker.pdf)
- [Project document (DOCX)](docs/Personal-Expense-Tracker.docx)

**Developed By - Ayush Pawar**
