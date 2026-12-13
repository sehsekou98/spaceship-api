# Spaceships API

REST API FOR MANAGING spaceships from TV series and movies (e.g. X-Wing, USS Enterprise). Build with Spring Boot.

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
- [] Centralized exception handling
- [ ] Caching
- [ ] Logging aspect for negative IDs
- [ ] Unit and integration tests
- [ ] API documentation, Docker, security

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

