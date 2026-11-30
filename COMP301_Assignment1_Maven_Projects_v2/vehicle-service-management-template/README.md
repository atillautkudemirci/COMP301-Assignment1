# COMP 301 - Assignment 1

## Vehicle Service Management

A Spring Boot application for managing customers,
vehicles and service appointments using synchronous
microservice communication.

## Technologies

- Java 21
- Spring Boot 4.2.0
- Maven
- Spring Web
- Spring Data JPA
- Spring RestClient
- H2 Database
- Lombok
- Postman

## Running the Application

1. Open both Maven projects in IntelliJ IDEA.
2. Configure Java 21 as the Project SDK.
3. Start PartsInventoryApplication on port 8081.
4. Start VehicleServiceApplication on port 8080.
5. Keep both applications running during testing.

Alternatively, run the following command in each
service directory:

mvn spring-boot:run

Docker is not required.

## H2 Database Console

URL: http://localhost:8080/h2-console

JDBC URL: jdbc:h2:mem:vehiclesdb

Username: sa

Password: Leave empty.

The database contains four tables: CUSTOMER, VEHICLE,
SERVICE_APPOINTMENT and APPOINTMENT_ITEM.

Data is stored in memory during application execution.

## API Testing with Postman

Base URL: http://localhost:8080

For POST requests, select Body, raw and JSON.

### 1. Register Customer

POST /api/customers

```json
{
"fullName": "Test Customer",
"email": "test@example.com",
"phone": "05551234567"
}
```

Expected: 201 Created.

### 2. Register Vehicle

POST /api/customers/1/vehicles

```json
{
"plateNumber": "34ABC123",
"brand": "Toyota",
"model": "Corolla",
"productionYear": 2022
}
```

Expected: 201 Created.

### 3. List Customer Vehicles

GET /api/customers/1/vehicles

Expected: 200 OK.

### 4. Create Appointment

POST /api/appointments

```json
{
"customerId": 1,
"vehicleId": 1,
"appointmentDate": "2026-12-15",
"items": [
{
"description": "Oil filter replacement",
"partId": 101,
"quantity": 2
}
]
}
```

Expected: 201 Created.
Estimated total: 500.00.

Use the actual IDs returned by the previous requests.

### 5. Insufficient Stock

Repeat the appointment request with quantity 9999.

Expected: 409 Conflict.

### 6. Unknown Part

Repeat the appointment request with partId 999999
and quantity 1.

Expected: 404 Not Found.

### 7. Inventory Service Unavailable

Stop PartsInventoryApplication and submit a valid
appointment request.

Expected: 503 Service Unavailable.

Restart the inventory service after testing.

### 8. Repository Queries

GET /api/customers/1/appointments

GET /api/vehicles/1/appointments

GET /api/customers/1/appointments/total

GET /api/appointments?status=PENDING&date=2026-01-01

Expected: 200 OK.

### Appointment Details

GET /api/appointments/1

Expected: 200 OK.

### Invalid Request

Submit an appointment with quantity 0.

Expected: 400 Bad Request.

## Architecture

- Controller: REST API endpoints
- Service: Business logic
- Repository: JPQL and Named Queries
- Entity: JPA relationships
- Client: Synchronous inventory communication

Centralized exception handling is implemented using
RestControllerAdvice.

Part prices and availability are retrieved from the
Parts Inventory Service. Appointment totals are
calculated on the server.