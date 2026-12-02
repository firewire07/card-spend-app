# Card Spend Web

A React single-page app for the Card Spend API. You search for a place with Google Places, see it on a map, save it
as a merchant, and follow the card spend made there. Pages need a signed-in user; the session survives a reload
through the API's refresh cookie.

## Tech Stack

- React 19 and TypeScript
- Vite
- Redux Toolkit and RTK Query
- React Router
- MUI (Material UI)
- axios
- Google Maps JavaScript API (Places and Maps) through `@vis.gl/react-google-maps`
- Vitest
- oxlint
- nginx (in the Docker image)

## Features

- Sign in, sign out, and a quiet token refresh when the access token expires.
- Place search with autocomplete, limited to Malaysia, after 2 letters and a 300 ms pause.
- Place details and a map for the selected place.
- Save a place as a merchant, with a clear message if it's already saved.
- Search history of the last 20 searches, kept in `localStorage`, and a click on one runs it again.
- Saved merchants list with paging, and a detail panel with the latest card spend at that merchant.
- Transactions page with a card last 4 filter, a merchant filter (opened from a saved merchant), paging, and an
optional MYR amount for each row. Filters and page are kept in the URL, so a filtered view can be shared.
- Simulate a card payment and reverse a transaction.
- Every API failure shown the same way, with the correlation id to look up in the API log.

## Project Structure

```text
src
├── app                 store, router, providers and pages
│   └── routes          home, login, merchants, transactions, error, not-found
├── components          shared UI (error alert, page loader)
├── config              environment variables and the MUI theme
├── features
│   ├── auth            login form, logout button, login/logout endpoints
│   ├── card-transactions
│   ├── merchants
│   ├── places          Google Places search, details and map
│   └── search-history
├── hooks               typed Redux hooks
├── lib                 axios client, RTK Query base API, auth state, session refresh
└── types               API error and page shapes
```

Each feature keeps its own `api`, `components`, `stores`, `types` and `utils`. Features don't import each other;
pages in `src/app` put them together. Lint rules enforce this.

## Configuration

The app reads the `.env` file at the repository root. Vite only exposes variables that start with `VITE_`.

| Variable                   | Required                                                                                                                                      | Purpose                                                      |
| -------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------ |
| `VITE_GOOGLE_MAPS_API_KEY` | Yes, for search and the mapGenerate demo key at ([https://developers.google.com/maps/demo-key](https://developers.google.com/maps/demo-key)) | Google Maps JavaScript API key with Places API (New) enabled |
| `VITE_GOOGLE_MAP_ID`       | No                                                                                                                                            | Map style id, default `DEMO_MAP_ID`                          |

Restrict the key to the HTTP referrers `http://localhost:5173/*` (dev) and `http://localhost/*` (Docker). Without a
key the rest of the app still works; the search page shows a warning instead.

The key is inlined into the JavaScript bundle at build time, as with any browser key. The referrer restriction is
what protects it.

## Prerequisites

- Node.js 22 (see `.nvmrc`)
- The API running on http://localhost:8080 (see `apps/api/README.md`)

## Install

From `apps/web`:

```bash
nvm use
```

```bash
npm ci
```

## Run Application

```bash
npm run dev
```

Open http://localhost:5173 and sign in with `APP_USER_EMAIL` and `APP_USER_PASSWORD` from `.env`.

The dev server forwards `/api` to http://localhost:8080, so the browser only talks to one origin and the API needs
no CORS setup. Port 5173 is fixed, because the Google key is restricted to it.

Or run everything (database, API and web app) with Docker from the repository root:

```bash
docker compose up -d --build
```

The app is then on http://localhost.

## Run Tests

```bash
npm test
```

The tests cover the Redux slices, the RTK Query endpoints, the API client, the session refresh and the payment
form. They mock axios, so they need no running API.

## Lint and Build

```bash
npm run lint
```

```bash
npm run build
```

`build` runs the TypeScript check first, then writes the bundle to `dist/`.

## Authentication

- The access token is kept in Redux memory only, never in `localStorage`.
- The refresh token is an HttpOnly cookie set by the API. JavaScript can't read it.
- Every API call sends `Authorization: Bearer <token>`. On a `401` the app calls `/api/v1/auth/refresh` once and
retries the request.
- Requests that fail at the same moment share one refresh call. The API revokes every session if one refresh token
is used twice, so two separate calls would sign the user out.
- After a reload, a route loader refreshes the session before any page renders. If that fails, the user is sent to
`/login?redirectTo=<page>` and comes back to that page after signing in.

## API Communication

All calls go through one axios instance (`src/lib/api-client.ts`) and one RTK Query API (`src/lib/base-api.ts`).

- Each request gets an `X-Correlation-Id`, so a browser error can be matched to the API log line.
- Every failure is turned into the API's `ApiError` shape, including timeouts and an unreachable server.
- Each feature adds its endpoints with `injectEndpoints`. Saving a merchant or recording a payment refreshes the
lists that show it, through cache tags.
- A simulated payment gets one `Idempotency-Key` when its form opens. Pressing submit again after a failure reuses
it, so the same payment can't be recorded twice.

## Docker Image

The image builds in two stages:

1. `node:22-alpine` installs dependencies, runs the tests, and builds the bundle. The tests must pass for the

   image to build.
2. `nginx-unprivileged` serves `dist/` on port 8080 and proxies `/api/` to the `api` service.

The Google key is passed as a Docker build secret, so it isn't stored in the image history. nginx caches the hashed
files in `/assets/` for a year and never caches `index.html`, so a new deploy is picked up on the next load.

## Known issues

**A changed Google Maps key stays in the web image until that image is rebuilt cleanly.** Vite writes `VITE_GOOGLE_MAPS_API_KEY` into the JavaScript while the web image builds. The running container serves that file and does not read `.env` again.

Two things keep the previous key in use:

- Docker does not rebuild a layer when only a build secret changes. `docker compose up -d --build` can reuse the old web bundle. `docker compose down -v` removes containers and volumes, and leaves the image in place.
- A `VITE_GOOGLE_MAPS_API_KEY` already exported in the shell overrides `.env`. Compose passes that shell value into the build, including a build with `--no-cache`.

After changing or clearing the key, rebuild from a shell where the variable is unset:

```bash
unset VITE_GOOGLE_MAPS_API_KEY
docker compose build --no-cache web
docker compose up -d --force-recreate web
```

`echo "${VITE_GOOGLE_MAPS_API_KEY:+set}"` should print nothing before that build. A fresh clone is unaffected: `.env` is git-ignored, and each machine bakes in the key from its own build.

## Design Notes

- Server data lives in RTK Query's cache. Redux slices hold only client state: auth, the place search and the
search history.
- Pages are loaded lazily, so each one is its own chunk. Libraries (React, MUI, Redux) are split into separate
chunks that stay cached between deploys.
- `@/` imports instead of `../`, and file names in kebab-case. Both are lint rules.
- `src/config/env.ts` is the only file that reads `import.meta.env`.
- A crash in a page is caught by the route's error boundary, so the navigation bar stays usable.

### Google Places Usage

Autocomplete uses a session token. Google bills the suggestions and the details call that follows as one session,
not per key press. Suggestions also wait for 2 letters and a 300 ms pause.

### Security Scope

In scope for this project:

- Access token in memory, refresh token in an HttpOnly cookie
- Same-origin API calls through the dev proxy and nginx
- `redirectTo` only accepts paths on this site, so a link can't send users elsewhere after sign-in
- The Google key kept out of the image history and limited by referrer

Out of scope, and expected in production:

- HTTPS, with `AUTH_COOKIE_SECURE=true`
- A Content Security Policy and other security headers in nginx
- Sign-out across tabs
- End-to-end tests (for example Playwright)

## Assumptions

- "Display all searches that user tries" keeps the last 20 searches, stored per browser in `localStorage`. They are not shared across devices.
- Redux Thunk is the middleware: `createAsyncThunk` for the place search, and RTK Query, which runs on thunks, for API calls.
- Place search is limited to Malaysia.
- Users have a current desktop browser.
- The Google Maps key has the Maps JavaScript API and Places API enabled.
