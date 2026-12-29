package com.vehiclerental;

/**
 * Strategy interface for processing rental payments.
 */
interface PaymentMethod {
    /**
     * Processes the given amount and returns a payment reference.
     *
     * @param amount non-null payment amount
     * @return generated transaction reference
     */
    String process(Money amount);
}
