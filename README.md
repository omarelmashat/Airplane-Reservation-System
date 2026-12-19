<<<<<<< HEAD
# Airline Reservation System

CSE 331s/339s Advanced Computer Programming, Fall 2026: Object-Oriented Programming project (JavaFX, JUnit 5).

Search upcoming flights, sort them, book a seat with a payment method, and cancel bookings. Flights come in three
kinds (domestic, international, charter) with different pricing rules; seats come in three classes.

## Requirements
- JDK 17 or newer
- Maven 3.8+ (downloads JavaFX 21 and JUnit 5 automatically)

## Run
```bash
mvn test            # 40 unit tests
mvn javafx:run      # start the GUI
```
In an IDE (IntelliJ / Eclipse) run `com.airline.Launcher` (this avoids the "JavaFX runtime components are missing" error).

## Try these in the demo
| What | How |
|------|-----|
| Sorting | Flights tab, *Sort by* (price / departure / duration / destination) |
| Polymorphism | Select flights of different types; open *Book* and compare the fare of the same seat class |
| Discounts | Tick *Premium member* when booking (15% off) |
| Payment failure | Credit card number ending in `0000` is declined; the seat is released again |
| Other errors | International flight without passport, cash below the fare, booking a taken seat, cancelling twice |

## Design in one minute
```
ui (JavaFX views)  ->  controller  ->  service  ->  model
                                         |
                              exception + util (GenericSorter)
```
* **Inheritance + abstract classes:** `Flight` (Domestic / International / Charter), `Seat` (Economy / Business / First), `Person` (Passenger / PremiumPassenger), `Payment` (CreditCard / Cash / Wallet).
* **Interfaces:** `Reservable` (implemented by `Flight`), `Payable` (implemented by `Booking`), plus `Comparable<Flight>`.
* **Polymorphism:** `calculateFare`, `getPriceMultiplier`, `getDiscountRate`, `doProcess`, `getDetails`.
* **Encapsulation:** private fields; state changes only through validated methods (`Seat.reserve()`, `Person.setEmail()` ...).
* **Generic sort:** `GenericSorter.sort(List<E>, Comparator<? super E>)` sorts the bold entity (flights).
* **Exception handling:** checked `AirlineException` hierarchy; rollback in `ReservationService.bookSeat`; GUI shows messages in alerts.
* **Unit tests (bonus):** `src/test/java`: fares, sorting, payments, booking rules, rollback, controllers.

Team split and presentation plan: [`docs/TEAM_SECTIONS.md`](docs/TEAM_SECTIONS.md). UML: `docs/uml_model.png`, `docs/uml_app.png`.
=======
# Airplane-Reservation-System
>>>>>>> 3268112ab3353c808f6681195ee15fca50d2a612
