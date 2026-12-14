package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class LottoDao {

    public void saveResult(int minimum,
                           int maximum,
                           int quantity,
                           String numbers)
            throws SQLException {

        String sql = """
                INSERT INTO lotto_results
                (minimum_number, maximum_number,
                 quantity, generated_numbers)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn =
                     DatabaseConnection.getConnection();

             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setInt(1, minimum);
            stmt.setInt(2, maximum);
            stmt.setInt(3, quantity);
            stmt.setString(4, numbers);

            int rows = stmt.executeUpdate();

            if (rows != 1) {
                throw new SQLException(
                        "Unable to save lotto result."
                );
            }
        }
    }
}