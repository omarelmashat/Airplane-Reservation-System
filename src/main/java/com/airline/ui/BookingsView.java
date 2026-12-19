package com.airline.ui;

import com.airline.controller.BookingController;
import com.airline.exception.AirlineException;
import com.airline.model.Booking;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** "Bookings" tab: every booking made so far, with a Cancel button. */
class BookingsView {
    private final BookingController controller;
    private final Runnable onBookingChanged;
    private final TableView<Booking> table = new TableView<>();
    private final VBox root = new VBox(10);

    BookingsView(BookingController controller, Runnable onBookingChanged) {
        this.controller = controller;
        this.onBookingChanged = onBookingChanged;
        build();
        refresh();
    }

    Node getRoot() {
        return root;
    }

    private void build() {
        table.getColumns().add(UiUtil.<Booking>column("Booking", 90, Booking::getBookingId));
        table.getColumns().add(UiUtil.<Booking>column("Passenger", 140, b -> b.getPassenger().getName()));
        table.getColumns().add(UiUtil.<Booking>column("Flight", 80, b -> b.getFlight().getFlightNumber()));
        table.getColumns().add(UiUtil.<Booking>column("Route", 200,
                b -> b.getFlight().getOrigin() + " -> " + b.getFlight().getDestination()));
        table.getColumns().add(UiUtil.<Booking>column("Departs", 140, b -> UiUtil.dateTime(b.getFlight().getDepartureTime())));
        table.getColumns().add(UiUtil.<Booking>column("Seat", 70, b -> b.getSeat().getSeatNumber()));
        table.getColumns().add(UiUtil.<Booking>column("Class", 80, b -> b.getSeat().getSeatClassName()));
        table.getColumns().add(UiUtil.<Booking>column("Paid", 80, Booking::formatAmount));
        table.getColumns().add(UiUtil.<Booking>column("Method", 100, b -> b.getPayment().getMethodName()));
        table.getColumns().add(UiUtil.<Booking>column("Status", 100, b -> b.getStatus().toString()));
        table.setPlaceholder(new Label("No bookings yet. Book a flight from the Flights tab."));
        VBox.setVgrow(table, Priority.ALWAYS);

        Button cancelButton = new Button("Cancel selected booking");
        cancelButton.setOnAction(e -> cancelSelected());
        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(e -> refresh());
        HBox buttons = new HBox(10, cancelButton, refreshButton);
        buttons.setAlignment(Pos.CENTER_LEFT);

        root.setPadding(new Insets(15));
        root.getChildren().addAll(table, buttons);
    }

    void refresh() {
        table.setItems(FXCollections.observableArrayList(controller.getBookings()));
    }

    private void cancelSelected() {
        Booking selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtil.error("Please select a booking first.");
            return;
        }
        try {
            Booking cancelled = controller.cancel(selected.getBookingId());
            UiUtil.info("Booking cancelled", "Seat " + cancelled.getSeat().getSeatNumber()
                    + " is free again and " + cancelled.formatAmount() + " was refunded.");
            refresh();
            onBookingChanged.run();
        } catch (AirlineException ex) {
            UiUtil.error(ex.getMessage());                       // e.g. already cancelled / flight departed
        }
    }
}
