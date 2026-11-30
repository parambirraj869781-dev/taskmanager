# Task Manager REST API

A backend REST API where users register, log in, and manage their own tasks. Built with Java and Spring Boot as a learning project.

**Live demo:** https://taskmanager-api-qt72.onrender.com  
*(Hosted on Render's free tier: the server sleeps after 15 minutes of inactivity, so the first request after idle may take up to ~1 minute to wake up. Note: Render's free PostgreSQL database expires 30 days after creation unless recreated or migrated.)*

## Tech stack

- Java 21, Spring Boot 4
- Spring Security with JWT login
- PostgreSQL with Spring Data JPA / Hibernate
- JUnit 5, Mockito, MockMvc (tests run on an H2 in-memory database)
- Docker and Docker Compose (multi-stage build)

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

No secrets are stored in the code. The app reads these environment variables:

- `DB_PASSWORD`: the PostgreSQL password
- `JWT_SECRET`: a long random text (at least 32 characters, no spaces) used to sign tokens
- `PORT`: server port (optional; defaults to `8080`)
- `SPRING_DATASOURCE_URL` / `SPRING_DATASOURCE_USERNAME`: database connection overrides used in cloud deployment

## Run with Docker Compose

1. Install Docker Desktop.
2. Create a file named `.env` in the project root: