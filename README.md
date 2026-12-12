# FinTrack Pro — AI-Powered Personal Finance & Analytics REST API

A multi-currency personal finance and expense analytics backend built with **Java 17**, **Spring Boot**, **PostgreSQL**, and **JUnit 5**. FinTrack Pro combines a normalized 3NF relational schema with Object-Oriented design patterns and a resilient hybrid AI/rule-based transaction categorization engine.

## Core Engineering Highlights

- **Strategy & Factory Design Patterns (`com.fintrack.pro.strategy`):**
  - **Multi-Currency Conversion:** Encapsulates currency rules (`CAD`, `USD`, `VND`) into dedicated `CurrencyConversionStrategy` beans resolved at runtime via `CurrencyStrategyFactory`, using `BigDecimal` (`NUMERIC(15, 2)`) to prevent floating-point rounding drift.
  - **Hybrid AI & Deterministic Fallback:** Prioritizes the **Gemini API** (`GeminiCategorizationStrategy`) to classify complex merchant descriptions, and automatically falls back to a deterministic keyword engine (`RuleBasedCategorizationStrategy`) if the LLM API times out, is unconfigured, or returns an error.
- **Normalized 3NF Schema & Composite B-Tree Indexing (`schema.sql`):**
  - Separates `users`, `accounts`, `categories`, `budgets`, and `transactions` into Third Normal Form (3NF) with strict foreign-key and check constraints.
  - Optimizes monthly transaction filtering and category aggregation queries (`WHERE account_id = ? AND transaction_date BETWEEN ? AND ?`) with composite B-Tree indexes on `(account_id, transaction_date DESC)`.
- **Automated Unit & Integration Testing (`src/test/java`):**
  - Verified with **13 JUnit 5 tests** covering currency math, fallback resilience, budget threshold detection (`WITHIN_BUDGET` vs. `OVER_BUDGET`), and date-range query ordering.

## Tech Stack

- **Language & Framework:** Java 17, Spring Boot 4 (Spring Web, Spring Data JPA, Bean Validation)
- **Database:** PostgreSQL (with PostgreSQL-compatible H2 in-memory mode for zero-setup local runs & CI tests)
- **AI Integration:** Google Gemini REST API (`java.net.http.HttpClient`)
- **Testing & Build:** JUnit 5, Maven Wrapper (`mvnw`)

## Quick Start

### 1. Run the Automated Test Suite
```bash
./mvnw test
```

### 2. Start the Local API Server
Create a `.env` file in the project root (optional — if omitted, the deterministic rule engine handles categorization automatically):
```env
GEMINI_API_KEY=your_gemini_api_key_here
```

Start the Spring Boot server on `http://localhost:8080`:
```bash
./mvnw spring-boot:run
```

*(To connect to a standalone PostgreSQL instance instead of the embedded PostgreSQL-compatible database, set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_DRIVER=org.postgresql.Driver`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD`.)*

## REST API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/v1/accounts` | List all user accounts and current balances |
| `POST` | `/api/v1/transactions` | Record a multi-currency transaction with automatic categorization |
| `GET` | `/api/v1/accounts/{id}/transactions?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD` | Query transactions ordered by date descending |
| `GET` | `/api/v1/accounts/{id}/analytics/monthly?month=YYYY-MM` | Aggregate monthly CAD spending and budget status per category |

### Example Request (`POST /api/v1/transactions`)
```json
{
  "accountId": 1,
  "amount": 8.50,
  "currency": "CAD",
  "description": "TIM HORTONS #1042 TORONTO",
  "transactionDate": "2026-12-12"
}
```