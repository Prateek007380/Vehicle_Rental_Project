package com.vehiclerental;

/**
 * Strongly typed identifier for a vehicle.
 *
 * @param value non-blank vehicle identifier
 */
record VehicleId(String value) {
    VehicleId {
        value = Contracts.text(value, "VehicleId");
    }
    @Override public String toString() { return value; }
}
