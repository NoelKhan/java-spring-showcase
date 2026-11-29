# Java Spring Boot Full-Stack Showcase

A task management system built with Spring Boot and React, plus a few Python scripts that
illustrate JVM and Spring performance topics.

## What's here

| Folder                                                | What it is                                                                                                                    |
| ----------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------- |
| [`02-task-management/`](02-task-management/README.md) | Spring Boot 3.5 (Java 21) REST API with JWT auth and PostgreSQL, and a React + TypeScript front end. Runs with Docker Compose |
| `analytics/`, `python-analysis/`                      | Standalone Python charts on JVM, startup and query performance. They plot **simulated** data, not measurements                |

## Quick start

```bash
cd 02-task-management
cp .env.example .env
docker compose up --build
```

The app is then at http://localhost:3000 and the API docs at http://localhost:8080/swagger-ui.html.

For running the back end and front end outside Docker, see the
[task manager's README](02-task-management/README.md).

## Tests

```bash
cd 02-task-management/backend && mvn verify
```

```bash
cd 02-task-management/frontend && npm ci && npm run lint && npm run build
```

## Ideas not built yet

The numbering leaves room for these; none of them exists in this repository.

- E-commerce microservices (Spring Cloud gateway, discovery, messaging)
- Real-time chat (WebSocket/STOMP)
- Banking transactions (Spring Batch, concurrency control)
- Booking, inventory, job portal and learning management systems

## License

[MIT](LICENSE)
