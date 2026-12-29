package com.vehiclerental;

import java.util.List;

/**
 * Repository port for storing and retrieving bookings.
 */
interface BookingRepository { List<Booking> findBookings(); void save(Booking b); }
