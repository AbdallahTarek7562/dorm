# Dorm API (05-dorm)

Java Spring Boot REST API for the student dorm project: buildings, rooms and students,
with full CRUD for each entity, moving a student to another room, a free-rooms filter,
and rooms-by-building / students-by-room queries.

The database schema, seed data and ERD come from the course repository
(`project/05-dorm`); see `database/`.

## Stack

- Java 21, Spring Boot 4.1.2
- Spring Web MVC, Spring Data JPA (Hibernate), Bean Validation
- PostgreSQL
- springdoc-openapi (Swagger UI)

## Database setup

See `database/SETUP.md`. In short, create the user and database in pgAdmin:

```sql
CREATE USER dorm WITH PASSWORD 'dorm';
CREATE DATABASE dorm OWNER dorm;
```

then run `database/schema.sql` once on the `dorm` database while logged in as `dorm`.

## Run

```bash
./mvnw spring-boot:run
```

The app runs on port **8080** with `spring.jpa.hibernate.ddl-auto=validate`, so it refuses
to start if an entity does not match its table.

- API base: `http://localhost:8080/api`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

## Endpoints

| Method | Path | Notes |
| --- | --- | --- |
| GET | `/api/buildings` | |
| GET | `/api/buildings/{id}` | 404 if missing |
| POST | `/api/buildings` | 201; name required, floors 1–20 |
| PUT | `/api/buildings/{id}` | |
| DELETE | `/api/buildings/{id}` | 204; still has rooms → 409 |
| GET | `/api/buildings/{id}/rooms` | 404 if building missing |
| GET | `/api/rooms` | every room with `occupiedBeds` and `freeBeds` |
| GET | `/api/rooms?free=true` | only rooms with at least one free bed |
| GET | `/api/rooms/{id}` | 404 if missing |
| POST | `/api/rooms` | 201; body has `buildingId`; beds 1–6 |
| PUT | `/api/rooms/{id}` | |
| DELETE | `/api/rooms/{id}` | 204; still has students → 409 |
| GET | `/api/rooms/{id}/students` | 404 if room missing |
| GET | `/api/students` | includes room number and building name |
| GET | `/api/students/{id}` | 404 if missing |
| POST | `/api/students` | 201; body has `roomId`; universityId is 8 digits |
| PUT | `/api/students/{id}` | |
| PUT | `/api/students/{id}/room` | move to another room, body `{ "roomId": 2 }` |
| DELETE | `/api/students/{id}` | 204 |

Errors return a JSON body with `status`, `error`, `message`, `fields`
(for validation errors) and `timestamp`. An id for another table that does not exist
(`buildingId`, `roomId`) returns 404.

## Business rules (409)

1. A room cannot hold more students than its beds — checked when adding a student,
   when moving one, and when a student's room changes in a normal update.
2. A room's beds cannot be reduced below the number of students living in it.
3. Moving a student to the room they already live in is rejected.
4. No two students share the same university id.
5. No two rooms share the same number (case-insensitive).

**Computed:** every room response has `occupiedBeds` (`countByRoomId`) and
`freeBeds` = `beds − occupiedBeds`.

## Testing the API

Import `postman_collection.json` into Postman (variable `baseUrl` = `http://localhost:8080`).
It has every endpoint plus an error case for each, grouped as Buildings, Rooms, Students,
Business rules and Cleanup, and each request checks its expected status code.

Run the whole collection in order with the Collection Runner on a freshly loaded
database: the requests save the ids of the rows they create and the cleanup folder
deletes them at the end, so the collection can be run again.
