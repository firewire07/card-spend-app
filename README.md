# Card Spend

A small full-stack app for tracking card spend at merchants. You search for a place with Google Places, save it as
a merchant, record card transactions against it, reverse them, and see each amount in MYR at the exchange rate of
the transaction date. A Spring Boot API and a React web app live in one repository and run together with Docker
Compose.

## Tech Stack

- **API:** Java 25, Spring Boot 4.2, Spring Data JPA, Spring Security (JWT), Flyway, MapStruct
- **Web:** React 19, TypeScript, Vite, Redux Toolkit and RTK Query, React Router, MUI
- **Database:** Microsoft SQL Server 2022
- **External APIs:** Google Maps JavaScript API (Places and Maps), Frankfurter exchange rates
- **Tooling:** Docker Compose, Maven, npm, Postman

## Features

- Sign in with a JWT access token and a rotating refresh token in an HttpOnly cookie.
- Search places in Malaysia with autocomplete, see them on a map, and save them as merchants.
- Keep a history of the last 20 searches in the browser.
- Record card transactions safely under retries with an `Idempotency-Key`.
- List and filter transactions, reverse one, and show amounts converted to MYR.
- A correlation id on every request, in the browser's error message and in every API log line.
- Card numbers masked and passwords and tokens redacted in the logs.

## Project Structure

```text
card-spend-app
├── apps
│   ├── api                 Spring Boot service (see apps/api/README.md)
│   └── web                 React app (see apps/web/README.md)
├── postman                 Postman collection and local environment
├── docker-compose.yml      db, db-init, api and web
├── .env.example            every setting, with comments
└── .editorconfig
```

## Configuration

All settings live in one `.env` file at the repository root. Docker Compose, the API and Vite all read it.

```bash
cp .env.example .env
```

Fill in at least:

| Variable | Purpose |
|---|---|
| `MSSQL_SA_PASSWORD` | SQL Server `sa` password (8+ characters with upper, lower, digit and symbol) |
| `JWT_SECRET` | Signs access tokens, at least 32 bytes: `openssl rand -base64 48` |
| `APP_USER_EMAIL` / `APP_USER_PASSWORD` | The account created on first start |
| `VITE_GOOGLE_MAPS_API_KEY` | Google Maps key with Places API (New) enabled |

`.env` is git-ignored. The full list, with defaults, is in `.env.example` and in each app's README.

## Run with Docker

The quickest way to run everything:

```bash
docker compose up -d --build
```

| Service | URL |
|---|---|
| Web app | http://localhost |
| API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| SQL Server | `localhost:1433` |

Sign in with `APP_USER_EMAIL` and `APP_USER_PASSWORD`. Compose starts the API with the `demo` profile, which adds
four sample merchants and some transactions on first start. All ports are bound to this machine only.

Stop everything:

```bash
docker compose down
```

Stop and delete the database volume as well:

```bash
docker compose down -v
```

## Postman Collection

```text
postman/card-spend.postman_collection.json
postman/local.postman_environment.json
```

Import both, set `userPassword` in the environment, and run **Auth > Login** first. It saves the access token for
the other requests.

## Documentation

- [API README](apps/api/README.md): endpoints, business rules, logging, external API and design notes
- [Web README](apps/web/README.md): structure, authentication flow, Google Places usage and the Docker image
- Swagger UI at `/swagger-ui.html` while the API is running

## Design Notes

- One repository holds both apps, so one pull request can change an endpoint and the web code that calls it. With separate teams or independent releases, the apps could move to separate repositories, or stay in one with per-folder CI and code owners.
- **One** `.env`**.** Compose, Spring Boot and Vite read the same file, so a setting is only defined once.
- **Same origin everywhere.** nginx in Docker and the Vite proxy in development put the web app and the API on one
origin. That keeps the refresh cookie `SameSite=Strict`, and the API needs no CORS setup.
- **Secrets stay out of images.** The API gets its settings at runtime. The Google key is passed to the web build  
as a Docker build secret, so it isn't stored in the image history.

## Assumptions

- The brief gives no business domain. Card spend at merchants was chosen to fit a cards team: merchants come from Google Places, and card transactions are recorded against them.
- "Mark a place as favourite" is done by saving the place as a merchant through the API.
- Card transactions are simulated. They are entered through the web app or Postman, not received from a card network.
- One user, created from `.env` on first start. There is no sign-up, and every signed-in user sees all data.
- Places are in Malaysia, and converted amounts are shown in MYR.
- "Local machine DB" is satisfied by SQL Server running in Docker on the same machine.
- The app runs as a single instance with internet access, for Google Maps and Frankfurter.
