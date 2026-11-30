# Task Manager REST API

A backend REST API where users register, log in, and manage their own tasks. Built with Java and Spring Boot as a learning project.

**Live demo:** coming soon

## Tech stack

- Java 21, Spring Boot 4
- Spring Security with JWT login
- PostgreSQL with Spring Data JPA / Hibernate
- JUnit 5, Mockito, MockMvc (tests run on an H2 in-memory database)
- Docker and Docker Compose

## Features

- Register and log in; passwords are hashed with BCrypt
- JWT tokens: the user is read from the token, never from the request body
- Full CRUD for tasks
- Each user can only see and change their own tasks (someone else's task returns 404)
- Input validation and clean JSON error responses
- 16 automated tests (unit and integration)

## API endpoints

| Method | Path | Needs token | What it does |
|--------|------|-------------|--------------|
| POST | /users | No | Register |
| POST | /login | No | Log in, returns a token |
| GET | /tasks | Yes | List my tasks |
| GET | /tasks/{id} | Yes | Get one of my tasks |
| POST | /tasks | Yes | Create a task |
| PUT | /tasks/{id} | Yes | Update one of my tasks |
| DELETE | /tasks/{id} | Yes | Delete one of my tasks |

## Settings (environment variables)

No secrets are stored in the code. The app reads two environment variables:

- `DB_PASSWORD`: the PostgreSQL password
- `JWT_SECRET`: a long random text (at least 32 characters, no spaces) used to sign tokens

## Run with Docker Compose

1. Install Docker Desktop and Java 21.
2. Create a file named `.env` in the project root:

```
DB_PASSWORD=choose_a_password
JWT_SECRET=choose_a_long_random_text_32_chars_or_more
```

3. Build the jar, then start the app and database:

```
.\mvnw.cmd clean package
docker compose up --build
```

The API is then at http://localhost:8081.

## Example requests

Register and log in:

```
curl -X POST http://localhost:8081/users -H "Content-Type: application/json" -d "{\"username\":\"carol\",\"password\":\"test123\"}"
curl -X POST http://localhost:8081/login -H "Content-Type: application/json" -d "{\"username\":\"carol\",\"password\":\"test123\"}"
```

Use the token from the login reply:

```
curl http://localhost:8081/tasks -H "Authorization: Bearer YOUR_TOKEN"
```

## Run the tests

```
.\mvnw.cmd test
```

## Notes

- `ddl-auto=update` is used for learning. A production app would use database migrations (for example Flyway).
- Planned next: Swagger/OpenAPI docs, pagination, deployment.