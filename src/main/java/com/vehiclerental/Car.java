package com.vehiclerental;

import java.math.BigDecimal;

/**
 * Represents a four-door sedan vehicle in the rental fleet.
 */
final class Car extends Vehicle {
    Car(VehicleId id, String registration, String brand, String model, BigDecimal price, BigDecimal deposit) {
        super(id, registration, brand, model, Category.CAR, price, deposit);
    }

    private Car(Car original, boolean available) { super(original, available); }
    @Override Vehicle withAvailability(boolean available) { return new Car(this, available); }
    @Override String specification() { return "4-door sedan"; }
}
