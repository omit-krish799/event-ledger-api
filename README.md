# Event Ledger API

A reliable, scalable Event Ledger API built using **Java & Spring Boot 3.x** designed to parse real-time transaction event streams with absolute validation, structural out-of-order tolerance, and atomic idempotency guards.

## Features Included
- **Idempotency Logic**: Guarded by database unique key constraints handling duplicate payloads safely.
- **Out-of-Order Execution**: Balances compile cleanly, and query histories format linearly based on chronological order.
- **Validation Blocks**: Invalid transaction shapes, negative parameters, or unmapped enums trigger a explicit `400 Bad Request`.
- **Bonus Capabilities Added**:
    - Full API Documentation via Swagger/OpenAPI UI.
    - Pagination mechanics attached natively via API params.
    - Race condition thread safety tested under extreme load profiles.
    - Docker Containerization layer.

## Quick Start Requirements
- Java 17 or higher Installed
- Maven 3.x Installed
- Docker Engine (Optional for container setup)

## Execution & Running Locally

### 1. Build and Run via Maven Command Line:
```bash
mvn clean spring-boot:run