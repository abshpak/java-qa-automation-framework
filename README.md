# Java QA Automation Framework

[![Tests](https://github.com/abshpak/java-qa-automation-framework/actions/workflows/tests.yml/badge.svg)](https://github.com/abshpak/java-qa-automation-framework/actions/workflows/tests.yml)
[![Allure Report](https://img.shields.io/badge/Allure-live%20report-orange)](https://abshpak.github.io/java-qa-automation-framework/)
**English** | [Русский](README.ru.md)

API, UI, database, gRPC and Kafka test automation framework
for [Toolshop](https://github.com/testsmith-io/practice-software-testing),
an open-source demo e-commerce application, and the product catalog and accounting services
of the [OpenTelemetry Demo](https://github.com/open-telemetry/opentelemetry-demo). Every push runs the full suite in
GitHub Actions against a dockerized
instance of the shop and publishes an Allure report with a quality gate.

**Live report:** https://abshpak.github.io/java-qa-automation-framework/

## Engineering highlights

- **Layered API client.** Tests talk to a single `ToolshopService`; HTTP details live in clients and raw request
  classes built on REST Assured. Authentication is an immutable copy of the service: `toolshop.withToken(token)`.
- **Modern Selenide page objects.** Elements are private fields with human-readable aliases
  (`$(...).as("Cart counter in the header")`), so failures and report steps read like plain English.
  Tests never touch Selenide elements - they call page methods and assert on returned data.
- **UI tests prepared through the API.** Sessions are created by logging in through the API and putting the JWT into
  browser storage; only one dedicated test covers the login form. Expected values come from the API, not hard-coded
  strings.
- **Test data lifecycle.** Data is created through the API and cleaned up both after each test and before it,
  so leftovers from crashed runs do not pile up on a shared environment.
- **Secrets never reach the report.** A custom REST Assured filter masks passwords and tokens in Allure HTTP
  attachments,
  Selenide inputs use sensitive values, and DTOs exclude secrets from `toString()`.
- **Stable waits, no sleeps.** Changing values are checked with expected-state conditions; the search waits for its own
  "results ready" marker; money is compared as `BigDecimal`.
- **Parallel execution.** API and UI test classes run in parallel; classes that share data are separated
  with `@ResourceLock`, and phone emulation runs alone with `@Isolated`.
- **Isolated component tests.** The API client is tested against WireMock (embedded and in Docker),
  the DAO layer against a disposable MariaDB in Testcontainers.
- **Reproducible CI.** The stand is pinned to an exact commit and image digests; an arm64-only image runs under QEMU.
- **Quality gate.** The build fails on any failed test or if fewer tests ran than expected. This catches silently
  skipped or filtered-out tests that a green Maven build would hide.

## Tech stack

| Area                      | Tools                                                         |
|---------------------------|---------------------------------------------------------------|
| Language & build          | Java 21, Maven (wrapper), multi-module                        |
| Test framework            | JUnit 6, AssertJ (incl. soft assertions)                      |
| API                       | REST Assured 7, Jackson, Lombok                               |
| UI                        | Selenide 7, Chrome (headless in CI, phone emulation)          |
| gRPC                      | grpc-java, Protobuf, PostgreSQL                               |
| Kafka                     | kafka-clients, Protobuf, Awaitility, PostgreSQL               |
| Database                  | Spring JDBC (`JdbcTemplate`), MariaDB                         |
| Test doubles & containers | WireMock, Testcontainers                                      |
| Configuration             | Owner (per-environment properties, overridable with `-D`)     |
| Reporting                 | Allure 3 (steps, HTTP attachments, screenshots, quality gate) |
| CI/CD                     | GitHub Actions, Docker Compose, GitHub Pages                  |

Exact versions are managed in the root [`pom.xml`](pom.xml).

## Architecture

```mermaid
flowchart LR
    subgraph Tests
        AT[API tests]
        UT[UI tests]
    end
    AT --> S[ToolshopService]
    UT --> P[Page objects<br/>and components]
    UT -. session and test data .-> S
    S --> C[API clients]
    C --> R[Raw requests<br/>REST Assured]
    S --> D[Repository and DAO<br/>JdbcTemplate]
    P --> SE[Selenide]
    R --> API[(Toolshop API)]
    SE --> UI[(Toolshop UI)]
    D --> DB[(MariaDB)]
    GT[gRPC tests] --> GC[gRPC client]
    GC --> CS[(Product catalog service)]
        KT[Kafka tests] --> KP[Kafka producer]
    KP --> K[(Kafka topic)]
    K --> AS[Accounting service]
    AS --> KDB[(PostgreSQL)]
    KT --> KD[DAO]
    KD --> KDB
    GT --> GD[DAO]
    GD --> PG[(PostgreSQL)]
```

| Module        | Contents                                                                                               |
|---------------|--------------------------------------------------------------------------------------------------------|
| `core`        | Configuration, JSON helpers, secret masking, shared test tags and features                             |
| `api-tests`   | API clients, DTOs, database access, API / component / DAO tests                                        |
| `grpc-tests`  | gRPC client generated from `.proto`, tests of the OpenTelemetry Demo product catalog in Testcontainers |
| `kafka-tests` | Kafka producer and DAO, tests of the OpenTelemetry Demo accounting service in Testcontainers           |
| `ui-tests`    | Page objects, components, browser session helpers, UI tests                                            |

## What is covered

| Feature                                             | API | UI | Other            |
|-----------------------------------------------------|-----|----|------------------|
| Authentication                                      | 4   | 5  |                  |
| Brands (CRUD, roles, conflicts, validation)         | 19  |    |                  |
| Product catalog, search, sorting and filters        | 14  | 4  |                  |
| Cart                                                |     | 1  |                  |
| Checkout, invoice totals and invoice PDF download   | 3   | 1  |                  |
| API client behaviour (errors, timeouts)             |     |    | 5 WireMock       |
| Database access                                     |     |    | 3 Testcontainers |
| gRPC product catalog (OpenTelemetry Demo)           |     |    | 11 gRPC          |
| Order accounting through Kafka (OpenTelemetry Demo) |     |    | 5 Kafka          |

Plus 8 unit tests for the `core` module. A smoke subset (`@Tag("smoke")`) checks that the environment is alive.

## Defects found in Toolshop

| Defect                                                                        | Issue                                                                                                                                                                                                                                     | Test                                                                           |
|-------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------|
| Any authenticated customer can download another customer's invoice PDF (BOLA) | [#866](https://github.com/testsmith-io/practice-software-testing/issues/866), fixed by the maintainer the same day ([ac40b81](https://github.com/testsmith-io/practice-software-testing/commit/ac40b810840bdaf6175d73a968870529a2adab34)) | `InvoiceDocumentTests`, disabled until the pinned stand image includes the fix |

## Running locally

**Prerequisites:** JDK 21, Docker Desktop, Google Chrome.

1. Start the Toolshop stand (not part of this repository):

   ```shell
   git clone https://github.com/testsmith-io/practice-software-testing.git
   cd practice-software-testing
   docker compose -f docker-compose.prod.yml up -d
   docker compose -f docker-compose.prod.yml exec laravel-api php artisan migrate:fresh --seed
   ```

   The API is then available at `http://localhost:8091` and the UI at `http://localhost:4200`.

2. Run the tests (use `mvnw.cmd` on Windows):

   ```shell
   ./mvnw verify -Denv=local -Dselenide.headless=true          # full regression
   ./mvnw verify -Denv=local -Dselenide.headless=true -Psmoke  # smoke only
   ./mvnw verify -Denv=local -pl api-tests -am                 # API module only
   ```

3. Open the Allure report of a module:

   ```shell
   ./mvnw -pl api-tests allure:serve
   ./mvnw -pl ui-tests allure:serve
   ```

Environments are selected with `-Denv` (`local`, `public`, `bugs`); any setting can be overridden on the command line,
for example `-Dapi.base.url=...`. The credentials in the config files are the public demo accounts of Toolshop.

## CI pipeline

On every push and pull request, and every Monday, [GitHub Actions](.github/workflows/tests.yml):

1. checks out the framework and the Toolshop stand at a pinned commit, with images pinned by digest;
2. starts the stand in Docker, seeds the database and waits until the API and the UI respond;
3. runs the smoke tests and, if they pass, all modules with Chrome in headless mode, passing credentials from
   repository secrets;
4. merges the Allure results of all modules and checks the quality gate;
5. publishes the report to GitHub Pages from `main`, also when tests fail, because that is when it is needed most.

## Notes

- Test names (`@DisplayName`) and Allure steps are written in Russian, the language of the intended report readers;
  code, commits and documentation are in English.
- Project rules for AI coding assistants are in [`AGENTS.md`](AGENTS.md).
- Toolshop is developed by [Testsmith](https://github.com/testsmith-io/practice-software-testing) and is used here
  only as a system under test; its code is not included in this repository.
