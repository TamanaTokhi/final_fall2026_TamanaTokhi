
package application;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javafx.application.Platform;

public class BookingTask implements Runnable {

    private final ServiceBooking booking;
    private final boolean viewBookings;
    private final Consumer<List<ServiceBooking>> onSuccess;
    private final Consumer<String> onError;

    public BookingTask(
            ServiceBooking booking,
            boolean viewBookings,
            Consumer<List<ServiceBooking>> onSuccess,
            Consumer<String> onError) {

        this.booking = booking;
        this.viewBookings = viewBookings;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    public void run() {

        try {

            if (viewBookings) {

                List<ServiceBooking> bookings = new ArrayList<>();

                String sql = "SELECT * FROM service_booking ORDER BY booking_id DESC";

                try (
                        Connection connection =
                                DatabaseConnection.getDBConnection();

                        PreparedStatement statement =
                                connection.prepareStatement(sql);

                        ResultSet result = statement.executeQuery()
                ) {

                    while (result.next()) {

                        ServiceBooking service = new ServiceBooking(
                                result.getInt("booking_id"),
                                result.getString("customer_id"),
                                result.getString("customer_name"),
                                result.getString("phone_number"),
                                result.getString("vehicle_registration"),
                                result.getString("vehicle_model"),
                                result.getString("service_type"),
                                result.getDate("appointment_date").toLocalDate(),
                                result.getString("appointment_time")
                        );

                        bookings.add(service);
                    }
                }

                Platform.runLater(() -> onSuccess.accept(bookings));

            } else {

                String sql = "INSERT INTO service_booking "
                        + "(customer_id, customer_name, phone_number, "
                        + "vehicle_registration, vehicle_model, "
                        + "service_type, appointment_date, appointment_time) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

                try (
                        Connection connection =
                                DatabaseConnection.getDBConnection();

                        PreparedStatement statement =
                                connection.prepareStatement(sql)
                ) {

                    statement.setString(1, booking.getCustomerId());
                    statement.setString(2, booking.getCustomerName());
                    statement.setString(3, booking.getPhoneNumber());
                    statement.setString(4, booking.getVehicleRegistration());
                    statement.setString(5, booking.getVehicleModel());
                    statement.setString(6, booking.getServiceType());

                    statement.setDate(
                            7,
                            java.sql.Date.valueOf(
                                    booking.getAppointmentDate()
                            )
                    );

                    statement.setString(8, booking.getAppointmentTime());

                    statement.executeUpdate();
                }

                Platform.runLater(() ->
                        onSuccess.accept(new ArrayList<>())
                );
            }

        } catch (SQLException | RuntimeException exception) {

            String message = exception.getMessage();

            if (message == null || message.isBlank()) {
                message = "An unexpected database error occurred.";
            }

            String errorMessage = "Database Error: " + message;

            Platform.runLater(() -> onError.accept(errorMessage));
        }
    }
}
