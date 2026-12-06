# Social Media Users: Spring Boot web app

A Spring Boot 4 application for managing users of a small social network, built on plain JDBC
over PostgreSQL. It has two interfaces:

* **Web pages** (Thymeleaf) at `/users/...`: find a user by ID, create, view, edit and delete.
* **JSON REST API** at `/api/users`: CRUD with proper status codes and input validation.

## Run
```bash
createdb socialmedia_db
psql -d socialmedia_db -f db/schema.sql

export DB_URL=jdbc:postgresql://localhost:5432/socialmedia_db
export DB_USER=postgres
export DB_PASSWORD=your_password      # never commit this
./mvnw spring-boot:run
```
Open http://localhost:8080 to use the web pages.

## REST API
| Method | Path | Success | Errors |
|---|---|---|---|
| GET | `/api/users/{id}` | 200 + user | 404 |
| POST | `/api/users` | 201 + `Location` header | 400 with a list of validation errors |
| PUT | `/api/users/{id}` | 200 + user | 400, 404 |
| DELETE | `/api/users/{id}` | 204 | 404 |

```bash
curl -i -X POST localhost:8080/api/users -H 'Content-Type: application/json' \
     -d '{"username":"zhaina","email":"zhaina@example.com","age":20}'
```

## Tests
```bash
./mvnw test
```
* Controller tests (REST and pages) run against an in-memory repository.
* `UserRepositoryIntegrationTest` runs against a real PostgreSQL when `DB_URL` is set, which
  it is in GitHub Actions.

## Structure
| Class | Role |
|---|---|
| `DbConnectionFactory` | JDBC connections; credentials come from environment variables |
| `UserRepository` | SQL (prepared statements only) |
| `UserValidator` | input checks (username, email format, age range) |
| `UserController` | REST API |
| `UserPageController` | Thymeleaf pages |
