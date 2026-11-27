# Personal Finance Tracker

A fullstack personal finance application built with **React (TypeScript)**, **Spring Boot**, and **MySQL**. Users can register and sign in securely, record income and expenses by category, review monthly summaries, and manage monthly category budgets with real-time remaining balances.


## Tech Stack

- **Backend:** Java 21, Spring Boot 4, Spring Security (JWT), Spring Data JPA, Bean Validation, MySQL 8
- **Frontend:** React 19, TypeScript, Vite, Tailwind CSS
- **Testing:** JUnit 5, Spring MockMvc, H2 (MySQL compatibility mode)

## Project Structure

```text
personal-finance-tracker/
├── backend/                  # Spring Boot REST API
│   └── src/
│       ├── main/java/com/financetracker/
│       │   ├── controller/   # Auth, Categories, Transactions, Budgets, Summary
│       │   ├── service/      # Business logic, ownership checks, aggregations
│       │   ├── repository/   # Spring Data JPA repositories
│       │   ├── entity/       # User, Category, Transaction, Budget
│       │   ├── dto/          # Validated request/response records
│       │   ├── security/     # JWT filter, SecurityConfig, UserPrincipal
│       │   └── exception/    # Global REST exception handler
│       └── test/             # Integration tests (auth, budgets, user isolation)
├── frontend/                 # React + TypeScript + Vite UI
├── docker-compose.yml        # Local MySQL 8 container
└── .env.example
```

## Quick Start

### 1. Start MySQL
Using Docker:
```bash
docker compose up -d
```
Or use a local MySQL 8 instance.

### 2. Run the Backend
```bash
cd backend
./mvnw spring-boot:run
```
*(On Windows PowerShell: `.\mvnw.cmd spring-boot:run`)*

The API runs on `http://localhost:8080`.

### 3. Run the Frontend
```bash
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173`.


## API Overview

| Method | Endpoint | Description |
|:---:| :---: | :---: |
| `POST` | `/api/auth/register` | Register a new user and return JWT |
| `POST` | `/api/auth/login` | Authenticate user and return JWT |
| `GET` | `/api/auth/me` | Get current authenticated user |
| `GET` | `/api/categories` | List seeded categories (optional `?type=EXPENSE\|INCOME`) |
| `GET` | `/api/summary?month=YYYY-MM` | Monthly income, expense, net balance, and budget status |
| `GET` | `/api/transactions` | List user transactions (`?month=`, `?type=`, `?categoryId=`) |
| `POST` | `/api/transactions` | Create a transaction |
| `PUT` | `/api/transactions/{id}` | Update a user-owned transaction |
| `DELETE` | `/api/transactions/{id}` | Delete a user-owned transaction |
| `GET` | `/api/budgets?month=YYYY-MM` | List user budgets with monthly spent & remaining |
| `PUT` | `/api/budgets` | Create or update a category's monthly budget |
| `DELETE` | `/api/budgets/{id}` | Remove a user-owned budget |
