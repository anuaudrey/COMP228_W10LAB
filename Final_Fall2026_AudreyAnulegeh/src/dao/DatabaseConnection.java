package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/vehicle_service_db"
            + "?connectTimeout=5000&socketTimeout=10000";

    private static final String USER =
            System.getenv("VEHICLE_DB_USER");

    private static final String PASSWORD =
            System.getenv("VEHICLE_DB_PASSWORD");

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
                URL, USER, PASSWORD
        );
    }
}