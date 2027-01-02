# Rules for AI assistants

Test automation framework: API, UI, database, gRPC and Kafka tests. Java 21, Maven, JUnit 6.
See `README.md` for the architecture and the full tech stack.

## Modules

- `core`: configuration, JSON helpers, secret masking, shared tags and features. Contains no tests of the applications.
- `api-tests`: REST and database tests of Toolshop.
- `ui-tests`: Selenide tests of Toolshop. Reuses `api-tests` to prepare sessions and data.
- `grpc-tests`: tests of the OpenTelemetry Demo product catalog. Starts its own containers.
- `kafka-tests`: tests of the OpenTelemetry Demo accounting service. Starts its own containers.

## Commands

Use `mvnw.cmd` instead of `./mvnw` on Windows.

- One class: `./mvnw -pl api-tests -am verify -Denv=local -Dtest=CheckoutTests -Dsurefire.failIfNoSpecifiedTests=false`
- Everything: `./mvnw clean verify -Denv=local -Dselenide.headless=true`

API and UI tests with `-Denv=local` need a running Toolshop stand. The gRPC and Kafka modules need only Docker.

## Architecture

- REST: test -> `ToolshopService` -> client -> raw request. Tests never call clients' raw classes or REST Assured.
  The only exception is `ProductsApiLearningTests`: a layer-free example for comparison, excluded from default runs.
- gRPC: test -> client -> generated stub. The stub plays the role of the raw layer.
- Kafka: test -> producer -> topic -> service -> database -> DAO. Results are asynchronous: wait with Awaitility.
  To prove that a message was skipped, send a valid order after it and wait for that order.
- Database: SQL lives only in DAO classes.
- UI: tests call page object methods and never touch Selenide elements. Elements are private fields with `.as("...")`.
- Mobile layout: extend `BaseMobileUiTest`. Test only what differs from the desktop layout.

## Tests

- Structure: Arrange, Act, Assert, marked with comments.
- Tests contain only the scenario. Constants and data builders go to `*TestData` and `*Data` classes,
  repeated preparation goes to `*Steps` classes.
- Test method names: `shouldDoSomethingWhenCondition`. Test class names end with `Tests`.
- Methods that request data or read it from a page start with `get`: `getBrand()`, `getUnitPrice()`.
  Methods that only return a part of an object do not: `header()`, `toolshop.brands()`.
- `@DisplayName` and `@Step` texts are in Russian, without the letter "ё".
- Same actions with different data: one parameterized test. Different actions: separate tests, no `if` inside a test.
- Every test cleans up the data it creates, also when it fails.
- API and UI test classes run in parallel. If classes share data, add `@ResourceLock` with a name from `Locks`.
- Compare money with `isEqualByComparingTo`, never with `double`.

## Never

- `Thread.sleep`: use Awaitility or Selenide conditions.
- Passwords or tokens in code, step names or logs.
- Hard-coded versions in modules: versions live in the root `pom.xml`, container images in `containers.properties`.
- Weakening an assertion, or adding `@Disabled` without a link to an issue, to make a build green.
- Generated gRPC classes edited by hand: change the `.proto` file.

## Before finishing

- Run the affected tests and report the real result. If they were not run, say so.
- After adding tests, raise `minTestsCount` in `ci/allurerc.yml` and update the coverage tables
  in `README.md` and `README.ru.md`.
