# Task Management Service

RESTful API for creating, managing, and prioritizing tasks.

## Tech Stack
- Java 17+ (tested with Java 21)
- Spring Boot 3.x
- H2 in-memory database
- Maven

## Run the application
```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8080`.
H2 console: `http://localhost:8080/h2-console`  
JDBC URL: `jdbc:h2:mem:taskdb` (user `user`, password `password`)

## Run tests
```bash
mvn test
```

## API Endpoints
- `POST /tasks`: create a new task (201 Created)
- `GET /tasks`: list all tasks (200 OK)
- `GET /tasks/urgent`: list pending tasks sorted by priority and createdAt (200 OK)
- `PUT /tasks/{id}`: update title/description/priority/status (200 OK)
- `DELETE /tasks/{id}`: delete a task by id (204 No Content)

### Create a task (valid example)
```
POST /tasks
Content-Type: application/json

{
  "title": "Write report",
  "description": "Draft the weekly status update",
  "priority": "HIGH"
}
```

### Request fields
- `title` (required): non-empty string, max 255 chars
- `description` (optional): max 2000 chars
- `priority` (optional): `LOW` | `MEDIUM` | `HIGH` (defaults to `MEDIUM`)
- `status` (optional, update only): `PENDING` | `DONE`

### Response shape (example)
```json
{
  "id": 1,
  "title": "Write report",
  "description": "Draft the weekly status update",
  "priority": "HIGH",
  "status": "PENDING",
  "createdAt": "2026-02-09T12:00:00Z",
  "completedAt": null
}
```

### Mark a task as done
```
PUT /tasks/{id}
Content-Type: application/json

{
  "status": "DONE"
}
```

### Urgent tasks (example)
```
GET /tasks/urgent
```

```json
[
  {
    "id": 3,
    "title": "Pay invoices",
    "description": null,
    "priority": "HIGH",
    "status": "PENDING",
    "createdAt": "2026-02-09T08:00:00Z",
    "completedAt": null
  },
  {
    "id": 4,
    "title": "Schedule team sync",
    "description": "Find a time for next week",
    "priority": "MEDIUM",
    "status": "PENDING",
    "createdAt": "2026-02-09T09:00:00Z",
    "completedAt": null
  }
]
```

### Validation rules
- `title` must be non-empty
- `title` must be unique per calendar day (local date from server clock)

### Timezone note
- "Same calendar day" is based on the server's local time zone (from the application clock).

## Error handling
- `400 Bad Request`: validation errors or invalid input
- `404 Not Found`: task does not exist
- `409 Conflict`: duplicate title on the same calendar day

### Example error response
```json
{
  "message": "Task title already exists for 2026-02-09: Duplicate",
  "timestamp": "2026-02-09T12:00:00Z",
  "path": "/tasks"
}
```

### Example validation error response
```json
{
  "message": "Validation failed",
  "timestamp": "2026-02-09T12:00:00Z",
  "path": "/tasks",
  "errors": {
    "title": "must not be blank"
  }
}
```
