package com.vehiclerental;

import java.math.BigDecimal;

/**
 * Represents a two-wheeler bike in the rental fleet.
 */
final class Bike extends Vehicle {
    Bike(VehicleId id, String registration, String brand, String model, BigDecimal price, BigDecimal deposit) {
        super(id, registration, brand, model, Category.BIKE, price, deposit);
    }

    private Bike(Bike original, boolean available) { super(original, available); }
    @Override Vehicle withAvailability(boolean available) { return new Bike(this, available); }
    @Override String specification() { return "two-wheeler"; }
}
