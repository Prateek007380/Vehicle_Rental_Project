package com.vehiclerental;

import java.time.LocalDate;

record RentalPeriod(LocalDate pickup, LocalDate returned) { RentalPeriod { if (pickup == null || returned == null || !returned.isAfter(pickup)) throw new IllegalArgumentException("Return date must be after pickup date"); } long days() { return java.time.temporal.ChronoUnit.DAYS.between(pickup, returned); } }
