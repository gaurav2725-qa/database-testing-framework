# Database Testing Framework

Java test framework for database connectivity, CRUD operations, and data validation.

## Requirements

- Java 17
- Maven
- MySQL available at the URL configured in `src/main/resources/config.properties`
- A database user with access to the configured test schema

## Configuration

Set `DB_USERNAME` and `DB_PASSWORD` in the shell. Java reads process environment
variables directly; copying `.env.example` to `.env` does not load it automatically.

```powershell
$env:DB_USERNAME = "<database user>"
$env:DB_PASSWORD = "<database password>"
```

## Run

```powershell
mvn clean test
```

Database-backed tests require the configured MySQL service to be running.

See [SQL_COVERAGE.md](SQL_COVERAGE.md) for additional join, subquery, query-plan,
index, and stored-procedure practice. Those examples are not part of the automated
suite; use only a disposable local database.