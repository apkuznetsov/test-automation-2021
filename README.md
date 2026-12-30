# Software Test Automation Course (2021)

![CI](https://github.com/apkuznetsov/test-automation-2021/actions/workflows/ci.yml/badge.svg?branch=refactoring)
![License](https://img.shields.io/badge/license-Apache--2.0-yellowgreen)
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.12-green?logo=springboot&logoColor=white)
![Angular](https://img.shields.io/badge/Angular-17.3-dd0031?logo=angular&logoColor=white)
![Vue](https://img.shields.io/badge/Vue-2.6-4fc08d?logo=vuedotjs&logoColor=black)
![Cypress](https://img.shields.io/badge/Cypress-16-333333?logo=cypress&logoColor=white)
![Testcontainers](https://img.shields.io/badge/Testcontainers-1.21-blue)

[English](README.md) | [Русский](README-ru.md)

A hands-on course on automated testing of web applications, built around two small
Spring Boot apps and an Angular workspace. Every chapter adds a new testing layer
(unit → database → integration → BDD → frontend → E2E) on top of code that keeps
working end to end. It is a showcase, not a library: the point is *how each layer
is wired and verified*, with exact test counts you can reproduce.

## What is tested, and with what

| Chapter | Directory | Subject | Verified by (counts reproduced in CI-parity runs) |
|---|---|---|---|
| 0 — Quiz app | `00-web-quiz-engine/` | Full-stack quiz engine (Spring Boot REST + Vue 2 SPA) | 14 MockMvc tests, 8 Jest tests, 3 Cypress E2E, 3 Cucumber scenarios (against the running Docker Compose stack) |
| 1 — Backend unit | `01-backend-unit-testing/` | Calculator over binary (base-2) numbers; parameterized and dynamic JUnit 5 tests driven by CSV data | 6042 JUnit 5 tests |
| 2 — Integration | `02-integration-testing/` | Passport REST API against Testcontainers PostgreSQL | 16 integration tests |
| 3 — Database | `03-database-testing/` | Flyway migrations (triggers, views, procedures) + DBUnit assertions | 16 integration + 5 DBUnit tests |
| 4 — BDD | `04-bdd-testing/` | Gherkin scenarios via Cucumber against the deployed stack | 16 + 5 tests, 3 BDD scenarios (`BddIt`, requires the running stack) |
| 5 — Frontend unit | `frontend/projects/app05` | Angular 17 calculator; Jasmine/Karma | 11 lib specs + 5 app specs |
| 6 — E2E | `frontend/projects/app06` | Cypress 16 end-to-end on the same app | 5 Karma specs + 15 E2E tests |

The passport application shared by chapters 2–4 lives in one module,
[`core/passport/`](core/passport/) (artifact `passport-core`); each chapter keeps
only its own test layer.

## Architecture

```mermaid
graph LR
  subgraph quiz ["00-web-quiz-engine (chapter 0)"]
    SPA["Vue 2 SPA (bundled into the jar at build)"] --> API["Spring Boot REST /api"]
    TPL["Thymeleaf pages /game /history"] --> API
    API --> QDB[("PostgreSQL<br/>Flyway V1–V4")]
  end
  subgraph passport ["core/passport + chapters 2–4"]
    PREST["PassportRestController /api/passport"] --> PDB[("PostgreSQL<br/>Flyway V1–V7<br/>trigger + view + procedure")]
    ADMI["AdminController /admin (test fixtures)"] --> PDB
  end
  subgraph ng ["frontend/ workspace (chapters 5–6)"]
    LIB["calculator-shared lib<br/>(inputs component, color directive, rounding pipe)"]
    A5["app05 — unit tests"] --- LIB
    A6["app06 — Cypress E2E"] --- LIB
  end
  TC["Testcontainers PostgreSQL"] -. runs inside .-> PREST
```

### Quiz play flow

```mermaid
sequenceDiagram
  participant U as User (HTTP Basic)
  participant A as /api
  U->>A: POST /api/register {email, password}
  U->>A: POST /api/quiz {title, question, answer…}
  U->>A: GET /api/quizzes?page=N
  U->>A: GET /api/quiz/{id}/mark/right | /mark/wrong
  A-->>U: completion recorded (quiz_completed)
  U->>A: GET /api/quizzes/completed
```

### Data model (by code)

```mermaid
erDiagram
  quiz_user ||--o{ quiz : creates
  quiz ||--o{ quiz_completed : answered
  quiz_user ||--o{ quiz_completed : answers
  citizen ||--o{ passport : holds
  citizen ||--o{ foreign_passport : holds
  issuing_division ||--o{ passport : issues
  valid_passport_view }o..o| citizen : "V7 view: passport valid by age rules"
```

## Quickstart

Prerequisites: **JDK 17**, **Maven 3.9+**, **Docker**, Node **18** (quiz) and **20** (frontend).

```bash
# 1. Quiz app + PostgreSQL in Docker (builds the jar first)
bash 00-web-quiz-engine/docker/1-up.sh

# 2. Register a user and use the API
curl -X POST -H 'Content-Type: application/json' \
     -d '{"email":"demo@example.com","password":"demo-pass-1"}' \
     http://localhost:8080/api/register
curl -u demo@example.com:demo-pass-1 http://localhost:8080/api/quizzes

# 3. Stop and clean
bash 00-web-quiz-engine/docker/2-down.sh
```

The same stack also serves the web UI: `1-up.sh` runs `npm ci` + `webpack --mode
production` first, so the packaged jar ships the bundle at `/js/dist/bundle.js`.
Setting `SPRING_PROFILES_ACTIVE=dev` switches pages back to the webpack dev server
on :8000 for frontend work.

### All checks at a glance

```bash
mvn -B install -f core/passport/pom.xml              # shared passport app
mvn -B clean verify -f 01-backend-unit-testing/pom.xml
mvn -B clean verify -f 02-integration-testing/pom.xml   # needs Docker
mvn -B clean verify -f 03-database-testing/pom.xml      # needs Docker
mvn -B clean verify -f 04-bdd-testing/pom.xml           # needs Docker
mvn -B clean verify -f 00-web-quiz-engine/pom.xml       # BddIt needs -DskipITs=false + the running stack

cd 00-web-quiz-engine && npm ci && npx jest             # Node 18
cd frontend && npm ci \
  && npx ng test calculator-shared --watch=false \
  && npx ng test app05 --watch=false \
  && npx ng test app06 --watch=false                    # Node 20, Chrome
cd frontend && npx ng serve app06 & npx cypress run --e2e
```

## API map — routes → required access

### Quiz API (`00-web-quiz-engine`, HTTP Basic via Spring Security)

| Route | Method | Access |
|---|---|---|
| `/api/register` | POST | public |
| `/api/quizzes`, `/api/quizzes/page/{page}`, `/api/quizzes/completed` | GET | authenticated |
| `/api/quiz/{id}` | GET | authenticated |
| `/api/quiz` | POST | authenticated |
| `/api/quiz/{id}` | PUT, DELETE | authenticated |
| `/api/quiz/{id}/mark/right`, `/api/quiz/{id}/mark/wrong` | GET | authenticated |
| `/admin/create/quizzes`, `/admin/truncate/database` | GET | authenticated |
| `/game`, `/history`, index page | GET | authenticated |
| `/js/**`, `/error` | any | public |

### Passport API (`core/passport`; course scope: no security layer)

| Route | Method | Access |
|---|---|---|
| `/api/passport/all` | GET | anonymous |
| `/api/passport/{serialNumber}` | GET | anonymous |
| `/api/passport/{surname}/{name}/{birthDate}` | GET | anonymous |
| `/api/passport/surname/{surname}`, `name/{name}`, `birth-date/{birthDate}` and pairwise combinations | GET | anonymous |
| `/api/passport/citizen/{id}` | GET | anonymous |
| `/admin/truncate/*`, `/admin/create/passport/*` | GET | anonymous (BDD fixtures) |

## Tech stack (as pinned in the code)

Spring Boot 3.2.12 (Java 17) · Spring Security · Spring Data JPA/Hibernate ·
Flyway + `flyway-spring-test` 9.5 · Testcontainers 1.21.4 (PostgreSQL 10.18) ·
JUnit 5.10 · Mockito · DBUnit 2.7 · Cucumber 7.34 · Jest 27 · Vue 2 ·
Angular 17 + Karma/Jasmine · Cypress 16 · GitHub Actions (`.github/workflows/ci.yml`).

## Repo layout

```
00-web-quiz-engine/   quiz app: Java backend + Vue 2 frontend + all test layers
01-backend-unit-testing/   base-2 calculator + JUnit 5 param/dynamic tests (+ notebook generating the CSVs)
core/passport/        shared passport web application (chapters 2–4)
02-integration-testing/    Testcontainers IT
03-database-testing/       DBUnit + migrations V6/V7 (trigger, view, procedure)
04-bdd-testing/            Gherkin + Cucumber
frontend/             Angular 17 workspace: calculator-shared lib, app05, app06
about/                course archive: design docs, models (StarUML/Balsamiq), 2021 screenshots
```

## Caveats (known limitations)

- **UI of chapter 0**: the sources in `src/main/resources/static/js` are plain ES modules; the runnable
  bundle is built by `npm run build` (run by CI and `1-up.sh`) into the git-ignored `static/js/dist/`.
- **`BddIt`** (chapters 0 and 4) talks HTTP to `localhost:8080`, so it is skipped by default and
  enabled in CI after `docker/1-up.sh` (`-DskipITs=false -Dit.test=BddIt`).
- **DBUnit expected data** in chapters 3–4 is age-stable by construction: seed birthdays and issue
  dates keep every passport permanently inside (or outside) the view's age buckets, and the volatile
  `years_old` column is excluded from the view comparison by projection.
- **The Cypress binary** currently fails to launch on macOS 26/27 (`--no-sandbox` rejection);
  run E2E through the `cypress/included` Docker image locally, or on any Linux CI.
- This page has a Russian mirror, [README-ru.md](README-ru.md), with the same sections and tables;
  the original 2021 course write-up (with its lab-appendix references) remains in git history.

## Course archive (2021 screenshots)

The UI as delivered in the 2021 course run (kept for provenance; not screenshots of the current build):

| Main page | History | Quiz |
|---|---|---|
| ![main](about/0-ui-main-page.png) | ![history](about/0-ui-history-page.png) | ![game](about/0-ui-game-page.png) |

Test-run protocols per chapter: [`about/`](about/) (`1-testing-result.png` … `6-testing-result.png`).
Editable diagram sources: `*.mdj` open in [StarUML](https://staruml.io/),
`*.bmpr` in [Balsamiq Mockups](https://balsamiq.com/); rendered PNG copies of
both are committed alongside.

## License

Apache-2.0 — see [LICENSE](LICENSE).
