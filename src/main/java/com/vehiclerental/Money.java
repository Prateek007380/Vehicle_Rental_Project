package com.vehiclerental;

import java.math.BigDecimal;
import java.math.RoundingMode;

record Money(BigDecimal amount) {
    Money {
        Contracts.required(amount, "Amount");
        if (amount.signum() < 0) throw new IllegalArgumentException("Money must be non-negative");
        amount = amount.setScale(2, RoundingMode.UNNECESSARY);
    }

    Money add(Money other) {
        return new Money(amount.add(Contracts.required(other, "Money").amount));
    }

    @Override public String toString() { return amount.toPlainString(); }
}
