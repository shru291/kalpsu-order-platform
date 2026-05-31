# Kalpsu Order Platform

A production-grade order management system built with Spring Boot + MySQL,
designed to process 10K+ transactions/day with p50 of 200ms and p99 of 500ms.

## Tech Stack
- Java 17
- Spring Boot 3.5.14
- Spring Data JPA + Hibernate
- MySQL 8.0.46
- HikariCP Connection Pool
- Maven

## Architecture
3-tier layered architecture:
- Controller → Service → Repository
- Entities: Customer, Product, Order, OrderItem

## Key Design Decisions
- HikariCP pool-size=20, min-idle=5 for burst absorption
- JOIN FETCH to eliminate N+1 queries
- @Transactional on order placement for atomic stock deduction
- unit_price snapshotted in order_items for immutable order history
- Indexed schema: customer_id, status, created_at on orders table

## API Endpoints

### Products
- POST   /api/products              — Add product
- GET    /api/products              — Get all products
- GET    /api/products/{id}         — Get product by id
- GET    /api/products/category/{c} — Get by category
- PATCH  /api/products/{id}/stock   — Update stock

### Customers
- POST   /api/customers             — Register customer
- GET    /api/customers             — Get all customers
- GET    /api/customers/{id}        — Get customer by id

### Orders
- POST   /api/orders                — Place order
- GET    /api/orders/{id}           — Get order with items
- GET    /api/orders/customer/{id}  — Get orders by customer
- PATCH  /api/orders/{id}/status    — Update order status
- DELETE /api/orders/{id}           — Cancel order

## Setup Instructions

### Prerequisites
- Java 17
- MySQL 8.0+
- Maven

### Database Setup
```sql
CREATE DATABASE order_db CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;
```

### Configuration
Copy `application-template.properties` to `application.properties`
and fill in your MySQL credentials.

### Run
```bash
mvn spring-boot:run
```

### Health Check
GET http://localhost:8080/actuator/health

## Performance Targets
| Metric | Target |
|--------|--------|
| Throughput | 10K+ tx/day |
| p50 latency | 200ms |
| p99 latency | 500ms |
| Connection pool | 20 max, 5 min-idle |