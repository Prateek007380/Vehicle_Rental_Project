# AOOP mapping

`Vehicle` is abstract and `Car`, `Bike`, `SUV`, and `Truck` satisfy the same contract, demonstrating inheritance, polymorphism and LSP. Vehicle state is private and can only change through `reserve()`/`release()`.

`Money`, `RentalPeriod`, and `VehicleId` are immutable typed value objects with constructor invariants. `BookingService.book()` validates customer/vehicle/period preconditions, checks overlap, reserves the vehicle, and persists the postcondition.

`PricingStrategy` demonstrates Strategy/OCP. `PaymentMethod` is a small ISP seam and `SimulatedPayment` is an adapter-safe implementation. `NotificationObserver` demonstrates Observer. `VehicleRepository` and `BookingRepository` demonstrate Repository and DIP. `BookingStatus` plus `changeStatus()` form an explicit state machine. `Cli` is the composition root and delegates business rules to services.
