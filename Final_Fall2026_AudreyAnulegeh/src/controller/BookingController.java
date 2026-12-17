package controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

import dao.BookingDao;
import model.ServiceBooking;
import thread.BookingTask;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class BookingController {

    // Input fields
    private final TextField customerIdField =
            new TextField();

    private final TextField customerNameField =
            new TextField();

    private final TextField phoneField =
            new TextField();

    private final TextField registrationField =
            new TextField();

    private final TextField vehicleModelField =
            new TextField();

    private final ComboBox<String> serviceTypeBox =
            new ComboBox<>();

    private final DatePicker appointmentDatePicker =
            new DatePicker();

    private final ComboBox<String> appointmentTimeBox =
            new ComboBox<>();

    // Buttons
    private final Button bookButton =
            new Button("Book Service");

    private final Button viewButton =
            new Button("View Bookings");

    // Status and progress
    private final Label statusLabel =
            new Label("Ready to create a service booking.");

    private final ProgressIndicator progress =
            new ProgressIndicator();

    // TableView
    private final TableView<ServiceBooking> bookingTable =
            new TableView<>();

    private final BookingDao bookingDao =
            new BookingDao();

    // Create the main interface
    public BorderPane createView() {

        // Main layout
        BorderPane root = new BorderPane();

        root.setPadding(new Insets(20));

        // Header
        Label title = new Label(
                "Vehicle Service Booking System"
        );

        title.getStyleClass().add("title");

        Label subtitle = new Label(
                "Manage customer service appointments"
        );

        subtitle.getStyleClass().add("subtitle");

        ImageView logo = new ImageView(
                new Image(
                    getClass().getResourceAsStream("/application/logo (3).png")
                )
        );

        logo.setFitWidth(100);
        logo.setFitHeight(100);
        logo.setPreserveRatio(true);

        VBox headerText = new VBox(5, title, subtitle);

        HBox header = new HBox(20, logo, headerText);

        header.setAlignment(Pos.CENTER_LEFT);

        header.getStyleClass().add("header");

        root.setTop(header);

        // Configure input fields
        customerIdField.setPromptText("e.g. CUS001");
        customerNameField.setPromptText("Full name");
        phoneField.setPromptText("e.g. 4165550123");
        registrationField.setPromptText("e.g. ABCD 123");
        vehicleModelField.setPromptText("e.g. Toyota Corolla");

        serviceTypeBox.getItems().addAll(
                "Oil Change",
                "Tire Service",
                "Brake Inspection",
                "General Maintenance"
        );

        serviceTypeBox.setPromptText("Select service");

        appointmentTimeBox.getItems().addAll(
                "08:00",
                "09:00",
                "10:00",
                "11:00",
                "12:00",
                "13:00",
                "14:00",
                "15:00",
                "16:00",
                "17:00"
        );

        appointmentTimeBox.setPromptText("Select time");

        appointmentDatePicker.setPromptText("Select date");

        // Prevent manually entering invalid dates
        appointmentDatePicker.setEditable(false);

        serviceTypeBox.setMaxWidth(Double.MAX_VALUE);
        appointmentTimeBox.setMaxWidth(Double.MAX_VALUE);
        appointmentDatePicker.setMaxWidth(Double.MAX_VALUE);

        // GridPane booking form
        GridPane form = new GridPane();

        form.setHgap(15);
        form.setVgap(12);
        form.setPadding(new Insets(20));

        form.getStyleClass().add("form-card");

        form.add(new Label("Customer ID:"), 0, 0);
        form.add(customerIdField, 1, 0);

        form.add(new Label("Customer Name:"), 2, 0);
        form.add(customerNameField, 3, 0);

        form.add(new Label("Phone Number:"), 0, 1);
        form.add(phoneField, 1, 1);

        form.add(new Label("Vehicle Registration:"), 2, 1);
        form.add(registrationField, 3, 1);

        form.add(new Label("Vehicle Make and Model:"), 0, 2);
        form.add(vehicleModelField, 1, 2);

        form.add(new Label("Service Type:"), 2, 2);
        form.add(serviceTypeBox, 3, 2);

        form.add(new Label("Appointment Date:"), 0, 3);
        form.add(appointmentDatePicker, 1, 3);

        form.add(new Label("Appointment Time:"), 2, 3);
        form.add(appointmentTimeBox, 3, 3);

        // Allow input columns to expand
        ColumnConstraints labelColumn1 =
                new ColumnConstraints();

        ColumnConstraints inputColumn1 =
                new ColumnConstraints();

        inputColumn1.setHgrow(Priority.ALWAYS);

        ColumnConstraints labelColumn2 =
                new ColumnConstraints();

        ColumnConstraints inputColumn2 =
                new ColumnConstraints();

        inputColumn2.setHgrow(Priority.ALWAYS);

        form.getColumnConstraints().addAll(
                labelColumn1,
                inputColumn1,
                labelColumn2,
                inputColumn2
        );

        // Button event handling
        bookButton.setOnAction(
                event -> bookService()
        );

        viewButton.setOnAction(
                event -> viewBookings()
        );

        bookButton.getStyleClass().add("primary-button");
        viewButton.getStyleClass().add("secondary-button");

        HBox buttons = new HBox(
                15, bookButton, viewButton
        );

        buttons.setAlignment(Pos.CENTER);

        form.add(buttons, 0, 4, 4, 1);

        // Configure TableView
        configureTable();

        Label tableTitle = new Label("Saved Service Bookings");

        tableTitle.getStyleClass().add("section-title");

        VBox center = new VBox(
                15,
                form,
                tableTitle,
                bookingTable
        );

        VBox.setVgrow(bookingTable, Priority.ALWAYS);

        BorderPane.setMargin(
                center, new Insets(20, 0, 20, 0)
        );

        root.setCenter(center);

        // Status area
        progress.setMaxSize(25, 25);
        progress.setVisible(false);

        progress.managedProperty().bind(
                progress.visibleProperty()
        );

        statusLabel.setWrapText(true);

        HBox statusArea = new HBox(
                10, progress, statusLabel
        );

        statusArea.setAlignment(Pos.CENTER_LEFT);
        statusArea.setPadding(new Insets(12));

        statusArea.getStyleClass().add("status-area");

        root.setBottom(statusArea);

        return root;
    }

    // Validate form inputs
    private void validateInput() {

        String customerId =
                customerIdField.getText().trim();

        String customerName =
                customerNameField.getText().trim();

        String phone =
                phoneField.getText().trim();

        String registration =
                registrationField.getText().trim();

        String vehicleModel =
                vehicleModelField.getText().trim();

        if (customerId.isEmpty()
                || customerName.isEmpty()
                || phone.isEmpty()
                || registration.isEmpty()
                || vehicleModel.isEmpty()) {

            throw new IllegalArgumentException(
                    "Please complete all required fields."
            );
        }

        if (customerId.length() > 20
                || customerName.length() > 100
                || phone.length() > 20
                || registration.length() > 20
                || vehicleModel.length() > 100) {

            throw new IllegalArgumentException(
                    "One or more input fields are too long."
            );
        }

        // Validate phone number
        String digits = phone.replaceAll("[ ()-]", "");

        if (!digits.matches("\\+?[0-9]{10,15}")) {

            throw new IllegalArgumentException(
                    "Please enter a valid phone number."
            );
        }

        // Validate vehicle registration
        if (!registration.matches("[A-Za-z0-9 -]{2,20}")
                || !registration.matches(".*[A-Za-z0-9].*")) {

            throw new IllegalArgumentException(
                    "Please enter a valid vehicle registration."
            );
        }

        if (serviceTypeBox.getValue() == null) {

            throw new IllegalArgumentException(
                    "Please select a service type."
            );
        }

        LocalDate appointmentDate =
                appointmentDatePicker.getValue();

        if (appointmentDate == null) {

            throw new IllegalArgumentException(
                    "Please select an appointment date."
            );
        }

        if (appointmentDate.isBefore(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Appointment date cannot be in the past."
            );
        }

        String appointmentTime =
                appointmentTimeBox.getValue();

        if (appointmentTime == null) {

            throw new IllegalArgumentException(
                    "Please select an appointment time."
            );
        }

        if (appointmentDate.equals(LocalDate.now())
                && !LocalTime.parse(appointmentTime)
                             .isAfter(LocalTime.now())) {

            throw new IllegalArgumentException(
                    "Appointment time must be in the future."
            );
        }
    }

    // Book Service button event
    private void bookService() {

        try {

            validateInput();

            ServiceBooking booking =
                    new ServiceBooking(

                    0,
                    customerIdField.getText().trim(),
                    customerNameField.getText().trim(),
                    phoneField.getText().trim(),

                    registrationField.getText()
                                     .trim()
                                     .toUpperCase(Locale.ROOT),

                    vehicleModelField.getText().trim(),
                    serviceTypeBox.getValue(),
                    appointmentDatePicker.getValue(),
                    appointmentTimeBox.getValue()
            );

            startTask(
                    booking,
                    "INSERT",
                    "Saving service booking..."
            );

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());

        } catch (Exception e) {

            e.printStackTrace();

            showError(
                    "An unexpected error occurred."
            );
        }
    }

    // View Bookings button event
    private void viewBookings() {

        startTask(
                null,
                "SELECT",
                "Retrieving service bookings..."
        );
    }

    // Start a background thread
    private void startTask(ServiceBooking booking,
                           String operation,
                           String message) {

        try {

            setBusy(true);

            statusLabel.setStyle(
                    "-fx-text-fill: #1d4ed8;"
            );

            statusLabel.setText(message);

            BookingTask task = new BookingTask(
                    bookingDao,
                    this,
                    booking,
                    operation
            );

            Thread worker = new Thread(task);

            worker.setDaemon(true);

            worker.start();

        } catch (RuntimeException e) {

            e.printStackTrace();

            showError("Unable to start database operation.");
        }
    }

    // Called after a successful INSERT
    public void bookingSaved() {

        clearForm();

        setBusy(false);

        statusLabel.setStyle(
                "-fx-text-fill: #15803d;"
        );

        statusLabel.setText(
                "Service booking successfully saved. "
                + "Click View Bookings to retrieve it."
        );
    }

    // Called after a successful SELECT
    public void displayBookings(
            List<ServiceBooking> bookings) {

        bookingTable.getItems().setAll(bookings);

        setBusy(false);

        statusLabel.setStyle(
                "-fx-text-fill: #15803d;"
        );

        statusLabel.setText(
                bookings.size()
                + " service booking(s) retrieved."
        );
    }

    // Display validation and database errors
    public void showError(String message) {

        setBusy(false);

        statusLabel.setStyle(
                "-fx-text-fill: #dc2626;"
        );

        statusLabel.setText(message);
    }

    // Disable controls during background operations
    private void setBusy(boolean busy) {

        bookButton.setDisable(busy);
        viewButton.setDisable(busy);

        customerIdField.setDisable(busy);
        customerNameField.setDisable(busy);
        phoneField.setDisable(busy);
        registrationField.setDisable(busy);
        vehicleModelField.setDisable(busy);

        serviceTypeBox.setDisable(busy);
        appointmentDatePicker.setDisable(busy);
        appointmentTimeBox.setDisable(busy);

        progress.setVisible(busy);
    }

    // Clear form after a successful booking
    private void clearForm() {

        customerIdField.clear();
        customerNameField.clear();
        phoneField.clear();
        registrationField.clear();
        vehicleModelField.clear();

        serviceTypeBox.setValue(null);
        appointmentDatePicker.setValue(null);
        appointmentTimeBox.setValue(null);
    }

    // Configure all TableView columns
    private void configureTable() {

        addColumn(
                "Booking ID",
                ServiceBooking::getBookingId,
                80
        );

        addColumn(
                "Customer ID",
                ServiceBooking::getCustomerId,
                100
        );

        addColumn(
                "Customer Name",
                ServiceBooking::getCustomerName,
                140
        );

        addColumn(
                "Phone Number",
                ServiceBooking::getPhoneNumber,
                120
        );

        addColumn(
                "Registration",
                ServiceBooking::getVehicleRegistration,
                110
        );

        addColumn(
                "Vehicle Model",
                ServiceBooking::getVehicleModel,
                150
        );

        addColumn(
                "Service Type",
                ServiceBooking::getServiceType,
                150
        );

        addColumn(
                "Date",
                ServiceBooking::getAppointmentDate,
                110
        );

        addColumn(
                "Time",
                ServiceBooking::getAppointmentTime,
                80
        );

        bookingTable.setPlaceholder(
                new Label("Click View Bookings to load records.")
        );
    }

    // Reusable method to create a table column
    private <T> void addColumn(
            String title,
            Function<ServiceBooking, T> getter,
            double width) {

        TableColumn<ServiceBooking, T> column =
                new TableColumn<>(title);

        column.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        getter.apply(data.getValue())
                )
        );

        column.setPrefWidth(width);

        bookingTable.getColumns().add(column);
    }
}