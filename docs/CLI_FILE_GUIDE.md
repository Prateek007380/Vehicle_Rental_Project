# CLI file guide and AOOP concepts

The CLI source files are in `src/main/java/com/vehiclerental/`. Each top-level Java type has its own file in the original package.

## File groups

| Purpose | Files |
| --- | --- |
| Entry point and terminal menus | VehicleRentalApplication, Cli |
| Vehicle hierarchy | Vehicle, Car, Bike, SUV, Truck |
| Domain values and states | VehicleId, RentalPeriod, Money, User, Booking, Role, Category, BookingStatus |
| Booking rules | BookingService |
| Pricing | PricingStrategy, WeekendPricingStrategy |
| Payments | PaymentMethod, SimulatedPayment |
| Notifications | NotificationObserver, ConsoleNotificationObserver |
| Data access | VehicleRepository, BookingRepository, InMemoryStore |

## Concepts demonstrated

- Encapsulation — Vehicle keeps fields private and changes availability through reserve() and release().
- Abstraction — Vehicle is abstract and declares specification(). Interfaces define contracts for pricing, payments, notifications and repositories.
- Inheritance — Car, Bike, SUV and Truck extend Vehicle.
- Polymorphism — Vehicle subclasses provide their own specification() implementations. BookingService calls pricing through the PricingStrategy interface.
- Strategy — WeekendPricingStrategy supplies the pricing algorithm through PricingStrategy.
- Repository and dependency inversion — BookingService receives repository interfaces and a pricing strategy through its constructor. InMemoryStore implements both repository interfaces.
- Records and value objects — VehicleId and RentalPeriod validate constructor inputs. Money also validates its amount, although the current booking flow uses BigDecimal directly.
- State transitions — Cli.changeStatus() checks transitions between CONFIRMED, ACTIVE and COMPLETED.
- Notification interface — ConsoleNotificationObserver implements NotificationObserver and stores messages in an in-memory inbox. The current implementation is a simplified notification mechanism.
- Simulated payments — SimulatedPayment implements PaymentMethod and generates a reference. The CLI constructs it directly.
- Collections and streams — Maps store vehicles and bookings. Streams support filtering, searching and reporting.

The existing CLI does not contain a VehicleFactory or StandardPricingStrategy. The existing documentation mentions them as a seam or pattern, but no such classes were added during the file split.
