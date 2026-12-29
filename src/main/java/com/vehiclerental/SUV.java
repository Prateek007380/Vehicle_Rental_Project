package com.vehiclerental;

import java.math.BigDecimal;

/**
 * Represents an all-terrain SUV in the rental fleet.
 */
final class SUV extends Vehicle {
    SUV(VehicleId id, String registration, String brand, String model, BigDecimal price, BigDecimal deposit) {
        super(id, registration, brand, model, Category.SUV, price, deposit);
    }

    private SUV(SUV original, boolean available) { super(original, available); }
    @Override Vehicle withAvailability(boolean available) { return new SUV(this, available); }
    @Override String specification() { return "all-terrain SUV"; }
}
