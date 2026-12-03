# Card Spend API

A Spring Boot application that stores merchants picked from Google Places and the card transactions made at them.  
It records transactions safely under retries, reverses them, and converts amounts to another currency using the  
exchange rate of the transaction date. Every endpoint except sign-in, health and the API docs needs a JWT.

## Tech Stack

- Java 25
- Spring Boot 4.2
- Spring Web MVC, Spring Data JPA, Bean Validation
- Spring Security OAuth2 Resource Server (JWT, HS256)
- Microsoft SQL Server 2022
- Flyway
- MapStruct and Lombok
- Caffeine cache
- springdoc-openapi (Swagger UI)
- JUnit 5, Mockito, MockMvc, JaCoCo
- Docker and Docker Compose

## Features

- Save, list and view merchants. The category (`FOOD`, `FUEL`, `ATM`, `RETAIL`, `OTHER`) is derived from the
Google place type.
- Record card transactions with an `Idempotency-Key` header, so a retried request never charges twice.
- List transactions 10 per page, newest first, filtered by merchant and card last 4.
- Reverse a transaction, protected against two requests changing it at the same time.
- Convert a transaction to another currency through the Frankfurter exchange rate API, cached for an hour.
- Sign in with a JWT access token and a rotating refresh token in an HttpOnly cookie.
- `X-Correlation-Id` on every request and response, and in every log line.
- Request and response logging to `logs/card-spend-api.log`, with card numbers masked and auth bodies redacted.
- One error shape (`ApiError`) for every failure, with a stable `code` the client can rely on.

## Business Rules

- Only the last 4 card digits are stored. A full card number is never accepted.
- A new transaction starts as `AUTHORISED`.
- The only status change allowed is `AUTHORISED` to `REVERSED`. `REVERSED` is final.
- The same `Idempotency-Key` with the same merchant, card last 4, amount and currency returns the original
transaction (`200`, `Idempotent-Replayed: true`).
- The same `Idempotency-Key` with different details is rejected (`409 IDEMPOTENCY_KEY_REUSED`).
- A Google place can be saved as a merchant only once (`409 DUPLICATE_MERCHANT`).
- Conversion uses the rate for the transaction date in Kuala Lumpur time. On weekends and holidays the last
published rate is used, and `rateDate` shows which day it came from.

## Project Structure

```text
src/main/java/com/alif/cardspend
├── auth                login, refresh, logout, JWT and security config
├── cardtransaction     transactions, idempotency, reversal, conversion
├── common
│   ├── config
│   ├── exception
│   ├── logging         correlation id, request/response logging, masking
│   ├── mapping
│   ├── paging
│   ├── security
│   ├── validation
│   └── web             ApiError, GlobalExceptionHandler, paths and headers
├── demo                demo data for the "demo" profile
├── fx                  exchange rate provider and the Frankfurter client
├── merchant            merchants and categories
└── user                user entity and the seeded account

src/main/resources/db/migration
├── V1__create_merchants.sql
├── V2__create_card_transactions.sql
├── V3__create_users.sql
└── V4__create_refresh_tokens.sql
```

## Configuration

Settings come from the `.env` file at the repository root. Copy the example and fill in the blanks.

```bash
cp .env.example .env
```

| Variable | Required | Purpose |
|---|---|---|
| `MSSQL_SA_PASSWORD` | Yes | SQL Server `sa` password (8+ characters with upper, lower, digit and symbol) |
| `MSSQL_DB` | No | Database name, default `TESTDB` |
| `DB_HOST` / `DB_PORT` | No | Default `localhost` / `1433` |
| `JWT_SECRET` | Yes | Signs access tokens. At least 32 bytes: `openssl rand -base64 48` |
| `APP_USER_EMAIL` / `APP_USER_PASSWORD` | Yes | The account created on first start |
| `AUTH_COOKIE_SECURE` | No | `true` once the app is served over HTTPS, default `false` |
| `FX_BASE_URL` | No | Exchange rate API, default `https://api.frankfurter.dev/v1` |

The API refuses to start if `JWT_SECRET` is missing or shorter than 32 bytes.

## Run SQL Server Locally

From the repository root, start the database and create the schema's database:

```bash
docker compose up -d db db-init
```

`db-init` creates `MSSQL_DB` if it does not exist and then exits. Flyway creates the tables when the API starts.  
SQL Server listens on `localhost:1433`, bound to this machine only.

## Database Reset

Remove the database volume and start again. This deletes all data.

```bash
docker compose down -v
```

```bash
docker compose up -d db db-init
```

Migrations are never edited once applied. A schema change is a new `V<n>__*.sql` file.

## Run Application

From `apps/api`:

```bash
./mvnw spring-boot:run
```

Or build the jar and run it:

```bash
./mvnw clean package
```

```bash
java -jar target/card-spend-api-0.0.1-SNAPSHOT.jar
```

The API runs on http://localhost:8080. To start with four demo merchants and some transactions, add the `demo`
profile:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

Or run everything (database, API and web app) with Docker from the repository root:

```bash
docker compose up -d --build
```

## Run Tests

```bash
./mvnw clean test
```

The tests are unit tests and MockMvc slice tests, so they need no database or network. For the coverage report
as well, run:

```bash
./mvnw clean verify
```

The report is written to `target/site/jacoco/index.html`.

## Authentication

1. `POST /api/v1/auth/login` with the email and password from `.env`. The response holds an `accessToken`

   (valid 15 minutes) and sets a `refresh_token` cookie (valid 7 days).
2. Send `Authorization: Bearer <accessToken>` on every other request.
3. When the access token expires, `POST /api/v1/auth/refresh` returns a new one and replaces the cookie.
4. `POST /api/v1/auth/logout` revokes the refresh token and clears the cookie.

The cookie is `HttpOnly`, `SameSite=Strict` and only sent to `/api/v1/auth`. The server stores a SHA-256 hash of
each refresh token, never the token itself. If a refresh token that was already used is sent again, every session
for that user is revoked.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/auth/login` | Sign in |
| `POST` | `/api/v1/auth/refresh` | Get a new access token (uses the cookie) |
| `POST` | `/api/v1/auth/logout` | Sign out |
| `POST` | `/api/v1/merchants` | Save a merchant |
| `GET` | `/api/v1/merchants` | List saved merchants (`page`, `sort=createdAt,desc` or `name`) |
| `GET` | `/api/v1/merchants/{id}` | Get one merchant |
| `POST` | `/api/v1/transactions` | Record a card transaction (needs `Idempotency-Key`) |
| `GET` | `/api/v1/transactions` | List transactions (`merchantId`, `cardLast4`, `page`, `sort`) |
| `GET` | `/api/v1/transactions/{id}` | Get one transaction |
| `PUT` | `/api/v1/transactions/{id}/status` | Reverse a transaction |
| `GET` | `/api/v1/transactions/{id}/converted?to=MYR` | Convert the amount to another currency |
| `GET` | `/actuator/health` | Health check |

Swagger UI: http://localhost:8080/swagger-ui.html. Use **Authorize** with the access token from login.

## Sample Requests

Save a merchant:

```json
{
  "googlePlaceId": "ChIJexample123",
  "name": "Kopi Corner",
  "address": "Jalan Example, Kuala Lumpur",
  "latitude": 3.1478,
  "longitude": 101.6953,
  "placeType": "cafe"
}
```

Record a transaction, with the header `Idempotency-Key: 6f1c2d3e-0000-4000-8000-000000000001`:

```json
{
  "merchantId": "<merchant id>",
  "cardLast4": "4821",
  "amount": 25.50,
  "currency": "USD",
  "transactedAt": "2026-11-30T03:00:00Z"
}
```

Reverse it:

```json
{
  "status": "REVERSED"
}
```

Every error uses the same shape:

```json
{
  "timestamp": "2026-12-01T03:00:00Z",
  "status": 409,
  "error": "Conflict",
  "code": "INVALID_STATE",
  "message": "Only an AUTHORISED transaction can be reversed; it is REVERSED",
  "path": "/api/v1/transactions/<id>/status",
  "correlationId": "36c6446b-3b73-49d8-9a22-58d46e6803b7"
}
```

## Request/Response Logging

Every request and response is logged to:

```text
logs/card-spend-api.log
```

Each line includes:

- the correlation id (taken from `X-Correlation-Id`, or generated)
- method, path and query
- response status and time taken
- the request and response body

Anything shaped like a card number is masked to its last 4 digits. Bodies under `/api/v1/auth` are replaced with
`[redacted]`, because they carry passwords and tokens. Files roll at 10 MB and are kept for 14 days.

## External API Integration

Exchange rates come from Frankfurter (European Central Bank reference rates). The default base URL is:

```text
https://api.frankfurter.dev/v1
```

Override it with an environment variable:

```bash
FX_BASE_URL=https://example.test/v1 ./mvnw spring-boot:run
```

The client has a 2 second connect timeout and a 3 second read timeout. A slow provider returns `504`, a failing
one `502`, and a currency or date with no published rate returns `422 RATE_NOT_AVAILABLE`. Rates are cached for
one hour.

### Caching

Rates are cached in memory with Caffeine for one hour, up to 1,000 entries. The rate for a date rarely changes,
so the API doesn't call Frankfurter again for the same rate. This makes conversions faster and reduces calls to
the provider. Caffeine runs inside the app, so no extra server is needed. With more than one API instance, a
shared cache such as Redis would be used instead.

## Postman Collection

Import the collection and the environment from the repository root:

```text
postman/card-spend.postman_collection.json
postman/local.postman_environment.json
```

Set `userPassword` in the environment (it is a secret variable and stays empty in the file), then run **Auth >
Login** first. It saves the access token for every other request.

## Design Notes

- DTOs use Java records for immutable request/response models.
- JPA entities use Lombok with `@Getter` and `@NoArgsConstructor` only. No `@Setter` or `@Data`, so state changes go through entity methods.
- MapStruct is used for compile-time DTO/entity mapping.
- Controllers only handle HTTP. Business rules and transaction boundaries are placed in the service layer.
- Services are `@Transactional(readOnly = true)` by default. Write methods override it.
- `spring.jpa.open-in-view` is off.
- The exchange rate API is isolated behind `ExchangeRateProvider`, with Frankfurter as the implementation.
- Page size is capped at 10, and sorting is limited to an allow-list of fields.
- MSSQL is used because it is common in banks, and its paid editions come with vendor support. PostgreSQL would also fit, since the schema uses only standard types.
- Database schema is managed by Flyway instead of relying on Hibernate auto-create. Hibernate only validates the schema.
- Flyway was chosen as the simplest tool for one database and plain SQL migrations. Mistakes are fixed with a new migration, not a rollback. Liquibase would fit better if several database vendors or scripted rollbacks were needed.
- Swagger UI creates the API docs straight from the code, so the docs are always up to date.

### Identifier Strategy

Merchants, transactions and users use UUIDs, generated by Hibernate when the record is saved. IDs in URLs can't
be guessed or counted, so one record's id says nothing about how many others exist or what their ids are.
Clients never send an id when creating a record; the server returns it in the body and the `Location` header.

### Concurrency and Idempotency

The idempotency key has a unique constraint in the database. If two requests with the same key arrive at the same
time, one insert wins and the other reads the saved row and replays it, so the check doesn't rely on a
read-then-write race.

Reversal uses optimistic locking (`@Version`). If two reversals race, one succeeds and the other gets
`409 CONCURRENT_MODIFICATION` instead of silently overwriting.

### Security Scope

In scope for this project:

- JWT access tokens with rotating refresh tokens and reuse detection
- BCrypt password hashing, and the same response time for unknown emails
- No full card numbers stored or logged

Out of scope, and expected in production:

- An identity provider (OAuth2 / OpenID Connect) instead of a local user table
- Roles and per-user data ownership
- Rate limiting on login
- TLS, secrets in a vault, and an audit trail

## Assumptions

- "UPDATE" in the brief is the transaction reversal (`PUT /transactions/{id}/status`). Merchants and transactions are never edited or deleted, so the history stays complete.
- The 10-record pagination applies to every list endpoint, not only one.
- Clients only ever send the last 4 card digits. A full card number never reaches the API.
- Amounts are positive with at most 2 decimals. Conversion only works for currencies Frankfurter(3rd party) publishes.
- The client supplies the transaction time (`transactedAt`), so past transactions can be recorded.
- European Central Bank reference rates are good enough for display. They are not settlement rates and include no fees.
- Merchant details are copied from Google when saved, and are not refreshed later.
- Idempotency keys do not expire.
