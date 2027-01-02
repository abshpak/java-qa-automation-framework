# Java QA Automation Framework

[![Tests](https://github.com/abshpak/java-qa-automation-framework/actions/workflows/tests.yml/badge.svg)](https://github.com/abshpak/java-qa-automation-framework/actions/workflows/tests.yml)
[![Allure Report](https://img.shields.io/badge/Allure-live%20report-orange)](https://abshpak.github.io/java-qa-automation-framework/)

[English](README.md) | **Русский**

Фреймворк автотестов API, UI, базы данных, gRPC и Kafka
для [Toolshop](https://github.com/testsmith-io/practice-software-testing), открытого демо-интернет-магазина,
и сервисов каталога товаров и учета заказов
из [OpenTelemetry Demo](https://github.com/open-telemetry/opentelemetry-demo). На каждый push
полный набор тестов запускается в GitHub Actions против магазина,
развернутого в Docker, а отчет Allure с quality gate публикуется на GitHub Pages.

**Живой отчет:** https://abshpak.github.io/java-qa-automation-framework/

## Инженерные решения

- **Слоистый API-клиент.** Тесты работают с одним `ToolshopService`, а детали HTTP спрятаны в клиентах и классах
  запросов на REST Assured. Авторизация - неизменяемая копия сервиса: `toolshop.withToken(token)`.
- **Современные Page Object'ы на Selenide.** Элементы - приватные поля с понятными именами
  (`$(...).as("Счетчик товаров в корзине (шапка)")`), поэтому ошибки и шаги отчета читаются как обычный текст.
  Тесты не трогают элементы Selenide - они вызывают методы страниц и проверяют возвращенные данные.
- **UI-тесты готовятся через API.** Сессия создается входом через API и записью JWT в хранилище браузера;
  форму входа проверяет один отдельный тест. Ожидаемые значения берутся из API, а не прописываются в коде.
- **Жизненный цикл тестовых данных.** Данные создаются через API и удаляются и после теста, и перед ним -
  чтобы мусор от аварийно прерванных прогонов не копился на общем стенде.
- **Секреты не попадают в отчет.** Собственный фильтр REST Assured маскирует пароли и токены во вложениях Allure,
  ввод пароля в Selenide помечен как чувствительный, а DTO исключают секреты из `toString()`.
- **Надежные ожидания без пауз.** Меняющиеся значения проверяются ожиданием нужного состояния; поиск ждет
  собственный признак готовности выдачи; деньги сравниваются как `BigDecimal`.
- **Параллельный запуск.** Классы API- и UI-тестов идут параллельно; классы с общими данными разведены
  через `@ResourceLock`, а эмуляция телефона выполняется отдельно с `@Isolated`.
- **Изолированные компонентные тесты.** API-клиент проверяется против WireMock (встроенного и в Docker),
  слой DAO - против одноразовой MariaDB в Testcontainers.
- **Воспроизводимый CI.** Стенд закреплен на конкретном коммите и digest образов; образ только под arm64
  запускается через эмуляцию QEMU.
- **Quality gate.** Сборка падает при любом упавшем тесте или если тестов выполнилось меньше ожидаемого -
  это ловит тихо пропущенные или отфильтрованные тесты, которые зеленая сборка Maven бы скрыла.

## Стек

| Область               | Инструменты                                                 |
|-----------------------|-------------------------------------------------------------|
| Язык и сборка         | Java 21, Maven (wrapper), многомодульный проект             |
| Тестовый фреймворк    | JUnit 6, AssertJ (включая мягкие проверки)                  |
| API                   | REST Assured 7, Jackson, Lombok                             |
| UI                    | Selenide 7, Chrome (headless в CI, эмуляция телефона)       |
| gRPC                  | grpc-java, Protobuf, PostgreSQL                             |
| Kafka                 | kafka-clients, Protobuf, Awaitility, PostgreSQL             |
| База данных           | Spring JDBC (`JdbcTemplate`), MariaDB                       |
| Заглушки и контейнеры | WireMock, Testcontainers                                    |
| Конфигурация          | Owner (настройки по окружениям, переопределение через `-D`) |
| Отчеты                | Allure 3 (шаги, HTTP-вложения, скриншоты, quality gate)     |
| CI/CD                 | GitHub Actions, Docker Compose, GitHub Pages                |

Точные версии - в корневом [`pom.xml`](pom.xml).

## Архитектура

```mermaid
flowchart LR
    subgraph Тесты
        AT[API-тесты]
        UT[UI-тесты]
    end
    AT --> S[ToolshopService]
    UT --> P[Page Object'ы<br/>и компоненты]
    UT -. сессия и тестовые данные .-> S
    S --> C[API-клиенты]
    C --> R[Запросы<br/>REST Assured]
    S --> D[Репозиторий и DAO<br/>JdbcTemplate]
    P --> SE[Selenide]
    R --> API[(Toolshop API)]
    SE --> UI[(Toolshop UI)]
    D --> DB[(MariaDB)]
    GT[gRPC-тесты] --> GC[gRPC-клиент]
    GC --> CS[(Сервис каталога товаров)]
    KT[Kafka-тесты] --> KP[Kafka-продюсер]
    KP --> K[(Топик Kafka)]
    K --> AS[Сервис учета заказов]
    AS --> KDB[(PostgreSQL)]
    KT --> KD[DAO]
    KD --> KDB
    GT --> GD[DAO]
    GD --> PG[(PostgreSQL)]
```

| Модуль        | Что внутри                                                                            |
|---------------|---------------------------------------------------------------------------------------|
| `core`        | Конфигурация, работа с JSON, маскирование секретов, общие теги и фичи                 |
| `api-tests`   | API-клиенты, DTO, доступ к БД, API-, компонентные и DAO-тесты                         |
| `grpc-tests`  | gRPC-клиент из `.proto`, тесты каталога товаров OpenTelemetry Demo в Testcontainers   |
| `kafka-tests` | Kafka-продюсер и DAO, тесты сервиса учета заказов OpenTelemetry Demo в Testcontainers |
| `ui-tests`    | Page Object'ы, компоненты, помощники для сессии браузера, UI-тесты                    |

## Что покрыто

| Возможность                                           | API | UI | Другое           |
|-------------------------------------------------------|-----|----|------------------|
| Авторизация                                           | 4   | 5  |                  |
| Бренды (CRUD, роли, конфликты, валидация)             | 19  |    |                  |
| Каталог товаров, поиск, сортировка и фильтры          | 14  | 4  |                  |
| Корзина                                               |     | 1  |                  |
| Оформление заказа, суммы счета и скачивание PDF счета | 3   | 1  |                  |
| Поведение API-клиента (ошибки, таймауты)              |     |    | 5 WireMock       |
| Доступ к базе данных                                  |     |    | 3 Testcontainers |
| Каталог товаров по gRPC (OpenTelemetry Demo)          |     |    | 11 gRPC          |
| Учет заказов через Kafka (OpenTelemetry Demo)         |     |    | 5 Kafka          |

Плюс 8 unit-тестов модуля `core`. Набор smoke (`@Tag("smoke")`) проверяет, что окружение живо.

## Найденные дефекты Toolshop

| Дефект                                                      | Issue                                                                                                                                                                                                                                | Тест                                                                   |
|-------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------|
| Любой вошедший покупатель скачивает PDF чужого счета (BOLA) | [#866](https://github.com/testsmith-io/practice-software-testing/issues/866), исправлен автором в тот же день ([ac40b81](https://github.com/testsmith-io/practice-software-testing/commit/ac40b810840bdaf6175d73a968870529a2adab34)) | `InvoiceDocumentTests`, выключен, пока исправления нет в образе стенда |

## Запуск локально

**Нужно:** JDK 21, Docker Desktop, Google Chrome.

1. Поднять стенд Toolshop (он не входит в этот репозиторий):

   ```shell
   git clone https://github.com/testsmith-io/practice-software-testing.git
   cd practice-software-testing
   docker compose -f docker-compose.prod.yml up -d
   docker compose -f docker-compose.prod.yml exec laravel-api php artisan migrate:fresh --seed
   ```

   API будет доступен на `http://localhost:8091`, интерфейс - на `http://localhost:4200`.

2. Запустить тесты (в Windows - `mvnw.cmd`):

   ```shell
   ./mvnw verify -Denv=local -Dselenide.headless=true          # полная регрессия
   ./mvnw verify -Denv=local -Dselenide.headless=true -Psmoke  # только smoke
   ./mvnw verify -Denv=local -pl api-tests -am                 # только API-модуль
   ```

3. Открыть отчет Allure модуля:

   ```shell
   ./mvnw -pl api-tests allure:serve
   ./mvnw -pl ui-tests allure:serve
   ```

Окружение выбирается параметром `-Denv` (`local`, `public`, `bugs`); любую настройку можно переопределить
в командной строке, например `-Dapi.base.url=...`. Учетные данные в файлах настроек - публичные демо-аккаунты Toolshop.

## CI

На каждый push и pull request, а также каждый понедельник [GitHub Actions](.github/workflows/tests.yml):

1. скачивает фреймворк и стенд Toolshop на закрепленном коммите, с образами, закрепленными по digest;
2. поднимает стенд в Docker, наполняет базу и ждет, пока ответят API и интерфейс;
3. запускает smoke-тесты и, если они прошли, все модули с Chrome в headless-режиме, передавая учетные данные
   из секретов репозитория;
4. объединяет результаты Allure всех модулей и проверяет quality gate;
5. публикует отчет на GitHub Pages из `main` - и при упавших тестах тоже, потому что тогда он нужнее всего.

## Примечания

- Названия тестов (`@DisplayName`) и шаги Allure - на русском, на языке тех, кто читает отчет;
  код, коммиты и документация - на английском.
- Правила проекта для AI-ассистентов - в [`AGENTS.md`](AGENTS.md).
- Toolshop разрабатывает [Testsmith](https://github.com/testsmith-io/practice-software-testing); здесь он используется
  только как тестируемая система, и его код в этот репозиторий не входит.
