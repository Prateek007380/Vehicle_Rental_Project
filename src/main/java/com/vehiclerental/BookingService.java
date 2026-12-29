package com.vehiclerental;

import java.util.NoSuchElementException;

/**
 * Application service coordinating vehicle booking creation and lifecycle status changes.
 */
final class BookingService {
    private final VehicleRepository vehicles;
    private final BookingRepository bookings;
    private final PricingStrategy pricing;

    BookingService(VehicleRepository vehicles, BookingRepository bookings, PricingStrategy pricing) {
        this.vehicles = Contracts.required(vehicles, "Vehicle repository");
        this.bookings = Contracts.required(bookings, "Booking repository");
        this.pricing = Contracts.required(pricing, "Pricing strategy");
    }

    /**
     * Books an available vehicle for the given customer and rental period.
     * Prevents overlapping active or confirmed bookings before reserving the vehicle.
     *
     * @param customer customer placing the booking
     * @param vehicleId target vehicle identifier
     * @param period desired rental period
     * @return newly created confirmed booking
     */
    Booking book(UserId customer, VehicleId vehicleId, RentalPeriod period) {
        Contracts.required(customer, "Customer ID");
        Contracts.required(vehicleId, "Vehicle ID");
        Contracts.required(period, "Rental period");
        Vehicle vehicle = vehicles.findById(vehicleId)
                .orElseThrow(() -> new NoSuchElementException("Vehicle not found"));
        if (!vehicle.available()) throw new IllegalStateException("Vehicle unavailable");

        boolean overlap = bookings.findBookings().stream()
                .filter(b -> b.vehicle().id().equals(vehicleId))
                .filter(b -> b.status() != BookingStatus.CANCELLED && b.status() != BookingStatus.COMPLETED)
                .anyMatch(b -> b.period().pickup().isBefore(period.returned())
                        && period.pickup().isBefore(b.period().returned()));
        if (overlap) throw new IllegalStateException("Overlapping booking exists");

        Money price = Contracts.required(pricing.calculate(vehicle, period), "Calculated price");
        Vehicle reserved = vehicle.reserve();
        Booking result = new Booking(new BookingId("B" + String.format("%03d", bookings.findBookings().size() + 1)),
                customer, reserved, period, price, vehicle.deposit(), BookingStatus.CONFIRMED);
        vehicles.save(reserved);
        bookings.save(result);
        return result;
    }

    /**
     * Transitions an existing booking to {@code target} using domain lifecycle rules
     * and releases the associated vehicle when completed.
     *
     * @param id booking identifier
     * @param target target lifecycle status
     * @return updated booking
     */
    Booking changeStatus(BookingId id, BookingStatus target) {
        Contracts.required(id, "Booking ID");
        Booking booking = bookings.findBookings().stream().filter(b -> b.id().equals(id)).findFirst()
                .orElseThrow(() -> new NoSuchElementException("Booking not found"));
        Booking updated = booking.withStatus(target);
        if (target == BookingStatus.COMPLETED) vehicles.save(booking.vehicle().release());
        bookings.save(updated);
        return updated;
    }
}
