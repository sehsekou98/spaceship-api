# Spaceships API

REST API FOR MANAGING spaceships from TV series and movies (e.g. X-Wing, USS Enterprise). Build with Spring Boot.

![CI](https://github.com/sehsekou98/spaceship-api/actions/workflows/ci.yml/badge.svg)

## Tech stack

- Java 21 (LTS)
- Spring Boot 
- Maven
- Spring Data JPA + H2 (in-memory)
- Flyway (database migration)

## Requirements
- JDK 21
- Maven

## Running the application

```bash
./mvnw spring-boot:run

The API starts on `http://localhost:8080`.

The H2 console is available at `http://localhost:8080/h2-console`
(JDBC URL: `jdbc:h2:mem:spaceshipsdb`, user: `sa`, empty password).

## Project structure

```
com.example.spaceships
├── controller   HTTP layer
├── service      business logic
├── repository   database access
├── model        JPA entities
├── dto          API input/output objects
├── exception    custom exceptions and global handler
└── aspect       logging aspect
```

## Features

- [x] Database schema managed with Flyway
- [x] Spaceship entity and repository
- [x] CRUD endpoints with pagination
- [x] Search by name
- [x] Centralized exception handling
- [x] Caching
- [x] Logging aspect for negative IDs
- [x] Unit and integration tests
- [x] API documentation (Swagger UI)
- [x] Docker
- [x] API documentation, Docker, security

## Running the tests

```bash
./mvnw test
```

## API endpoints

| Method | URL | Description |
|---|---|---|
| GET | `/api/spaceships?page=0&size=10` | List ships (paginated) |
| GET | `/api/spaceships/{id}` | Get a ship by id |
| GET | `/api/spaceships/search?name=wing` | Search ships by name |
| POST | `/api/spaceships` | Create a ship |
| PUT | `/api/spaceships/{id}` | Update a ship |
| DELETE | `/api/spaceships/{id}` | Delete a ship |

## Error handling

Errors follow the RFC 9457 Problem Details format.

| Status | When |
|---|---|
| 400 | Validation fails, malformed JSON, wrong parameter type, or a missing parameter |
| 404 | Spaceship not found |
| 500 | Unexpected error (details are logged, never exposed)|


## Caching

Single-ship lookups (`GET /api/spaceships/{id}`) are cached with Caffeine
(max 500 entries, 10 minute expiry).

- `update` refreshes the cached entry (`@CachePut`)
- `delete` removes it (`@CacheEvict`)
- Paginated lists and searches are not cached, because every page/sort
  combination is a different key and writes would make them stale.


## Logging aspect

`NegativeIdLoggingAspect` (Spring AOP, `@Before`) logs a WARN line whenever
`SpaceshipService.findById` receives a negative id.


## Tests

- `SpaceshipServiceTest`: business logic with a mocked repository
- `NegativeIdLoggingAspectTest`: the aspect in isolation
- `SpaceshipApiTest`: full application tests with MockMvc, H2 and Flyway
  (endpoints, error responses, aspect and cache behavior)

Run them with `./mvnw test`.

## API documentation

With the app running, open http://localhost:8080/swagger-ui.html
(raw OpenAPI JSON at /v3/api-docs).

## Running with Docker

```bash
docker compose up --build
```

The API is available at http://localhost:8080.

## Security

- `GET` endpoints and the Swagger docs are public.
- `POST`, `PUT` and `DELETE` require HTTP Basic authentication with the `ADMIN` role.
- Credentials come from the environment variables `APP_ADMIN_USERNAME` and
  `APP_ADMIN_PASSWORD`. The defaults (`admin` / ``) are for **local
  development only**. Always override them when deploying.

Example:

```bash
curl -u admin:admin123 -X DELETE http://localhost:8080/api/spaceships/1
```
