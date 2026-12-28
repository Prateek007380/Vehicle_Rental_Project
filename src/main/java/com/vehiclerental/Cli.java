package com.vehiclerental;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.UUID;

final class Cli {
    private final Scanner input = new Scanner(System.in);
    private final VehicleRepository vehicles;
    private final BookingRepository bookings;
    private final BookingService booking;
    private final NotificationInbox notifications;
    private User current;

    Cli(VehicleRepository vehicles, BookingRepository bookings, BookingService booking, NotificationInbox notifications) {
        this.vehicles = Contracts.required(vehicles, "Vehicle repository");
        this.bookings = Contracts.required(bookings, "Booking repository");
        this.booking = Contracts.required(booking, "Booking service");
        this.notifications = Contracts.required(notifications, "Notification inbox");
    }

    void run() {
        while (true) {
            header("VEHICLE RENTAL MANAGEMENT SYSTEM");
            System.out.println("1. Login\n2. Register\n3. Browse Vehicles\n4. Exit");
            String choice = ask("Choice");
            try {
                switch (choice) {
                    case "1" -> login();
                    case "2" -> register();
                    case "3" -> listVehicles(vehicles.findVehicles());
                    case "4" -> { System.out.println("Goodbye!"); return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
    }

    private void login() {
        String email = ask("Email");
        String password = ask("Password");
        if (email.equals("admin@rental.local") && password.equals("Password123!")) {
            current = new User(new UserId("U001"), "System Admin", email, "bcrypt", Role.ADMIN, true);
            adminMenu();
        } else if (email.equals("manager@rental.local") && password.equals("Password123!")) {
            current = new User(new UserId("U002"), "Rental Manager", email, "bcrypt", Role.RENTAL_MANAGER, true);
            managerMenu();
        } else if (email.equals("customer@rental.local") && password.equals("Password123!")) {
            current = new User(new UserId("U003"), "Demo Customer", email, "bcrypt", Role.CUSTOMER, true);
            customerMenu();
        } else System.out.println("Invalid credentials.");
    }

    private void register() {
        String name = ask("Full name");
        String email = ask("Email");
        current = new User(new UserId("U" + UUID.randomUUID()), name, email, "bcrypt", Role.CUSTOMER, true);
        customerMenu();
    }

    private void customerMenu() {
        while (current != null) {
            header("CUSTOMER DASHBOARD - " + current.name());
            System.out.println("1. View profile\n2. Browse vehicles\n3. Search vehicles\n4. Book a vehicle\n5. My bookings\n6. Make payment\n7. Notifications\n8. Logout");
            try {
                switch (ask("Choice")) {
                    case "1" -> System.out.println(current.name() + " | " + current.email());
                    case "2" -> listVehicles(vehicles.findVehicles());
                    case "3" -> search();
                    case "4" -> makeBooking();
                    case "5" -> listMine();
                    case "6" -> pay();
                    case "7" -> notifications.messages(current.id().value()).forEach(System.out::println);
                    case "8" -> current = null;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
    }

    private void adminMenu() {
        while (current != null) {
            header("ADMIN DASHBOARD");
            System.out.println("1. Dashboard\n2. View vehicles\n3. View bookings\n4. Reports\n5. Logout");
            switch (ask("Choice")) {
                case "1" -> System.out.printf("Vehicles: %d | Available: %d | Bookings: %d%n",
                        vehicles.findVehicles().size(), vehicles.findVehicles().stream().filter(Vehicle::available).count(),
                        bookings.findBookings().size());
                case "2" -> listVehicles(vehicles.findVehicles());
                case "3" -> bookings.findBookings().forEach(b -> System.out.println(b.id() + " " + b.status() + " " + b.vehicle().model()));
                case "4" -> System.out.println("Revenue: " + bookings.findBookings().stream()
                        .map(b -> b.total().amount()).reduce(BigDecimal.ZERO, BigDecimal::add));
                case "5" -> current = null;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void managerMenu() {
        while (current != null) {
            header("RENTAL MANAGER");
            System.out.println("1. Confirmed bookings\n2. Process pickup\n3. Process return\n4. Logout");
            try {
                switch (ask("Choice")) {
                    case "1" -> bookings.findBookings().stream().filter(b -> b.status() == BookingStatus.CONFIRMED)
                            .forEach(b -> System.out.println(b.id() + " " + b.vehicle().model() + " " + b.period()));
                    case "2" -> changeStatus(BookingStatus.ACTIVE);
                    case "3" -> changeStatus(BookingStatus.COMPLETED);
                    case "4" -> current = null;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
    }

    private void changeStatus(BookingStatus target) {
        String id = ask("Booking ID");
        Booking existing = bookings.findBookings().stream().filter(b -> b.id().value().equalsIgnoreCase(id))
                .findFirst().orElseThrow(() -> new NoSuchElementException("Booking not found"));
        Booking updated = booking.changeStatus(existing.id(), target);
        notifications.notify(updated.customerId().value(), "Booking " + updated.id() + " is now " + target);
        System.out.println("Updated.");
    }

    private void makeBooking() {
        VehicleId id = new VehicleId(ask("Vehicle ID"));
        RentalPeriod period = new RentalPeriod(LocalDate.parse(ask("Pickup date (YYYY-MM-DD)")),
                LocalDate.parse(ask("Return date (YYYY-MM-DD)")));
        Booking result = booking.book(current.id(), id, period);
        notifications.notify(current.id().value(), "Booking " + result.id() + " confirmed");
        System.out.println("Booking " + result.id() + " confirmed. Total: " + result.total());
    }

    private void listMine() {
        bookings.findBookings().stream().filter(b -> b.customerId().equals(current.id()))
                .forEach(b -> System.out.println(b.id() + " | " + b.vehicle().brand() + " " + b.vehicle().model()
                        + " | " + b.status() + " | " + b.total()));
    }

    private void pay() {
        String id = ask("Booking ID");
        Booking result = bookings.findBookings().stream()
                .filter(b -> b.id().value().equalsIgnoreCase(id) && b.customerId().equals(current.id()))
                .findFirst().orElseThrow(() -> new NoSuchElementException("Booking not found"));
        PaymentMethod payment = new SimulatedPayment(ask("Payment method (UPI/CARD/CASH/WALLET)"));
        String reference = payment.process(result.total());
        notifications.notify(current.id().value(), "Payment success: " + reference);
        System.out.println("Payment successful. Receipt: " + reference + " | Amount: " + result.total());
    }

    private void search() {
        String query = ask("Brand or model").toLowerCase();
        listVehicles(vehicles.findVehicles().stream()
                .filter(v -> (v.brand() + " " + v.model()).toLowerCase().contains(query)).toList());
    }

    private void listVehicles(List<Vehicle> list) {
        System.out.println("ID     BRAND       MODEL          CATEGORY   PRICE/DAY  STATUS");
        list.forEach(v -> System.out.printf("%-6s %-11s %-14s %-10s %-10s %s%n", v.id(), v.brand(),
                v.model(), v.category(), v.dailyPrice(), v.available() ? "AVAILABLE" : "RENTED"));
    }

    private String ask(String label) {
        System.out.print(label + ": ");
        return input.nextLine().trim();
    }

    private void header(String text) {
        System.out.println("\n====================================================\n  " + text
                + "\n====================================================");
    }
}
