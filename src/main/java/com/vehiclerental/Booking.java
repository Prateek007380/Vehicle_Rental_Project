package com.vehiclerental;

/**
 * Immutable record capturing a vehicle booking, its pricing breakdown, and current status.
 *
 * @param id unique booking identifier
 * @param customerId identifier of the customer who placed the booking
 * @param vehicle reserved vehicle snapshot
 * @param period rental date range
 * @param rentalPrice calculated rental price excluding deposit
 * @param deposit refundable security deposit
 * @param status current lifecycle status
 */
record Booking(BookingId id, UserId customerId, Vehicle vehicle, RentalPeriod period,
               Money rentalPrice, Money deposit, BookingStatus status) {
    Booking {
        Contracts.required(id, "Booking ID");
        Contracts.required(customerId, "Customer ID");
        Contracts.required(vehicle, "Vehicle");
        Contracts.required(period, "Rental period");
        Contracts.required(rentalPrice, "Rental price");
        Contracts.required(deposit, "Deposit");
        Contracts.required(status, "Status");
    }

    /**
     * Returns a copy of this booking transitioned to {@code target}.
     * Only {@code CONFIRMED -> ACTIVE} and {@code ACTIVE -> COMPLETED} are permitted.
     *
     * @param target desired lifecycle status
     * @return updated booking copy
     * @throws IllegalStateException if the transition is not permitted
     */
    Booking withStatus(BookingStatus target) {
        Contracts.required(target, "Target status");
        if (!((status == BookingStatus.CONFIRMED && target == BookingStatus.ACTIVE)
                || (status == BookingStatus.ACTIVE && target == BookingStatus.COMPLETED))) {
            throw new IllegalStateException("Invalid lifecycle transition");
        }
        return new Booking(id, customerId, vehicle, period, rentalPrice, deposit, target);
    }

    /**
     * Returns the combined total of {@code rentalPrice} and {@code deposit}.
     *
     * @return total payable amount
     */
    Money total() { return rentalPrice.add(deposit); }
}
