package com.vehiclerental;

import java.util.UUID;

/**
 * Classroom payment implementation that validates inputs and returns a synthetic reference.
 *
 * @param method non-blank payment method label (for example, {@code CARD})
 */
record SimulatedPayment(String method) implements PaymentMethod {
    SimulatedPayment {
        Contracts.text(method, "Payment method");
    }

    @Override public String process(Money amount) {
        Contracts.required(amount, "Payment amount");
        return "SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
