# Campus Bank — ATM Banking Simulator

## Project Description

The Campus Bank ATM Banking Simulator is a desktop application developed using JavaFX, JDBC, MySQL and Java multithreading. It allows users to log in using fictional account credentials, view their balance, deposit funds, withdraw funds and retrieve transaction history.

This application is intended for educational purposes only and does not connect to any real banking system.

## Technologies Used

- Java JDK 25
- JavaFX SDK 25
- MySQL 8 
- MySQL Connector/J
- JDBC
- Eclipse IDE
- CSS

## Features

- Account login with hashed PIN verification
- Balance inquiry
- Deposit and withdrawal operations
- Transaction history
- Input validation
- Background database operations
- Database transactions and rollback
- Concurrent withdrawal protection
- Logout

## Installation and Setup

1. Install JDK 25 and JavaFX SDK 25.
2. Install MySQL Server and MySQL Workbench.
3. Import the project into Eclipse as an existing Java project.
4. Add the JavaFX SDK JAR files to the project's Modulepath.
5. Add the MySQL Connector/J JAR to the Modulepath.
6. Open and execute database/campus_atm_db.sql in MySQL Workbench.
7. Configure the ATM_DB_USER and ATM_DB_PASSWORD environment variables in Eclipse Run Configurations.
8. Run application.Main as a Java Application.

## Database Configuration

Database name: campus_atm_db

Host: localhost

Port: 3306

The database credentials are retrieved from environment variables and are not stored directly in the source code.

## Fictional Test Accounts

| Account Number | PIN  | Customer     | Initial Balance |
|---             |---   |    ---       |              ---|
| 1000001001     | 1234 | Alex Morgan  |       $1,000.00 |
| 1000001002     | 5678 | Jordan Smith |         $500.00 |

These credentials are fictional and intended for testing purposes only.

## Multithreading

JavaFX Task and Thread are used to execute database operations in the background. This prevents JDBC operations from blocking the JavaFX Application Thread. Task event handlers update the graphical interface safely when operations complete.

## Transaction Management

Deposits and withdrawals use JDBC transactions. The account balance update and transaction-history insertion are committed together. If an operation fails, the transaction is rolled back.

SELECT FOR UPDATE is used to lock account records and prevent concurrent withdrawals from creating an invalid negative balance.

## Concurrency Testing

Run testing.ConcurrencyTest as a Java Application after configuring its database environment variables.

The second sample account must have a starting balance of $500. Two threads attempt withdrawals of $400 and $300. Only one withdrawal should succeed, leaving a final balance of either $100 or $200.

## Disclaimer

This application is an educational simulation. All account information is fictional and must not be replaced with real banking or customer information.