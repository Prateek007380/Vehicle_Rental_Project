package com.vehiclerental;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Non-negative monetary amount normalized to two decimal places.
 *
 * @param amount non-negative amount with at most two decimal places
 */
record Money(BigDecimal amount) {
    Money {
        Contracts.required(amount, "Amount");
        if (amount.signum() < 0) throw new IllegalArgumentException("Money must be non-negative");
        amount = amount.setScale(2, RoundingMode.UNNECESSARY);
    }

    /**
     * Returns a new {@code Money} instance representing the sum of this amount and {@code other}.
     *
     * @param other amount to add (must not be {@code null})
     * @return sum of the two amounts
     */
    Money add(Money other) {
        return new Money(amount.add(Contracts.required(other, "Money").amount));
    }

    @Override public String toString() { return amount.toPlainString(); }
}
