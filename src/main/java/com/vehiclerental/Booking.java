package com.vehiclerental;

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

    // Only the lifecycle transitions supported by the CLI are allowed.
    Booking withStatus(BookingStatus target) {
        Contracts.required(target, "Target status");
        if (!((status == BookingStatus.CONFIRMED && target == BookingStatus.ACTIVE)
                || (status == BookingStatus.ACTIVE && target == BookingStatus.COMPLETED))) {
            throw new IllegalStateException("Invalid lifecycle transition");
        }
        return new Booking(id, customerId, vehicle, period, rentalPrice, deposit, target);
    }

    Money total() { return rentalPrice.add(deposit); }
}
