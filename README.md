<div align="center">

# 💸 Expense Tracker

**Record your expenses, group them by category, and see where your money goes.**

A full-stack Spring Boot application: a secured REST API with JWT and Swagger, server-rendered pages with Thymeleaf, PostgreSQL with Flyway migrations, and tests at every level.

[![CI](https://github.com/hikmatgasimov-dev/expense-tracker/actions/workflows/ci.yaml/badge.svg)](https://github.com/hikmatgasimov-dev/expense-tracker/actions/workflows/ci.yaml)
![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.10-6DB33F)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED)

[Features](#-features) · [Screenshots](#-screenshots) · [Tech stack](#-tech-stack) · [Architecture](#-architecture) · [Run with Docker](#-run-with-docker) · [Run locally](#-run-locally) · [API](#-rest-api) · [Tests](#-tests)

</div>

---

## ✨ Features

| | Feature | What it does |
|---|---|---|
| 🔐 | **Accounts** | Register and log in. The API uses a JWT, the web pages use a session. |
| 🗂️ | **Categories** | Each user creates their own categories. A name is unique per user, and "Food" and "food" count as the same. |
| 💰 | **Expenses** | Add, edit and delete expenses with an amount, a date, a note and a category. Filter by date range and category, with paging. |
| 📊 | **Monthly summary** | Totals per category for any month. |
| 🕶️ | **Private by design** | Every user sees only their own data. Another user's id always answers 404 and never reveals that it exists. |
| 🛡️ | **Admin area** | An admin lists all users and enables or disables them. A disabled user cannot log in, neither through the API nor through the pages. |
| 📖 | **Swagger UI** | Explore and try the whole API in the browser with an **Authorize** button. |
| 🚨 | **Clear errors** | One JSON error shape for the API. Friendly 403, 404 and 500 pages for the browser. |
| 🧪 | **Tested** | Unit, controller, security, repository and integration tests, run on every push. |

### Business rules

- The amount must be greater than 0 and the date is required.
- An expense can use only a category that belongs to the same user.
- A category that still has expenses cannot be deleted (409).
- Passwords are stored as BCrypt hashes and are never returned by the API.
- An admin account is created at startup from environment variables.

## 🖼️ Screenshots

| Expenses | Summary |
|---|---|
| ![Expenses](docs/screenshots/expenses.png) | ![Summary](docs/screenshots/summary.png) |

| Categories | Admin |
|---|---|
| ![Categories](docs/screenshots/categories.png) | ![Admin](docs/screenshots/admin.png) |

| Swagger UI |
|---|
| ![Swagger](docs/screenshots/swagger.png) |

## 🧰 Tech stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.0.10 (Web MVC, Data JPA, Validation) |
| Security | Spring Security 7, BCrypt, JWT (HS256, OAuth2 resource server) |
| Database | PostgreSQL 16 |
| Schema | Flyway migrations, Hibernate in `validate` mode |
| Pages | Thymeleaf and Bootstrap |
| API docs | springdoc OpenAPI and Swagger UI |
| Build | Maven (wrapper included) |
| Tests | JUnit 5, Mockito, AssertJ, MockMvc, Testcontainers |
| Delivery | Docker, Docker Compose, GitHub Actions |

## 🏗️ Architecture

```mermaid
flowchart LR
    A["REST client or Swagger"] -->|"Bearer JWT"| B["API security chain<br/>stateless, CSRF off"]
    U["Browser"] -->|"session and CSRF"| C["Page security chain"]
    B --> D["controller.api"]
    C --> E["controller.web"]
    D --> F["Services<br/>business rules"]
    E --> F
    F --> G["Mappers and DTOs"]
    F --> H["Repositories"]
    H --> I[("PostgreSQL<br/>Flyway migrations")]
```

- **Two security chains.** `/api/**` is stateless and uses a JWT. Everything else uses a session with CSRF protection. `/api/admin/**` and `/admin/**` need the `ADMIN` role.
- **One service layer.** The REST controllers and the page controllers call the same services, so every business rule exists only once.
- **Layers.** Controllers only handle HTTP. Services hold the rules. Repositories talk to the database. Mappers turn entities into DTO records, so entities never leave the service layer and the password hash can never leak.
- **Ownership in the query.** Repository queries always include the owner's email. Another user's id finds nothing, so the API answers 404.
- **One error shape** for the API:

```json
{ "status": 400, "message": "Validation failed", "errors": ["email: must be a well-formed email address"] }
```

### Data model

```mermaid
erDiagram
    USERS ||--o{ CATEGORY : owns
    USERS ||--o{ EXPENSE : owns
    CATEGORY ||--o{ EXPENSE : groups

    USERS {
        bigint id PK
        string email UK
        string password_hash
        string role
        boolean enabled
    }
    CATEGORY {
        bigint id PK
        string name
        bigint user_id FK
    }
    EXPENSE {
        bigint id PK
        decimal amount
        date spent_on
        string note
        bigint category_id FK
        bigint user_id FK
    }
```

## 🐳 Run with Docker

The quickest way. You need only Docker Desktop.

```bash
git clone https://github.com/hikmatgasimov-dev/expense-tracker.git
cd expense-tracker
cp .env.example .env
```

Open `.env` and set your own values (never commit this file):

| Variable | Meaning |
|---|---|
| `DB_PASSWORD` | password of the database |
| `JWT_SECRET` | random text of at least 32 characters |
| `ADMIN_EMAIL` | email of the admin account created at startup |
| `ADMIN_PASSWORD` | password of the admin account (at least 8 characters) |

```bash
docker compose up --build
```

Then open:

- the application: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui.html>

Log in with `ADMIN_EMAIL` and `ADMIN_PASSWORD` to see the admin area, or register a normal account.

To stop: `docker compose down`. To also delete the data: `docker compose down -v`.

## 🚀 Run locally

**Requirements:** Java 21 and Docker Desktop (for the database).

**1. Start only the database**

```powershell
copy .env.example .env        # then set DB_PASSWORD inside .env
docker compose up -d db
```

PostgreSQL runs on **port 5433** (database `expense`, user `expense`).

**2. Set the environment variables.** Spring Boot reads them from the environment, not from the `.env` file.

| Variable | Value |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5433/expense` |
| `DB_USER` | `expense` |
| `DB_PASSWORD` | the password from `.env` |
| `JWT_SECRET` | random text of at least 32 characters |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | optional: the admin account created at startup |

Generate a secret in PowerShell:

```powershell
-join ((48..57 + 65..90 + 97..122) | Get-Random -Count 48 | ForEach-Object {[char]$_})
```

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5433/expense"
$env:DB_USER = "expense"
$env:DB_PASSWORD = "<your password>"
$env:JWT_SECRET = "<your 48 random characters>"
$env:ADMIN_EMAIL = "admin@example.com"
$env:ADMIN_PASSWORD = "<at least 8 characters>"
```

In IntelliJ, put the same variables under *Run → Edit Configurations → Environment variables*, and leave "Store as project file" unchecked.

**3. Start the application**

```powershell
.\mvnw.cmd spring-boot:run
```

On Linux or macOS: `./mvnw spring-boot:run`

<details>
<summary><b>Troubleshooting</b></summary>

<br>

- **`app.jwt.secret must be at least 32 characters long`**: `JWT_SECRET` is missing or too short.
- **`invalid value for parameter "TimeZone"`**: PostgreSQL 16 does not know some old time zone names, for example `Europe/Kiev`. Start with UTC: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.jvmArguments=-Duser.timezone=UTC"`. In IntelliJ, add `-Duser.timezone=UTC` to the VM options.
- **`Found non-empty schema(s) ... but no schema history table`**: the local database has tables that Flyway did not create. Reset it with `docker compose down -v` and start again (this deletes the local data).
- **`Could not find a valid Docker environment` during tests**: start Docker Desktop and wait until the engine is running.

</details>

## 🔌 REST API

Swagger UI: <http://localhost:8080/swagger-ui.html>

1. Call `POST /api/auth/login` and copy the `accessToken` from the response.
2. Click **Authorize**, paste the token, and confirm.
3. Every `/api/**` call now runs as that user.

| Method | Path | Description | Access |
|---|---|---|---|
| POST | `/api/auth/register` | Create an account | public |
| POST | `/api/auth/login` | Get a JWT | public |
| GET, POST | `/api/categories` | List and create categories | user |
| GET, PUT, DELETE | `/api/categories/{id}` | Read, rename and delete a category | user |
| GET, POST | `/api/expenses` | List (filters and paging) and create | user |
| GET, PUT, DELETE | `/api/expenses/{id}` | Read, change and delete an expense | user |
| GET | `/api/summary?month=YYYY-MM` | Monthly totals by category | user |
| GET | `/api/admin/users` | List all users | admin |
| PUT | `/api/admin/users/{id}/enable` and `/disable` | Enable or disable a user | admin |

| Status | Meaning |
|---|---|
| 400 | invalid input or unreadable JSON |
| 401 | missing or invalid token, or wrong credentials |
| 403 | not allowed (for example a user calling an admin path) |
| 404 | not found, or belongs to another user |
| 409 | conflict (duplicate email or category name, category still in use) |

Example with PowerShell:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/register -ContentType "application/json" -Body '{"email":"anna@example.com","password":"secret123"}'

$r = Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/login -ContentType "application/json" -Body '{"email":"anna@example.com","password":"secret123"}'
$r.accessToken
```

## 🖥️ Web pages

| Page | Path |
|---|---|
| Login and register | `/login`, `/register` |
| Expenses (list, filters, paging) | `/expenses` |
| Add and edit an expense | `/expenses/new`, `/expenses/{id}/edit` |
| Categories | `/categories` |
| Monthly summary | `/summary` |
| Admin: users | `/admin/users` (admin only) |

Forms are protected with CSRF tokens, and every action shows a success or an error message.

## 🧪 Tests

```powershell
.\mvnw.cmd verify
```

Docker Desktop must be running, because some tests start a real PostgreSQL 16 in a container with Testcontainers.

| Level | What is real | Example |
|---|---|---|
| Unit | one class, everything else mocked | `AuthServiceTest`, `CategoryServiceTest` |
| Controller slice | controller, validation, error handler | `AuthApiControllerTest` |
| Security slice | the real security rules and real tokens | `SecurityConfigTest` |
| Repository slice | entities, queries, Flyway, real PostgreSQL | `CategoryRepositoryTest` |
| Integration | the whole application and a real database | `AuthIntegrationTest` |

The refusal cases are tested as well, not only the happy path: a wrong password, a missing token, a disabled user, another user's id, and a missing CSRF token.

## 🗄️ Database migrations

The database structure lives in Git as versioned SQL files in `src/main/resources/db/migration`. Flyway runs them in order at startup, and Hibernate only **validates** that the tables match the entities.

| File | Creates |
|---|---|
| `V1__create_users_table.sql` | `users` |
| `V2__create_category_table.sql` | `category`, with a unique name per user |
| `V3__create_expense_table.sql` | `expense` |

Rule: never edit a migration that has already run. Every change is a new `V<n>__` file.

## 📁 Project structure

```
src/main/java/com/example/expensetracker/
├── config/        security chains, JWT, Swagger, admin seeder, error handler
├── controller/
│   ├── api/       REST controllers
│   └── web/       Thymeleaf page controllers
├── service/       business rules
├── mapper/        entity to DTO mapping
├── repository/    Spring Data JPA interfaces
├── entity/        User, Role, Category, Expense
├── dto/           request and response records
└── exception/     ConflictException, NotFoundException
src/main/resources/
├── db/migration/  Flyway SQL files
└── templates/     Thymeleaf pages
src/test/java/...  unit, slice and integration tests
```

## ⚙️ Continuous integration

The GitHub Actions workflow (`.github/workflows/ci.yaml`) runs `./mvnw verify` on every push and pull request to `main`. A failing test turns the badge at the top red.

## 🔭 Possible improvements

- Refresh tokens and a login rate limit.
- Export of expenses to CSV.
- Budgets per category with alerts.
- Events with Apache Kafka for notifications.

## 👤 Author

**Hikmat Gasimov** · [GitHub](https://github.com/hikmatgasimov-dev)