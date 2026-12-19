# Team sections: Airline Reservation System (CSE 331/339, Fall 2026)

5 members, 5 sections. Every member owns a set of files, has one unit-test file or a GUI to explain,
and presents one part of the 15-minute presentation. Replace "Member N" with your names.

| # | Section | Main files | ~Lines | OOP concepts you own |
|---|---------|-----------|-------:|----------------------|
| 1 | **Flights and Airline** (domain core) | `Flight`, `DomesticFlight`, `InternationalFlight`, `CharterFlight`, `Airline`, `Reservable`, `FlightTest` | 450 | Abstract class, inheritance hierarchy, polymorphic `calculateFare`, `Comparable`, interface `Reservable` |
| 2 | **Seats, People and Generic Sort** | `Seat` + 3 seat classes, `Person`, `Passenger`, `PremiumPassenger`, `GenericSorter`, `SortOption`, `GenericSorterTest` | 460 | Encapsulation (validation in setters), second hierarchy, **generic sort** |
| 3 | **Bookings and Payments** | `Booking`, `Payable`, `Payment` + 3 payment classes, status enums, `SampleData`, `IdGenerator`, `PaymentTest` | 390 | Interface `Payable`, abstract `Payment` with template method `process()`, polymorphism of payment types |
| 4 | **Business logic, Controllers and Exceptions** | `ReservationService`, `FlightController`, `BookingController`, 5 exception classes, `ReservationServiceTest` | 580 | Exception handling (custom checked hierarchy, rollback with try/catch), controllers, extension points |
| 5 | **JavaFX GUI and Demo** | `MainApp`, `FlightsView`, `BookingDialog`, `BookingsView`, `AddFlightView`, `UiUtil`, `Launcher`, `pom.xml` | 620 | GUI wired to controllers, GUI-level exception handling, live demo driver |

Package map: `model` (1, 2, 3) → `service` (4, 3) → `controller` (4, 2) → `ui` (5). `exception` (4) and `util` (2, 3) are used everywhere.

---

## Presentation running order (15 min, in the order required by the guidelines)

| Time | Part | Speaker | Slides |
|-----:|------|---------|--------|
| 0:00 to 3:00 | 1. System overview + UML + roles | **Member 1** (UML), everyone says their role in one line | 2 to 5 |
| 3:00 to 6:00 | 2. OOP concepts | **Member 2** encapsulation (1 min), **Member 3** interface/abstract/polymorphism (1 min), **Member 1** inheritance hierarchy and why (1 min) | 6 to 8 |
| 6:00 to 7:00 | 3. Generic sort | **Member 2** | 9 |
| 7:00 to 8:00 | 4. Exception handling | **Member 4** | 10 |
| 8:00 to 10:00 | 5. GUI walkthrough | **Member 5** | 11 |
| 10:00 to 13:00 | 6. Live demo | **Member 5** drives, the others narrate their part (script below) | 12 |
| 13:00 to 15:00 | 7. Q&A + individual roles (+ unit-test bonus) | **All**, about 20 seconds each | 13 to 14 |

Code and slides (PDF) go to LMS **24 hours before your slot**. Run `mvn test` and the demo once before you submit.

## Live demo script (3 minutes: rehearse it!)

1. **Member 5**, launch (`mvn javafx:run`): "Flights tab shows 10 upcoming flights of 3 types." Click a row: the details line changes per type (polymorphism).
2. **Member 2**, sorting: change *Sort by* to Departure, then Duration, then Destination. "One `GenericSorter`, different comparators."
3. **Member 1**, polymorphic fares: select `SV302` (International), click *Book*. Open the seat list: every seat shows its own fare. Then compare with `MS101` (Domestic) and `SM901` (Charter). Same seat class, three different fares.
4. **Member 3**, payments and discounts: book `MS101` seat `E1` with a **new e-mail** (a known e-mail reuses the existing passenger), tick *Premium*, pay by **Cash** `500`. Confirmation shows 15% off. Then book another seat with **Credit Card** `4111 1111 1111 1111`.
5. **Member 4**, exceptions (do these live):
   - International flight with an empty passport field (use a new e-mail): "International flights require a passport number."
   - Card `4111 1111 1111 0000`: "card was declined by the bank", then show the seat is still free (rollback).
   - Cash `10` on any flight: "insufficient cash".
   - Bookings tab: select a booking, cancel it, then cancel it again: "already cancelled".
   - "Seat already booked" cannot happen through the GUI (the dialog only lists free seats), so show the unit test `bookingAnAlreadyBookedSeatThrows` instead.
6. **Member 5**, close: Add flight tab, add a `Charter` flight, return to Flights and show that it appears and sorts correctly.

Test cards: any 16 digits works; **numbers ending in `0000` are declined** (simulated bank).

---

## Member 1: Flights and Airline

**You built:** the abstract `Flight` and its three subclasses. `Flight implements Comparable<Flight>, Reservable`. `calculateFare(Seat)`, `getFlightType()` and `getDetails()` are abstract, so each flight type decides its own price (5% tax / 15% + $45 / 25% premium). `requiresPassport()` is overridden only by `InternationalFlight`.

**Say (about 1 min, inheritance):** "A flight is a general idea; domestic, international and charter flights differ only in how they price a seat and what documents they need. So `Flight` holds everything shared (route, times, seats, availability, ordering) and subclasses override only the differences. Adding a flight type never touches the rest of the system."

**Likely questions**
- *Why abstract and not an interface?* Flights share state (route, seats) and code (`findSeat`, `compareTo`); an interface cannot hold that. The interface `Reservable` captures only the "has places to reserve" capability.
- *What is the natural order of a flight?* Cheapest base fare first, flight number as tie-breaker (`compareTo`). Other orders are comparators in `SortOption`.
- *How would you add a low-cost flight with a baggage fee?* New subclass `LowCostFlight extends Flight` (override 3 methods) + one `case` in `FlightController.addFlight` + one entry in `FLIGHT_TYPES`. Nothing else changes.

## Member 2: Seats, People and Generic Sort

**You built:** `Seat` (abstract) with Economy/Business/First (multipliers 1.0 / 2.2 / 3.5); `Person` (abstract) → `Passenger` → `PremiumPassenger`; `GenericSorter`; `SortOption`.

**Say (1 min, encapsulation):** "Fields are private. `Seat.booked` can change only through `reserve()` (which throws if already taken) and `release()`. `Person` validates in setters, so a Person can never exist with an empty name or an invalid e-mail." Show `Seat.reserve()` or `Person.setEmail()`.

**Say (1 min, generic sort):** "`GenericSorter.sort(List<E>, Comparator<? super E>)` is our own insertion sort. It is generic, so one method sorts flights by price, departure, duration or destination, and works for any type. It is stable. `FlightController.getFlights` calls it, and the GUI combo box only chooses which comparator." Show the 5-line loop and the `SortOption` enum.

**Likely questions**
- *Why `E extends Comparable<? super E>`?* So a subclass whose superclass implements `Comparable` still works.
- *Why insertion sort?* Simple, stable, and fine for a few hundred flights. Swapping the algorithm touches only this class.
- *Add a new sort order?* One new constant in `SortOption`, for example `SEATS_LEFT(..., Comparator.comparingInt(Flight::getAvailableSeatCount))`. The GUI list fills from `SortOption.values()`.

## Member 3: Bookings and Payments

**You built:** `Booking implements Payable`; abstract `Payment` with the **template method** `process(amount)` (validation + status in the base class, `doProcess` in the subclass); `CreditCardPayment`, `CashPayment`, `WalletPayment`; `SampleData`; `IdGenerator`.

**Say (1 min, interface/abstract/polymorphism):** "`Payable` is an interface: anything with an amount due. `Payment` is an abstract class because payments share state and the `process` workflow, but each method decides how it succeeds. `ReservationService` calls `payment.process(due)` and does not know which kind it is: that is polymorphism." Show `Payment.process` and one `doProcess`.

**Likely questions**
- *What is the template method?* `process()` is `final` and fixes the order: validate, `doProcess`, update status. Subclasses can change only the middle step.
- *Add Apple Pay?* New subclass of `Payment` (`doProcess`, `getMethodName`) + one `case` in `BookingController.createPayment` + one entry in `PAYMENT_METHODS`.
- *Why is the card number not shown anywhere?* `getMaskedNumber()` exposes only the last four digits (encapsulation).

## Member 4: Service, Controllers and Exceptions

**You built:** `ReservationService` (all business rules), the two controllers, and the exception hierarchy (`AirlineException` → `SeatUnavailableException`, `PaymentFailedException`, `EntityNotFoundException`, `InvalidBookingException`).

**Say (1 min, exceptions):** "Business errors are checked exceptions, so the compiler forces callers to handle them. In `bookSeat` we reserve the seat, then charge the payment inside a `try`. If the payment throws, the `catch` releases the seat and rethrows, so a failed payment never leaves a seat locked. The GUI catches `AirlineException` and shows the message in an alert; bad input (`IllegalArgumentException`, `NumberFormatException`) is caught separately." Show `ReservationService.bookSeat` (try/catch) and the catch in `BookingDialog.confirmBooking`.

**Likely questions**
- *Why checked exceptions?* They describe expected business failures the caller must decide about; programmer errors (null, invalid arguments) use unchecked `IllegalArgumentException`.
- *Why a base class `AirlineException`?* The GUI can catch all business errors with one `catch`, or a specific one when it wants different behaviour.
- *Why controllers?* The GUI never calls the model directly; controllers translate user input (strings) into model calls, so the logic can be unit-tested without JavaFX.
- *Why a `Clock` in the service?* Tests freeze time, so "flight already departed" is testable without waiting.

## Member 5: JavaFX GUI and Demo

**You built:** three tabs (Flights, Bookings, Add flight), the booking dialog, the demo flow, `pom.xml` and `Launcher`.

**Say (2 min, GUI walkthrough):** "`MainApp` creates the `ReservationService`, loads sample data, creates the two controllers and passes them to the views. Views never contain business rules: `FlightsView` asks `FlightController.getFlights(from, to, sortOption)`; `BookingDialog` calls `BookingController.registerPassenger` and `.book`; `BookingsView` calls `.cancel`. Controllers call the service, the service uses the model. When an exception comes back, the view shows it in an alert." Show the layer diagram slide, then one handler (`confirmBooking`).

**Likely questions**
- *How does the GUI refresh after a booking?* The `Runnable` callback passed to each view re-queries the controller; tables are rebuilt from the model.
- *Why no FXML?* Code-only views keep the project small and every control visible in one file; FXML would split the same code across files without changing the design.
- *Add a new screen?* New view class + one more `Tab` in `MainApp`; no change to the model.

---

## Extensions with minimal code changes (grading item)

| Extension | What changes |
|-----------|--------------|
| New flight type | 1 new subclass of `Flight` + 1 `case` in `FlightController` + 1 name in `FLIGHT_TYPES` |
| New seat class (e.g. Premium Economy) | 1 new subclass of `Seat`; the `Flight` constructor decides how many to create |
| New payment method | 1 new subclass of `Payment` + 1 `case` in `BookingController` + 1 name in `PAYMENT_METHODS` |
| New sort order | 1 constant in `SortOption` (GUI list and sorting update automatically) |
| New kind of customer (staff, student) | 1 subclass of `Passenger` overriding `getDiscountRate()` |
| Save/load data | Only `ReservationService` (+ a small repository class); model and GUI untouched |
| Seat map screen | New view only; uses `Flight.getSeats()` |

## Git workflow (suggested)

One branch per member, merge into `main` in this order: 2 and 3 → 1 → 4 → 5. Nobody edits another member's files without telling them. `mvn test` must pass before every merge.
