package com.vehiclerental;

/**
 * Strongly typed identifier for a user account.
 *
 * @param value non-blank user identifier
 */
record UserId(String value) {
    UserId {
        value = Contracts.text(value, "UserId");
    }
    @Override public String toString() { return value; }
}
