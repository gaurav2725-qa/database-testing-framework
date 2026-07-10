USE automation_db;

DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(100) UNIQUE NOT NULL,
    age        INT NOT NULL,
    grade      VARCHAR(10),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE orders (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT NOT NULL,
    product    VARCHAR(100) NOT NULL,
    amount     DECIMAL(10,2) NOT NULL,
    status     VARCHAR(20) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

INSERT INTO users (name, email, age, grade) VALUES
    ('John Smith',   'john@test.com',  20, 'A'),
    ('Sarah Connor', 'sarah@test.com', 22, 'B'),
    ('Mike Ross',    'mike@test.com',  19, 'A'),
    ('Emma Watson',  'emma@test.com',  21, 'C');

INSERT INTO orders (user_id, product, amount, status) VALUES
    (1, 'Laptop',     999.99, 'COMPLETED'),
    (1, 'Mouse',       29.99, 'PENDING'),
    (2, 'Keyboard',    79.99, 'COMPLETED'),
    (3, 'Monitor',    299.99, 'CANCELLED');