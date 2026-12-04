package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
 * Description:
 * Establishes a connection between the ATM
 * application and the MySQL database.
 */
public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/campus_atm_db"
            + "?connectTimeout=5000&socketTimeout=10000";

    private static final String USER =
            System.getenv("ATM_DB_USER");

    private static final String PASSWORD =
            System.getenv("ATM_DB_PASSWORD");

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
                URL, USER, PASSWORD
        );
    }
}