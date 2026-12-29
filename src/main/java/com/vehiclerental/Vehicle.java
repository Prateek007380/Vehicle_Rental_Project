package com.vehiclerental;

/**
 * Immutable sealed base type representing a rentable vehicle in the fleet.
 * Availability transitions return a new copy without mutating existing instances.
 */
abstract sealed class Vehicle permits Car, Bike, SUV, Truck {
    private final VehicleId id;
    private final String registration;
    private final String brand;
    private final String model;
    private final Category category;
    private final Money dailyPrice;
    private final Money deposit;
    private final boolean available;

    Vehicle(VehicleId id, String registration, String brand, String model, Category category,
            java.math.BigDecimal price, java.math.BigDecimal deposit) {
        this.id = Contracts.required(id, "Vehicle ID");
        this.registration = Contracts.text(registration, "Registration");
        this.brand = Contracts.text(brand, "Brand");
        this.model = Contracts.text(model, "Model");
        this.category = Contracts.required(category, "Category");
        this.dailyPrice = new Money(price);
        if (dailyPrice.amount().signum() == 0) throw new IllegalArgumentException("Daily price must be positive");
        this.deposit = new Money(deposit);
        this.available = true;
    }

    // Subclasses copy the immutable fields when availability changes.
    Vehicle(Vehicle original, boolean available) {
        this.id = original.id;
        this.registration = original.registration;
        this.brand = original.brand;
        this.model = original.model;
        this.category = original.category;
        this.dailyPrice = original.dailyPrice;
        this.deposit = original.deposit;
        this.available = available;
    }

    final VehicleId id() { return id; }
    final String registration() { return registration; }
    final String brand() { return brand; }
    final String model() { return model; }
    final Category category() { return category; }
    final Money dailyPrice() { return dailyPrice; }
    final Money deposit() { return deposit; }
    final boolean available() { return available; }

    // Returns a new vehicle. The original remains unchanged.
    final Vehicle reserve() {
        if (!available) throw new IllegalStateException("Vehicle unavailable");
        return withAvailability(false);
    }

    final Vehicle release() {
        if (available) throw new IllegalStateException("Vehicle is already available");
        return withAvailability(true);
    }

    abstract Vehicle withAvailability(boolean available);
    abstract String specification();
}
