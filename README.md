# Student Portal API

This Spring Boot API backs the existing static frontend. It listens on `127.0.0.1:8080`, so the frontend's `/api/students` requests work without changing its API URLs.

## Run locally

Requirements: Java 17 or later and Maven 3.9 or later.

```sh
cd backend
mvn spring-boot:run
```

Student records are stored in the local H2 database at `backend/data/student_portal`. Set `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD` to use another database.

Serve the frontend separately from `frontend/html` (for example, with a local static file server), or open its HTML pages directly. The API accepts browser requests from localhost and file-based frontend origins. It only binds to loopback by default; set `SERVER_ADDRESS` if you intentionally need another bind address.

## API

| Method | Path | Purpose |
| --- | --- | --- |
| `POST` | `/api/students` | Register a student |
| `POST` | `/api/students/login` | Authenticate by Student ID and password; returns `{ "student": ... }` |
| `GET` | `/api/students` | List students |
| `PUT` | `/api/students/{id}` | Update a student's profile |
| `DELETE` | `/api/students/{id}` | Delete a student |

Passwords are stored as BCrypt hashes and are never included in student API responses. Registration requires a password of at least six characters; profile updates preserve the existing password.

The current frontend stores login state in `localStorage` and does not send a server-issued session or token. Accordingly, the list and student-management endpoints are not authenticated. This backend is intended for local development only; add server-side authentication and authorization before exposing it to a network or using real student data.

## Verify

```sh
mvn test
```
# Student-Registration-Portal
