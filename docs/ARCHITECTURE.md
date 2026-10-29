# Salary Management System — Architecture

## 1. Architecture Overview

The Salary Management System will use a client-server architecture with a separate frontend, backend REST API, and relational database.

```text
┌──────────────────────────────┐
│       Angular Frontend       │
│                              │
│ Dashboard                    │
│ Employee Management          │
│ Search / Filter / Pagination │
└──────────────┬───────────────┘
               │
               │ REST / JSON
               ▼
┌──────────────────────────────┐
│     Spring Boot Backend      │
│                              │
│ Controller Layer             │
│ Service Layer                │
│ Repository Layer             │
│ Validation / Error Handling  │
└──────────────┬───────────────┘
               │
               │ JPA / Hibernate
               ▼
┌──────────────────────────────┐
│         PostgreSQL           │
│                              │
│ Employees                    │
│ Salary Data                  │
└──────────────────────────────┘
```

## 2. Technology Stack

### Frontend

- Angular
- TypeScript
- Angular Material
- HTML/CSS
- RxJS

Angular provides a structured component-based architecture suitable for building the HR management interface.

Angular Material will provide accessible and reusable UI components such as tables, forms, dialogs, pagination, and notifications.

### Backend

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Jakarta Bean Validation
- Maven

Spring Boot provides a simple and maintainable approach for exposing REST APIs and implementing the application's business logic.

### Database

- PostgreSQL

A relational database is appropriate because employee and salary information is structured and benefits from validation, constraints, indexing, filtering, sorting, and aggregation.

### Testing

Backend:

- JUnit 5
- Mockito
- Spring Boot Test

Frontend:

- Angular testing utilities

Tests will focus primarily on business rules and important API behavior.

## 3. Backend Architecture

The backend will follow a layered structure.

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
Database
```

### Controller Layer

Responsible for:

- Receiving HTTP requests.
- Validating request data.
- Calling the appropriate service.
- Returning HTTP responses.

Controllers should remain thin and should not contain business logic.

### Service Layer

Responsible for:

- Employee management business rules.
- Salary-related business logic.
- Salary analytics.
- Coordinating repository operations.

This layer will contain the core application behavior and will be the primary focus of unit testing.

### Repository Layer

Responsible for:

- Database access.
- Employee queries.
- Pagination.
- Filtering.
- Sorting.
- Aggregate salary queries where appropriate.

Spring Data JPA will be used to keep persistence code simple and maintainable.

## 4. Proposed Domain Model

The initial Employee model will contain:

```text
Employee
--------
id
employeeId
name
department
jobTitle
country
salary
currency
```

`id` will be the internal database identifier.

`employeeId` will be the human-readable unique employee identifier used by HR.

Salary will use a decimal numeric representation rather than floating-point arithmetic to avoid monetary precision problems.

Currency will be stored separately from the salary amount.

## 5. REST API Design

The backend will expose REST APIs under:

```text
/api/v1
```

Initial endpoints:

```text
GET    /api/v1/employees
GET    /api/v1/employees/{id}
POST   /api/v1/employees
PUT    /api/v1/employees/{id}
DELETE /api/v1/employees/{id}

GET    /api/v1/salary-analytics/summary
GET    /api/v1/salary-analytics/by-department
GET    /api/v1/salary-analytics/by-country
```

The employee listing endpoint will support server-side:

- Pagination
- Search
- Filtering
- Sorting

Example:

```text
GET /api/v1/employees?page=0&size=20&department=Engineering&country=India&sort=salary,desc
```

## 6. Handling 10,000 Employees

The application will not load all 10,000 employee records into the browser.

Employee lists will use server-side pagination.

Filtering and sorting will also be performed by the backend/database.

Database indexes will be considered for commonly searched or filtered fields such as:

- employee ID
- department
- country

A seed process will generate 10,000 employee records for development and assessment.

## 7. Multi-Currency Salary Handling

Employees may belong to different countries and have salaries in different currencies.

The initial application will store:

```text
salary amount + currency
```

For example:

```text
950000 INR
75000 USD
65000 GBP
```

The application will not add salaries from different currencies together and present the result as a single meaningful payroll value without currency conversion.

Where monetary analytics involve multiple currencies, results will be grouped by currency where necessary.

Automatic currency conversion is outside the initial scope because no exchange-rate source or conversion requirements were specified.

## 8. Validation

Backend validation will enforce important rules including:

- Employee ID is required and unique.
- Name is required.
- Department is required.
- Country is required.
- Salary must be greater than zero.
- Currency is required.

Validation will be enforced on the backend even when similar validation exists in the Angular frontend.

## 9. Error Handling

A centralized exception-handling mechanism will provide consistent API errors.

Example response:

```json
{
  "status": 404,
  "message": "Employee not found"
}
```

Expected errors include:

- Employee not found.
- Duplicate employee ID.
- Invalid request data.
- Invalid salary.
- Unexpected server errors.

The Angular application will translate API failures into understandable messages for the HR Manager.

## 10. Architectural Decision: Modular Monolith

The backend will initially be implemented as a single Spring Boot application rather than multiple microservices.

For approximately 10,000 employees and the current feature set, microservices would introduce additional deployment, networking, monitoring, testing, and operational complexity without a demonstrated requirement.

A modular monolith provides:

- Simpler development.
- Easier testing.
- Easier deployment.
- Clear separation of responsibilities.
- Lower operational complexity.

The application can be separated into independent services in the future if scale, team structure, deployment independence, or domain complexity requires it.

## 11. Security

Authentication and authorization are intentionally outside the initial implementation scope because the assessment does not define identity providers, user accounts, or role requirements.

In a production HR system, salary information is sensitive and authentication, authorization, audit logging, encryption, and appropriate access controls would be essential.

## 12. Deployment

The frontend, backend, and database will be independently configurable for deployment.

Environment-specific configuration such as database credentials and API URLs will not be hard-coded into source code.

Docker may be used to provide a reproducible local development environment.

The final application will be deployed and accompanied by a video demonstration as required by the assessment.

## 13. Key Engineering Principles

The implementation will prioritize:

- Simplicity over unnecessary complexity.
- Clear separation of responsibilities.
- Maintainability and readability.
- Testable business logic.
- Efficient handling of 10,000 employee records.
- Consistent validation and error handling.
- Incremental development with meaningful Git commits.
- Intentional use of AI with human review of generated suggestions.