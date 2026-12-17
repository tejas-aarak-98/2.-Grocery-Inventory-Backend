# Shared Grocery Inventory - Backend

Spring Boot 3 (Java 17) + Spring Security (JWT) + Spring Data JPA + MySQL.

## Run locally
```bash
export DB_URL="jdbc:mysql://localhost:3306/grocery?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true"
export DB_USERNAME=root
export DB_PASSWORD=yourpassword
export JWT_SECRET="a-long-random-secret-with-at-least-32-characters"
export ALLOWED_ORIGINS="http://localhost:5173"
mvn spring-boot:run
```
Tables are created automatically on first start (`DDL_AUTO=update`).

## Roles
The **first registered user becomes ADMIN**; everyone after is a MEMBER.
Admins can promote/demote via `PUT /api/users/{id}/role`.
Set `REGISTRATION_CODE` to require an invite code at sign-up.

## Endpoints
| Method | Path | Access |
|---|---|---|
| GET | /api/health (`?deep=true` pings DB) | Public |
| POST | /api/auth/register | Public |
| POST | /api/auth/login | Public |
| GET | /api/items?category=&search=&lowStock=true | Any logged-in user |
| POST | /api/items | ADMIN |
| PUT | /api/items/{id} | ADMIN |
| PATCH | /api/items/{id}/quantity  `{ "delta": -0.5 }` | ADMIN, MEMBER |
| DELETE | /api/items/{id} | ADMIN |
| GET | /api/logs (latest 50) | Any logged-in user |
| GET | /api/users | ADMIN |
| DELETE | /api/users/{id} | ADMIN |
| PUT | /api/users/{id}/role  `{ "role": "ADMIN" }` | ADMIN |

## Docker
```bash
docker build -t grocery-backend .
docker run -p 8080:8080 --env-file .env grocery-backend
```
