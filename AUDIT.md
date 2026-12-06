# Technical Audit — demo (Spring Boot social media users)

_Audit date: 2026-12-06 · Scope: Phase 3.5_

## Initial condition
A Spring Boot 4 REST controller over plain JDBC, plus five HTML templates. Two features were
broken: creating users and the web pages. The database password was published in the code.

## Problems found
| # | Problem | Severity |
|---|---|---|
| 1 | **Database password hard-coded** in `db_connection_class.java` in a public repo | Critical |
| 2 | **`POST /users` never worked**: the mapping was `"/usersо"`, whose last letter is a Cyrillic "о" (U+043E). Requests to `/users` returned 405 | High |
| 3 | **All 5 templates were broken.** They had been saved through macOS TextEdit (`Cocoa HTML Writer`), so the Thymeleaf source was escaped text inside `<p>` tags. There was also no Thymeleaf dependency and no controller serving them | High |
| 4 | `connect()` returned `null` on failure, so every repository call then failed with a `NullPointerException`, caught and printed | Medium |
| 5 | Errors swallowed with `printStackTrace()`. The API answered "User created" / "User deleted" even when nothing happened, and `GET` returned an empty 200 for a missing user | Medium |
| 6 | No input validation: empty username, invalid email and negative age were all accepted | Medium |
| 7 | `postgresql` driver pinned to 42.6.0, which is affected by **CVE-2024-1597** (SQL injection with `preferQueryMode=simple`) | Medium |
| 8 | No database schema in the repo, so the project could not be set up from scratch | Low |
| 9 | Dead code copied from another project (`Post`, `PostDB_create`, `SocialItem_PC`). `ResultSet` not closed in `findById`. `artifactId` was `jar` | Low |
| 10 | Only test: an empty `contextLoads()`. No README | Low |
| 11 | `User.id`/`age` were primitive `int`. Under Spring Boot 4 (Jackson 3, which binds through the constructor), any JSON without an `id`, i.e. every create request, failed with HTTP 400 "Cannot map null into type int". Found by the new tests in CI | High |

## Fixes
* Credentials come from `DB_URL`, `DB_USER`, `DB_PASSWORD` through `application.properties`.
  New `DbConnectionFactory` throws `SQLException` instead of returning `null`.
* **REST API** moved to `/api/users` so it no longer collides with the pages:
  * 201 + `Location` on create, 204 on delete, 404 for missing users, 400 with validation messages;
  * database errors map to a generic 500, with no SQL details leaked.
* **Web pages:** templates decoded back to real Thymeleaf HTML (same design). New
  `UserPageController` serves view-by-id, view, create, edit and delete, with validation errors
  shown on the form.
* `UserRepository` returns `Optional`/`boolean`, closes every `ResultSet`, and gets the
  generated id with `RETURNING id`.
* `User.id`/`age` changed to `Integer`, so create requests without an id deserialise; null age is a validation error.
* The driver version is now managed by Spring Boot. Thymeleaf dependency added.
* `db/schema.sql` with `NOT NULL`, `UNIQUE` and `CHECK` constraints. Dead code removed. README added.

## Tests performed
* 13 new tests:
  * REST controller: 4 (create/validation/get/update/delete);
  * page controller: 4;
  * validator: 2;
  * PostgreSQL integration: 2 (CRUD round-trip; an SQL-injection string is stored as plain text);
  * plus the existing `contextLoads`.
* GitHub Actions builds with Maven and runs all tests against PostgreSQL 16.
* **CI result: build passes, 13/13 tests green on PostgreSQL 16.** The first CI run caught problem #11.
  (The audit environment could not reach Maven Central, so the build was verified in GitHub Actions.)

## Remaining limitations
* ⚠️ The old password stays in the **git history**. Change it on the database server, and anywhere else it was reused.
* No authentication: anyone who can reach the app can edit users.
* Plain JDBC is kept on purpose (it is the course topic). Spring's `JdbcTemplate` or JPA would remove the boilerplate.
