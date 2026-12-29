package com.vehiclerental;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Single-threaded in-memory repository implementation seeded with sample fleet vehicles.
 * Read methods return unmodifiable snapshots so callers cannot mutate internal state.
 */
final class InMemoryStore implements VehicleRepository, BookingRepository {
    private final Map<VehicleId, Vehicle> vehicles = new LinkedHashMap<>();
    private final Map<BookingId, Booking> bookings = new LinkedHashMap<>();

    InMemoryStore() {
        save(new Car(new VehicleId("V001"), "ABC-001", "Honda", "City", new BigDecimal("1500"), new BigDecimal("5000")));
        save(new Bike(new VehicleId("V002"), "BIK-002", "Royal Enfield", "Classic 350", new BigDecimal("800"), new BigDecimal("2000")));
        save(new SUV(new VehicleId("V003"), "SUV-003", "Tata", "Safari", new BigDecimal("2500"), new BigDecimal("8000")));
    }

    @Override public List<Vehicle> findVehicles() { return List.copyOf(vehicles.values()); }
    @Override public Optional<Vehicle> findById(VehicleId id) {
        return Optional.ofNullable(vehicles.get(Contracts.required(id, "Vehicle ID")));
    }
    @Override public void save(Vehicle vehicle) {
        Contracts.required(vehicle, "Vehicle");
        vehicles.put(vehicle.id(), vehicle);
    }
    @Override public List<Booking> findBookings() { return List.copyOf(bookings.values()); }
    @Override public void save(Booking booking) {
        Contracts.required(booking, "Booking");
        bookings.put(booking.id(), booking);
    }
}
