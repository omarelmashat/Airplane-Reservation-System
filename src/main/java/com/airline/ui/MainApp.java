package com.airline.ui;

import com.airline.controller.BookingController;
import com.airline.controller.FlightController;
import com.airline.service.ReservationService;
import com.airline.service.SampleData;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/** Application entry point: builds the model, the controllers and the three screens, then shows the window. */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        ReservationService service = new ReservationService();
        SampleData.load(service);

        FlightController flightController = new FlightController(service);
        BookingController bookingController = new BookingController(service);

        BookingsView bookingsView = new BookingsView(bookingController, () -> { });
        FlightsView flightsView = new FlightsView(flightController, bookingController, bookingsView::refresh);
        AddFlightView addFlightView = new AddFlightView(flightController, flightsView::refresh);

        TabPane tabs = new TabPane();
        tabs.getTabs().add(tab("Flights", flightsView.getRoot()));
        tabs.getTabs().add(tab("Bookings", bookingsView.getRoot()));
        tabs.getTabs().add(tab("Add flight (admin)", addFlightView.getRoot()));
        tabs.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            flightsView.refresh();
            bookingsView.refresh();
        });

        Label title = new Label("Airline Reservation System");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        title.setPadding(new Insets(12, 15, 4, 15));

        BorderPane root = new BorderPane();
        root.setTop(title);
        root.setCenter(tabs);

        stage.setTitle("Airline Reservation System");
        stage.setScene(new Scene(root, 1150, 680));
        stage.show();
    }

    private static Tab tab(String title, Node content) {
        Tab tab = new Tab(title);
        tab.setContent(content);
        tab.setClosable(false);
        return tab;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
