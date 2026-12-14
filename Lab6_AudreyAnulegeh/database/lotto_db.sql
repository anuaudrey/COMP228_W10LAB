CREATE DATABASE IF NOT EXISTS lotto_db;

USE lotto_db;

CREATE TABLE IF NOT EXISTS lotto_results (
    run_id INT AUTO_INCREMENT PRIMARY KEY,
    minimum_number INT NOT NULL,
    maximum_number INT NOT NULL,
    quantity INT NOT NULL,
    generated_numbers VARCHAR(500) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CHECK (minimum_number BETWEEN 0 AND 100),
    CHECK (maximum_number BETWEEN 0 AND 100),
    CHECK (minimum_number <= maximum_number),
    CHECK (quantity > 0),
    CHECK (quantity <= maximum_number - minimum_number + 1)
);


SHOW TABLES;

DESCRIBE lotto_results;

SELECT * FROM lotto_results;