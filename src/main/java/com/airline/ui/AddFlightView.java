package com.airline.ui;

import com.airline.controller.FlightController;
import com.airline.exception.AirlineException;
import com.airline.model.Airline;
import com.airline.model.Flight;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/** "Add flight" tab (admin): the chosen type decides which Flight subclass the controller creates. */
class AddFlightView {
    private final FlightController controller;
    private final Runnable onFlightAdded;

    private final ComboBox<String> typeBox = new ComboBox<>();
    private final TextField numberField = new TextField();
    private final ComboBox<Airline> airlineBox = new ComboBox<>();
    private final TextField originField = new TextField();
    private final TextField destinationField = new TextField();
    private final DatePicker datePicker = new DatePicker();
    private final TextField timeField = new TextField("09:00");
    private final TextField durationField = new TextField();
    private final TextField fareField = new TextField();
    private final GridPane root = new GridPane();

    AddFlightView(FlightController controller, Runnable onFlightAdded) {
        this.controller = controller;
        this.onFlightAdded = onFlightAdded;
        build();
    }

    Node getRoot() {
        return root;
    }

    private void build() {
        typeBox.getItems().addAll(FlightController.FLIGHT_TYPES);
        typeBox.setValue(FlightController.FLIGHT_TYPES[0]);
        airlineBox.getItems().addAll(controller.getAirlines());
        datePicker.setValue(LocalDate.now().plusDays(7));
        durationField.setPromptText("minutes, e.g. 90");
        fareField.setPromptText("base economy fare, e.g. 120");
        numberField.setPromptText("e.g. MS555");

        Button addButton = new Button("Add flight");
        addButton.setOnAction(e -> addFlight());

        root.setHgap(12);
        root.setVgap(10);
        root.setPadding(new Insets(20));
        int row = 0;
        root.add(new Label("Flight type"), 0, row);
        root.add(typeBox, 1, row++);
        root.add(new Label("Flight number"), 0, row);
        root.add(numberField, 1, row++);
        root.add(new Label("Airline"), 0, row);
        root.add(airlineBox, 1, row++);
        root.add(new Label("From"), 0, row);
        root.add(originField, 1, row++);
        root.add(new Label("To"), 0, row);
        root.add(destinationField, 1, row++);
        root.add(new Label("Date"), 0, row);
        root.add(datePicker, 1, row++);
        root.add(new Label("Time (HH:mm)"), 0, row);
        root.add(timeField, 1, row++);
        root.add(new Label("Duration"), 0, row);
        root.add(durationField, 1, row++);
        root.add(new Label("Base fare ($)"), 0, row);
        root.add(fareField, 1, row++);
        root.add(addButton, 1, row);
    }

    private void addFlight() {
        try {
            Airline airline = airlineBox.getValue();
            LocalDate date = datePicker.getValue();
            if (airline == null || date == null) {
                throw new IllegalArgumentException("Please choose an airline and a date");
            }
            LocalTime time = LocalTime.parse(timeField.getText().trim());
            int duration = Integer.parseInt(durationField.getText().trim());
            double fare = Double.parseDouble(fareField.getText().trim());

            Flight flight = controller.addFlight(typeBox.getValue(), numberField.getText(), airline.getCode(),
                    originField.getText(), destinationField.getText(), LocalDateTime.of(date, time), duration, fare);

            UiUtil.info("Flight added", flight + "  (" + flight.getFlightType() + ")\n" + flight.getDetails());
            numberField.clear();
            originField.clear();
            destinationField.clear();
            durationField.clear();
            fareField.clear();
            onFlightAdded.run();
        } catch (AirlineException ex) {
            UiUtil.error(ex.getMessage());
        } catch (DateTimeParseException ex) {
            UiUtil.error("Time must look like 09:30");
        } catch (NumberFormatException ex) {
            UiUtil.error("Duration and fare must be numbers.");
        } catch (IllegalArgumentException ex) {
            UiUtil.error(ex.getMessage());                       // rules from the model: same city, negative fare...
        }
    }
}
