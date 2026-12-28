package com.vehiclerental;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

/** Also runnable without Maven or JUnit using the commands in the run guide. */
public final class DomainContractChecks {
    public static void main(String[] args) {
        runAll();
        System.out.println("All domain contract checks passed.");
    }

    static void runAll() {
        expect(IllegalArgumentException.class, () -> new VehicleId(" "));
        expect(IllegalArgumentException.class, () -> new UserId(null));
        expect(IllegalArgumentException.class, () -> new BookingId(""));
        expect(IllegalArgumentException.class, () -> new Money(new BigDecimal("-1")));
        expect(IllegalArgumentException.class, () -> new Money(null));
        check(new Money(new BigDecimal("1")).toString().equals("1.00"), "Money scale");
        expect(IllegalArgumentException.class, () -> new RentalPeriod(null, LocalDate.now()));
        LocalDate friday = LocalDate.of(2026, 1, 2);
        expect(IllegalArgumentException.class, () -> new RentalPeriod(friday, friday));
        expect(IllegalArgumentException.class, () -> new Car(new VehicleId("X"), "", "A", "B",
                BigDecimal.ONE, BigDecimal.ZERO));
        expect(IllegalArgumentException.class, () -> new Car(new VehicleId("X"), "R", "A", "B",
                BigDecimal.ZERO, BigDecimal.ZERO));
        expect(IllegalArgumentException.class, () -> new User(new UserId("U"), "", "a@b", "demo", Role.CUSTOMER, true));
        expect(IllegalArgumentException.class, () -> new SimulatedPayment(""));

        InMemoryStore store = new InMemoryStore();
        List<Vehicle> snapshot = store.findVehicles();
        Vehicle original = snapshot.getFirst();
        expect(UnsupportedOperationException.class, () -> snapshot.clear());
        Vehicle reservedCopy = original.reserve();
        check(original.available() && !reservedCopy.available(), "Vehicle copies preserve original");
        expect(IllegalStateException.class, reservedCopy::reserve);
        expect(IllegalStateException.class, original::release);
        check(store.findById(original.id()).orElseThrow().available(), "No reference escapes to mutate store");

        BookingService service = new BookingService(store, store, new WeekendPricingStrategy());
        RentalPeriod period = new RentalPeriod(friday, friday.plusDays(3));
        Booking booking = service.book(new UserId("U003"), original.id(), period);
        check(booking.rentalPrice().toString().equals("5100.00"), "Weekend pricing");
        check(booking.total().toString().equals("10100.00"), "Total includes deposit");
        check(!store.findById(original.id()).orElseThrow().available(), "Vehicle reserved");
        check(snapshot.getFirst().available(), "Earlier snapshot remains unchanged");
        expect(IllegalStateException.class, () -> service.book(new UserId("U004"), original.id(), period));
        expect(IllegalStateException.class, () -> service.changeStatus(booking.id(), BookingStatus.COMPLETED));
        service.changeStatus(booking.id(), BookingStatus.ACTIVE);
        Booking completed = service.changeStatus(booking.id(), BookingStatus.COMPLETED);
        check(completed.status() == BookingStatus.COMPLETED, "Completed status");
        check(store.findById(original.id()).orElseThrow().available(), "Vehicle released");
        expect(IllegalStateException.class, () -> service.changeStatus(booking.id(), BookingStatus.ACTIVE));
        expect(UnsupportedOperationException.class, () -> store.findBookings().clear());
        expect(NoSuchElementException.class, () -> service.changeStatus(new BookingId("missing"), BookingStatus.ACTIVE));

        Vehicle another = store.findVehicles().get(1);
        BookingService failingPricing = new BookingService(store, store, (v, p) -> { throw new IllegalStateException("pricing"); });
        expect(IllegalStateException.class, () -> failingPricing.book(new UserId("U"), another.id(), period));
        check(store.findById(another.id()).orElseThrow().available(), "Pricing failure leaves vehicle available");

        NotificationInbox inbox = new ConsoleNotificationObserver();
        inbox.notify("U", "first");
        List<String> messages = inbox.messages("U");
        inbox.notify("U", "second");
        check(messages.size() == 1, "Inbox returns a snapshot");
        expect(UnsupportedOperationException.class, () -> messages.add("third"));
        check(new SimulatedPayment("CARD").process(booking.total()).startsWith("SIM-"), "Payment reference");
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }

    private static void expect(Class<? extends Throwable> type, Runnable action) {
        try {
            action.run();
        } catch (Throwable error) {
            if (type.isInstance(error)) return;
            throw new AssertionError("Expected " + type.getSimpleName(), error);
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
}
