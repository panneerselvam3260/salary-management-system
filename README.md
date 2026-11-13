# Salary Management System

Employee Salary Management System — Incubyte Engineering Assessment.

## Live application

- **Frontend:** [salary-management-system](https://salary-management-system-gu0gal7ul-panneerselvam3260.vercel.app)
- **Backend health:** [GET /healthz](https://salary-management-system-jutw.onrender.com/healthz) — returns `{"status":"UP"}` when the backend is available.

## Overview

This application provides an employee directory and salary dashboard. Users can browse, search, filter, sort, create, update, and delete employee records. The dashboard shows salary summaries and salary groupings by department and country, keeping amounts grouped by currency.

## Technology stack

- **Frontend:** Angular 21, TypeScript, RxJS, HTML, and SCSS
- **Backend:** Java 17, Spring Boot, Spring Web MVC, Spring Data JPA, and Jakarta Bean Validation
- **Database:** PostgreSQL with Hibernate/JPA; the deployed application uses Neon PostgreSQL
- **Build and deployment:** Maven Wrapper, npm, Docker, Render, and Vercel
- **Tests:** Spring Boot/JUnit tests and Angular CLI unit tests

## Architecture

The frontend calls a versioned JSON REST API. The Spring Boot backend separates HTTP controllers, services, and JPA repositories; PostgreSQL stores employee records and supports the dashboard aggregations.

```text
Angular frontend (Vercel)
          │ REST / JSON
          ▼
Spring Boot API (Render)
  controllers → services → repositories
          │ JPA / Hibernate
          ▼
PostgreSQL (Neon in deployment)
```

## Features

- Employee create, read, update, and delete operations
- Server-side employee pagination, search, filtering, and sorting
- Salary summaries and breakdowns by department and country, grouped by currency
- Optional sample-data seeding up to 10,000 employees
- Request validation in the backend

## Database and configuration

The deployed backend connects to Neon PostgreSQL. Database credentials are provided through the deployment environment and are intentionally not included in this repository documentation. Never commit database credentials or other secrets.

The backend reads these environment variables:

| Variable | Purpose |
| --- | --- |
| `DB_URL` | JDBC PostgreSQL connection URL. Defaults locally to `jdbc:postgresql://localhost:5432/salary_management`. |
| `DB_USERNAME` | Database username. |
| `DB_PASSWORD` | Database password. |
| `POSTGRES_USER` | Local Compose database username; set it to the same value as `DB_USERNAME`. |
| `POSTGRES_PASSWORD` | Local Compose database password; set it to the same value as `DB_PASSWORD`. |
| `PORT` | HTTP port; defaults to `8080`. |
| `APP_SEED_ENABLED` | Enables sample employee seeding; defaults to `true`. Set to `false` when seeding is not wanted. |
| `CORS_ALLOWED_ORIGIN` | Allowed browser origin for `/api/**`; defaults to `http://localhost:4200`. Set this to the deployed frontend origin in Render. |

The Angular frontend uses `frontend/src/environments/environment.ts` for local development and `environment.prod.ts` for production. The production API URL is selected at build time; it is not a runtime environment variable.

## Run locally

Requirements: Java 17, Docker with Compose, Node.js/npm, and network access to install project dependencies.

### 1. Start PostgreSQL and the backend

The included Compose file starts PostgreSQL 17. Set local database credentials in your shell first; use the same username and password for the Compose variables and the backend variables. The values below are placeholders—choose your own locally and do not commit them.

**PowerShell:**

```powershell
$env:POSTGRES_USER = "<local-user>"
$env:POSTGRES_PASSWORD = "<local-password>"
$env:DB_USERNAME = $env:POSTGRES_USER
$env:DB_PASSWORD = $env:POSTGRES_PASSWORD
Set-Location backend
docker compose up -d postgres
.\mvnw.cmd spring-boot:run
```

**macOS/Linux shell:**

```bash
export POSTGRES_USER="<local-user>"
export POSTGRES_PASSWORD="<local-password>"
export DB_USERNAME="$POSTGRES_USER"
export DB_PASSWORD="$POSTGRES_PASSWORD"
cd backend
docker compose up -d postgres
./mvnw spring-boot:run
```

The backend starts at `http://localhost:8080`. `DB_URL` may be set if PostgreSQL is running at a different address. With the default `APP_SEED_ENABLED=true`, the application fills a fresh database with sample records up to 10,000 employees.

### 2. Start the Angular frontend

In another terminal, from the repository root:

```bash
cd frontend
npm ci
npm start
```

Open [http://localhost:4200](http://localhost:4200). The local Angular environment points to `http://localhost:8080`.

## API

The API base path is `/api/v1`.

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/api/v1/employees` | List employees. Supports `page`, `size`, `search`, `department`, `country`, `sortBy`, and `sortDirection` query parameters. Defaults: page `0`, size `20`, sort by `name` ascending. Search covers employee ID, name, department, job title, and country. |
| `GET` | `/api/v1/employees/{id}` | Get one employee. |
| `POST` | `/api/v1/employees` | Create an employee. |
| `PUT` | `/api/v1/employees/{id}` | Update an employee. |
| `DELETE` | `/api/v1/employees/{id}` | Delete an employee. |
| `GET` | `/api/v1/salary-analytics/summary` | Get salary summary statistics grouped by currency. |
| `GET` | `/api/v1/salary-analytics/by-department` | Get salary statistics grouped by department and currency. |
| `GET` | `/api/v1/salary-analytics/by-country` | Get salary statistics grouped by country and currency. |
| `GET` | `/healthz` | Health check; returns `{"status":"UP"}`. |

For local requests, prepend `http://localhost:8080`. The deployed API base URL is `https://salary-management-system-jutw.onrender.com`.

## Test and build

Run backend tests and build from `backend`:

```bash
./mvnw test
./mvnw clean package
```

On Windows, use `mvnw.cmd test` and `mvnw.cmd clean package`.

Run frontend unit tests and create a production build from `frontend`:

```bash
npm ci
npm test
npm run build
```

## Deployment

- **Backend on Render:** Deploy the backend with `backend/Dockerfile`. Configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in Render using the Neon PostgreSQL connection details, and set `CORS_ALLOWED_ORIGIN` to the deployed frontend origin. The server reads Render's `PORT` value and falls back to `8080`. Keep credential values in Render's environment settings, not in source control.
- **Frontend on Vercel:** Set the project root to `frontend` and build with the existing npm scripts (`npm ci` and `npm run build`). `frontend/vercel.json` includes the SPA route rewrite. The production Angular environment points to the Render API URL above.
