package com.vehiclerental;
import org.springframework.data.jpa.repository.*; import java.time.*; import java.util.*;
interface UserRepository extends JpaRepository<User,UUID>{Optional<User> findByEmail(String email);long countByRole(Role role);}
interface VehicleRepository extends JpaRepository<Vehicle,UUID>{List<Vehicle> findByAvailableTrueAndMaintenanceFalse();long countByAvailableTrueAndMaintenanceFalse();}
interface BookingRepository extends JpaRepository<Booking,UUID>{List<Booking> findByCustomerId(UUID id);long countByStatus(BookingStatus s);@Query("select count(b)>0 from Booking b where b.vehicle.id=:vehicleId and b.status in :statuses and b.pickupDate < :to and b.returnDate > :from") boolean existsOverlap(UUID vehicleId,LocalDate from,LocalDate to,Collection<BookingStatus> statuses);}
interface PaymentRepository extends JpaRepository<Payment,UUID>{List<Payment> findByBookingCustomerId(UUID id);}
