package com.vehiclerental;

import java.util.NoSuchElementException;

final class BookingService {
    private final VehicleRepository vehicles;
    private final BookingRepository bookings;
    private final PricingStrategy pricing;

    BookingService(VehicleRepository vehicles, BookingRepository bookings, PricingStrategy pricing) {
        this.vehicles = Contracts.required(vehicles, "Vehicle repository");
        this.bookings = Contracts.required(bookings, "Booking repository");
        this.pricing = Contracts.required(pricing, "Pricing strategy");
    }

    // Requires a valid customer, vehicle ID and period. On success, saves the
    // confirmed booking and the reserved vehicle. The in-memory store is single-threaded.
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

    // Centralizes lifecycle rules so every caller follows the same transitions.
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
