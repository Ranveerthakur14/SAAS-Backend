# BACKEND ARCHITECTURE

## 1. Architecture Type
Layered Architecture (Spring Boot)

## 2. Main Layers

### Controller Layer
- Receives HTTP requests.
- Validates incoming request data.
- Calls the service layer.
- Returns HTTP responses.

### Service Layer
- Contains business logic.
- Handles business rules.
- Performs validations.
- Coordinates repository operations.

### Repository Layer
- Communicates with the database.
- Performs CRUD operations.
- Uses Spring Data JPA.

### Entity Layer
- Represents database tables.
- Defines table relationships.
- Maps Java objects to database records.

### DTO Layer
- Transfers request and response data.
- Prevents direct exposure of entities.
- Controls API response structure.

### Security Layer
- Handles JWT authentication.
- Checks user roles.
- Protects private APIs.
- Enforces access permissions.

## 3. Request Flow

Client
|
v
Security Filter
|
v
Controller
|
v
Service
|
v
Repository
|
v
Database
|
v
Response DTO
|
v
Client

## 4. Suggested Package Structure

src/main/java/com/saas/gym/
|
|-- config/
|-- security/
|-- common/
|   |-- exception/
|   |-- response/
|   |-- util/
|
|-- auth/
|   |-- controller/
|   |-- service/
|   |-- dto/
|
|-- user/
|   |-- controller/
|   |-- service/
|   |-- repository/
|   |-- entity/
|   |-- dto/
|
|-- business/
|-- category/
|-- subscription/
|-- gymplan/
|-- member/
|-- payment/
|-- dashboard/
|-- report/

## 5. Architecture Rules

- Controllers should not contain business logic.
- Services handle business operations.
- Repositories handle database access.
- DTOs should be used for API communication.
- Entities should not be directly exposed.
- Common exception handling should be implemented.
- Tenant authorization must be checked on every protected business operation.
-