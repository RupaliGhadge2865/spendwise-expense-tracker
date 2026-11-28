# SpendWise – Full Stack Expense Tracker

A full stack personal finance app: **Spring Boot REST API + React (Vite) + MySQL**.
Add expenses, filter and search them, set a monthly budget, and see a monthly dashboard with a
category breakdown, budget usage and change compared with last month. Export any month to CSV.

![SpendWise screenshot](docs/screenshot.png)

## Features

**Backend (Spring Boot)**
- REST API with full **CRUD** for expenses (8 endpoints)
- **Dynamic filtering** (date range, category, keyword) with the **JPA Criteria API / Specifications**, plus **pagination and sorting**
- **Monthly report** using **JPQL `GROUP BY` aggregation** mapped straight into a DTO (constructor expression)
- **Monthly budget** with upsert logic, percent used, over-budget flag and month-over-month change
- Money stored as **`BigDecimal`** (no floating-point rounding errors)
- **CSV export** with proper escaping (opens in Excel)
- **Bean Validation** + **global exception handler** with field-level error messages
- **CORS** configured for the React app, **Swagger UI** docs
- **Tests:** JUnit 5 + Mockito (service logic), `@DataJpaTest` (real queries on H2), `@WebMvcTest` (validation)

**Frontend (React 19 + Vite)**
- Dashboard cards: total spent, change vs last month, budget progress bar (turns amber at 80%, red when over)
- Category breakdown bars, add/edit/delete form, searchable and filterable table with pagination
- Month picker and one-click CSV download
- Plain `fetch` API client with error handling; no UI library

## Tech stack

Java 17 · Spring Boot 3.3 · Spring Data JPA / Hibernate · MySQL 8 · H2 · springdoc-openapi · JUnit 5 · Mockito ·
React 19 · Vite · JavaScript (ES6+) · HTML5 · CSS3

## Project structure

```
spendwise-expense-tracker/
├── backend/                     Spring Boot API
│   └── src/main/java/com/rupali/spendwise
│       ├── config/              CORS
│       ├── controller/          ExpenseController, ReportController
│       ├── dto/                 Request/response records, CategoryTotal
│       ├── entity/              Expense, MonthlyBudget, enums
│       ├── exception/           GlobalExceptionHandler
│       ├── repository/          JPQL aggregation queries, Specifications
│       └── service/             ExpenseService, ReportService, BudgetService
└── frontend/                    React app (Vite)
    └── src/
        ├── api/client.js        fetch wrapper + helpers
        └── components/          SummaryCards, CategoryBreakdown, ExpenseForm, ExpenseTable
```

## API endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/expenses` | Add an expense |
| GET | `/api/expenses?from=&to=&category=&keyword=&page=&size=&sort=` | Search / list expenses |
| GET | `/api/expenses/{id}` | Get one expense |
| PUT | `/api/expenses/{id}` | Update an expense |
| DELETE | `/api/expenses/{id}` | Delete an expense |
| GET | `/api/expenses/export?from=2026-11-01&to=2026-11-30` | Download CSV |
| GET | `/api/reports/monthly/{yyyy-MM}` | Monthly summary |
| PUT | `/api/budgets/{yyyy-MM}` | Set or update monthly budget |

## How to run

You need **JDK 17+**, **Maven** and **Node.js 20+**.

### 1. Backend

```bash
cd backend
# Quick start, in-memory H2 database (no MySQL needed):
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Or with MySQL (user root / password root, database created automatically):
mvn spring-boot:run
```

API: http://localhost:8080 · Swagger UI: http://localhost:8080/swagger-ui.html

### 2. Frontend

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173.

### Tests

```bash
cd backend
mvn test
```

## Possible next steps

- Login with JWT so each user sees only their own expenses
- Recurring expenses (rent, subscriptions) with a scheduled job
- Charts for daily spending trends

## Author

**Rupali Ghadge**, [github.com/RupaliGhadge2865](https://github.com/RupaliGhadge2865)
