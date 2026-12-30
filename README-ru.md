# Курс автоматизации тестирования ПО (2021)

![CI](https://github.com/apkuznetsov/test-automation-2021/actions/workflows/ci.yml/badge.svg?branch=refactoring)
![License](https://img.shields.io/badge/license-Apache--2.0-yellowgreen)
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.12-green?logo=springboot&logoColor=white)
![Angular](https://img.shields.io/badge/Angular-17.3-dd0031?logo=angular&logoColor=white)
![Vue](https://img.shields.io/badge/Vue-2.6-4fc08d?logo=vuedotjs&logoColor=black)
![Cypress](https://img.shields.io/badge/Cypress-16-333333?logo=cypress&logoColor=white)
![Testcontainers](https://img.shields.io/badge/Testcontainers-1.21-blue)

[English](README.md) | [Русский](README-ru.md)

Практический курс по автоматизированному тестированию веб-приложений вокруг двух
небольших Spring Boot-приложений и Angular-workspace. Каждая глава добавляет новый
слой тестирования (модульное → базы данных → интеграционное → BDD → фронтенд → E2E)
поверх кода, который продолжает работать целиком. Это витрина, а не библиотека:
ценность — в том, *как собран и проверен каждый слой*, с точными числами тестов,
воспроизводимыми прогоном.

## Что и чем тестируется

| Глава | Каталог | Предмет | Проверено (числа воспроизводятся в прогонах, эквивалентных CI) |
|---|---|---|---|
| 0 — Викторина | `00-web-quiz-engine/` | Полностекное приложение викторин (Spring Boot REST + Vue 2 SPA) | 14 MockMvc-тестов, 8 Jest-тестов, 3 Cypress E2E, 3 Cucumber-сценария (на compose-стенде) |
| 1 — Бэкенд, модульные | `01-backend-unit-testing/` | Калькулятор двоичной арифметики; параметризованные и динамические JUnit 5 тесты по CSV | 6042 теста JUnit 5 |
| 2 — Интеграционные | `02-integration-testing/` | REST API паспортов против Testcontainers PostgreSQL | 16 интеграционных тестов |
| 3 — Базы данных | `03-database-testing/` | Миграции Flyway (триггер, представление, процедура) + проверки DBUnit | 16 интеграционных + 5 DBUnit-тестов |
| 4 — BDD | `04-bdd-testing/` | Сценарии Gherkin через Cucumber на развёрнутом стенде | 16 + 5 тестов, 3 BDD-сценария (`BddIt`, нужен стенд) |
| 5 — Фронтенд, модульные | `frontend/projects/app05` | Калькулятор на Angular 17; Jasmine/Karma | 11 спеков библиотеки + 5 спеков приложения |
| 6 — E2E | `frontend/projects/app06` | Cypress 16 сквозные тесты того же приложения | 5 Karma-спеков + 15 E2E-тестов |

Исходники паспорт-приложения глав 2–4 вынесены в общий модуль
[`core/passport/`](core/passport/) (артефакт `passport-core`) — в главах остаются
только собственные тестовые слои.

## Архитектура

```mermaid
graph LR
  subgraph quiz ["00-web-quiz-engine (глава 0)"]
    SPA["Vue 2 SPA (бандл собирается в jar)"] --> API["Spring Boot REST /api"]
    TPL["Thymeleaf-страницы /game /history"] --> API
    API --> QDB[("PostgreSQL<br/>Flyway V1–V4")]
  end
  subgraph passport ["core/passport + главы 2–4"]
    PREST["PassportRestController /api/passport"] --> PDB[("PostgreSQL<br/>Flyway V1–V7<br/>триггер + представление + процедура")]
    ADMI["AdminController /admin (тестовые фикстуры)"] --> PDB
  end
  subgraph ng ["workspace frontend/ (главы 5–6)"]
    LIB["calculator-shared<br/>(компонент ввода, директива цвета, pipe округления)"]
    A5["app05 — модульные тесты"] --- LIB
    A6["app06 — Cypress E2E"] --- LIB
  end
  TC["Testcontainers PostgreSQL"] -. выполняется внутри .-> PREST
```

### Сценарий прохождения викторины

```mermaid
sequenceDiagram
  participant U as Пользователь (HTTP Basic)
  participant A as /api
  U->>A: POST /api/register {email, password}
  U->>A: POST /api/quiz {title, question, answer…}
  U->>A: GET /api/quizzes?page=N
  U->>A: GET /api/quiz/{id}/mark/right | /mark/wrong
  A-->>U: ответ зафиксирован (quiz_completed)
  U->>A: GET /api/quizzes/completed
```

### Модель данных (по коду)

```mermaid
erDiagram
  quiz_user ||--o{ quiz : создаёт
  quiz ||--o{ quiz_completed : отвечают
  quiz_user ||--o{ quiz_completed : отвечает
  citizen ||--o{ passport : имеет
  citizen ||--o{ foreign_passport : имеет
  issuing_division ||--o{ passport : выдаёт
  valid_passport_view }o..o| citizen : "V7: паспорт действителен по возрастным правилам"
```

## Быстрый старт

Требуется: **JDK 17**, **Maven 3.9+**, **Docker**, Node **18** (викторина) и **20** (frontend).

```bash
# 1. Приложение викторины + PostgreSQL в Docker (jar собирается сам)
bash 00-web-quiz-engine/docker/1-up.sh

# 2. Регистрация пользователя и работа с API
curl -X POST -H 'Content-Type: application/json' \
     -d '{"email":"demo@example.com","password":"demo-pass-1"}' \
     http://localhost:8080/api/register
curl -u demo@example.com:demo-pass-1 http://localhost:8080/api/quizzes

# 3. Остановить и убрать тома
bash 00-web-quiz-engine/docker/2-down.sh
```

Тот же стенд отдаёт и веб-интерфейс: `1-up.sh` сначала выполняет `npm ci` +
`webpack --mode production`, и собранный бандл `/js/dist/bundle.js` попадает в jar.
При `SPRING_PROFILES_ACTIVE=dev` страницы снова обращаются к webpack dev server
на :8000 — так удобнее разрабатывать фронтенд.

### Все проверки одной таблицей команд

```bash
mvn -B install -f core/passport/pom.xml              # общее паспорт-приложение
mvn -B clean verify -f 01-backend-unit-testing/pom.xml
mvn -B clean verify -f 02-integration-testing/pom.xml   # нужен Docker
mvn -B clean verify -f 03-database-testing/pom.xml      # нужен Docker
mvn -B clean verify -f 04-bdd-testing/pom.xml           # нужен Docker
mvn -B clean verify -f 00-web-quiz-engine/pom.xml       # IT (BddIt) через -DskipITs=false + стенд

cd 00-web-quiz-engine && npm ci && npx jest             # Node 18
cd frontend && npm ci \
  && npx ng test calculator-shared --watch=false \
  && npx ng test app05 --watch=false \
  && npx ng test app06 --watch=false                    # Node 20, Chrome
cd frontend && npx ng serve app06 &  npx cypress run --e2e
```

## Карта API — маршрут → требуемый доступ

### API викторины (`00-web-quiz-engine`, HTTP Basic через Spring Security)

| Маршрут | Метод | Доступ |
|---|---|---|
| `/api/register` | POST | открыт |
| `/api/quizzes`, `/api/quizzes/page/{page}`, `/api/quizzes/completed` | GET | аутентификация |
| `/api/quiz/{id}` | GET | аутентификация |
| `/api/quiz` | POST | аутентификация |
| `/api/quiz/{id}` | PUT, DELETE | аутентификация |
| `/api/quiz/{id}/mark/right`, `/api/quiz/{id}/mark/wrong` | GET | аутентификация |
| `/admin/create/quizzes`, `/admin/truncate/database` | GET | аутентификация |
| `/game`, `/history`, главная | GET | аутентификация |
| `/js/**`, `/error` | любой | открыт |

### API паспортов (`core/passport`, слой безопасности отсутствует — рамка курса)

| Маршрут | Метод | Доступ |
|---|---|---|
| `/api/passport/all` | GET | анонимно |
| `/api/passport/{serialNumber}` | GET | анонимно |
| `/api/passport/{surname}/{name}/{birthDate}` | GET | анонимно |
| `/api/passport/surname/{surname}`, `name/{name}`, `birth-date/{birthDate}` (+ попарные комбинации) | GET | анонимно |
| `/api/passport/citizen/{id}` | GET | анонимно |
| `/admin/truncate/*`, `/admin/create/passport/*` | GET | анонимно (фикстуры BDD) |

## Технологический стек (как закреплено в коде)

Spring Boot 3.2.12 (Java 17) · Spring Security · Spring Data JPA/Hibernate ·
Flyway + `flyway-spring-test` 9.5 · Testcontainers 1.21.4 (PostgreSQL 10.18) ·
JUnit 5.10 · Mockito · DBUnit 2.7 · Cucumber 7.34 · Jest 27 · Vue 2 ·
Angular 17 + Karma/Jasmine · Cypress 16 · GitHub Actions (`.github/workflows/ci.yml`).

## Структура репозитория

```
00-web-quiz-engine/   приложение викторин: Java-бэкенд + Vue 2 + все слои тестов
01-backend-unit-testing/   калькулятор двоичной арифметики + JUnit 5 (параметризация/динамика, CSV)
core/passport/        общее паспорт-приложение (главы 2–4)
02-integration-testing/    Testcontainers IT
03-database-testing/       DBUnit + миграции V6/V7 (триггер, представление, процедура)
04-bdd-testing/            Gherkin + Cucumber
frontend/             Angular 17 workspace: библиотека calculator-shared, app05, app06
about/                архив курса: дизайн-документы, модели (StarUML/Balsamiq), скриншоты 2021
```

## Оговорки (известные ограничения)

- **UI главы 0**: исходники в `src/main/resources/static/js` — обычные ES-модули; рабочий бандл
  собирает `npm run build` (его вызывают CI и `1-up.sh`) в git-игнорируемый `static/js/dist/`.
- **`BddIt`** (главы 0 и 4) обращается к `localhost:8080`, поэтому по умолчанию
  пропускается и включается в CI после `docker/1-up.sh`
  (`-DskipITs=false -Dit.test=BddIt`).
- **Ожидаемые данные DBUnit** в главах 3–4 не зависят от даты прогона: сид-даты
  подобр так, чтобы каждый паспорт навсегда оставался внутри (или вне) возрастных
  корзин представления, а меняющаяся колонка `years_old` исключена из сравнения
  проекцией.
- **Бинарь Cypress** на macOS 26/27 не запускается (`--no-sandbox`); локально
  прогоняйте E2E через Docker-образ `cypress/included` или на любом Linux CI.
- Эта страница — зеркало [README.md](README.md): тот же набор секций и общая таблица прав;
  исходный курсовой текст 2021 года (со ссылками на приложения А/В) остаётся в git-истории.

## Архив курса (скриншоты 2021)

Интерфейс таким, каким его сдали в 2021 (для преемственности; не скриншоты текущей сборки):

| Главная | История | Викторина |
|---|---|---|
| ![main](about/0-ui-main-page.png) | ![history](about/0-ui-history-page.png) | ![game](about/0-ui-game-page.png) |

Протоколы прогонов тестов по главам: [`about/`](about/)
(`1-testing-result.png` … `6-testing-result.png`).
Исходники диаграмм: `*.mdj` открываются в [StarUML](https://staruml.io/),
`*.bmpr` — в [Balsamiq Mockups](https://balsamiq.com/); отрисованные PNG-копии
обеих лежат рядом в том же каталоге.

## Лицензия

Apache-2.0 — см. [LICENSE](LICENSE).
