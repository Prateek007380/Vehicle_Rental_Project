package com.vehiclerental;

import java.util.UUID;

record SimulatedPayment(String method) implements PaymentMethod {
    SimulatedPayment {
        Contracts.text(method, "Payment method");
    }

    @Override public String process(Money amount) {
        Contracts.required(amount, "Payment amount");
        return "SIM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
