package com.airline.ui;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;

/** Small helpers shared by all screens. */
final class UiUtil {
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("EEE dd MMM, HH:mm");

    private UiUtil() {
    }

    /** Builds a read-only text column from a getter, e.g. column("No.", 80, Flight::getFlightNumber). */
    static <S> TableColumn<S, String> column(String title, double width, Function<S, String> getter) {
        TableColumn<S, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(getter.apply(cell.getValue())));
        column.setPrefWidth(width);
        return column;
    }

    static void error(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText("Something went wrong");
        alert.showAndWait();
    }

    static void info(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setHeaderText(title);
        alert.showAndWait();
    }

    static String money(double amount) {
        return String.format("$%.2f", amount);
    }

    static String dateTime(LocalDateTime value) {
        return DATE_TIME.format(value);
    }

    static String duration(int minutes) {
        return (minutes / 60) + "h " + String.format("%02d", minutes % 60) + "m";
    }
}
