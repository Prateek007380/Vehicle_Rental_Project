package com.vehiclerental;

interface PricingStrategy {
    // Requires a vehicle and period. Returns a non-negative rental price.
    Money calculate(Vehicle vehicle, RentalPeriod period);
}
