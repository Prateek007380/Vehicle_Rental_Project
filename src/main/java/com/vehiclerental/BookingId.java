package com.vehiclerental;

record BookingId(String value) {
    BookingId {
        value = Contracts.text(value, "BookingId");
    }
    @Override public String toString() { return value; }
}
