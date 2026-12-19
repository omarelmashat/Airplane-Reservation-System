package com.airline.ui;

import com.airline.controller.BookingController;
import com.airline.exception.AirlineException;
import com.airline.model.Booking;
import com.airline.model.Flight;
import com.airline.model.Passenger;
import com.airline.model.Seat;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

/**
 * Pop-up window for booking one flight: passenger details, seat, payment method.
 * Every business error comes back from the controller as an AirlineException and is shown in a
 * message box, so the window stays open and the user can correct the input and try again.
 */
class BookingDialog extends Stage {
    private final BookingController controller;
    private final Flight flight;

    private final TextField nameField = new TextField();
    private final TextField emailField = new TextField();
    private final TextField passportField = new TextField();
    private final CheckBox premiumBox = new CheckBox("Premium member (15% discount)");
    private final ComboBox<Seat> seatBox = new ComboBox<>();
    private final Label seatInfo = new Label("");
    private final ComboBox<String> methodBox = new ComboBox<>();
    private final TextField paymentField = new TextField();

    BookingDialog(BookingController controller, Flight flight) {
        this.controller = controller;
        this.flight = flight;
        initModality(Modality.APPLICATION_MODAL);
        setTitle("Book " + flight);
        setScene(new Scene(buildForm()));
    }

    private GridPane buildForm() {
        Label header = new Label(flight + "  |  " + flight.getFlightType() + "  |  " + UiUtil.dateTime(flight.getDepartureTime()));
        header.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        passportField.setPromptText(flight.requiresPassport() ? "Required for international flights" : "Optional");

        // each seat is shown with its own fare: calculateFare() is polymorphic (Domestic/International/Charter)
        seatBox.getItems().addAll(flight.getAvailableSeats());
        seatBox.setConverter(new StringConverter<Seat>() {
            @Override
            public String toString(Seat seat) {
                return seat == null ? "" : seat + "  -  " + UiUtil.money(flight.calculateFare(seat));
            }

            @Override
            public Seat fromString(String text) {
                return null;
            }
        });
        seatBox.valueProperty().addListener((obs, oldSeat, seat) ->
                seatInfo.setText(seat == null ? "" : seat.getAmenities()));

        methodBox.getItems().addAll(BookingController.PAYMENT_METHODS);
        methodBox.setValue(BookingController.PAYMENT_METHODS[0]);
        updatePaymentPrompt();
        methodBox.setOnAction(e -> updatePaymentPrompt());

        Button confirm = new Button("Confirm booking");
        confirm.setOnAction(e -> confirmBooking());
        Button cancel = new Button("Close");
        cancel.setOnAction(e -> close());

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));
        grid.add(header, 0, 0, 2, 1);
        grid.add(new Label("Full name"), 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(new Label("E-mail"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Passport no."), 0, 3);
        grid.add(passportField, 1, 3);
        grid.add(premiumBox, 1, 4);
        grid.add(new Label("Seat"), 0, 5);
        grid.add(seatBox, 1, 5);
        grid.add(seatInfo, 1, 6);
        grid.add(new Label("Pay by"), 0, 7);
        grid.add(methodBox, 1, 7);
        grid.add(new Label("Payment detail"), 0, 8);
        grid.add(paymentField, 1, 8);
        grid.add(new HBox(10, confirm, cancel), 1, 9);
        return grid;
    }

    private void updatePaymentPrompt() {
        String method = methodBox.getValue();
        if ("Credit Card".equals(method)) {
            paymentField.setPromptText("16-digit card number (ending 0000 is declined)");
        } else if ("Cash".equals(method)) {
            paymentField.setPromptText("Cash handed over, e.g. 500");
        } else {
            paymentField.setPromptText("Wallet balance, e.g. 500");
        }
    }

    private void confirmBooking() {
        Seat seat = seatBox.getValue();
        if (seat == null) {
            UiUtil.error("Please choose a seat.");
            return;
        }
        try {
            Passenger passenger = controller.registerPassenger(nameField.getText(), emailField.getText(),
                    passportField.getText(), premiumBox.isSelected());
            Booking booking = controller.book(passenger, flight, seat.getSeatNumber(),
                    methodBox.getValue(), paymentField.getText());
            UiUtil.info("Booking confirmed", booking.summary());
            close();
        } catch (AirlineException ex) {
            UiUtil.error(ex.getMessage());                       // seat taken, payment failed, no passport...
        } catch (IllegalArgumentException ex) {
            UiUtil.error("Invalid input: " + ex.getMessage());   // empty name, bad e-mail...
        }
    }
}
