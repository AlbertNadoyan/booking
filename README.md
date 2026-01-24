# Booking System (Test Task Spribe OÜ)

## Description
This is a **Unit Booking System** with a REST API.  
Users can:
- Create units (Unit)
- Search units with filters and by dates
- Book units
- Pay for bookings
- Cancel bookings
- Check unit availability
- See the total number of available units (cached in Redis)

## Tech Stack
- Java 21
- Spring Boot 3.3.2
- Spring Data JPA + PostgreSQL
- Liquibase (database migrations)
- Redis (caching available units count)
- Springdoc OpenAPI / Swagger
- TaskScheduler (automatic booking cancellation)
- JUnit 5, Spring Test (unit & integration tests)
- Gradle
- Docker / Docker Compose

## OpenAPI specification is generated automatically by Springdoc:
- http://localhost:8080/v3/api-docs
- http://localhost:8080/v3/api-docs.yaml


## Git
- https://github.com/AlbertNadoyan/booking

## Running the Project
1. Install Docker and Docker Compose
2. Start PostgreSQL and Redis:
```bash
docker-compose up -d



