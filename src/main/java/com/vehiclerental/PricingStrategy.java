package com.vehiclerental;

/**
 * Strategy interface for computing rental pricing based on a vehicle and rental period.
 */
interface PricingStrategy {
    /**
     * Calculates the rental price for the specified vehicle and date range.
     *
     * @param vehicle vehicle being rented
     * @param period rental date range
     * @return non-negative rental price excluding security deposit
     */
    Money calculate(Vehicle vehicle, RentalPeriod period);
}
