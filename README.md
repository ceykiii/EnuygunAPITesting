# Petstore API Test Suite

Automated REST API test suite for the [Swagger Petstore](https://petstore.swagger.io/) built with **REST Assured**, **TestNG**, and **Allure Reports**. Covers all 20 endpoints across the Pet, Store, and User tags with both positive and negative scenarios.

---

## Tech Stack

| Tool | Version | Purpose |
|---|---|---|
| Java | 11 | Language |
| REST Assured | 5.3.2 | HTTP client & JSON Schema validation |
| TestNG | 7.8.0 | Test framework & execution ordering |
| AssertJ | 3.24.2 | Fluent assertions |
| Jackson | 2.15.2 | JSON serialization / deserialization |
| Log4j2 | 2.22.0 | Colored console + file logging |
| Allure | 2.24.0 | Test reporting |
| dotenv-java | 3.0.0 | Environment variable management |
| Maven | 3.x | Build & dependency management |

---

## Project Structure

```
src/test/java/com/enuygun/qa/
├── api/
│   ├── BaseApi.java          # Shared RequestSpecification (built once at class-load)
│   ├── PetApi.java           # All /pet endpoint methods
│   ├── StoreApi.java         # All /store endpoint methods
│   └── UserApi.java          # All /user endpoint methods
├── base/
│   └── BaseTest.java         # @BeforeSuite / @AfterSuite lifecycle hooks
├── config/
│   └── ConfigReader.java     # Thread-safe singleton — reads .env + system env
├── constants/
│   ├── AppConstants.java     # Infrastructure constants (URLs, log paths)
│   ├── Endpoints.java        # API path templates
│   ├── HttpStatus.java       # HTTP status code constants
│   ├── SchemaFiles.java      # Classpath paths to JSON Schema files
│   └── TestData.java         # All test data (IDs, names, payloads)
├── models/
│   ├── Category.java
│   ├── Order.java
│   ├── Pet.java
│   ├── PetstoreApiResponse.java
│   ├── Tag.java
│   └── User.java
└── tests/
    ├── PetPositiveTests.java  # Pet CRUD lifecycle chain (POST→GET→PUT→DELETE)
    ├── PetNegativeTests.java  # Pet error scenarios
    ├── PetFormTests.java      # findByTags, form-data update, file upload
    ├── StorePositiveTests.java
    ├── StoreNegativeTests.java
    ├── UserPositiveTests.java # User CRUD + bulk create + login/logout
    └── UserNegativeTests.java

src/test/resources/
├── schemas/
│   ├── api-response-schema.json
│   ├── inventory-schema.json
│   ├── order-schema.json
│   ├── pet-list-schema.json
│   ├── pet-schema.json
│   └── user-schema.json
├── allure.properties
└── log4j2.xml
```

---

## Test Coverage

### Pet — 8 / 8 endpoints

| Method | Endpoint | Positive | Negative |
|---|---|:---:|:---:|
| POST | `/pet` | ✅ | ✅ |
| PUT | `/pet` | ✅ | ✅ |
| GET | `/pet/findByStatus` | ✅ | ✅ |
| GET | `/pet/findByTags` | ✅ | ✅ |
| GET | `/pet/{petId}` | ✅ | ✅ |
| POST | `/pet/{petId}` (form update) | ✅ | ✅ |
| DELETE | `/pet/{petId}` | ✅ | ✅ |
| POST | `/pet/{petId}/uploadFile` | ✅ | — |

### Store — 4 / 4 endpoints

| Method | Endpoint | Positive | Negative |
|---|---|:---:|:---:|
| GET | `/store/inventory` | ✅ | — |
| POST | `/store/order` | ✅ | ✅ |
| GET | `/store/order/{orderId}` | ✅ | ✅ |
| DELETE | `/store/order/{orderId}` | ✅ | ✅ |

### User — 8 / 8 endpoints

| Method | Endpoint | Positive | Negative |
|---|---|:---:|:---:|
| POST | `/user` | ✅ | — |
| POST | `/user/createWithArray` | ✅ | ✅ |
| POST | `/user/createWithList` | ✅ | — |
| GET | `/user/login` | ✅ | ✅ |
| GET | `/user/logout` | ✅ | — |
| GET | `/user/{username}` | ✅ | ✅ |
| PUT | `/user/{username}` | ✅ | ✅ |
| DELETE | `/user/{username}` | ✅ | ✅ |

**Total: 50 tests — 20 / 20 endpoints covered**

---

## Getting Started

### Prerequisites

- Java 11+
- Maven 3.6+

### Configuration

Copy `.env.example` to `.env` and adjust if needed:

```bash
cp .env.example .env
```

```env
PETSTORE_BASE_URL=https://petstore.swagger.io/v2
PETSTORE_API_KEY=special-key
```

Environment variables override `.env` values — useful for CI/CD pipelines.

---

## Running Tests

```bash
# Run the full suite
mvn test

# Run and clean previous results first
mvn clean test
```

---

## Reports

### Allure (interactive)

```bash
# Run tests then open live report in browser
mvn clean test
mvn allure:serve
```

### Allure (static HTML)

```bash
mvn allure:report
# Output: target/site/allure-maven-plugin/index.html
```

### Logs

| File | Content |
|---|---|
| `target/logs/test-execution.log` | Application-level logs (Log4j2) |
| `target/logs/api-requests.log` | Full HTTP request & response dump |

---

## Architecture Decisions

### API Object Pattern
Test classes never construct raw REST Assured requests. Each endpoint group has a dedicated API class (`PetApi`, `StoreApi`, `UserApi`) that exposes typed methods. Endpoint changes require a single edit.

### No Hardcoded Values
Every string literal, numeric ID, status value, error message, schema path, and raw JSON payload is defined in a constants class (`TestData`, `HttpStatus`, `SchemaFiles`, `Endpoints`, `AppConstants`).

### Test Isolation
Each negative test that uses a numeric ID has its own dedicated constant (`NEG_READ_ID`, `NEG_UPDATE_ID`, `NEG_DELETE_ID`) to prevent cross-test pollution. The Petstore `PUT /pet` performs an upsert — sharing one ID across tests would cause a subsequent DELETE test to find a pet it expected not to exist.

### Known API Deviations
The live Petstore server diverges from its own spec in several places. All deviations are documented inline and handled with flexible assertions:

| Endpoint | Spec says | Live server returns |
|---|---|---|
| `PUT /pet` (non-existent ID) | 404 | 200 (upsert) |
| `POST /pet/{petId}` (non-existent ID) | 405 | 200 (upsert) |
| `DELETE /user/{username}` (non-existent) | 404 | 200 |
| `GET /pet/{petId}` (non-numeric ID) | 400 | 404 |
| `POST /pet/{petId}/uploadFile` | 200 | 404 for some IDs |
