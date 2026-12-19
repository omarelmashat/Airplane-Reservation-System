package com.airline.ui;

import com.airline.controller.BookingController;
import com.airline.controller.FlightController;
import com.airline.controller.SortOption;
import com.airline.model.Flight;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * "Flights" tab: search by origin/destination, choose how to sort, pick a flight and press Book.
 * The view never touches the model's data rules: it asks FlightController for a sorted list.
 */
class FlightsView {
    private final FlightController flightController;
    private final BookingController bookingController;
    private final Runnable onBookingChanged;

    private final TableView<Flight> table = new TableView<>();
    private final TextField fromField = new TextField();
    private final TextField toField = new TextField();
    private final ComboBox<SortOption> sortBox = new ComboBox<>();
    private final Label countLabel = new Label();
    private final Label detailsLabel = new Label();
    private final VBox root = new VBox(10);

    FlightsView(FlightController flightController, BookingController bookingController, Runnable onBookingChanged) {
        this.flightController = flightController;
        this.bookingController = bookingController;
        this.onBookingChanged = onBookingChanged;
        build();
        refresh();
    }

    Node getRoot() {
        return root;
    }

    private void build() {
        fromField.setPromptText("e.g. Cairo");
        toField.setPromptText("e.g. Dubai");
        sortBox.getItems().addAll(SortOption.values());
        sortBox.setValue(SortOption.PRICE);

        Button searchButton = new Button("Search");
        searchButton.setOnAction(e -> refresh());
        sortBox.setOnAction(e -> refresh());       // choosing a new sort order re-sorts the list at once

        HBox filterBar = new HBox(10, new Label("From:"), fromField, new Label("To:"), toField,
                new Label("Sort by:"), sortBox, searchButton);
        filterBar.setAlignment(Pos.CENTER_LEFT);

        table.getColumns().add(UiUtil.<Flight>column("Flight", 80, Flight::getFlightNumber));
        table.getColumns().add(UiUtil.<Flight>column("Airline", 110, f -> f.getAirline().getName()));
        table.getColumns().add(UiUtil.<Flight>column("Type", 100, Flight::getFlightType));
        table.getColumns().add(UiUtil.<Flight>column("From", 120, Flight::getOrigin));
        table.getColumns().add(UiUtil.<Flight>column("To", 130, Flight::getDestination));
        table.getColumns().add(UiUtil.<Flight>column("Departs", 140, f -> UiUtil.dateTime(f.getDepartureTime())));
        table.getColumns().add(UiUtil.<Flight>column("Duration", 80, f -> UiUtil.duration(f.getDurationMinutes())));
        table.getColumns().add(UiUtil.<Flight>column("From price", 100, f -> UiUtil.money(f.getStartingFare())));
        table.getColumns().add(UiUtil.<Flight>column("Seats left", 80, f -> String.valueOf(f.getAvailableSeatCount())));
        table.setPlaceholder(new Label("No flights match your search."));
        VBox.setVgrow(table, Priority.ALWAYS);

        // polymorphism on screen: getDetails() returns different text for each Flight subclass
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldFlight, flight) ->
                detailsLabel.setText(flight == null ? "" : flight.getFlightType() + " flight: " + flight.getDetails()));

        Button bookButton = new Button("Book selected flight...");
        bookButton.setOnAction(e -> bookSelected());
        HBox bottomBar = new HBox(15, bookButton, detailsLabel, countLabel);
        bottomBar.setAlignment(Pos.CENTER_LEFT);

        root.setPadding(new Insets(15));
        root.getChildren().addAll(filterBar, table, bottomBar);
    }

    void refresh() {
        List<Flight> flights = flightController.getFlights(fromField.getText(), toField.getText(), sortBox.getValue());
        table.setItems(FXCollections.observableArrayList(flights));
        countLabel.setText(flights.size() + " flights");
    }

    private void bookSelected() {
        Flight flight = table.getSelectionModel().getSelectedItem();
        if (flight == null) {
            UiUtil.error("Please select a flight first.");
            return;
        }
        if (!flight.hasAvailability()) {
            UiUtil.error("Flight " + flight.getFlightNumber() + " is full.");
            return;
        }
        new BookingDialog(bookingController, flight).showAndWait();
        refresh();
        onBookingChanged.run();
    }
}
