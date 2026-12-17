
package application;

import java.time.LocalDate;

import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Main extends Application {

    private TextField customerIdField;
    private TextField customerNameField;
    private TextField phoneField;
    private TextField registrationField;
    private TextField vehicleModelField;

    private ComboBox<String> serviceComboBox;
    private DatePicker datePicker;
    private ComboBox<String> timeComboBox;

    private TableView<ServiceBooking> bookingTable;
    private Label statusLabel;

    private Button bookButton;
    private Button viewButton;

    @Override
    public void start(Stage primaryStage) {

        BorderPane root = new BorderPane();

        Label title = new Label("Vehicle Service Booking System");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        HBox titleBox = new HBox(title);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(20));
        root.setTop(titleBox);

        // Create the booking form.
        GridPane form = new GridPane();
        form.setPadding(new Insets(20));
        form.setHgap(15);
        form.setVgap(15);

        customerIdField = new TextField();
        customerNameField = new TextField();
        phoneField = new TextField();
        registrationField = new TextField();
        vehicleModelField = new TextField();

        customerIdField.setPromptText("Enter customer ID");
        customerNameField.setPromptText("Enter customer name");
        phoneField.setPromptText("Enter phone number");
        registrationField.setPromptText("Enter vehicle registration");
        vehicleModelField.setPromptText("Enter vehicle make and model");

        serviceComboBox = new ComboBox<>();
        serviceComboBox.getItems().addAll(
                "Oil Change",
                "Tire Service",
                "Brake Inspection",
                "General Maintenance"
        );
        serviceComboBox.setPromptText("Select service");

        datePicker = new DatePicker();
        datePicker.setPromptText("Select appointment date");

        // Prevent users from selecting past dates.
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isBefore(LocalDate.now()));
            }
        });

        timeComboBox = new ComboBox<>();
        timeComboBox.getItems().addAll(
                "09:00 AM",
                "10:00 AM",
                "11:00 AM",
                "12:00 PM",
                "01:00 PM",
                "02:00 PM",
                "03:00 PM",
                "04:00 PM"
        );
        timeComboBox.setPromptText("Select appointment time");

        // Add fields to the form.
        form.add(new Label("Customer ID:"), 0, 0);
        form.add(customerIdField, 1, 0);

        form.add(new Label("Customer Name:"), 0, 1);
        form.add(customerNameField, 1, 1);

        form.add(new Label("Phone Number:"), 0, 2);
        form.add(phoneField, 1, 2);

        form.add(new Label("Vehicle Registration Number:"), 0, 3);
        form.add(registrationField, 1, 3);

        form.add(new Label("Vehicle Make and Model:"), 0, 4);
        form.add(vehicleModelField, 1, 4);

        form.add(new Label("Service Type:"), 0, 5);
        form.add(serviceComboBox, 1, 5);

        form.add(new Label("Appointment Date:"), 0, 6);
        form.add(datePicker, 1, 6);

        form.add(new Label("Appointment Time:"), 0, 7);
        form.add(timeComboBox, 1, 7);

        bookButton = new Button("Book Service");
        viewButton = new Button("View Bookings");

        bookButton.setPrefWidth(140);
        viewButton.setPrefWidth(140);

        HBox buttonBox = new HBox(15, bookButton, viewButton);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(15));

        statusLabel = new Label("Welcome! Enter booking information.");

        VBox formSection = new VBox(10, form, buttonBox, statusLabel);
        formSection.setAlignment(Pos.CENTER);
        formSection.setPadding(new Insets(10));

        // Create the bookings table.
        bookingTable = new TableView<>();
        createTableColumns();
        bookingTable.setPrefHeight(280);

        VBox centerContent = new VBox(
                10,
                formSection,
                new Label("Saved Service Bookings"),
                bookingTable
        );

        centerContent.setPadding(new Insets(15));
        root.setCenter(centerContent);

        // Handle button clicks.
        bookButton.setOnAction(event -> bookService());
        viewButton.setOnAction(event -> viewBookings());

        Scene scene = new Scene(root, 1100, 850);

        primaryStage.setTitle("Vehicle Service Booking System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Create the columns for the bookings table.
    private void createTableColumns() {

        TableColumn<ServiceBooking, Number> idColumn =
                new TableColumn<>("Booking ID");
        idColumn.setCellValueFactory(data ->
                new SimpleIntegerProperty(data.getValue().getBookingId()));

        TableColumn<ServiceBooking, String> customerIdColumn =
                new TableColumn<>("Customer ID");
        customerIdColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getCustomerId()));

        TableColumn<ServiceBooking, String> customerColumn =
                new TableColumn<>("Customer Name");
        customerColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getCustomerName()));

        TableColumn<ServiceBooking, String> phoneColumn =
                new TableColumn<>("Phone");
        phoneColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getPhoneNumber()));

        TableColumn<ServiceBooking, String> registrationColumn =
                new TableColumn<>("Registration");
        registrationColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getVehicleRegistration()));

        TableColumn<ServiceBooking, String> vehicleColumn =
                new TableColumn<>("Vehicle");
        vehicleColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getVehicleModel()));

        TableColumn<ServiceBooking, String> serviceColumn =
                new TableColumn<>("Service");
        serviceColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getServiceType()));

        TableColumn<ServiceBooking, String> dateColumn =
                new TableColumn<>("Date");
        dateColumn.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getAppointmentDate().toString()));

        TableColumn<ServiceBooking, String> timeColumn =
                new TableColumn<>("Time");
        timeColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getAppointmentTime()));

        bookingTable.getColumns().addAll(
                idColumn,
                customerIdColumn,
                customerColumn,
                phoneColumn,
                registrationColumn,
                vehicleColumn,
                serviceColumn,
                dateColumn,
                timeColumn
        );
    }

    // Validate the form and save a booking.
    private void bookService() {

        try {
            String customerId = customerIdField.getText().trim();
            String customerName = customerNameField.getText().trim();
            String phone = phoneField.getText().trim();
            String registration = registrationField.getText().trim();
            String vehicleModel = vehicleModelField.getText().trim();

            String serviceType = serviceComboBox.getValue();
            LocalDate appointmentDate = datePicker.getValue();
            String appointmentTime = timeComboBox.getValue();

            // Check that all fields are completed.
            if (customerId.isEmpty() || customerName.isEmpty()
                    || phone.isEmpty() || registration.isEmpty()
                    || vehicleModel.isEmpty() || serviceType == null
                    || appointmentDate == null || appointmentTime == null) {

                statusLabel.setText("Please fill in all required fields.");
                return;
            }

            // Check the phone number.
            String digits = phone.replaceAll("[^0-9]", "");

            if (!phone.matches("[0-9+()\\- ]{7,20}")
                    || digits.length() < 7 || digits.length() > 15) {

                statusLabel.setText("Please enter a valid phone number.");
                return;
            }

            // Check the vehicle registration.
            if (!registration.matches(
                    "(?=.*[A-Za-z0-9])[A-Za-z0-9 -]{2,20}")) {

                statusLabel.setText(
                        "Please enter a valid vehicle registration.");
                return;
            }

            // Do not allow past appointment dates.
            if (appointmentDate.isBefore(LocalDate.now())) {
                statusLabel.setText(
                        "Appointment date cannot be in the past.");
                return;
            }

            ServiceBooking booking = new ServiceBooking(
                    0,
                    customerId,
                    customerName,
                    phone,
                    registration,
                    vehicleModel,
                    serviceType,
                    appointmentDate,
                    appointmentTime
            );

            bookButton.setDisable(true);
            viewButton.setDisable(true);
            statusLabel.setText("Saving booking...");

            // Run the database operation in a background thread.
            Thread thread = new Thread(
                    new BookingTask(
                            booking,
                            false,
                            bookings -> {
                                statusLabel.setText(
                                        "Service booking saved successfully!");
                                clearForm();
                                bookButton.setDisable(false);
                                viewButton.setDisable(false);
                            },
                            error -> {
                                statusLabel.setText(error);
                                bookButton.setDisable(false);
                                viewButton.setDisable(false);
                            }
                    )
            );

            thread.setDaemon(true);
            thread.start();

        } catch (RuntimeException exception) {
            statusLabel.setText(
                    "Unexpected Error: " + exception.getMessage());

            bookButton.setDisable(false);
            viewButton.setDisable(false);
        }
    }

    // Load saved bookings from the database.
    private void viewBookings() {

        try {
            bookButton.setDisable(true);
            viewButton.setDisable(true);
            statusLabel.setText("Loading bookings...");

            Thread thread = new Thread(
                    new BookingTask(
                            null,
                            true,
                            bookings -> {
                                bookingTable.getItems().setAll(bookings);

                                statusLabel.setText(
                                        "Bookings loaded: " + bookings.size());

                                bookButton.setDisable(false);
                                viewButton.setDisable(false);
                            },
                            error -> {
                                statusLabel.setText(error);
                                bookButton.setDisable(false);
                                viewButton.setDisable(false);
                            }
                    )
            );

            thread.setDaemon(true);
            thread.start();

        } catch (RuntimeException exception) {
            statusLabel.setText(
                    "Unexpected Error: " + exception.getMessage());

            bookButton.setDisable(false);
            viewButton.setDisable(false);
        }
    }

    // Clear the form after a successful booking.
    private void clearForm() {

        customerIdField.clear();
        customerNameField.clear();
        phoneField.clear();
        registrationField.clear();
        vehicleModelField.clear();

        serviceComboBox.setValue(null);
        datePicker.setValue(null);
        timeComboBox.setValue(null);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
