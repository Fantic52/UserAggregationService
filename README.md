## Overview

Aggregates user data from multiple PostgreSQL databases with optional filtering and pagination. Exposes a REST API with
Swagger documentation.

### The main idea of some implementation

The main goal of this implementation was to retrieve all user data from multiple databases efficiently in memory,
without relying on external tools like Elasticsearch or any specialized multi-database search libraries.
The service queries each database directly, fetches the results, and merges them in memory.
This approach avoids introducing additional dependencies and keeps the solution simple and performant for moderate-sized
datasets.

Limitation: Because all merging happens in memory, global sorting across multiple databases is not implemented. Sorting
is only applied locally per database query.

In short: the solution prioritizes simplicity and efficiency over advanced search features.

### Endpoints

- GET /users – returns paginated users with optional filters: page, size, name, surname, username.

### Run

- docker-compose up -d
- ./gradlew bootRun
- ./gradlew test