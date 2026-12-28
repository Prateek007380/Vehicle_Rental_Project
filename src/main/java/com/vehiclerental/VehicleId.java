package com.vehiclerental;

record VehicleId(String value) {
    VehicleId {
        value = Contracts.text(value, "VehicleId");
    }
    @Override public String toString() { return value; }
}
