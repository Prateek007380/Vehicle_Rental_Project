# Running the CLI and understanding AOOP

## Run with Maven

Install JDK 21 and Maven. Open PowerShell in the folder containing this project's `pom.xml`.

~~~powershell
java -version
mvn -version
mvn test
mvn package
java -cp target/classes com.vehiclerental.VehicleRentalApplication
~~~

## Run without Maven

Only JDK 21 is needed for the CLI and the standalone contract checks.

~~~powershell
New-Item -ItemType Directory -Force target/classes | Out-Null
$javaFiles = @(Get-ChildItem src/main/java -Recurse -Filter *.java | ForEach-Object FullName)
javac --release 21 -d target/classes $javaFiles
java -cp target/classes com.vehiclerental.VehicleRentalApplication
~~~

To run the standalone checks after compiling the application:

~~~powershell
New-Item -ItemType Directory -Force target/test-classes | Out-Null
javac --release 21 -cp target/classes -d target/test-classes src/test/java/com/vehiclerental/DomainContractChecks.java
java -cp "target/classes;target/test-classes" com.vehiclerental.DomainContractChecks
~~~

## Try the menus

Use `customer@rental.local`, `manager@rental.local`, or `admin@rental.local` with password `Password123!`. Browse vehicles, book `V001` with a pickup and later return date, then log out. Sign in as the manager to process pickup and return using the booking ID. Data is held in memory and resets when the program exits.

## Concepts and their purpose

| Concept | Where and why |
| --- | --- |
| Invariants | `Money`, `VehicleId`, `UserId`, `BookingId`, `RentalPeriod`, `Vehicle`, `User` and `Booking` validate construction. A rental must end after pickup, prices must be positive, and deposits cannot be negative. |
| Broken guarantees and setters | The domain exposes no public setters. Vehicle fields are final. `reserve()` and `release()` return a new vehicle and enforce availability rules. This prevents callers from changing stored state through a reference. |
| Escaping references | Repository reads return immutable vehicles and bookings. Vehicle is sealed to the four final subclasses, so a mutable subclass cannot be introduced. |
| Mutable elements in immutable collections | `List.copyOf` protects the list structure. Its elements are safe here because the vehicle and booking objects are immutable. The notification inbox returns a snapshot of immutable strings. |
| Constructors | Constructors reject missing IDs, blank required text, invalid dates and invalid monetary amounts. This catches malformed objects at creation. |
| Money is a semantic value | `Money` wraps `BigDecimal`, validates non-negative values and uses two decimal places. Pricing, deposits, booking totals and payments use it. It has no currency code, so all amounts assume one currency. Values with fractional cents are rejected. Weekend pricing rounds the calculated total to cents using HALF_UP. |
| Type IDs | `VehicleId`, `UserId` and `BookingId` are distinct records. The compiler prevents passing a user ID where a vehicle ID is required. |
| Defensive copying | Repository and inbox lists are snapshots. Immutable domain objects can be shared safely. Vehicle state changes produce copies. |
| Illegal states | `Vehicle.reserve()` rejects a second reservation. `Booking.withStatus()` allows only CONFIRMED to ACTIVE and ACTIVE to COMPLETED. |
| Design by contract | Constructor checks establish invariants. `BookingService.book()` checks required inputs and availability before saving a confirmed booking. `changeStatus()` enforces lifecycle rules. |
| Preconditions | A booking requires a customer ID, existing available vehicle and valid rental period. Invalid inputs raise exceptions. |
| Postconditions | A successful booking returns a confirmed booking and stores the reserved vehicle. Completing a booking releases the vehicle. The contract checks exercise these outcomes. |
| Method contracts | Read the comments and checks in `BookingService`, `Vehicle`, `Booking` and `PricingStrategy`. They describe accepted inputs, results and invalid operations. |
| Abstraction and interfaces | Abstract `Vehicle` defines common state and the `specification()` contract. Pricing, payment, repository and notification interfaces define small capabilities. |
| Inheritance and polymorphism | Car, Bike, SUV and Truck extend Vehicle and provide their specifications. Code can work with Vehicle or PricingStrategy without selecting a concrete class. |
| Semantic classes | IDs, Money and RentalPeriod give domain concepts their own names and validation. They make method signatures clearer. |
| Cohesion | BookingService owns booking rules, Vehicle owns availability rules, and Cli handles terminal input and output. |
| Coupling | BookingService receives repository and pricing interfaces. The application entry point chooses implementations and supplies them to the CLI and service. |
| Collections and streams | The in-memory store uses maps. Streams filter bookings and vehicles for menus and reports. |

## SOLID in this project

- **Single responsibility** â€” Vehicle manages availability, Booking holds booking data and transitions, BookingService coordinates booking operations, and Cli handles interaction.
- **Open/closed** â€” Pricing can be extended by implementing PricingStrategy without changing BookingService. The sealed vehicle hierarchy deliberately requires an explicit change when adding a vehicle type.
- **Liskov substitution** â€” Each vehicle subtype supports the Vehicle contract. The copy operation preserves its concrete type.
- **Interface segregation** â€” VehicleRepository and BookingRepository expose separate capabilities. PaymentMethod and NotificationInbox provide focused contracts.
- **Dependency inversion** â€” BookingService depends on repository and pricing interfaces. VehicleRentalApplication wires the concrete implementations.

## Design patterns

- **Strategy** â€” WeekendPricingStrategy supplies the pricing algorithm through PricingStrategy.
- **Repository** â€” InMemoryStore implements the two repository interfaces.
- **Dependency injection** â€” Constructors receive collaborators from VehicleRentalApplication.
- **State transitions** â€” Booking validates transitions using BookingStatus. This is a state machine implemented with checks, without separate State pattern classes.
- **Observer-style notifications** â€” ConsoleNotificationObserver stores messages in an inbox. The CLI explicitly sends notifications after actions. There is no general subscription mechanism.
- **Simulated payment** â€” SimulatedPayment implements PaymentMethod and returns a demo receipt. It does not contact a payment provider.

## Scope and limitations

This is a single-threaded teaching CLI. Repository writes are not transactional and vehicle availability prevents multiple future bookings for the same vehicle even for different dates. The demo login uses hard-coded credentials and a placeholder password hash. Registration creates a user for the current menu session and does not persist login credentials. Payment is simulated and admin revenue is a sum of booking totals, not verified payments. PostgreSQL schema and legacy web projects remain separate from the CLI runtime.
please check it
