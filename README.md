# Database Testing Framework

Java test framework for database connectivity, CRUD operations, and data validation.

## Description and workflow

**Description:** A Java database-testing project for connection checks, CRUD behavior, and data validation,
using an isolated in-memory H2 database by default.

**Workflow:**
1. Tests create and use the isolated H2 test schema.
2. The suite exercises database connectivity, CRUD operations, and data-validation cases.
3. An optional MySQL configuration is available for a disposable schema; its schema script
   drops and recreates tables.

**Run and validate:** Run `mvn clean test` to execute the suite against H2 by default.

## Requirements

- Java 17
- Maven

## Configuration

The default test configuration uses an isolated in-memory H2 database, so no
external database or credentials are required. The test schema is recreated for
each JVM run. To target MySQL instead, set `DB_URL`, `DB_DRIVER`,
`DB_USERNAME`, and `DB_PASSWORD` in the shell. The schema script drops and
recreates its tables; use only a disposable schema.

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/automation_db"
$env:DB_DRIVER = "com.mysql.cj.jdbc.Driver"
$env:DB_USERNAME = "<database user>"
$env:DB_PASSWORD = "<database password>"
```

## Run

```powershell
mvn clean test
```

`mvn clean test` runs the CRUD and data-validation suite against H2 by default.

See [SQL_COVERAGE.md](SQL_COVERAGE.md) for additional join, subquery, query-plan,
index, and stored-procedure practice. Those examples are not part of the automated
suite; use only a disposable local database.