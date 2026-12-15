# Manufacturing Backend

Backend services for authentication, planning, production, quality, and dispatch workflows.

## Proposed service structure

```text
server/
├── auth-service/
│   └── src/
│       ├── main/java/
│       ├── main/resources/
│       └── test/java/
├── planning-service/
│   └── src/
│       ├── main/java/
│       ├── main/resources/
│       └── test/java/
└── production-service/
    └── src/
        ├── main/java/
        ├── main/resources/
        └── test/java/
```

## Ownership

- `auth-service`: users, login, roles, password security, and authorization.
- `planning-service`: customer orders, production plans, allocations, dispatch, and planning dashboards.
- `production-service`: machines, shifts, output entries, material consumption, inspection, and quality summaries.

Add service package trees, Maven/Gradle builds, configuration, and database migrations only when implementing each service.
