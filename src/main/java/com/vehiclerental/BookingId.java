package com.vehiclerental;

/**
 * Strongly typed identifier for a booking.
 *
 * @param value non-blank booking identifier
 */
record BookingId(String value) {
    BookingId {
        value = Contracts.text(value, "BookingId");
    }
    @Override public String toString() { return value; }
}
