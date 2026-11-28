# SpendWise – Interview Notes

## 30-second explanation

"SpendWise is a full stack expense tracker. The backend is a Spring Boot REST API with JPA and MySQL; the
frontend is React. Users add expenses, filter them, set a monthly budget, and see a dashboard with spending
by category and how this month compares with last month. I used JPQL aggregation for the reports, the
Criteria API for dynamic filters, and wrote unit, repository and controller tests."

## Likely questions and answers

**Why BigDecimal and not double for money?**
`double` can't store values like 0.1 exactly, so totals drift (0.1 + 0.2 = 0.30000000000000004).
`BigDecimal` is exact. I compare with `compareTo`, not `equals`, because `equals` also checks scale (2.0 vs 2.00).

**How does the category report work?**
One JPQL query: `SELECT new ...CategoryTotal(e.category, SUM(e.amount), COUNT(e)) ... GROUP BY e.category`.
The database does the summing; Java receives ready-made DTOs. Much faster than loading every expense and
adding them up in a loop.

**Why does `sumBetween` return null sometimes?**
In SQL, `SUM` of zero rows is `NULL`, not 0. The service converts null to `BigDecimal.ZERO`. There is a test for this.

**Specification vs @Query – when do you use which?**
`@Query` for a fixed query (the report). `Specification` when filters are optional and combine in many ways
(date range, category, keyword): only the filters the user sent become `WHERE` conditions.

**What is CORS and why did you need it?**
The browser blocks JavaScript on `localhost:5173` from reading responses from `localhost:8080` (a different
origin) unless the server allows it. `WebConfig` allows the React origin for `/api/**`.

**How does pagination work end to end?**
React sends `page`, `size`, `sort`. Spring turns them into a `Pageable`; JPA adds `LIMIT/OFFSET` and runs a
count query. The API returns a `PageResponse` with `totalPages`, which React uses for Previous/Next buttons.

**What is the budget "upsert"?**
`PUT /api/budgets/2026-11`: if a budget for that month exists it's updated, otherwise created. `PUT` fits
because calling it twice with the same value gives the same result (idempotent).

**How is CSV export safe?**
Values with commas, quotes or newlines are wrapped in quotes and inner quotes are doubled (RFC 4180),
so "Dinner, friends" stays in one column.

**Three kinds of tests – why?**
- `ReportServiceTest` (Mockito): business maths in isolation, very fast.
- `ExpenseRepositoryTest` (`@DataJpaTest` + H2): the real SQL works (grouping, date ranges, filters).
- `ExpenseControllerTest` (`@WebMvcTest`): JSON in and out, validation returns 400 with field errors.

**React: how does data load?**
`useEffect` calls `load()` whenever the month, page or filters change. `load` fetches the summary and the
expense list in parallel with `Promise.all`. Editing passes the expense into the form; a `key` prop
resets the form state when switching between add and edit.

**What would you improve?**
JWT login per user (like HireHub), recurring expenses with `@Scheduled`, charts, and Flyway migrations.
