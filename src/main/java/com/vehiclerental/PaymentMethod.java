package com.vehiclerental;

interface PaymentMethod {
    String process(Money amount);
}
