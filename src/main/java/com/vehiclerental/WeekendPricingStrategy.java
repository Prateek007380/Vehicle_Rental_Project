package com.vehiclerental;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Pricing strategy that applies a 20% surcharge on Saturday and Sunday rental days.
 */
final class WeekendPricingStrategy implements PricingStrategy {
    @Override public Money calculate(Vehicle vehicle, RentalPeriod period) {
        Contracts.required(vehicle, "Vehicle");
        Contracts.required(period, "Rental period");
        BigDecimal total = BigDecimal.ZERO;
        for (LocalDate day = period.pickup(); day.isBefore(period.returned()); day = day.plusDays(1)) {
            BigDecimal multiplier = day.getDayOfWeek().getValue() > 5 ? new BigDecimal("1.20") : BigDecimal.ONE;
            total = total.add(vehicle.dailyPrice().amount().multiply(multiplier));
        }
        return new Money(total.setScale(2, RoundingMode.HALF_UP));
    }
}
