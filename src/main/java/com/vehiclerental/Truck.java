package com.vehiclerental;

import java.math.BigDecimal;

/**
 * Represents a utility truck in the rental fleet.
 */
final class Truck extends Vehicle {
    Truck(VehicleId id, String registration, String brand, String model, BigDecimal price, BigDecimal deposit) {
        super(id, registration, brand, model, Category.TRUCK, price, deposit);
    }

    private Truck(Truck original, boolean available) { super(original, available); }
    @Override Vehicle withAvailability(boolean available) { return new Truck(this, available); }
    @Override String specification() { return "utility truck"; }
}
