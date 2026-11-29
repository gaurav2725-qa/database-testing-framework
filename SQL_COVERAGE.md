# SQL Practice Coverage

These examples use the `users` and `orders` tables from `src/main/resources/sql/schema.sql`.
That schema drops and recreates tables, so run it only against a disposable local database.
The framework's current tests focus on CRUD and basic validation; these examples are
learning material and are not currently executed by the TestNG suite.

## Joins and aggregation

List completed orders with their user:

```sql
SELECT u.name, o.product, o.amount
FROM users AS u
JOIN orders AS o ON o.user_id = u.id
WHERE o.status = 'COMPLETED'
ORDER BY u.name, o.product;
```

Summarize order value by user, retaining only users whose completed orders total at least
100:

```sql
SELECT u.id, u.name, SUM(o.amount) AS completed_total
FROM users AS u
JOIN orders AS o ON o.user_id = u.id
WHERE o.status = 'COMPLETED'
GROUP BY u.id, u.name
HAVING SUM(o.amount) >= 100;
```

## Subqueries

Find users with at least one completed order:

```sql
SELECT id, name
FROM users
WHERE id IN (
    SELECT user_id
    FROM orders
    WHERE status = 'COMPLETED'
);
```

Compare this with an equivalent `EXISTS` query and use `EXPLAIN` to inspect the chosen
plan on a local disposable database.

## Index and query-plan exercise

Inspect the query plan before considering an index:

```sql
EXPLAIN
SELECT id, product, status
FROM orders
WHERE user_id = 1 AND status = 'COMPLETED';
```

Discuss whether a composite index on `(user_id, status)` helps this workload. Measure
before and after on representative local data; indexes have write and storage costs.
Do not add an index to a shared database as part of this exercise.

## Stored procedure example

The following read-only procedure demonstrates parameters and result sets in MySQL:

```sql
DELIMITER //
CREATE PROCEDURE get_orders_by_user(IN p_user_id INT)
BEGIN
    SELECT id, product, amount, status
    FROM orders
    WHERE user_id = p_user_id
    ORDER BY id;
END //
DELIMITER ;
```

Run database DDL only in a disposable local schema. The examples are not production
migrations and do not alter the framework's existing schema or test setup.
