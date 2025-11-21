# Credit Society Backend

A Spring Boot application for managing credit society operations including members, accounts, loans, and transactions.

## Prerequisites

- Java 17 or higher
- PostgreSQL 12 or higher
- Gradle 7.0 or higher

## Database Setup

1. Install PostgreSQL and create a database:
```sql
CREATE DATABASE postgres;
```

2. Create a user (or use existing postgres user):
```sql
CREATE USER postgres WITH PASSWORD 'password123';
GRANT ALL PRIVILEGES ON DATABASE postgres TO postgres;
```

## Configuration

The application is configured to use PostgreSQL with the following default settings:

- **Database URL**: `jdbc:postgresql://localhost:5432/postgres`
- **Username**: `postgres`
- **Password**: `password123`
- **Port**: `8081`
- **Context Path**: `/api`

You can modify these settings in `src/main/resources/application.properties`.

## Authentication

The application uses HTTP Basic Authentication with:
- **Username**: `philo`
- **Password**: `1234`
- **Role**: `ADMIN`

## Running the Application

### Option 1: Using Gradle
```bash
./gradlew bootRun
```

### Option 2: Using the verification script (Windows)
```bash
verify-setup.bat
```

### Option 3: Build and run JAR
```bash
./gradlew build
java -jar build/libs/credit-society-backend-0.0.1-SNAPSHOT.jar
```

## API Documentation

Once the application is running, you can access:

- **Swagger UI**: http://localhost:8081/api/swagger-ui.html
- **API Docs**: http://localhost:8081/api/api-docs

## Available Endpoints

### Members
- `GET /api/members` - Get all members
- `POST /api/members` - Create a new member
- `GET /api/members/{id}` - Get member by ID
- `PUT /api/members/{id}` - Update member
- `DELETE /api/members/{id}` - Delete member

### Accounts
- `GET /api/accounts` - Get all accounts
- `POST /api/accounts` - Create a new account
- `GET /api/accounts/{id}` - Get account by ID
- `PUT /api/accounts/{id}` - Update account
- `DELETE /api/accounts/{id}` - Delete account

### Loans
- `GET /api/loans` - Get all loans
- `POST /api/loans` - Create a new loan
- `GET /api/loans/{id}` - Get loan by ID
- `PUT /api/loans/{id}` - Update loan
- `DELETE /api/loans/{id}` - Delete loan

### Transactions
- `GET /api/transactions` - Get all transactions
- `POST /api/transactions` - Create a new transaction
- `POST /api/transactions/deposit` - Process deposit
- `POST /api/transactions/withdrawal` - Process withdrawal
- `POST /api/transactions/transfer` - Process transfer

### Dashboard
- `GET /api/dashboard` - Get dashboard statistics

## Testing

Run the test suite:
```bash
./gradlew test
```

The tests use an in-memory H2 database and verify CRUD operations for all entities.

## CORS Configuration

The application is configured to allow CORS requests from:
- `http://localhost:4200` (Angular development server)
- `http://localhost:3000` (React development server)

## Database Schema

The application automatically creates the following tables:
- `members` - Member information
- `accounts` - Account details
- `loans` - Loan information
- `transactions` - Transaction records

## Troubleshooting

### PostgreSQL Connection Issues
1. Ensure PostgreSQL is running
2. Verify database credentials in `application.properties`
3. Check if the database exists
4. Verify network connectivity to PostgreSQL

### Authentication Issues
1. Use the correct credentials: `philo` / `1234`
2. Include Basic Auth header in API requests
3. Check CORS settings if calling from a web application

### Build Issues
1. Ensure Java 17 is installed
2. Run `./gradlew clean build` to clean and rebuild
3. Check for any dependency conflicts

## Development

### Adding New Features
1. Create model classes in `com.creditsociety.model`
2. Create repository interfaces in `com.creditsociety.repository`
3. Create service classes in `com.creditsociety.service`
4. Create controller classes in `com.creditsociety.controller`
5. Add validation and error handling
6. Write tests for new functionality

### Code Structure
```
src/main/java/com/creditsociety/
├── config/          # Configuration classes
├── controller/      # REST controllers
├── manager/         # Business logic managers
├── model/          # Entity classes
├── repository/     # Data access layer
└── service/        # Service layer
```