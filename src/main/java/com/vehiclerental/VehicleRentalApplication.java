package com.vehiclerental;

public final class VehicleRentalApplication {
    public static void main(String[] args) {
        InMemoryStore store = new InMemoryStore();
        PricingStrategy pricing = new WeekendPricingStrategy();
        BookingService booking = new BookingService(store, store, pricing);
        NotificationInbox inbox = new ConsoleNotificationObserver();
        new Cli(store, store, booking, inbox).run();
    }
}
