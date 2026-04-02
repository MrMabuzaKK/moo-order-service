# Order Service

A Spring Boot microservice for managing customer orders with integration to an inventory service.

## Overview

This service provides REST APIs for creating and retrieving orders. It integrates with the Inventory Service to validate product availability and reserve stock before confirming orders.

## Features

- ✅ Create orders with automatic stock validation and reservation
- ✅ Retrieve order details by ID
- ✅ Comprehensive error handling with proper HTTP status codes
- ✅ Request validation
- ✅ H2 in-memory database for order persistence
- ✅ RESTful API design

## Technology Stack

- **Java 25**
- **Spring Boot 4.0.4**
- **Spring Data JPA**
- **H2 Database**
- **Maven**

## Prerequisites

- Java 25 (OpenJDK recommended)
- Maven 3.9+
- Inventory Service running on port 8081

## Getting Started

### 1. Start the Inventory Service

First, ensure the inventory service is running:
```bash
cd ../inventory-service
./mvnw spring-boot:run
```

Verify it's running:
```bash
curl http://localhost:8081/inventory/BUSINESSCARD
```

### 2. Start the Order Service

```bash
cd order-service
./mvnw spring-boot:run
```

The service will start on port 8080.

## API Endpoints

### Create Order

Creates a new order after validating product availability and reserving stock.

**Request:**
```http
POST /orders
Content-Type: application/json

{
  "productId": "BUSINESSCARD",
  "quantity": 2,
  "customerId": "cust-123"
}
```

**Success Response (201 Created):**
```json
{
  "orderId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "customerId": "cust-123",
  "productId": "BUSINESSCARD",
  "quantity": 2,
  "status": "CONFIRMED",
  "createdAt": "2026-04-02T10:00:00Z"
}
```

**Error Responses:**
- `400 Bad Request` - Invalid request body or validation errors
- `404 Not Found` - Product does not exist
- `409 Conflict` - Insufficient stock available
- `503 Service Unavailable` - Inventory service unreachable

### Get Order

Retrieves an existing order by ID.

**Request:**
```http
GET /orders/{orderId}
```

**Success Response (200 OK):**
```json
{
  "orderId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "customerId": "cust-123",
  "productId": "BUSINESSCARD",
  "quantity": 2,
  "status": "CONFIRMED",
  "createdAt": "2026-04-02T10:00:00Z"
}
```

**Error Response:**
- `404 Not Found` - Order does not exist

## Example Usage

### Successful Order Creation
```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "productId": "BUSINESSCARD",
    "quantity": 2,
    "customerId": "cust-123"
  }'
```

### Retrieve Order
```bash
curl http://localhost:8080/orders/a1b2c3d4-e5f6-7890-abcd-ef1234567890
```

### Error Cases

**Invalid Product:**
```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "productId": "INVALID",
    "quantity": 2,
    "customerId": "cust-123"
  }'
# Response: 404 - {"error":"Product not found: INVALID"}
```

**Insufficient Stock:**
```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "productId": "PEN",
    "quantity": 100,
    "customerId": "cust-123"
  }'
# Response: 409 - {"error":"Insufficient stock for product: PEN"}
```

**Missing Required Fields:**
```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "productId": "BUSINESSCARD",
    "customerId": "cust-123"
  }'
# Response: 400 - {"quantity":"Quantity is required"}
```

## Project Structure

```
order-service/
├── src/
│   ├── main/
│   │   ├── java/com/moo/orders/
│   │   │   ├── client/
│   │   │   │   └── InventoryClient.java
│   │   │   ├── config/
│   │   │   │   └── RestTemplateConfig.java
│   │   │   ├── controller/
│   │   │   │   └── OrderController.java
│   │   │   ├── dto/
│   │   │   │   ├── CreateOrderRequest.java
│   │   │   │   ├── OrderResponse.java
│   │   │   │   ├── InventoryProductResponse.java
│   │   │   │   ├── ReserveStockRequest.java
│   │   │   │   └── ReserveStockResponse.java
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── InsufficientStockException.java
│   │   │   │   ├── InventoryServiceException.java
│   │   │   │   ├── OrderNotFoundException.java
│   │   │   │   └── ProductNotFoundException.java
│   │   │   ├── model/
│   │   │   │   ├── Order.java
│   │   │   │   └── OrderStatus.java
│   │   │   ├── repository/
│   │   │   │   └── OrderRepository.java
│   │   │   ├── service/
│   │   │   │   └── OrderService.java
│   │   │   └── OrderServiceApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/moo/orders/
│           └── OrderServiceApplicationTest.java
├── pom.xml
└── README.md
```

## Configuration

The service can be configured via `application.properties`:

```properties
# Server Configuration
server.port=8080

# Database Configuration
spring.datasource.url=jdbc:h2:mem:orders
spring.jpa.hibernate.ddl-auto=create-drop

# Inventory Service URL
inventory.service.url=http://localhost:8081
```

## Business Logic

1. **Order Creation Flow:**
   - Validate request body (product ID, quantity, customer ID)
   - Check if product exists in inventory service
   - Attempt to reserve requested quantity
   - If successful, persist order to database
   - Return order details with CONFIRMED status

2. **Error Handling:**
   - Product validation failures return 404
   - Stock reservation failures return 409
   - Network/timeout issues return 503
   - Validation errors return 400

## Testing

Run the application tests:
```bash
./mvnw test
```

## Author

Technical Test Implementation - Order Processing Microservice
