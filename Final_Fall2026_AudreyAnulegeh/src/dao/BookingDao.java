package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;

import java.util.ArrayList;
import java.util.List;

import model.ServiceBooking;

public class BookingDao {

    // Insert a new booking
    public void insertBooking(ServiceBooking booking)
            throws SQLException {

        String sql = """
                INSERT INTO service_booking
                (customer_id, customer_name, phone_number,
                 vehicle_registration, vehicle_model,
                 service_type, appointment_date,
                 appointment_time)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn =
                     DatabaseConnection.getConnection();

             PreparedStatement stmt =
                     conn.prepareStatement(sql)) {

            stmt.setString(1, booking.getCustomerId());
            stmt.setString(2, booking.getCustomerName());
            stmt.setString(3, booking.getPhoneNumber());
            stmt.setString(4, booking.getVehicleRegistration());
            stmt.setString(5, booking.getVehicleModel());
            stmt.setString(6, booking.getServiceType());

            stmt.setDate(7, Date.valueOf(
                    booking.getAppointmentDate()
            ));

            stmt.setString(8, booking.getAppointmentTime());

            int rows = stmt.executeUpdate();

            if (rows != 1) {
                throw new SQLException(
                        "Booking could not be saved."
                );
            }
        }
    }

    // Retrieve all existing bookings
    public List<ServiceBooking> getAllBookings()
            throws SQLException {

        List<ServiceBooking> bookings =
                new ArrayList<>();

        String sql = """
                SELECT booking_id, customer_id,
                       customer_name, phone_number,
                       vehicle_registration, vehicle_model,
                       service_type, appointment_date,
                       appointment_time
                FROM service_booking
                ORDER BY appointment_date,
                         appointment_time,
                         booking_id
                """;

        try (Connection conn =
                     DatabaseConnection.getConnection();

             PreparedStatement stmt =
                     conn.prepareStatement(sql);

             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                ServiceBooking booking =
                        new ServiceBooking(

                        rs.getInt("booking_id"),
                        rs.getString("customer_id"),
                        rs.getString("customer_name"),
                        rs.getString("phone_number"),
                        rs.getString("vehicle_registration"),
                        rs.getString("vehicle_model"),
                        rs.getString("service_type"),

                        rs.getDate("appointment_date")
                          .toLocalDate(),

                        rs.getString("appointment_time")
                );

                bookings.add(booking);
            }
        }

        return bookings;
    }
}