# Customer CRUD API

Spring Boot REST API for customer CRUD operations.

Uses:

- Spring Boot
- PostgreSQL
- Redis cache
- Maven
- Java 17

## Requirements

- Java 17
- PostgreSQL
- Redis

## Start Services

```bash
brew services start postgresql@16
brew services start redis
```

Check services:

```bash
pg_isready -h localhost -p 5432
redis-cli ping
```

Redis should return:

```text
PONG
```

## Database

Create database if needed:

```bash
createdb customer_crud_db
```

## Run App

```bash
sdk use java 17.0.19-amzn
./mvnw spring-boot:run
```

Base URL:

```text
http://localhost:8080
```

## APIs

```text
POST   /api/customers
GET    /api/customers
GET    /api/customers/{id}
PUT    /api/customers
DELETE /api/customers/{id}
```

## Dummy Data

The app creates 1000 dummy customers on startup.

Example emails:

```text
dummy.customer.1@example.com
dummy.customer.1000@example.com
```

Restarting the app will not create duplicates.

## Redis Cache

Cached APIs:

```text
GET /api/customers
GET /api/customers/{id}
```

Cache is cleared after create, update, and delete.

Cache key prefix:

```text
customer-crud-api:v3:
```

## Project Structure

```text
src/main/java/com/example/customercrudapi/
├── CustomerCrudApiApplication.java
├── config/
│   └── CorsConfig.java
├── customer/
│   ├── Customer.java
│   ├── CustomerController.java
│   ├── CustomerService.java
│   ├── CustomerRepository.java
│   ├── CustomerCacheService.java
│   ├── CustomerDataSeeder.java
│   ├── CustomerRequest.java
│   ├── CustomerUpdateRequest.java
│   └── CustomerResponse.java
└── exception/
    ├── ApiError.java
    ├── GlobalExceptionHandler.java
    ├── ResourceNotFoundException.java
    └── DuplicateResourceException.java
```