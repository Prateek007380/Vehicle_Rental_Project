package com.vehiclerental;
import java.math.BigDecimal; import java.time.LocalDate; import java.util.UUID;
final class Domain { private Domain(){} }
enum Role { CUSTOMER, ADMIN, RENTAL_MANAGER }
enum Category { CAR, BIKE, SUV, TRUCK }
enum FuelType { PETROL, DIESEL, HYBRID, ELECTRIC }
enum Transmission { MANUAL, AUTOMATIC }
enum BookingStatus { PENDING, CONFIRMED, CANCELLED, ACTIVE, COMPLETED, OVERDUE }
enum PaymentStatus { INITIATED, SUCCESS, FAILED, REFUNDED }
record Money(BigDecimal amount){ public Money{ if(amount==null||amount.signum()<0) throw new IllegalArgumentException("Amount must be non-negative"); amount=amount.setScale(2); } }
record RentalPeriod(LocalDate pickup, LocalDate returned){ public RentalPeriod{ if(pickup==null||returned==null||!returned.isAfter(pickup)) throw new IllegalArgumentException("Return date must be after pickup date"); } public long days(){return java.time.temporal.ChronoUnit.DAYS.between(pickup,returned);} }
record TypedId(UUID value) {}
