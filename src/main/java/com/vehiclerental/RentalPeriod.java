package com.vehiclerental;

import java.time.LocalDate;

/**
 * Immutable half-open rental date range where the return date must be after the pickup date.
 *
 * @param pickup start date of the rental (inclusive)
 * @param returned end date of the rental (exclusive)
 */
record RentalPeriod(LocalDate pickup, LocalDate returned) { RentalPeriod { if (pickup == null || returned == null || !returned.isAfter(pickup)) throw new IllegalArgumentException("Return date must be after pickup date"); } /** Returns the number of rental days in this period. */ long days() { return java.time.temporal.ChronoUnit.DAYS.between(pickup, returned); } }
