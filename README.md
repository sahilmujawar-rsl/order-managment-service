# Order Management Service

This project is a Spring Boot-based order management service built with Java and Gradle. It provides a small but realistic backend for creating, retrieving, updating, and cancelling orders. The application uses in-memory storage so it can run locally without external infrastructure.

## Project overview

The service exposes a REST API for managing customer orders. Each order includes the customer identifier, product name, quantity, unit price, total price, status, and timestamps for creation and update operations. The total price is calculated by the business layer rather than accepted blindly from the client.

## Technology stack

- Java 21
- Spring Boot 3.3.3
- Gradle
- JUnit 5
- Spring Web and Validation
- H2 in-memory database

## Prerequisites

- Java 21 or later
- Git
- macOS

The project intentionally uses the Gradle Wrapper, so there is no requirement to install Gradle globally.

## Running the application

Use Bazel to run the application from a macOS shell:

```bash
bazel run //:order_management_service
```

## Running tests

```bash
bazel test //:order_management_service_tests
```

## Building the application

```bash
bazel build //:order_management_service
```

## API documentation

### Create an order

Request:

```http
POST /api/orders
Content-Type: application/json
```

```json
{
  "customerId": "CUST-1001",
  "productName": "Laptop",
  "quantity": 2,
  "unitPrice": 1250.00
}
```

Response:

```json
{
  "id": 1,
  "customerId": "CUST-1001",
  "productName": "Laptop",
  "quantity": 2,
  "unitPrice": 1250.00,
  "totalPrice": 2500.00,
  "status": "CREATED",
  "createdAt": "2026-08-17T10:00:00Z",
  "updatedAt": "2026-08-17T10:00:00Z"
}
```

### Retrieve an order by ID

```http
GET /api/orders/1
```

### Retrieve all orders

```http
GET /api/orders
```

### Update an order

```http
PUT /api/orders/1
Content-Type: application/json
```

```json
{
  "customerId": "CUST-1001",
  "productName": "Gaming Laptop",
  "quantity": 1,
  "unitPrice": 1600.00
}
```

### Cancel an order

```http
DELETE /api/orders/1
```

Returns HTTP 204 No Content when the order is cancelled successfully.

## Assignment context

This repository is the starting Gradle-based application for a build-system migration assessment. Candidates are expected to migrate the project from Gradle to Bazel while preserving the application's behavior and API contracts.

The code intentionally remains focused on a realistic Spring Boot service without introducing external infrastructure or advanced distributed-system concerns.
