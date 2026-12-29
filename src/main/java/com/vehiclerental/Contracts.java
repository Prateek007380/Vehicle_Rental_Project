package com.vehiclerental;

/**
 * Input validation helpers used to enforce domain invariants across the CLI package.
 */
final class Contracts {
    private Contracts() {}

    /**
     * Validates that a string value is neither {@code null} nor blank.
     *
     * @param value text to validate
     * @param name field name used in error messages
     * @return the validated string
     * @throws IllegalArgumentException if {@code value} is {@code null} or blank
     */
    static String text(String value, String name) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " is required");
        return value;
    }

    /**
     * Validates that a reference value is not {@code null}.
     *
     * @param value reference to validate
     * @param name field name used in error messages
     * @param <T> type of the validated reference
     * @return the validated non-null reference
     * @throws IllegalArgumentException if {@code value} is {@code null}
     */
    static <T> T required(T value, String name) {
        if (value == null) throw new IllegalArgumentException(name + " is required");
        return value;
    }
}
