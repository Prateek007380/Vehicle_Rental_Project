package com.vehiclerental;

record UserId(String value) {
    UserId {
        value = Contracts.text(value, "UserId");
    }
    @Override public String toString() { return value; }
}
