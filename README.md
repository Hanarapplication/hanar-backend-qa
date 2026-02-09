# Hanar Backend API QA

REST API tests for **Hanar** ([www.hanar.com](https://www.hanar.com)) and related backends, using [Rest Assured](https://rest-assured.io/) and JUnit 5.

## Requirements

- **Java 11+**
- **Maven 3.6+**

## Quick Start

```bash
# Run all tests (default base URL: https://www.hanar.com)
mvn test

# Override base URL (e.g. staging or local)
mvn test -Dapi.base.url=https://api.hanar.com
mvn test -Dapi.base.url=http://localhost:3000

# Or set environment variable
set API_BASE_URL=http://localhost:8080
mvn test
```

## Test credentials (login, post, comment, like)

Tests use a test user for login and authenticated flows. Credentials are loaded from:

- **`src/test/resources/credentials.properties`** (gitignored) — copy from `credentials.example.properties` and set:
  - `test.user.email` / `test.user.password`
- Or environment: `TEST_USER_EMAIL`, `TEST_USER_PASSWORD`

If your backend uses **Supabase Auth**, add to `credentials.properties` (or env):

- `supabase.url` / `supabase.anon.key` (or `SUPABASE_URL` / `SUPABASE_ANON_KEY`)

Then run login and authenticated tests:

```bash
mvn test -Dgroups=login
mvn test -Dgroups=authenticated
mvn test -Dtest=PostApiTest,CommentApiTest,LikeApiTest
```

## Project Structure

```
src/test/java/com/hanar/qa/
├── config/
│   ├── ApiConfig.java          # Base URL and paths
│   └── TestCredentials.java   # Test user credentials loader
├── base/
│   ├── BaseApiTest.java       # Rest Assured spec, shared setup
│   └── AuthenticatedApiTest.java # Base for tests using login token
├── util/
│   ├── AuthHelper.java        # Login and access token
│   └── StressTestUtil.java    # Concurrent execution & response-time stats
└── tests/
    ├── HealthApiTest.java     # Health/readiness, root endpoint
    ├── LoginApiTest.java      # Login with credentials
    ├── PostApiTest.java       # Create/list posts (authenticated)
    ├── CommentApiTest.java    # Create/list comments (authenticated)
    ├── LikeApiTest.java       # Like/unlike (authenticated)
    ├── AuthApiTest.java       # Auth headers, 401/403
    ├── CrudApiTest.java       # GET/POST/PUT/PATCH/DELETE
    └── stress/                # Stress, load, spike, endurance
        ├── StressApiTest.java
        ├── LoadApiTest.java
        ├── SpikeApiTest.java
        ├── ConcurrentUsersApiTest.java
        ├── EnduranceApiTest.java
        └── ThroughputApiTest.java
```

## Stress, load & performance tests

Tests under **`tests/stress/`** verify the API under heavy traffic and concurrency:

| Tag / class | What it does |
|-------------|----------------|
| **stress** | High concurrency to key endpoints (/, /api/health, /api/posts) |
| **load** | Sustained total requests with limited concurrency |
| **spike** | Sudden burst of many concurrent requests |
| **concurrent** | Simulated users each doing multiple requests (realistic flow) |
| **endurance** | Soak test: sustained load for a period (e.g. 30s) to catch degradation |
| **throughput** | Measures requests per second under load |

Run all stress-related tests:

```bash
mvn test -Dgroups=stress
```

Run with custom intensity (fewer requests / shorter duration for quick runs):

```bash
mvn test -Dgroups=stress -Dstress.totalRequests=30 -Dstress.concurrent=5 -Dstress.enduranceDurationSeconds=10
```

Stress test configuration (system properties, all optional):

| Property | Default | Description |
|----------|---------|-------------|
| `stress.concurrent` | 20 | Concurrent threads / users |
| `stress.totalRequests` | 100 | Total requests in load/stress runs |
| `stress.spikeBurstSize` | 50 | Burst size in spike tests |
| `stress.enduranceDurationSeconds` | 30 | Duration of endurance (soak) test in seconds |
| `stress.minSuccessRate` | 0.95 | Minimum success rate (0–1) to pass |
| `stress.maxP95Ms` | 10000 | Max acceptable p95 response time (ms); 0 = skip assert |
| `stress.maxP99Ms` | 15000 | Max acceptable p99 response time (ms); 0 = skip assert |

## Running Specific Tests

```bash
# By tag
mvn test -Dgroups=health
mvn test -Dgroups=crud
mvn test -Dgroups=auth
mvn test -Dgroups=stress

# Single test class
mvn test -Dtest=HealthApiTest
mvn test -Dtest=CrudApiTest
mvn test -Dtest=StressApiTest
mvn test -Dtest=com.hanar.qa.tests.stress.*
```

## Configuration

| Source | Variable | Example |
|--------|----------|---------|
| System property | `api.base.url` | `-Dapi.base.url=https://api.hanar.com` |
| Environment | `API_BASE_URL` | `export API_BASE_URL=http://localhost:8080` |
| Default | — | `https://www.hanar.com` |
| Credentials | `credentials.properties` | `test.user.email`, `test.user.password` |
| Env (credentials) | `TEST_USER_EMAIL`, `TEST_USER_PASSWORD` | For CI / no committed secrets |
| Supabase (optional) | `supabase.url`, `supabase.anon.key` | For Supabase Auth login |

Trailing slashes are stripped from the base URL. The file `credentials.properties` is gitignored; copy `credentials.example.properties` and fill in your test user.

## Customizing for Your API

1. **Base URL** – Use `-Dapi.base.url` or `API_BASE_URL` for your API root (e.g. Supabase project URL or your backend).
2. **Paths** – Edit constants in test classes (e.g. `CrudApiTest.LIST_PATH`, `AuthApiTest` paths) to match your real endpoints.
3. **Payloads** – Update request bodies in `CrudApiTest` and add JSON files under `src/test/resources` if needed.
4. **Schemas** – Use `io.restassured.module.jsv.JsonSchemaValidator` and add `.json` schemas in `src/test/resources/schemas` for strict validation.

## Frontend Repo

- **hanar-frontend**: [https://github.com/Hanarapplication/hanar-frontend](https://github.com/Hanarapplication/hanar-frontend)  
- Deployed at: [hanar-frontend.vercel.app](https://hanar-frontend.vercel.app)

Point `api.base.url` at the same backend your frontend uses (e.g. Supabase REST URL or custom API) for realistic E2E API coverage.

## License

Internal use for Hanar QA.
