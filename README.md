# Banking Management System

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-REST%20API-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-blue)
![JWT](https://img.shields.io/badge/Auth-JWT-purple)
![Maven](https://img.shields.io/badge/Build-Maven-red)

A secure banking REST API built with **Spring Boot, Spring Security (JWT) and PostgreSQL**. Users can register, log in, create accounts, deposit, withdraw and transfer money, and every money movement is recorded as a transaction.

---

## Table of Contents

- [Objectives](#objectives)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Database Schema](#database-schema)
- [API Endpoints](#api-endpoints)
- [Sample Requests and Responses](#sample-requests-and-responses)
- [Setup and Installation](#setup-and-installation)
- [Project Structure](#project-structure)
- [Running Tests](#running-tests)
- [Known Limitations and Future Improvements](#known-limitations-and-future-improvements)
- [Author](#author)

---

## Objectives

- Build a layered backend application (Controller, Service, Repository) using Spring Boot.
- Secure the API with stateless JWT authentication and BCrypt password hashing.
- Keep balances consistent by using database transactions for transfers.
- Return clear JSON error messages through a global exception handler.
- Keep all credentials out of the source code using environment variables.

## Features

- User registration and login with **JWT** (token valid for 1 hour)
- Passwords stored as **BCrypt** hashes
- Create bank accounts
- Deposit and withdraw money with validation (amount must be greater than 0, sufficient balance required)
- Transfer money between two accounts inside a single `@Transactional` method
- Automatic transaction log for every deposit, withdrawal and transfer
- Centralized error handling (`404` for missing accounts, `400` for invalid operations)
- Secrets read from environment variables (no hardcoded credentials)

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot (Spring Web MVC) |
| Security | Spring Security, JWT (jjwt 0.12.6), BCrypt |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Build tool | Maven (Maven Wrapper included) |
| Testing | JUnit 5, Spring Boot Test |

## Architecture

```mermaid
flowchart LR
    A[Client / Postman] --> B[JWT Authentication Filter]
    B --> C[Controllers]
    C --> D[Services]
    D --> E[JPA Repositories]
    E --> F[(PostgreSQL)]
    C -. errors .-> G[Global Exception Handler]
```

**Request flow**

1. The client logs in through `/api/auth/login` and receives a JWT.
2. For every other request, the client sends `Authorization: Bearer <token>`.
3. `JwtAuthenticationFilter` validates the token and authenticates the request.
4. The controller passes the request to a service, which applies the business rules.
5. The repository reads or writes data in PostgreSQL.
6. Errors are converted to JSON messages by `GlobalExceptionHandler`.

## Database Schema

```mermaid
erDiagram
    USERS {
        int id PK
        string name
        string email
        string password "BCrypt hash"
    }
    ACCOUNTS {
        int id PK
        int account_number
        double balance
        string user_name
    }
    TRANSACTIONS {
        int id PK
        string transaction_type "DEPOSIT, WITHDRAW, TRANSFER"
        double amount
        long timestamp "epoch milliseconds"
        int sender_account
        int receiver_account
    }
```

Tables are created automatically by Hibernate (`spring.jpa.hibernate.ddl-auto=update`).

For deposits, `sender_account` is stored as `0`. For withdrawals, `receiver_account` is stored as `0`.

## API Endpoints

Base URL: `http://localhost:8787`

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | No | Register a new user |
| POST | `/api/auth/login` | No | Log in and receive a JWT |
| POST | `/api/accounts` | Yes | Create a bank account |
| POST | `/api/accounts/{accountId}/deposit` | Yes | Deposit money |
| POST | `/api/accounts/{accountId}/withdraw` | Yes | Withdraw money |
| POST | `/api/accounts/transfer` | Yes | Transfer money between accounts |
| GET | `/api/transactions` | Yes | List all transactions |

> `{accountId}`, `fromAccountId` and `toAccountId` refer to the account's database `id`, not the `accountNumber` field.

Send the token on protected endpoints:

```
Authorization: Bearer <your_jwt_token>
```

## Sample Requests and Responses

### 1. Register

`POST /api/auth/register`

```json
{
  "name": "Saloni",
  "email": "saloni@example.com",
  "password": "Pass@123"
}
```

Response `200 OK`: the created user (the password is stored as a BCrypt hash).

### 2. Login

`POST /api/auth/login`

```json
{
  "email": "saloni@example.com",
  "password": "Pass@123"
}
```

Response `200 OK`: a JWT string, for example `eyJhbGciOiJIUzI1NiJ9...`

### 3. Create account

`POST /api/accounts` (requires token)

```json
{
  "accountNumber": 1001,
  "balance": 5000,
  "user": "Saloni"
}
```

Response:

```json
{
  "id": 1,
  "accountNumber": 1001,
  "balance": 5000.0,
  "user": "Saloni"
}
```

### 4. Deposit

`POST /api/accounts/1/deposit` (requires token)

```json
{ "amount": 1000 }
```

Response:

```json
{
  "id": 1,
  "accountNumber": 1001,
  "balance": 6000.0,
  "user": "Saloni"
}
```

### 5. Withdraw

`POST /api/accounts/1/withdraw` (requires token)

```json
{ "amount": 500 }
```

### 6. Transfer

`POST /api/accounts/transfer` (requires token)

```json
{
  "fromAccountId": 1,
  "toAccountId": 2,
  "amount": 500
}
```

Response: `200 OK` with an empty body.

### 7. View transactions

`GET /api/transactions` (requires token)

```json
[
  {
    "id": 1,
    "transactionType": "DEPOSIT",
    "amount": 1000.0,
    "timestamp": 1790000000000,
    "senderAccount": 0,
    "receiverAccount": 1
  }
]
```

### Error responses

| Case | Status | Body |
|---|---|---|
| Account not found | 404 | `{"message": "Account not found"}` |
| Insufficient balance | 400 | `{"message": "Insufficient balance"}` |
| Amount is 0 or negative | 400 | `{"message": "Amount must be greater than 0"}` |
| Email already registered | 400 | `{"message": "Email already registered"}` |

## Setup and Installation

### Prerequisites

- Java 17 or higher
- PostgreSQL installed and running
- Git
- (Optional) Postman for testing the API

### Steps

**1. Clone the repository**

```bash
git clone https://github.com/salonikedari/banking-management-system.git
cd banking-management-system/banking
```

**2. Create the database**

```sql
CREATE DATABASE banking;
```

**3. Set environment variables**

The application reads its credentials from the environment, so nothing secret is stored in the code.

| Variable | Description |
|---|---|
| `DB_USERNAME` | PostgreSQL username |
| `DB_PASSWORD` | PostgreSQL password |
| `JWT_SECRET` | Secret used to sign tokens (**at least 32 characters**) |

Linux / macOS:

```bash
export DB_USERNAME=postgres
export DB_PASSWORD=your_password
export JWT_SECRET=replace_with_a_long_random_secret_of_32_plus_chars
```

Windows (PowerShell):

```powershell
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_password"
$env:JWT_SECRET="replace_with_a_long_random_secret_of_32_plus_chars"
```

**4. Run the application**

```bash
./mvnw spring-boot:run
```

On Windows use `mvnw.cmd spring-boot:run`.

**5. Test it**

The API runs at `http://localhost:8787`. Register a user, log in, copy the token and call the protected endpoints with Postman.

## Project Structure

```
banking/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/jsp/banking/
    │   │   ├── BankingApplication.java
    │   │   ├── controller/      # AuthController, AccountController, TransactionController
    │   │   ├── service/         # UserService, AccountService, TransactionService
    │   │   ├── repo/            # UserRepo, AccountRepo, TransactionRepo
    │   │   ├── entity/          # User, Account, Transaction
    │   │   ├── dto/             # LoginRequest, RegisterRequest, MoneyRequest, TransferRequest
    │   │   ├── security/        # SecurityConfig, JwtService, JwtAuthenticationFilter
    │   │   └── Exception/       # GlobalExceptionHandler, ResourceNotFoundException
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/jsp/banking/BankingApplicationTests.java
```

## Running Tests

```bash
./mvnw test
```

The test context needs a running PostgreSQL database and the environment variables from the setup section.

## Known Limitations and Future Improvements

- [ ] Link accounts to users and allow a user to access only their own accounts and transactions
- [ ] Use `BigDecimal` instead of `double` for money
- [ ] Add input validation with `@Valid` and return a proper `401` for failed logins
- [ ] Add unit tests for the service layer (Mockito)
- [ ] Add Swagger / OpenAPI documentation
- [ ] Add Docker and `docker-compose` for one-command setup
- [ ] Add role-based access (customer / admin)

## Author

**Saloni Kedari**
Java Backend Developer | Pune, India

- GitHub: [@salonikedari](https://github.com/salonikedari)
- LinkedIn: [_add your LinkedIn link here_](https://www.linkedin.com/in/saloni-kedari-b92057345/)
- Email: kedarisaloni5@gmail.com
