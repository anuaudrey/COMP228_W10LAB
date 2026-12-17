package thread;

import java.sql.SQLException;
import java.util.List;

import controller.BookingController;
import dao.BookingDao;
import model.ServiceBooking;

import javafx.application.Platform;

public class BookingTask implements Runnable {

    private final BookingDao bookingDao;
    private final BookingController controller;
    private final ServiceBooking booking;
    private final String operation;

    public BookingTask(BookingDao bookingDao,
                       BookingController controller,
                       ServiceBooking booking,
                       String operation) {

        this.bookingDao = bookingDao;
        this.controller = controller;
        this.booking = booking;
        this.operation = operation;
    }

    @Override
    public void run() {

        try {

            if ("INSERT".equals(operation)) {

                bookingDao.insertBooking(booking);

                Platform.runLater(() -> {

                    controller.bookingSaved();

                });

            } else if ("SELECT".equals(operation)) {

                List<ServiceBooking> bookings =
                        bookingDao.getAllBookings();

                Platform.runLater(() -> {

                    controller.displayBookings(bookings);

                });

            } else {

                throw new IllegalArgumentException(
                        "Invalid database operation."
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            Platform.runLater(() -> {

                controller.showError(
                        "Database error: Unable to complete "
                        + "the requested operation."
                );

            });

        } catch (Exception e) {

            e.printStackTrace();

            Platform.runLater(() -> {

                controller.showError(
                        "An unexpected error occurred."
                );

            });
        }
    }
}