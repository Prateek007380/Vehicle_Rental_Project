package com.vehiclerental;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class VehicleRentalUnitTest {
    @Test void moneyAddNormalizesScaleAndRejectsInvalidValues() {
        Money base = new Money(new BigDecimal("100"));
        Money tax = new Money(new BigDecimal("18.5"));
        assertEquals("118.50", base.add(tax).toString());
        assertThrows(IllegalArgumentException.class, () -> new Money(new BigDecimal("-0.01")));
        assertThrows(IllegalArgumentException.class, () -> base.add(null));
    }

    @Test void rentalPeriodCalculatesDaysAndRejectsNonIncreasingDates() {
        LocalDate monday = LocalDate.of(2026, 1, 5);
        RentalPeriod period = new RentalPeriod(monday, monday.plusDays(4));
        assertEquals(4L, period.days());
        assertThrows(IllegalArgumentException.class, () -> new RentalPeriod(monday, monday));
        assertThrows(IllegalArgumentException.class, () -> new RentalPeriod(monday.plusDays(1), monday));
    }

    @Test void vehicleSubclassesExposeCategorySpecificationAndImmutability() {
        Vehicle car = new Car(new VehicleId("C1"), "KA-01", "Honda", "City",
                new BigDecimal("1000"), new BigDecimal("2000"));
        Vehicle bike = new Bike(new VehicleId("B1"), "KA-02", "Royal Enfield", "Classic",
                new BigDecimal("500"), new BigDecimal("1000"));
        Vehicle suv = new SUV(new VehicleId("S1"), "KA-03", "Tata", "Safari",
                new BigDecimal("2000"), new BigDecimal("5000"));
        Vehicle truck = new Truck(new VehicleId("T1"), "KA-04", "Tata", "Ace",
                new BigDecimal("1800"), new BigDecimal("4000"));

        assertEquals(Category.CAR, car.category());
        assertEquals("4-door sedan", car.specification());
        assertEquals(Category.BIKE, bike.category());
        assertEquals("two-wheeler", bike.specification());
        assertEquals(Category.SUV, suv.category());
        assertEquals("all-terrain SUV", suv.specification());
        assertEquals(Category.TRUCK, truck.category());
        assertEquals("utility truck", truck.specification());

        Vehicle reserved = truck.reserve();
        assertTrue(truck.available());
        assertFalse(reserved.available());
        assertTrue(reserved.release().available());
    }

    @Test void weekendPricingAppliesSurchargeOnlyOnWeekendDays() {
        PricingStrategy strategy = new WeekendPricingStrategy();
        Vehicle car = new Car(new VehicleId("V9"), "REG-9", "Toyota", "Etios",
                new BigDecimal("1000"), new BigDecimal("3000"));

        // Monday to Thursday: 3 weekday nights -> 3000.00
        LocalDate monday = LocalDate.of(2026, 1, 5);
        assertEquals("3000.00", strategy.calculate(car, new RentalPeriod(monday, monday.plusDays(3))).toString());

        // Saturday to Monday: 2 weekend nights at 1.20x -> 2400.00
        LocalDate saturday = LocalDate.of(2026, 1, 3);
        assertEquals("2400.00", strategy.calculate(car, new RentalPeriod(saturday, saturday.plusDays(2))).toString());

        // Friday to Monday: 1 weekday + 2 weekend nights -> 3400.00
        LocalDate friday = LocalDate.of(2026, 1, 2);
        assertEquals("3400.00", strategy.calculate(car, new RentalPeriod(friday, friday.plusDays(3))).toString());
    }

    @Test void bookingServiceAllowsRebookingAfterCompletionAndRejectsMissingVehicle() {
        InMemoryStore store = new InMemoryStore();
        BookingService service = new BookingService(store, store, new WeekendPricingStrategy());
        RentalPeriod period = new RentalPeriod(LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 7));

        assertThrows(NoSuchElementException.class,
                () -> service.book(new UserId("U001"), new VehicleId("MISSING"), period));

        VehicleId vehicleId = new VehicleId("V001");
        Booking first = service.book(new UserId("U001"), vehicleId, period);
        assertEquals("B001", first.id().value());
        service.changeStatus(first.id(), BookingStatus.ACTIVE);
        service.changeStatus(first.id(), BookingStatus.COMPLETED);

        Booking second = service.book(new UserId("U002"), vehicleId, period);
        assertEquals("B002", second.id().value());
        assertEquals(BookingStatus.CONFIRMED, second.status());
    }

    @Test void notificationInboxIsolatesUsersAndPaymentRejectsNullAmount() {
        NotificationInbox inbox = new ConsoleNotificationObserver();
        assertTrue(inbox.messages("U1").isEmpty());
        inbox.notify("U1", "Booking confirmed");
        inbox.notify("U2", "Reminder");
        assertEquals(1, inbox.messages("U1").size());
        assertEquals("Booking confirmed", inbox.messages("U1").getFirst());
        assertEquals("Reminder", inbox.messages("U2").getFirst());

        SimulatedPayment payment = new SimulatedPayment("UPI");
        assertTrue(payment.process(new Money(new BigDecimal("500"))).startsWith("SIM-"));
        assertThrows(IllegalArgumentException.class, () -> payment.process(null));
    }
}
